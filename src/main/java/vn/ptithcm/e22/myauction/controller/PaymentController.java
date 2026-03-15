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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.ResponseEntity;

import vn.ptithcm.e22.myauction.entity.Account;
import vn.ptithcm.e22.myauction.entity.Auction_Detail;
import vn.ptithcm.e22.myauction.entity.Product;
import vn.ptithcm.e22.myauction.entity.User;
import vn.ptithcm.e22.myauction.entity.PaymentRequest;
import vn.ptithcm.e22.myauction.repository.AccountRepository;
import vn.ptithcm.e22.myauction.repository.AuctionRepository;
import vn.ptithcm.e22.myauction.repository.ProductRepository;
import vn.ptithcm.e22.myauction.repository.UserRepository;
import vn.ptithcm.e22.myauction.repository.PaymentRequestRepository;
import vn.ptithcm.e22.myauction.entity.WinnerTransfer;
import vn.ptithcm.e22.myauction.repository.WinnerTransferRepository;
import vn.ptithcm.e22.myauction.service.IMomoService;
import vn.ptithcm.e22.myauction.dto.OrderInfoModel;
import vn.ptithcm.e22.myauction.dto.MomoCreatePaymentResponseModel;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.HashMap;

@Controller
@RequestMapping("/payment")
public class PaymentController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private PaymentRequestRepository paymentRequestRepository;

    @Autowired
    private WinnerTransferRepository winnerTransferRepository;

    @Autowired
    private IMomoService momoService;

    @GetMapping("/{product_id}")
    public String paymentPage(Model model, @PathVariable("product_id") String productId) {
        try {
            // Lấy thông tin sản phẩm
            Product product = productRepository.findById(productId);
            if (product == null) {
                logger.error("Product not found: " + productId);
                return "redirect:/";
            }

            // Lấy thông tin người dùng hiện tại
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Account account = accountRepository.findByUsername(authentication.getName());
            User currentUser = userRepository.findByAccount(account);

            if (currentUser == null) {
                logger.error("User not found for username: " + authentication.getName());
                return "redirect:/login";
            }

            // Lấy thông tin người thắng đấu giá
            List<Auction_Detail> auctions = auctionRepository
                    .findAll()
                    .stream()
                    .filter(auction -> auction.getProduct().compareTo(productId) == 0)
                    .collect(Collectors.toList());

            if (auctions.isEmpty()) {
                logger.error("No auction found for product: " + productId);
                return "redirect:/";
            }

            Auction_Detail winnerAuction = auctions.stream()
                    .max(Comparator.comparingDouble(Auction_Detail::getPrice))
                    .orElse(null);

            if (winnerAuction == null) {
                logger.error("No winner found for product: " + productId);
                return "redirect:/";
            }

            // Xác định người thắng hiện tại (có xem xét WinnerTransfer)
            String currentWinnerName = getCurrentWinnerName(productId);

            // Kiểm tra xem người dùng hiện tại có phải là người thắng hiện tại không
            if (currentWinnerName == null || !currentWinnerName.equals(currentUser.getName())) {
                logger.error("Current user is not the current winner. Current Winner: " + currentWinnerName
                        + ", Current User: "
                        + currentUser.getName() + ", Original Winner: " + winnerAuction.getUser());
                return "redirect:/auction/" + productId;
            }

            logger.info("Payment access granted for current winner: " + currentUser.getName() + " for product: "
                    + productId);

            // Kiểm tra xem đã có yêu cầu thanh toán ACTIVE chưa
            Optional<PaymentRequest> existingRequest = paymentRequestRepository.findActiveByProductId(productId);
            if (existingRequest.isPresent()) {
                return "redirect:/payment/status/" + existingRequest.get().getId();
            }

            // Lấy giá thắng hiện tại (có xem xét transfer)
            Double currentWinningPrice = getCurrentWinningPrice(productId);
            if (currentWinningPrice == null) {
                currentWinningPrice = winnerAuction.getPrice(); // fallback to original price
            }

            // Thêm thông tin vào model
            model.addAttribute("product", product);
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("winnerAuction", winnerAuction);
            model.addAttribute("winningPrice", currentWinningPrice);

            // Thông tin thanh toán ngân hàng
            model.addAttribute("bankAccountName", "admin");
            model.addAttribute("bankName", "ptit");
            model.addAttribute("bankAccountNumber", "111111111");

            logger.info("Payment page loaded for user: " + currentUser.getName() + ", product: " + productId
                    + ", price: " + winnerAuction.getPrice());

            return "payment/index";

        } catch (Exception e) {
            logger.error("Error loading payment page: ", e);
            return "redirect:/";
        }
    }

    @PostMapping("/confirm")
    public String confirmPayment(@RequestParam("product_id") String productId,
            @RequestParam("winning_price") Double winningPrice,
            @RequestParam(value = "payment_note", required = false) String paymentNote,
            Model model) {
        try {
            // Lấy thông tin người dùng hiện tại
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Account account = accountRepository.findByUsername(authentication.getName());
            User currentUser = userRepository.findByAccount(account);

            if (currentUser == null) {
                logger.error("User not found for username: " + authentication.getName());
                return "redirect:/login";
            }

            // Lấy thông tin sản phẩm
            Product product = productRepository.findById(productId);
            if (product == null) {
                logger.error("Product not found: " + productId);
                return "redirect:/";
            }

            // Kiểm tra xem đã có yêu cầu thanh toán ACTIVE cho sản phẩm này chưa
            if (paymentRequestRepository.findActiveByProductId(productId).isPresent()) {
                logger.warn("Active payment request already exists for product: " + productId);
                return "redirect:/payment/" + productId + "?error=already_requested";
            }

            // Tạo yêu cầu thanh toán thủ công
            PaymentRequest paymentRequest = new PaymentRequest();
            paymentRequest.setProduct(product);
            paymentRequest.setWinner(currentUser);
            paymentRequest.setWinningPrice(winningPrice);
            paymentRequest.setRequestTime(java.time.LocalDateTime.now());
            paymentRequest.setPaymentStatus(PaymentRequest.PaymentStatus.PENDING);
            paymentRequest.setPaymentProofNote(paymentNote);
            paymentRequest.setPaymentMethod("MANUAL");

            paymentRequestRepository.save(paymentRequest);

            logger.info("Payment request created: " + paymentRequest.getId() + " for product: " + productId);

            return "redirect:/payment/confirmation/" + paymentRequest.getId();

        } catch (Exception e) {
            logger.error("Error creating payment request: ", e);
            model.addAttribute("error", "Có lỗi xảy ra khi tạo yêu cầu thanh toán: " + e.getMessage());
            return "redirect:/payment/" + productId + "?error=exception";
        }
    }

    @GetMapping("/confirmation/{request_id}")
    public String paymentConfirmation(@PathVariable("request_id") String requestId, Model model) {
        try {
            PaymentRequest paymentRequest = paymentRequestRepository.findById(requestId).orElse(null);

            if (paymentRequest == null) {
                logger.error("Payment request not found: " + requestId);
                return "redirect:/";
            }

            model.addAttribute("paymentRequest", paymentRequest);
            model.addAttribute("product", paymentRequest.getProduct());
            model.addAttribute("winner", paymentRequest.getWinner());

            return "payment/confirmation";

        } catch (Exception e) {
            logger.error("Error loading payment confirmation: ", e);
            return "redirect:/";
        }
    }

    @GetMapping("/status/{request_id}")
    public String paymentStatus(@PathVariable("request_id") String requestId, Model model) {
        try {
            PaymentRequest paymentRequest = paymentRequestRepository.findById(requestId).orElse(null);

            if (paymentRequest == null) {
                logger.error("Payment request not found: " + requestId);
                return "redirect:/";
            }

            model.addAttribute("paymentRequest", paymentRequest);

            return "payment/status";

        } catch (Exception e) {
            logger.error("Error loading payment status: ", e);
            return "redirect:/";
        }
    }

    /**
     * Helper method để xác định người thắng hiện tại của một sản phẩm
     * Xem xét cả WinnerTransfer và Auction_Detail
     */
    private String getCurrentWinnerName(String productId) {
        try {
            // Kiểm tra xem có winner transfer không
            List<WinnerTransfer> transfers = winnerTransferRepository.findByProductIdOrderByTransferTimeDesc(productId);

            if (!transfers.isEmpty()) {
                // Nếu có transfer, lấy người thắng từ transfer mới nhất
                WinnerTransfer latestTransfer = transfers.get(0);
                return latestTransfer.getNewWinner().getName();
            } else {
                // Nếu không có transfer, lấy người có giá cao nhất từ auction
                List<Auction_Detail> allAuctions = auctionRepository.findAll();
                Auction_Detail winnerAuction = allAuctions.stream()
                        .filter(auction -> auction.getProduct().equals(productId))
                        .max(Comparator.comparingDouble(Auction_Detail::getPrice))
                        .orElse(null);

                if (winnerAuction == null) {
                    return null;
                }
                // winnerAuction.getUser() hiện đang là userId, cần map sang tên hiển thị
                User winner = userRepository.findById(winnerAuction.getUser());
                return winner != null ? winner.getName() : null;
            }
        } catch (Exception e) {
            logger.error("Error determining current winner for product: " + productId, e);
            return null;
        }
    }

    /**
     * Helper method để lấy giá thắng hiện tại của một sản phẩm
     * Xem xét cả WinnerTransfer và Auction_Detail
     */
    private Double getCurrentWinningPrice(String productId) {
        try {
            // Kiểm tra xem có winner transfer không
            List<WinnerTransfer> transfers = winnerTransferRepository.findByProductIdOrderByTransferTimeDesc(productId);

            if (!transfers.isEmpty()) {
                // Nếu có transfer, lấy giá từ transfer mới nhất
                WinnerTransfer latestTransfer = transfers.get(0);
                return latestTransfer.getNewPrice();
            } else {
                // Nếu không có transfer, lấy giá cao nhất từ auction
                List<Auction_Detail> allAuctions = auctionRepository.findAll();
                Auction_Detail winnerAuction = allAuctions.stream()
                        .filter(auction -> auction.getProduct().equals(productId))
                        .max(Comparator.comparingDouble(Auction_Detail::getPrice))
                        .orElse(null);

                return winnerAuction != null ? winnerAuction.getPrice() : null;
            }
        } catch (Exception e) {
            logger.error("Error determining current winning price for product: " + productId, e);
            return null;
        }
    }

    /**
     * Tạo payment URL MoMo
     */
    @PostMapping("/momo/create")
    public String createMomoPayment(@RequestParam("product_id") String productId,
            @RequestParam("winning_price") Double winningPrice,
            @RequestParam("full_name") String fullName) {
        try {
            // Validate amount for MoMo sandbox constraints
            if (winningPrice == null || winningPrice <= 0) {
                return "redirect:/payment/" + productId + "?error=invalid_amount";
            }
            // MoMo sandbox thường từ 1,000 đến 50,000,000 VND
            if (winningPrice > 50_000_000d) {
                return "redirect:/payment/" + productId + "?error=amount_too_large";
            }
            // Lấy thông tin người dùng hiện tại
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Account account = accountRepository.findByUsername(authentication.getName());
            User currentUser = userRepository.findByAccount(account);

            if (currentUser == null) {
                logger.error("User not found for username: " + authentication.getName());
                return "redirect:/login";
            }

            // Lấy thông tin sản phẩm
            Product product = productRepository.findById(productId);
            if (product == null) {
                logger.error("Product not found: " + productId);
                return "redirect:/";
            }

            // Kiểm tra xem đã có yêu cầu thanh toán ACTIVE cho sản phẩm này chưa
            if (paymentRequestRepository.findActiveByProductId(productId).isPresent()) {
                logger.warn("Active payment request already exists for product: " + productId);
                return "redirect:/payment/" + productId + "?error=already_requested";
            }

            // Tạo order info cho MoMo
            OrderInfoModel orderInfo = new OrderInfoModel();
            orderInfo.setFullName(fullName);
            orderInfo.setOrderInfo("Thanh toán đấu giá sản phẩm: " + product.getName());
            orderInfo.setAmount(winningPrice.longValue());
            orderInfo.setProductId(productId);

            // Gọi MoMo API
            MomoCreatePaymentResponseModel momoResponse = momoService.createPaymentAsync(orderInfo);

            logger.info("MoMo API response - ErrorCode: {}, Message: {}, PayUrl: {}",
                    momoResponse.getErrorCode(), momoResponse.getMessage(), momoResponse.getPayUrl());

            if (momoResponse.getErrorCode() == 0) {
                // Tạo payment request với method MOMO và status PENDING
                PaymentRequest paymentRequest = new PaymentRequest();
                paymentRequest.setProduct(product);
                paymentRequest.setWinner(currentUser);
                paymentRequest.setWinningPrice(winningPrice);
                paymentRequest.setRequestTime(java.time.LocalDateTime.now());
                paymentRequest.setPaymentStatus(PaymentRequest.PaymentStatus.PENDING);
                paymentRequest.setPaymentMethod("MOMO");
                paymentRequest.setPaymentProofNote("MoMo OrderId: " + momoResponse.getOrderId());

                paymentRequestRepository.save(paymentRequest);

                logger.info("MoMo payment request created: " + paymentRequest.getId() +
                        " for product: " + productId + ", MoMo OrderId: " + momoResponse.getOrderId());

                // Redirect đến MoMo payment URL
                return "redirect:" + momoResponse.getPayUrl();
            } else {
                logger.error("MoMo payment creation failed - ErrorCode: {}, Message: {}",
                        momoResponse.getErrorCode(), momoResponse.getMessage());
                return "redirect:/payment/" + productId + "?error=momo_failed&message=" +
                        java.net.URLEncoder.encode(momoResponse.getMessage(), "UTF-8");
            }

        } catch (Exception e) {
            logger.error("Error creating MoMo payment: ", e);
            return "redirect:/payment/" + productId + "?error=system_error";
        }
    }

    /**
     * Callback từ MoMo sau khi user thanh toán
     */
    @GetMapping("/momo/callback")
    public String momoCallback(HttpServletRequest request, Model model) {
        try {
            Map<String, String> params = new HashMap<>();
            request.getParameterMap().forEach((key, values) -> {
                if (values.length > 0) {
                    params.put(key, values[0]);
                }
            });

            String orderId = params.get("orderId");
            String resultCode = params.get("resultCode");
            String message = params.get("message");

            logger.info("MoMo callback received - OrderId: {}, ResultCode: {}, Message: {}",
                    orderId, resultCode, message);

            if ("0".equals(resultCode)) {
                // Thanh toán thành công
                // Tự động confirm payment request
                autoConfirmMomoPayment(orderId);

                model.addAttribute("success", true);
                model.addAttribute("message", "Thanh toán MoMo thành công!");
                model.addAttribute("orderId", orderId);
            } else {
                // Thanh toán thất bại
                model.addAttribute("success", false);
                model.addAttribute("message", "Thanh toán MoMo thất bại: " + message);
                model.addAttribute("orderId", orderId);
            }

            return "payment/momo_result";

        } catch (Exception e) {
            logger.error("Error processing MoMo callback: ", e);
            model.addAttribute("success", false);
            model.addAttribute("message", "Có lỗi xảy ra khi xử lý kết quả thanh toán");
            return "payment/momo_result";
        }
    }

    /**
     * Notify từ MoMo server (IPN)
     */
    @PostMapping("/momo/notify")
    public ResponseEntity<String> momoNotify(HttpServletRequest request) {
        try {
            Map<String, String> params = new HashMap<>();
            request.getParameterMap().forEach((key, values) -> {
                if (values.length > 0) {
                    params.put(key, values[0]);
                }
            });

            String signature = params.get("signature");
            String orderId = params.get("orderId");
            String resultCode = params.get("resultCode");

            logger.info("MoMo notify received - OrderId: {}, ResultCode: {}", orderId, resultCode);

            // Verify signature
            if (!momoService.verifySignature(params, signature)) {
                logger.warn("Invalid MoMo signature for OrderId: {}", orderId);
                return ResponseEntity.badRequest().body("Invalid signature");
            }

            if ("0".equals(resultCode)) {
                // Thanh toán thành công, auto confirm
                autoConfirmMomoPayment(orderId);
            }

            return ResponseEntity.ok("Received");

        } catch (Exception e) {
            logger.error("Error processing MoMo notify: ", e);
            return ResponseEntity.status(500).body("Error");
        }
    }

    /**
     * Tự động confirm payment request cho MoMo
     */
    private void autoConfirmMomoPayment(String momoOrderId) {
        try {
            // Tìm payment request theo MoMo OrderId
            List<PaymentRequest> paymentRequests = paymentRequestRepository.findAll()
                    .stream()
                    .filter(pr -> pr.getPaymentMethod().equals("MOMO") &&
                            pr.getPaymentProofNote() != null &&
                            pr.getPaymentProofNote().contains(momoOrderId))
                    .collect(Collectors.toList());

            if (paymentRequests.isEmpty()) {
                logger.warn("No payment request found for MoMo OrderId: {}", momoOrderId);
                return;
            }

            PaymentRequest paymentRequest = paymentRequests.get(0);

            // Auto confirm payment (không cần admin xác nhận)
            paymentRequest.setPaymentStatus(PaymentRequest.PaymentStatus.CONFIRMED);
            paymentRequest.setProcessedTime(java.time.LocalDateTime.now());
            paymentRequest.setAdminNote("Tự động xác nhận thanh toán MoMo thành công. OrderId: " + momoOrderId);
            // Không set processedBy vì đây là auto confirm

            paymentRequestRepository.save(paymentRequest);

            logger.info("Auto confirmed MoMo payment - PaymentRequestId: {}, OrderId: {}",
                    paymentRequest.getId(), momoOrderId);

        } catch (Exception e) {
            logger.error("Error auto confirming MoMo payment for OrderId: " + momoOrderId, e);
        }
    }

    /**
     * Test endpoint để debug MoMo integration
     */
    @GetMapping("/momo/test")
    public ResponseEntity<Map<String, Object>> testMomoIntegration() {
        Map<String, Object> result = new HashMap<>();
        try {
            // Test basic configuration
            result.put("apiUrl", momoService != null ? "Service loaded" : "Service not loaded");

            // Test với dữ liệu mẫu
            OrderInfoModel testOrder = new OrderInfoModel();
            testOrder.setFullName("Test User");
            testOrder.setOrderInfo("Test payment");
            testOrder.setAmount(10000L);
            testOrder.setProductId("test-product");

            MomoCreatePaymentResponseModel response = momoService.createPaymentAsync(testOrder);

            result.put("success", true);
            result.put("errorCode", response.getErrorCode());
            result.put("message", response.getMessage());
            result.put("payUrl", response.getPayUrl());

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            logger.error("MoMo test failed: ", e);
            result.put("success", false);
            result.put("error", e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }
}