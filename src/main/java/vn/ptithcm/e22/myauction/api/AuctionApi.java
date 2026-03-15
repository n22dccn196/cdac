package vn.ptithcm.e22.myauction.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import vn.ptithcm.e22.myauction.controller.HomeController;
import vn.ptithcm.e22.myauction.entity.Account;
import vn.ptithcm.e22.myauction.entity.Auction_Detail;
import vn.ptithcm.e22.myauction.entity.Product;
import vn.ptithcm.e22.myauction.entity.User;
import vn.ptithcm.e22.myauction.repository.AccountRepository;
import vn.ptithcm.e22.myauction.repository.AuctionRepository;
import vn.ptithcm.e22.myauction.repository.ProductRepository;
import vn.ptithcm.e22.myauction.repository.UserRepository;
import vn.ptithcm.e22.myauction.dto.AuctionParticipantDTO;
import vn.ptithcm.e22.myauction.dto.AuctionWinnerDTO;

import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Comparator;

@RestController
@RequestMapping(value = "/api/auction/")
public class AuctionApi {

        Logger logger = LoggerFactory.getLogger(HomeController.class);
        @Autowired
        AccountRepository accountRepository;

        @Autowired
        ProductRepository productRepository;

        @Autowired
        UserRepository userRepository;

        @Autowired
        AuctionRepository auctionRepository;

        @PostMapping(value = "bid")
        public ResponseEntity<?> saveBidProduct(
                        @RequestParam("product_id") String productId,
                        @RequestParam("auction_price") Double price) {

                try {
                        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                        Account account = accountRepository.findByUsername(authentication.getName());
                        User user = userRepository.findByAccount(account);
                        String userId = user.getId();

                        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
                        LocalDateTime now = LocalDateTime.now();
                        String time = dtf.format(now);

                        if (price == null) {
                                return new ResponseEntity<>("Không thể bỏ trống giá", HttpStatus.BAD_REQUEST);
                        }

                        Product product = productRepository.findById(productId);

                        if (product.getSeller().getId().equals(user.getId())) {
                                return new ResponseEntity<>("Người bán không thể đấu giá", HttpStatus.BAD_REQUEST);
                        }

                        if (product.getStart_price() < price &&
                                        price >= (getMaxpriceAuction(productId) + product.getGap())) {

                                auctionRepository.save(
                                                Auction_Detail.builder()
                                                                .user(userId)
                                                                .product(productId)
                                                                .time(time)
                                                                .price(price)
                                                                .build());

                                return new ResponseEntity<>("Đấu giá thành công", HttpStatus.OK);
                        } else {
                                return new ResponseEntity<>("Kiểm tra lại giá", HttpStatus.BAD_REQUEST);
                        }

                } catch (Exception ex) {
                        logger.error("Error in bid: ", ex);
                        return new ResponseEntity<>("Lỗi đấu giá", HttpStatus.BAD_REQUEST);
                }
        }

        @GetMapping("/participants/{product_id}")
        public List<AuctionParticipantDTO> getAllParticipantsForAuction(@PathVariable("product_id") String productId) {
                List<Auction_Detail> auctions = auctionRepository
                                .findAll()
                                .stream()
                                .filter(auction -> auction.getProduct().compareTo(productId) == 0)
                                .collect(Collectors.toList());

                return auctions.stream().map(ad -> {
                        // ad.getUser() đang là userId -> map sang userName
                        User bidder = userRepository.findById(ad.getUser());
                        String displayName = bidder != null && bidder.getName() != null ? bidder.getName() : ad.getUser();
                        return new AuctionParticipantDTO(ad.getTime(), displayName, ad.getPrice());
                }).collect(Collectors.toList());
        }

        @GetMapping("/max-price-product/{product_id}")
        public Double getMaxpriceAuction(@PathVariable("product_id") String productId) {

                List<Auction_Detail> auctions = auctionRepository
                                .findAll()
                                .stream()
                                .filter(
                                                auction -> auction.getProduct().compareTo(productId) == 0) // Example
                                                                                                           // filter
                                                                                                           // condition
                                .collect(Collectors.toList());

                Auction_Detail auction = auctions.stream().max(Comparator.comparingDouble(Auction_Detail::getPrice))
                                .orElse(Auction_Detail.builder().price(0d).build());
                return auction.getPrice();
        }

        @GetMapping("/winner/{product_id}")
        public ResponseEntity<?> getAuctionWinner(@PathVariable("product_id") String productId) {
                try {
                        // Kiểm tra trạng thái sản phẩm trước
                        Product product = productRepository.findById(productId);
                        if (product == null) {
                                return new ResponseEntity<>("Sản phẩm không tồn tại", HttpStatus.NOT_FOUND);
                        }

                        // Chỉ trả về winner cho sản phẩm đã bán hoặc kết thúc đấu giá
                        if (!"SOLD".equals(product.getStatus())) {
                                return new ResponseEntity<>("Đấu giá chưa kết thúc", HttpStatus.BAD_REQUEST);
                        }

                        List<Auction_Detail> auctions = auctionRepository
                                        .findAll()
                                        .stream()
                                        .filter(auction -> auction.getProduct().compareTo(productId) == 0)
                                        .collect(Collectors.toList());

                        if (auctions.isEmpty()) {
                                return new ResponseEntity<>("Không có người tham gia đấu giá", HttpStatus.NOT_FOUND);
                        }

                        Auction_Detail winnerAuction = auctions.stream()
                                        .max(Comparator.comparingDouble(Auction_Detail::getPrice))
                                        .orElse(null);

                        if (winnerAuction == null) {
                                return new ResponseEntity<>("Không tìm thấy người thắng", HttpStatus.NOT_FOUND);
                        }

                        // Map userId -> userName
                        User winner = userRepository.findById(winnerAuction.getUser());
                        String winnerName = winner != null ? winner.getName() : winnerAuction.getUser();
                        AuctionWinnerDTO dto = new AuctionWinnerDTO(winnerName, winnerAuction.getPrice());
                        return new ResponseEntity<>(dto, HttpStatus.OK);
                } catch (Exception ex) {
                        logger.error("Error getting auction winner: ", ex);
                        return new ResponseEntity<>("Lỗi khi lấy thông tin người thắng",
                                        HttpStatus.INTERNAL_SERVER_ERROR);
                }
        }

}
