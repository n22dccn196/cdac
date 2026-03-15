package vn.ptithcm.e22.myauction.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import vn.ptithcm.e22.myauction.entity.Account;
import vn.ptithcm.e22.myauction.entity.Auction;
import vn.ptithcm.e22.myauction.entity.Auction_Detail;
import vn.ptithcm.e22.myauction.entity.Product;
import vn.ptithcm.e22.myauction.entity.User;
import vn.ptithcm.e22.myauction.repository.AccountRepository;
import vn.ptithcm.e22.myauction.repository.AuctionRepository;
import vn.ptithcm.e22.myauction.repository.ProductRepository;
import vn.ptithcm.e22.myauction.repository.RoomRepository;
import vn.ptithcm.e22.myauction.repository.UserRepository;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Controller
public class AuctionController {
    
    private static final Logger logger = LoggerFactory.getLogger(AuctionController.class);
    
    @Autowired
    ProductRepository productRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    AccountRepository accountRepository;
    @Autowired
    RoomRepository roomRepository;
    @Autowired
    AuctionRepository auctionRepository;

    @GetMapping("/auction/{product_id}")
    public String getProduct(Model model, @PathVariable("product_id") String productId) {

        try {
            Product product = productRepository.findById(productId);
            if (product == null) {
                logger.error("Product not found: " + productId);
                return "redirect:/";
            }

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Account account = accountRepository.findByUsername(authentication.getName());
            User user = userRepository.findByAccount(account);

            model.addAttribute("product", product);
            if (user != null) {
                model.addAttribute("currentUser", user);
            }

            // Debug: Check product data - SỬA TẤT CẢ thành getTime()
            logger.info("Product ID: " + product.getId());
            logger.info("Product amount time (seconds): " + product.getTime()); // SỬA: getTime()
            logger.info("Product status: " + product.getStatus());
            logger.info("Product approved at: " + product.getApprovedAt());

            // Tính thời gian kết thúc = product_approved_at + product_amount_time (giây)
            if (product.getApprovedAt() != null && product.getTime() != null) {
                try {
                    // Lấy thời gian admin chấp nhận (product_approved_at)
                    LocalDateTime approvedTime = product.getApprovedAt();
                    
                    // Cộng thêm product_amount_time (giây)
                    LocalDateTime endTime = approvedTime.plusSeconds(product.getTime()); // SỬA: getTime()

                    // Format để hiển thị
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
                    String endTimeStr = endTime.format(formatter);
                    model.addAttribute("auctionEndTime", endTimeStr);
                    
                    // Tính milliseconds để JavaScript sử dụng
                    long endTimeMillis = endTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
                    model.addAttribute("auctionEndTimeMillis", endTimeMillis);
                    
                    // Thời gian bắt đầu để hiển thị (nếu cần)
                    String startTimeStr = approvedTime.format(formatter);
                    model.addAttribute("auctionStartTime", startTimeStr);
                    
                    logger.info("Auction start time (approved at): " + startTimeStr);
                    logger.info("Calculated auction end time: " + endTimeStr);
                    logger.info("End time milliseconds: " + endTimeMillis);
                    
                    // Kiểm tra xem đấu giá đã kết thúc chưa
                    LocalDateTime now = LocalDateTime.now();
                    boolean isExpired = now.isAfter(endTime);
                    model.addAttribute("auctionExpired", isExpired);
                    
                    if (isExpired) {
                        logger.info("Auction has expired");
                    } else {
                        long remainingSeconds = java.time.Duration.between(now, endTime).getSeconds();
                        logger.info("Time remaining: " + remainingSeconds + " seconds");
                    }
                    
                } catch (Exception e) {
                    logger.error("Error calculating end time: ", e);
                    model.addAttribute("auctionEndTime", "Không xác định");
                    model.addAttribute("auctionEndTimeMillis", 0);
                    model.addAttribute("auctionExpired", false);
                }
            } else {
                logger.warn("Missing approved time or amount time");
                logger.warn("Approved at: " + product.getApprovedAt());
                logger.warn("Amount time: " + product.getTime()); // SỬA: getTime()
                
                if (product.getApprovedAt() == null) {
                    model.addAttribute("auctionEndTime", "Chưa được duyệt");
                } else {
                    model.addAttribute("auctionEndTime", "Chưa xác định thời gian");
                }
                model.addAttribute("auctionEndTimeMillis", 0);
                model.addAttribute("auctionExpired", false);
            }
            
            // Lấy thông tin auction nếu có (để hiển thị thêm thông tin)
            Optional<Auction> auctionOpt = roomRepository.findById(productId);
            if (auctionOpt.isPresent()) {
                model.addAttribute("auction", auctionOpt.get());
            }
            
            // Lấy danh sách người tham gia đấu giá
            try {
                List<Auction_Detail> participants = auctionRepository.findAllByProduct(productId);
                model.addAttribute("participants", participants);
                logger.info("Found " + participants.size() + " participants");
            } catch (Exception e) {
                logger.error("Error loading participants: ", e);
            }

        } catch (Exception e) {
            logger.error("Error in auction controller: ", e);
            return "redirect:/";
        }

        return "auction/index";
    }
}