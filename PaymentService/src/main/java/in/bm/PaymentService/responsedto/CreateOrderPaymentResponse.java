package in.bm.PaymentService.responsedto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CreateOrderPaymentResponse{
    private String razorpayOrderId;
    private Double amount;
    private String currency;
}
