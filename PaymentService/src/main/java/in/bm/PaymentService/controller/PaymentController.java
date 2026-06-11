package in.bm.PaymentService.controller;

import com.razorpay.RazorpayException;
import in.bm.PaymentService.responsedto.CreateOrderPaymentResponse;
import in.bm.PaymentService.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/{bookingCode}/create-order")
    @ResponseStatus(HttpStatus.OK)
    public CreateOrderPaymentResponse createOrder(@PathVariable String bookingCode,@RequestHeader("x-user-id")String userId) throws RazorpayException {
        return paymentService.createOrder(bookingCode,userId);
    }

    @PostMapping("/webhook")
    @ResponseStatus(HttpStatus.OK)
    public void webhook(
            @RequestBody String payload,
            @RequestHeader("X-Razorpay-Signature") String signature) {

        paymentService.processWebhook(payload, signature);
    }


}
