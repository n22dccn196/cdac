package vn.ptithcm.e22.myauction.service;

import vn.ptithcm.e22.myauction.dto.MomoCreatePaymentResponseModel;
import vn.ptithcm.e22.myauction.dto.MomoExecuteResponseModel;
import vn.ptithcm.e22.myauction.dto.OrderInfoModel;

import java.util.Map;

public interface IMomoService {
    /**
     * Tạo payment URL cho MoMo
     */
    MomoCreatePaymentResponseModel createPaymentAsync(OrderInfoModel model) throws Exception;

    /**
     * Xử lý response từ MoMo callback
     */
    MomoExecuteResponseModel paymentExecuteAsync(Map<String, String> params);

    /**
     * Verify signature từ MoMo callback
     */
    boolean verifySignature(Map<String, String> params, String signature);
}
