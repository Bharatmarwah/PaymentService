package in.bm.PaymentService.responsedto;

import lombok.*;
import in.bm.PaymentService.model.BookingStatus;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BookingPaymentDetailsResponse {

    private String bookingCode;
    private String userId;
    private Double amount;
    private String currency;
    private BookingStatus status;

}
