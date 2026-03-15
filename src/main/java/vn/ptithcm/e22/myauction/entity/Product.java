package vn.ptithcm.e22.myauction.entity;

import org.hibernate.annotations.GenericGenerator;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import jakarta.persistence.PrePersist;

@Entity // dùng để khai báo với Spring Boot rằng đây là 1 entity biểu diễn table trong db
@Data // annotation này sẽ tự động khai báo getter và setter cho class
@AllArgsConstructor // dùng để khai báo constructor với tất cả các properties
@NoArgsConstructor // dùng để khai báo constructor rỗng không có param
@Table(name = "product")
public class Product {
    @Id
    @GenericGenerator(name = "product_id", strategy = "vn.ptithcm.e22.myauction.utils.CustomProductIdGenerator")
    @GeneratedValue(generator = "product_id")
    @Column(name = "product_id")
    private String id;
    
    @Column(name = "product_name")
    private String name;
    
    @Column(name = "product_category")
    private String category;

    // @ManyToOne
    // @JoinColumn(name = "product_category_id")
    // private Category category;

    @Column(name = "product_image")
    private String image;
    
    @Column(name = "product_description")
    private String description;
    
    @Column(name = "product_address")
    private String address;
    
    @Column(name = "product_start_price")
    private Double start_price;
    
    @Column(name = "product_gap")
    private Double gap;

    @Column(name = "product_status")
    private String status;

    @Column(name = "product_amount_time")
    private Integer time;

    @Column(name = "product_approved_at")
    private LocalDateTime approvedAt;

    @ManyToOne
    @JoinColumn(name = "product_seller_id")
    private User seller;

    @Column(name = "product_created_date")
    private LocalDateTime createdDate;

    @Column(name = "product_commission_percentage")
    private Double commissionPercentage;

    @Column(name = "product_commission_approved")
    private Boolean commissionApproved = false;

    @PrePersist
    protected void onCreate() {
        createdDate = LocalDateTime.now();
    }

    // Method to calculate auction end time
    public LocalDateTime getAuctionEndTime() {
        if (approvedAt != null && time != null) {
            return approvedAt.plusSeconds(time);
        }
        return null;
    }

    // Method to check if auction is still active
    public boolean isAuctionActive() {
        LocalDateTime endTime = getAuctionEndTime();
        return endTime != null && LocalDateTime.now().isBefore(endTime) && "SELLING".equals(status);
    }

    // Getter và setter cho createdDate (override Lombok)
    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    // Getter và setter cho commissionPercentage (override Lombok)
    public Double getCommissionPercentage() {
        return commissionPercentage;
    }

    public void setCommissionPercentage(Double commissionPercentage) {
        this.commissionPercentage = commissionPercentage;
    }

    // Getter và setter cho commissionApproved (override Lombok)
    public Boolean getCommissionApproved() {
        return commissionApproved;
    }

    public void setCommissionApproved(Boolean commissionApproved) {
        this.commissionApproved = commissionApproved;
    }

    // Getter và setter cho approvedAt (override Lombok)
    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }

    // Getter và setter cho time (product_amount_time) - Lombok tự động tạo
    // Nhưng có thể override nếu cần
    public Integer getTime() {
        return time;
    }

    public void setTime(Integer time) {
        this.time = time;
    }

    // Các getter/setter khác được tự động tạo bởi @Data annotation:
    // getId(), setId()
    // getName(), setName()
    // getCategory(), setCategory()
    // getImage(), setImage()
    // getDescription(), setDescription()
    // getAddress(), setAddress()
    // getStart_price(), setStart_price()
    // getGap(), setGap()
    // getStatus(), setStatus()
    // getSeller(), setSeller()
}