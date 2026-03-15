package vn.ptithcm.e22.myauction.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import vn.ptithcm.e22.myauction.entity.Account;
import vn.ptithcm.e22.myauction.entity.Product;
import vn.ptithcm.e22.myauction.entity.User;
import vn.ptithcm.e22.myauction.repository.AccountRepository;
import vn.ptithcm.e22.myauction.repository.ProductRepository;
import vn.ptithcm.e22.myauction.repository.UserRepository;
import vn.ptithcm.e22.myauction.repository.PaymentRequestRepository;
import vn.ptithcm.e22.myauction.entity.PaymentRequest;
import vn.ptithcm.e22.myauction.dto.PurchasedAssetDTO;
import vn.ptithcm.e22.myauction.dto.ExpiredAssetDTO;
import vn.ptithcm.e22.myauction.service.file_storage.FileStorageService;
import vn.ptithcm.e22.myauction.repository.CommissionHistoryRepository;
import vn.ptithcm.e22.myauction.dto.CommissionResponseDTO;
import vn.ptithcm.e22.myauction.entity.CommissionHistory;
import vn.ptithcm.e22.myauction.entity.Auction_Detail;
import vn.ptithcm.e22.myauction.repository.AuctionRepository;
import vn.ptithcm.e22.myauction.entity.WinnerTransfer;
import vn.ptithcm.e22.myauction.repository.WinnerTransferRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/client")
public class ClientController {

    @Autowired
    FileStorageService fileStorageService;

    @Autowired
    UserRepository userRepository;

    @Autowired
    AccountRepository accountRepository;

    Logger logger = LoggerFactory.getLogger(ClientController.class);

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CommissionHistoryRepository commissionHistoryRepository;

    @Autowired
    private PaymentRequestRepository paymentRequestRepository;

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private WinnerTransferRepository winnerTransferRepository;

    @GetMapping(value = "/add_product")
    public String showAddProduct(Model model) {
        model.addAttribute("product", new Product());
        return "client/add_product";
    }

    @PostMapping(value = "/add_product")
    public String saveProduct(
            @Valid @ModelAttribute("product") Product product,
            @RequestParam("file") MultipartFile file) {

        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            Account account = accountRepository.findByUsername(authentication.getName());
            User user = userRepository.findByAccount(account);

            fileStorageService.save(file);
            String productImage = fileStorageService.getFileName();
            product.setImage(productImage);
            product.setStatus("PENDING");
            product.setSeller(user);
            productRepository.save(product);
        } catch (RuntimeException ex) {
            logger.error(ex.getMessage(), ex);
            return "redirect:/client/add_product?error";
        } catch (Exception ex) {
            logger.error("Loi them san pham", ex);
            return "redirect:/client/add_product?error";
        }

