package vn.ptithcm.e22.myauction.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.ptithcm.e22.myauction.entity.Auction;
import vn.ptithcm.e22.myauction.entity.User;

public interface RoomRepository extends JpaRepository<Auction, String> {
    Auction findByEmployee(User employee);

    Optional<Auction> findById(String id);
}
