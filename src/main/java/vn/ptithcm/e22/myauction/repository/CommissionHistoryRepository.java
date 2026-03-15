package vn.ptithcm.e22.myauction.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.ptithcm.e22.myauction.entity.CommissionHistory;
import vn.ptithcm.e22.myauction.entity.Product;

import java.util.List;

@Repository
public interface CommissionHistoryRepository extends JpaRepository<CommissionHistory, Long> {
    List<CommissionHistory> findByProductOrderByRequestTimeDesc(Product product);
    List<CommissionHistory> findByProductAndIsActiveTrue(Product product);
    CommissionHistory findByProductAndIsActiveTrueAndResponseStatus(Product product, String responseStatus);
}