        return "redirect:/client/add_product?success";
    }

    @GetMapping("/my-products")
    public String myProducts(Model model, HttpServletRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // Kiểm tra authentication
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            System.out.println("ERROR: Not authenticated! Redirecting to login...");
            return "redirect:/login";
        }


        Account account = accountRepository.findByUsername(auth.getName());
        User user = userRepository.findByAccount(account);

        if (user == null) {
            System.out.println("ERROR: User not found! Creating new user...");
            // Tạo User mới cho Account này
            user = new User();
            user.setName(auth.getName());
            user.setEmail(auth.getName() + "@example.com");
            user.setStatus("ACTIVATED");
            user.setAccount(account);
            // Username and password are in Account entity, not User // Sử dụng password đã encode từ account
            userRepository.save(user);
            System.out.println("Created new user for account: " + auth.getName());
        }

        // Get all products of this seller
        List<Product> myProducts = productRepository.findBySeller(user);


        // Group products by status for better display
        Map<String, List<Product>> productsByStatus = myProducts.stream()
                .collect(Collectors.groupingBy(Product::getStatus));


        // Get commission histories for products that have commission negotiations
        Map<String, List<CommissionHistory>> commissionHistories = new HashMap<>();
        for (Product product : myProducts) {
            List<CommissionHistory> histories = commissionHistoryRepository
                    .findByProductOrderByRequestTimeDesc(product);
            if (!histories.isEmpty()) {
                commissionHistories.put(product.getId(), histories);
            }
        }


        model.addAttribute("myProducts", myProducts);
        model.addAttribute("productsByStatus", productsByStatus);
        model.addAttribute("commissionHistories", commissionHistories);
        model.addAttribute("user", user);


        return "client/my_products";
    }


    @PostMapping("/test-ajax")
    public String testAjax(@RequestParam("test") String test, HttpServletRequest request) {
        logger.info("=== TEST AJAX DEBUG ===");
        logger.info("Test parameter: " + test);
        logger.info("Request method: " + request.getMethod());
        logger.info("Content type: " + request.getContentType());
        logger.info("X-Requested-With: " + request.getHeader("X-Requested-With"));
        logger.info("=== END TEST AJAX DEBUG ===");

        if (request.getHeader("X-Requested-With") != null) {
            return "test-success";
        }
        return "redirect:/client/my-products";
    }

    @GetMapping("/product-detail/{id}")
    public String viewMyProductDetail(@PathVariable("id") String id, Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Account account = accountRepository.findByUsername(authentication.getName());
        User user = userRepository.findByAccount(account);

        Product product = productRepository.findById(id);

        // Check if this product belongs to current user
        if (product == null || !product.getSeller().getId().equals(user.getId())) {
            return "redirect:/client/my-products";
        }

        // Get commission history
        List<CommissionHistory> commissionHistory = commissionHistoryRepository
                .findByProductOrderByRequestTimeDesc(product);

        // Get active commission request
        CommissionHistory activeCommission = commissionHistoryRepository
                .findByProductAndIsActiveTrueAndResponseStatus(product, "PENDING");

        // Get auction details if product is in auction
        List<Auction_Detail> auctionDetails = new ArrayList<>();
        try {
            if ("SELLING".equals(product.getStatus()) || "SOLD".equals(product.getStatus())) {
                auctionDetails = auctionRepository.findAllByProduct(product.getId());
            }
        } catch (Exception e) {
            auctionDetails = new ArrayList<>();
        }

        model.addAttribute("product", product);
        model.addAttribute("commissionHistory", commissionHistory);
        model.addAttribute("activeCommission", activeCommission);
        model.addAttribute("auctionDetails", auctionDetails);
        model.addAttribute("response", new CommissionResponseDTO());

        return "client/product_detail";
    }

    @PostMapping("/respond_commission/{id}")
    public String respondCommission(@PathVariable("id") String id,
            @ModelAttribute CommissionResponseDTO response) {
        logger.info("=== RESPOND COMMISSION DEBUG ===");
        logger.info("Product ID: " + id);
        logger.info("Response Status: " + response.getResponseStatus());
        logger.info("Seller Response: " + response.getSellerResponse());
        logger.info("Counter Offer: " + response.getCounterOfferPercentage());

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Account account = accountRepository.findByUsername(authentication.getName());
        User user = userRepository.findByAccount(account);

        logger.info("User: " + user.getName());

        Product product = productRepository.findById(id);
        if (product != null) {
            logger.info("Product found: " + product.getName());
            logger.info("Product seller: " + product.getSeller().getId());
            logger.info("Current user: " + user.getId());

            if (product.getSeller().getId().equals(user.getId())) {
                CommissionHistory activeHistory = commissionHistoryRepository
                        .findByProductAndIsActiveTrueAndResponseStatus(product, "PENDING");

                if (activeHistory != null) {
                    logger.info("Active commission history found");
                    activeHistory.setResponseTime(LocalDateTime.now());
                    activeHistory.setResponseStatus(response.getResponseStatus());
                    activeHistory.setSellerResponse(response.getSellerResponse());

                    if ("COUNTER_OFFER".equals(response.getResponseStatus())) {
                        logger.info("Processing COUNTER_OFFER");
                        activeHistory.setCounterOfferPercentage(response.getCounterOfferPercentage());
                        product.setStatus("COMMISSION_COUNTER_OFFER");
                    } else if ("ACCEPTED".equals(response.getResponseStatus())) {
                        logger.info("Processing ACCEPTED");
                        product.setCommissionApproved(true);
                        product.setStatus("COMMISSION_ACCEPTED");
                    } else if ("REJECTED".equals(response.getResponseStatus())) {
                        logger.info("Processing REJECTED");
                        product.setStatus("COMMISSION_REJECTED");
                    }

                    commissionHistoryRepository.save(activeHistory);
                    productRepository.save(product);
                    logger.info("Changes saved successfully");
                } else {
                    logger.warn("No active commission history found");
                }
            } else {
                logger.warn("User is not the seller of this product");
            }
        } else {
            logger.warn("Product not found with ID: " + id);
        }

        logger.info("=== END RESPOND COMMISSION DEBUG ===");
        return "redirect:/client/my-products";
    }

    // Sửa method quickRespond
    @PostMapping("/quick-respond/{id}")
    @ResponseBody
    public Map<String, Object> quickRespond(@PathVariable("id") String id,
            @RequestParam("action") String action,
            @RequestParam(value = "counterOffer", required = false) Double counterOffer,
            @RequestParam(value = "note", required = false) String note,
            HttpServletRequest request) {

        Map<String, Object> response = new HashMap<>();

        logger.info("=== QUICK RESPOND DEBUG ===");
        logger.info("Product ID: " + id);
        logger.info("Action: " + action);
        logger.info("Counter Offer: " + counterOffer);
        logger.info("Note: " + note);

        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Account account = accountRepository.findByUsername(authentication.getName());
            User user = userRepository.findByAccount(account);

            logger.info("User: " + user.getName());

            Product product = productRepository.findById(id);
            if (product != null) {
                logger.info("Product found: " + product.getName());
                logger.info("Product status: " + product.getStatus());

                // Kiểm tra user có phải là seller không
                if (product.getSeller().getId().equals(user.getId())) {
                    logger.info("User is the seller, proceeding...");

                    // Lấy tất cả commission histories của product và debug
                    List<CommissionHistory> allHistories = commissionHistoryRepository
                            .findByProductOrderByRequestTimeDesc(product);

                    logger.info("Total commission histories found: " + allHistories.size());
                    for (CommissionHistory h : allHistories) {
                        logger.info("History ID: " + h.getCommissionHistoryId() +
                                ", Active: " + h.getIsActive() +
                                ", ResponseStatus: '" + h.getResponseStatus() + "'" +
                                ", RequestTime: " + h.getRequestTime());
                    }

                    // Tìm history đang active và chưa có response
                    CommissionHistory activeHistory = allHistories.stream()
                            .filter(h -> Boolean.TRUE.equals(h.getIsActive()) &&
                                    (h.getResponseStatus() == null ||
                                            h.getResponseStatus().trim().isEmpty()))
                            .findFirst()
                            .orElse(null);

                    if (activeHistory != null) {
                        logger.info("Active commission history found: " + activeHistory.getCommissionHistoryId());
                        logger.info("Current responseStatus: " + activeHistory.getResponseStatus());

                        // Cập nhật thời gian phản hồi
                        activeHistory.setResponseTime(LocalDateTime.now());

                        switch (action) {
                            case "ACCEPT":
                                logger.info("Processing ACCEPT action");
                                activeHistory.setResponseStatus("ACCEPTED");
                                activeHistory.setSellerResponse("Đã chấp nhận");
                                product.setStatus("COMMISSION_ACCEPTED");
                                break;

                            case "REJECT":
                                logger.info("Processing REJECT action");
                                activeHistory.setResponseStatus("REJECTED");
                                activeHistory.setSellerResponse("Đã từ chối");
                                product.setStatus("COMMISSION_REJECTED");
                                break;

                            case "COUNTER":
                                logger.info("Processing COUNTER action");
                                if (counterOffer != null) {
                                    activeHistory.setResponseStatus("COUNTER_OFFER");
                                    activeHistory.setCounterOfferPercentage(counterOffer);
                                    activeHistory.setSellerResponse(note != null ? note : "Đề xuất hoa hồng ngược");
                                    product.setStatus("COMMISSION_COUNTER_OFFER");
                                } else {
                                    response.put("success", false);
                                    response.put("message", "Thiếu thông tin phần trăm hoa hồng");
                                    return response;
                                }
                                break;

                            default:
                                logger.warn("Unknown action: " + action);
                                response.put("success", false);
                                response.put("message", "Hành động không hợp lệ");
                                return response;
                        }

                        // Lưu thay đổi
                        try {
                            commissionHistoryRepository.save(activeHistory);
                            logger.info("Commission history saved");

                            productRepository.save(product);
                            logger.info("Product saved");

                            logger.info("Changes saved successfully");
                            logger.info("Product status updated to: " + product.getStatus());
                            logger.info("Commission response status: " + activeHistory.getResponseStatus());

                            response.put("success", true);
                            response.put("message", "Đã xử lý thành công");

                        } catch (Exception e) {
                            logger.error("Error saving changes: ", e);
                            response.put("success", false);
                            response.put("message", "Lỗi khi lưu thay đổi: " + e.getMessage());
                        }

                    } else {
                        logger.warn("No active commission history found");
                        logger.warn("Available histories:");
                        for (CommissionHistory h : allHistories) {
                            logger.warn("  - ID: " + h.getCommissionHistoryId() +
                                    ", Active: " + h.getIsActive() +
                                    ", ResponseStatus: '" + h.getResponseStatus() + "'");
                        }
                        response.put("success", false);
                        response.put("message", "Không tìm thấy yêu cầu hoa hồng đang chờ");
                    }
                } else {
                    logger.warn("User is not the seller of this product");
                    response.put("success", false);
                    response.put("message", "Bạn không có quyền phản hồi cho sản phẩm này");
                }
            } else {
                logger.warn("Product not found with ID: " + id);
                response.put("success", false);
                response.put("message", "Không tìm thấy sản phẩm");
            }

        } catch (Exception e) {
            logger.error("Error in quickRespond: ", e);
            response.put("success", false);
            response.put("message", "Có lỗi xảy ra: " + e.getMessage());
        }

        logger.info("=== END QUICK RESPOND DEBUG ===");
        return response;
    }

    @GetMapping("/purchased-assets")
    public String purchasedAssets(Model model) {
        try {
            // Lấy thông tin user hiện tại
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            // Kiểm tra authentication
            if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getName())) {
                logger.error("Not authenticated!");
                return "redirect:/login";
            }
            
            Account account = accountRepository.findByUsername(authentication.getName());
            User currentUser = userRepository.findByAccount(account);

            if (currentUser == null) {
                logger.error("User not found for username: " + authentication.getName() + ". Creating new user...");
                // Tạo User mới cho Account này
                currentUser = new User();
                currentUser.setName(authentication.getName());
                currentUser.setEmail(authentication.getName() + "@example.com");
                currentUser.setStatus("ACTIVATED");
                currentUser.setAccount(account);
                // Username and password are in Account entity, not User
                userRepository.save(currentUser);
                logger.info("Created new user for account: " + authentication.getName());
            }

            // Lấy tất cả auction detail mà user này đã thắng
            List<Auction_Detail> allAuctions = auctionRepository.findAll();
            List<PurchasedAssetDTO> purchasedAssets = new ArrayList<>();

            // Nhóm auctions theo product ID và lấy giá cao nhất
            Map<String, Auction_Detail> winningAuctions = new HashMap<>();
            for (Auction_Detail auction : allAuctions) {
                String productId = auction.getProduct();
                if (!winningAuctions.containsKey(productId) ||
                        auction.getPrice() > winningAuctions.get(productId).getPrice()) {
                    winningAuctions.put(productId, auction);
                }
            }

            // Lấy tất cả sản phẩm SOLD và kiểm tra xem user hiện tại có phải là người thắng
            // hiện tại không
            List<Product> soldProducts = productRepository.findAll().stream()
                    .filter(p -> "SOLD".equals(p.getStatus()))
                    .collect(Collectors.toList());

            for (Product product : soldProducts) {
                String currentWinnerName = getCurrentWinnerName(product.getId());

                if (currentWinnerName != null && currentWinnerName.equals(currentUser.getName())) {
                    // Lấy thông tin giá thắng hiện tại
                    Double winningPrice = null;
                    String auctionTime = null;

                    // Kiểm tra xem có transfer không để lấy giá đúng
                    List<WinnerTransfer> transfers = winnerTransferRepository
                            .findByProductIdOrderByTransferTimeDesc(product.getId());
                    if (!transfers.isEmpty()) {
                        // Nếu có transfer, lấy giá từ transfer mới nhất
                        WinnerTransfer latestTransfer = transfers.get(0);
                        winningPrice = latestTransfer.getNewPrice();
                        auctionTime = latestTransfer.getTransferTime()
                                .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
                    } else {
                        // Nếu không có transfer, lấy giá từ auction detail
                        Auction_Detail winningAuction = winningAuctions.get(product.getId());
                        if (winningAuction != null) {
                            winningPrice = winningAuction.getPrice();
                            auctionTime = winningAuction.getTime();
                        }
                    }

                    if (winningPrice != null) {
                        // Kiểm tra xem có payment request ACTIVE không
                        PaymentRequest paymentRequest = paymentRequestRepository
                                .findActiveByProductIdAndWinnerId(product.getId(), currentUser.getId()).orElse(null);

                        PurchasedAssetDTO dto = new PurchasedAssetDTO(
                                product,
                                winningPrice,
                                auctionTime,
                                paymentRequest);
                        purchasedAssets.add(dto);
                    }
                }
            }

            // Phân loại theo trạng thái thanh toán
            List<PurchasedAssetDTO> paidAssets = purchasedAssets.stream()
                    .filter(PurchasedAssetDTO::isPaid)
                    .collect(Collectors.toList());

            List<PurchasedAssetDTO> unpaidAssets = purchasedAssets.stream()
                    .filter(PurchasedAssetDTO::isUnpaid)
                    .collect(Collectors.toList());

            List<PurchasedAssetDTO> pendingAssets = purchasedAssets.stream()
                    .filter(PurchasedAssetDTO::isPending)
                    .collect(Collectors.toList());

            // Lấy tài sản đã hết hạn thanh toán (đã bị chuyển đổi)
            List<WinnerTransfer> expiredTransfers = winnerTransferRepository
                    .findExpiredAssetsByUserId(currentUser.getId());
            List<ExpiredAssetDTO> expiredAssets = expiredTransfers.stream()
                    .map(ExpiredAssetDTO::new)
                    .collect(Collectors.toList());

            model.addAttribute("currentUser", currentUser);
            model.addAttribute("paidAssets", paidAssets);
            model.addAttribute("unpaidAssets", unpaidAssets);
            model.addAttribute("pendingAssets", pendingAssets);
            model.addAttribute("expiredAssets", expiredAssets);
            model.addAttribute("totalAssets", purchasedAssets.size());
            model.addAttribute("paidCount", paidAssets.size());
            model.addAttribute("unpaidCount", unpaidAssets.size());
            model.addAttribute("pendingCount", pendingAssets.size());
            model.addAttribute("expiredCount", expiredAssets.size());

            logger.info("Loaded purchased assets for user: " + currentUser.getName() +
                    ", Total: " + purchasedAssets.size() +
                    ", Paid: " + paidAssets.size() +
                    ", Unpaid: " + unpaidAssets.size() +
                    ", Pending: " + pendingAssets.size() +
                    ", Expired: " + expiredAssets.size());

            return "client/purchased_assets";

        } catch (Exception e) {
            logger.error("Error loading purchased assets: ", e);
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

                return winnerAuction != null ? winnerAuction.getUser() : null;
            }
        } catch (Exception e) {
            logger.error("Error determining current winner for product: " + productId, e);
            return null;
        }
    }
}