package vn.ptithcm.e22.myauction.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import vn.ptithcm.e22.myauction.entity.Account;
import vn.ptithcm.e22.myauction.entity.Auction;
import vn.ptithcm.e22.myauction.entity.Product;
import vn.ptithcm.e22.myauction.entity.User;
import vn.ptithcm.e22.myauction.repository.AccountRepository;
import vn.ptithcm.e22.myauction.repository.ProductRepository;
import vn.ptithcm.e22.myauction.repository.RoomRepository;
import vn.ptithcm.e22.myauction.repository.UserRepository;

import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.time.LocalDateTime;

@RestController
@RequestMapping(value = "/api/product/")
public class ProductApi {

    private static final Logger logger = LoggerFactory.getLogger(ProductApi.class);

    @Autowired
    ProductRepository productRepository;

    @Autowired
    RoomRepository roomRepository;

    @Autowired
    AccountRepository accountRepository;

    @Autowired
    UserRepository userRepository;

    @PostMapping(value = "approve")
    public ResponseEntity<?> approveProduct(@RequestParam("product_id") String productId) {
        if (productId != "") {
            try {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                Account account = accountRepository.findByUsername(authentication.getName());
                User user = userRepository.findByAccount(account);

                Product product = productRepository.findById(productId);
                product.setStatus("SELLING");
                product.setApprovedAt(LocalDateTime.now()); // Set approval timestamp

                Auction room = new Auction();
                DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
                LocalDateTime now = LocalDateTime.now();
                String time = dtf.format(now);
                room.setId(productId);
                room.setStatus("PROCESSING");
                room.setTime(time);
                room.setEmployee(user);

                productRepository.save(product);
                roomRepository.save(room);
                return new ResponseEntity<>("success", HttpStatus.OK);
            } catch (Exception ex) {
                return new ResponseEntity<>(HttpStatus.EXPECTATION_FAILED);
            }
        }
        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

    @PostMapping(value = "reject")
    public ResponseEntity<?> rejectProduct(@RequestParam("product_id") String productId) {
        if (productId != "") {
            try {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                Account account = accountRepository.findByUsername(authentication.getName());
                User user = userRepository.findByAccount(account);

                Product product = productRepository.findById(productId);
                product.setStatus("REJECTED");

                Auction room = new Auction();
                DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
                LocalDateTime now = LocalDateTime.now();
                String time = dtf.format(now);
                room.setId(productId);
                room.setStatus(product.getStatus());
                room.setTime(time);
                room.setEmployee(user);

                productRepository.save(product);
                roomRepository.save(room);
                return new ResponseEntity<>("success", HttpStatus.OK);
            } catch (Exception ex) {
                return new ResponseEntity<>(HttpStatus.EXPECTATION_FAILED);
            }
        }
        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

    @PostMapping(value = "end")
    public ResponseEntity<?> endProduct(@RequestParam("product_id") String productId) {
        logger.info("End product called with ID: " + productId);
        
        if (productId != null && !productId.isEmpty()) {
            try {
                Product product = productRepository.findById(productId);
                if (product == null) {
                    return new ResponseEntity<>("Product not found", HttpStatus.NOT_FOUND);
                }
                
                Optional<Auction> tempRoom = roomRepository.findById(productId);
                if (tempRoom.isPresent()) {
                    Auction room = tempRoom.get();
                    product.setStatus("SOLD");
                    room.setStatus("END");
                    productRepository.save(product);
                    roomRepository.save(room);
                    logger.info("Product ended successfully: " + productId);
                } else {
                    product.setStatus("SOLD");
                    productRepository.save(product);
                    logger.info("Product ended (no auction room): " + productId);
                }

                return new ResponseEntity<>("success", HttpStatus.OK);
            } catch (Exception ex) {
                logger.error("Error ending product: ", ex);
                return new ResponseEntity<>("Error: " + ex.getMessage(), HttpStatus.EXPECTATION_FAILED);
            }
        }
        return new ResponseEntity<>("Invalid product ID", HttpStatus.BAD_REQUEST);
    }
}
