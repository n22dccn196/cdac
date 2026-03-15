package vn.ptithcm.e22.myauction.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Entity
@Data
@Table(name = "auction")
public class Auction {

    @Id
    @Column(name = "auction_id", nullable = false, unique = true)
    private String id;

    @Column(name = "auction_status")
    private String status;

    @Column(name = "auction_start_time")
    private String time;

    @ManyToOne
    @JoinColumn(name = "auction_employee")
    private User employee;
}
