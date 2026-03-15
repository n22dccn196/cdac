package vn.ptithcm.e22.myauction.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "auction_detail")
@Builder
public class Auction_Detail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "auction_detail_id", nullable = false, unique = true)
    private Long id;

    @Column(name = "auction_detail_product_id")
    private String product;

    @Column(name = "auction_detail_price")
    private Double price;

    @Column(name = "auction_detail_user_id")
    private String user;

    @Column(name = "auction_detail_time")
    private String time;

}
