package vn.ptithcm.e22.myauction.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import vn.ptithcm.e22.myauction.config.MomoConfig;
import vn.ptithcm.e22.myauction.dto.MomoCreatePaymentResponseModel;
import vn.ptithcm.e22.myauction.dto.MomoExecuteResponseModel;
import vn.ptithcm.e22.myauction.dto.OrderInfoModel;
import vn.ptithcm.e22.myauction.service.IMomoService;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Service
public class MomoServiceImpl implements IMomoService {

    private static final Logger logger = LoggerFactory.getLogger(MomoServiceImpl.class);

    @Autowired
    private MomoConfig momoConfig;

    @Autowired
    private RestTemplate restTemplate;

    @Override
    public MomoCreatePaymentResponseModel createPaymentAsync(OrderInfoModel model) throws Exception {
        try {
            // Generate unique order ID
            model.setOrderId(String.valueOf(System.currentTimeMillis()));
            model.setOrderInfo("Khách hàng: " + model.getFullName() + ". Nội dung: " + model.getOrderInfo());

            // Create raw data for signature
            String rawData = String.format(
                    "partnerCode=%s&accessKey=%s&requestId=%s&amount=%s&orderId=%s&orderInfo=%s&returnUrl=%s&notifyUrl=%s&extraData=",
                    momoConfig.getPartnerCode(),
                    momoConfig.getAccessKey(),
                    model.getOrderId(),
                    model.getAmount(),
                    model.getOrderId(),
                    model.getOrderInfo(),
                    momoConfig.getReturnUrl(),
                    momoConfig.getNotifyUrl());

            logger.info("MoMo raw data for signature: {}", rawData);

            // Generate signature
            String signature = computeHmacSha256(rawData, momoConfig.getSecretKey());

            // Create request data
            Map<String, Object> requestData = new HashMap<>();
            requestData.put("accessKey", momoConfig.getAccessKey());
            requestData.put("partnerCode", momoConfig.getPartnerCode());
            requestData.put("requestType", momoConfig.getRequestType());
            requestData.put("notifyUrl", momoConfig.getNotifyUrl());
            requestData.put("returnUrl", momoConfig.getReturnUrl());
            requestData.put("orderId", model.getOrderId());
            requestData.put("amount", String.valueOf(model.getAmount()));
            requestData.put("orderInfo", model.getOrderInfo());
            requestData.put("requestId", model.getOrderId());
            requestData.put("extraData", "");
            requestData.put("signature", signature);

            logger.info("MoMo request data: {}", requestData);

            // Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Create HTTP entity
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestData, headers);

            // Make API call
            ResponseEntity<String> response = restTemplate.exchange(
                    momoConfig.getApiUrl(),
                    HttpMethod.POST,
                    entity,
                    String.class);

            logger.info("MoMo API response: {}", response.getBody());

            // Parse response
            ObjectMapper mapper = new ObjectMapper();
            MomoCreatePaymentResponseModel momoResponse = mapper.readValue(
                    response.getBody(),
                    MomoCreatePaymentResponseModel.class);

            logger.info("MoMo payment response - OrderId: {}, ErrorCode: {}, PayUrl: {}",
                    model.getOrderId(), momoResponse.getErrorCode(), momoResponse.getPayUrl());

            return momoResponse;

        } catch (Exception e) {
            logger.error("Error creating MoMo payment: ", e);
            logger.error("Request data: partnerCode={}, accessKey={}, amount={}, orderId={}",
                    momoConfig.getPartnerCode(), momoConfig.getAccessKey(), model.getAmount(), model.getOrderId());
            throw new Exception("Không thể tạo payment URL MoMo: " + e.getMessage());
        }
    }

    @Override
    public MomoExecuteResponseModel paymentExecuteAsync(Map<String, String> params) {
        try {
            String amount = params.get("amount");
            String orderInfo = params.get("orderInfo");
            String orderId = params.get("orderId");

            return new MomoExecuteResponseModel(orderId, amount, "", orderInfo);
        } catch (Exception e) {
            logger.error("Error executing MoMo payment response: ", e);
            return null;
        }
    }

    @Override
    public boolean verifySignature(Map<String, String> params, String signature) {
        try {
            // Create raw data for signature verification
            String rawData = String.format(
                    "partnerCode=%s&accessKey=%s&requestId=%s&amount=%s&orderId=%s&orderInfo=%s&orderType=%s&transId=%s&message=%s&localMessage=%s&responseTime=%s&errorCode=%s&payType=%s&extraData=",
                    params.get("partnerCode"),
                    momoConfig.getAccessKey(),
                    params.get("requestId"),
                    params.get("amount"),
                    params.get("orderId"),
                    params.get("orderInfo"),
                    params.get("orderType"),
                    params.get("transId"),
                    params.get("message"),
                    params.get("localMessage"),
                    params.get("responseTime"),
                    params.get("errorCode"),
                    params.get("payType"));

            String expectedSignature = computeHmacSha256(rawData, momoConfig.getSecretKey());
            return expectedSignature.equals(signature);
        } catch (Exception e) {
            logger.error("Error verifying MoMo signature: ", e);
            return false;
        }
    }

    private String computeHmacSha256(String message, String secretKey) throws Exception {
        try {
            Mac hmac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            hmac.init(keySpec);

            byte[] hashBytes = hmac.doFinal(message.getBytes(StandardCharsets.UTF_8));

            StringBuilder hashString = new StringBuilder();
            for (byte b : hashBytes) {
                hashString.append(String.format("%02x", b));
            }

            return hashString.toString();
        } catch (Exception e) {
            logger.error("Error computing HMAC SHA256: ", e);
            throw e;
        }
    }
}