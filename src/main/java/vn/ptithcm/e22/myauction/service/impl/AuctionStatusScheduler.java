package vn.ptithcm.e22.myauction.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.ptithcm.e22.myauction.entity.Product;
import vn.ptithcm.e22.myauction.entity.Auction;
import vn.ptithcm.e22.myauction.repository.ProductRepository;
import vn.ptithcm.e22.myauction.repository.RoomRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
public class AuctionStatusScheduler {
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private RoomRepository roomRepository;

    // Chạy mỗi phút
    @Scheduled(fixedRate = 60000)
    public void checkAndEndAuctions() {
        List<Product> sellingProducts = productRepository.findAll();
        for (Product product : sellingProducts) {
            if ("SELLING".equals(product.getStatus())) {
                LocalDateTime endTime = product.getAuctionEndTime();
                if (endTime != null && LocalDateTime.now().isAfter(endTime)) {
                    product.setStatus("SOLD");
                    productRepository.save(product);
                    // Cập nhật trạng thái phòng nếu có
                    Optional<Auction> roomOpt = roomRepository.findById(product.getId());
                    if (roomOpt.isPresent()) {
                        Auction room = roomOpt.get();
                        room.setStatus("END");
                        roomRepository.save(room);
                    }
                }
            }
        }
    }
}