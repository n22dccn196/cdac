package vn.ptithcm.e22.myauction.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.ptithcm.e22.myauction.entity.Auction_Detail;
import vn.ptithcm.e22.myauction.entity.User;

import java.util.List;

public interface AuctionRepository extends JpaRepository<Auction_Detail, Long> {
    List<Auction_Detail> findAllByProduct(String product);
}
