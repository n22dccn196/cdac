package vn.ptithcm.e22.myauction.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "winner_transfer")
public class WinnerTransfer {

    @Id
    @GenericGenerator(name = "winner_transfer_id", strategy = "vn.ptithcm.e22.myauction.utils.CustomWinnerTransferIdGenerator")
    @GeneratedValue(generator = "winner_transfer_id")
    @Column(name = "transfer_id", unique = true)
    private String id;

    @ManyToOne
    @JoinColumn(name = "product_id", referencedColumnName = "product_id")
    private Product product;

    @ManyToOne
    @JoinColumn(name = "original_winner_id", referencedColumnName = "user_id")
    private User originalWinner;

    @ManyToOne
    @JoinColumn(name = "new_winner_id", referencedColumnName = "user_id")
    private User newWinner;

    @Column(name = "original_price")
    private Double originalPrice;

    @Column(name = "new_price")
    private Double newPrice;

    @Column(name = "transfer_reason", length = 500)
    private String transferReason;

    @Column(name = "transfer_time")
    private LocalDateTime transferTime;

    @ManyToOne
    @JoinColumn(name = "transferred_by", referencedColumnName = "user_id")
    private User transferredBy;

    @Column(name = "transfer_order")
    private Integer transferOrder; // 1 = first transfer (to 2nd highest), 2 = to 3rd highest, etc.
}
