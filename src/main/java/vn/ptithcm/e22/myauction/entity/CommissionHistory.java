package vn.ptithcm.e22.myauction.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "commission_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommissionHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "commission_history_id")
    private Long commissionHistoryId;
    
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;
    
    @ManyToOne
    @JoinColumn(name = "requested_by")
    private User requestedBy;
    
    @Column(name = "commission_percentage")
    private Double commissionPercentage;
    
    @Column(name = "request_time")
    private LocalDateTime requestTime;
    
    @Column(name = "response_time")
    private LocalDateTime responseTime;
    
    @Column(name = "response_status")
    private String responseStatus; // PENDING, ACCEPTED, REJECTED, COUNTER_OFFER
    
    @Column(name = "seller_response")
    private String sellerResponse;
    
    @Column(name = "admin_note")
    private String adminNote;
    
    @Column(name = "counter_offer_percentage")
    private Double counterOfferPercentage;
    
    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "admin_final_approval")
    private LocalDateTime adminFinalApproval;

    @Column(name = "final_approval_status")
    private String finalApprovalStatus; // PENDING, APPROVED, REJECTED

    // THÊM: Getter và Setter cho id (alias cho commissionHistoryId)
    public Long getId() {
        return commissionHistoryId;
    }
    
    public void setId(Long id) {
        this.commissionHistoryId = id;
    }

    // Getter và Setter cho commissionHistoryId
    public Long getCommissionHistoryId() {
        return commissionHistoryId;
    }
    
    public void setCommissionHistoryId(Long commissionHistoryId) {
        this.commissionHistoryId = commissionHistoryId;
    }

    // Getter và Setter cho adminFinalApproval
    public LocalDateTime getAdminFinalApproval() {
        return adminFinalApproval;
    }

    public void setAdminFinalApproval(LocalDateTime adminFinalApproval) {
        this.adminFinalApproval = adminFinalApproval;
    }

    // Getter và Setter cho finalApprovalStatus
    public String getFinalApprovalStatus() {
        return finalApprovalStatus;
    }

    public void setFinalApprovalStatus(String finalApprovalStatus) {
        this.finalApprovalStatus = finalApprovalStatus;
    }
}