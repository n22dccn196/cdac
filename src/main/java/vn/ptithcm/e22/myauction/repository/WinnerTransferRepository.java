package vn.ptithcm.e22.myauction.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.ptithcm.e22.myauction.entity.WinnerTransfer;
import vn.ptithcm.e22.myauction.entity.Product;

import java.util.List;

@Repository
public interface WinnerTransferRepository extends JpaRepository<WinnerTransfer, String> {

    // Tìm tất cả transfer của một sản phẩm theo thứ tự thời gian
    List<WinnerTransfer> findByProductOrderByTransferTimeDesc(Product product);

    // Tìm transfer của sản phẩm theo product ID
    @Query("SELECT wt FROM WinnerTransfer wt WHERE wt.product.id = :productId ORDER BY wt.transferTime DESC")
    List<WinnerTransfer> findByProductIdOrderByTransferTimeDesc(@Param("productId") String productId);

    // Tìm transfer mới nhất của một sản phẩm
    @Query("SELECT wt FROM WinnerTransfer wt WHERE wt.product.id = :productId ORDER BY wt.transferTime DESC LIMIT 1")
    WinnerTransfer findLatestByProductId(@Param("productId") String productId);

    // Đếm số lần transfer của một sản phẩm
    long countByProduct(Product product);

    // Tìm tất cả transfer theo thứ tự thời gian
    List<WinnerTransfer> findAllByOrderByTransferTimeDesc();

    // Tìm tất cả tài sản đã bị chuyển đổi của một user (user là original winner)
    @Query("SELECT wt FROM WinnerTransfer wt WHERE wt.originalWinner.id = :userId ORDER BY wt.transferTime DESC")
    List<WinnerTransfer> findExpiredAssetsByUserId(@Param("userId") String userId);
}
