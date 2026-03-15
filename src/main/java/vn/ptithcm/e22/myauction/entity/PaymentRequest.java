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
@Table(name = "payment_request")
public class PaymentRequest {

    @Id
    @GenericGenerator(name = "payment_request_id", strategy = "vn.ptithcm.e22.myauction.utils.CustomPaymentRequestIdGenerator")
    @GeneratedValue(generator = "payment_request_id")
    @Column(name = "payment_request_id", unique = true)
    private String id;

    @ManyToOne
    @JoinColumn(name = "product_id", referencedColumnName = "product_id")
    private Product product;

    @ManyToOne
    @JoinColumn(name = "winner_user_id", referencedColumnName = "user_id")
    private User winner;

    @Column(name = "winning_price")
    private Double winningPrice;

    @Column(name = "request_time")
    private LocalDateTime requestTime;

    @Column(name = "payment_status")
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;

    @Column(name = "admin_note", length = 500)
    private String adminNote;

    @Column(name = "processed_time")
    private LocalDateTime processedTime;

    @ManyToOne
    @JoinColumn(name = "processed_by", referencedColumnName = "user_id")
    private User processedBy;

    @Column(name = "payment_proof_note", length = 500)
    private String paymentProofNote;

    @Column(name = "payment_method")
    private String paymentMethod; // "MANUAL"

    public enum PaymentStatus {
        PENDING, // Chờ xác nhận
        CONFIRMED, // Admin xác nhận đã thanh toán
        REJECTED // Admin từ chối
    }
}
