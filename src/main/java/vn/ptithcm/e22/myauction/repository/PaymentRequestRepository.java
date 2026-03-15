package vn.ptithcm.e22.myauction.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.ptithcm.e22.myauction.entity.PaymentRequest;
import vn.ptithcm.e22.myauction.entity.Product;
import vn.ptithcm.e22.myauction.entity.User;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRequestRepository extends JpaRepository<PaymentRequest, String> {

    // Tìm yêu cầu thanh toán theo sản phẩm
    Optional<PaymentRequest> findByProduct(Product product);

    // Tìm yêu cầu thanh toán theo product ID
    @Query("SELECT pr FROM PaymentRequest pr WHERE pr.product.id = :productId")
    Optional<PaymentRequest> findByProductId(@Param("productId") String productId);

    // Tìm tất cả yêu cầu thanh toán của một user
    List<PaymentRequest> findByWinner(User winner);

    // Tìm yêu cầu thanh toán theo trạng thái
    List<PaymentRequest> findByPaymentStatus(PaymentRequest.PaymentStatus status);

    // Tìm tất cả yêu cầu thanh toán theo thứ tự thời gian (mới nhất trước)
    List<PaymentRequest> findAllByOrderByRequestTimeDesc();

    // Tìm yêu cầu thanh toán chờ xử lý
    @Query("SELECT pr FROM PaymentRequest pr WHERE pr.paymentStatus = 'PENDING' ORDER BY pr.requestTime ASC")
    List<PaymentRequest> findPendingRequests();

    // Kiểm tra xem sản phẩm đã có yêu cầu thanh toán chưa
    boolean existsByProduct(Product product);

    // Kiểm tra xem sản phẩm đã có yêu cầu thanh toán chưa theo product ID
    @Query("SELECT CASE WHEN COUNT(pr) > 0 THEN true ELSE false END FROM PaymentRequest pr WHERE pr.product.id = :productId")
    boolean existsByProductId(@Param("productId") String productId);

    // Tìm PaymentRequest ACTIVE (không bị rejected) theo product ID và winner
    @Query("SELECT pr FROM PaymentRequest pr WHERE pr.product.id = :productId AND pr.winner.id = :winnerId AND pr.paymentStatus != 'REJECTED'")
    Optional<PaymentRequest> findActiveByProductIdAndWinnerId(@Param("productId") String productId,
            @Param("winnerId") String winnerId);

    // Tìm PaymentRequest ACTIVE (không bị rejected) theo product ID
    @Query("SELECT pr FROM PaymentRequest pr WHERE pr.product.id = :productId AND pr.paymentStatus != 'REJECTED'")
    Optional<PaymentRequest> findActiveByProductId(@Param("productId") String productId);
}
