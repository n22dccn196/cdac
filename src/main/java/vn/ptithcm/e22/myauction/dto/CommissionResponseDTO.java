package vn.ptithcm.e22.myauction.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommissionResponseDTO {
    private String productId;
    private String responseStatus; // ACCEPTED, REJECTED, COUNTER_OFFER
    private String sellerResponse;
    private Double counterOfferPercentage;
}