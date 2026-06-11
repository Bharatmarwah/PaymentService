package in.bm.PaymentService.service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import in.bm.PaymentService.client.BookingClient;
import in.bm.PaymentService.entity.Payment;
import in.bm.PaymentService.model.PaymentStatus;
import in.bm.PaymentService.repository.PaymentRepo;
import in.bm.PaymentService.responsedto.BookingPaymentDetailsResponse;
import in.bm.PaymentService.responsedto.CreateOrderPaymentResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepo paymentRepo;

    @Value("${razorpay.client-id}")
    private String clientId;

    @Value("${razorpay.client-secret}")
    private String clientSecret;

    @Value("${razorpay.webhook.secret}")
    private String webhookSecret;

    private final BookingClient bookingClient;

    @Transactional
    public CreateOrderPaymentResponse createOrder(
            String bookingCode,
            String userId) throws RazorpayException {

        BookingPaymentDetailsResponse paymentResponse =
                bookingClient.getPaymentResponse(bookingCode);

        if (!paymentResponse.getUserId().equals(userId)) {
            throw new RuntimeException("Booking does not belong to user");
        }

        RazorpayClient razorpayClient =
                new RazorpayClient(clientId, clientSecret);

        JSONObject options = new JSONObject();

        options.put("amount", (long) (paymentResponse.getAmount() * 100));

        options.put("currency", paymentResponse.getCurrency());

        options.put("receipt", paymentResponse.getBookingCode());

        Order order = razorpayClient.orders.create(options);

        Payment payment = new Payment();

        payment.setUserId(userId);
        payment.setAmount(paymentResponse.getAmount());
        payment.setBookingCode(paymentResponse.getBookingCode());
        payment.setCurrency(paymentResponse.getCurrency());

        payment.setRazorpayOrderId(order.get("id"));
        payment.setPaymentStatus(PaymentStatus.CREATED);

        paymentRepo.save(payment);


        return CreateOrderPaymentResponse.builder()
                .razorpayOrderId(payment.getRazorpayOrderId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .build();
    }


    @Transactional
    public void processWebhook(String payload,
                               String signature) {

        try {

            boolean valid = Utils.verifyWebhookSignature(
                    payload,
                    signature,
                    webhookSecret);

            if (!valid) {
                throw new RuntimeException(
                        "Invalid webhook signature");
            }

            JSONObject json = new JSONObject(payload);

            String event = json.getString("event");

            JSONObject paymentEntity = json
                    .getJSONObject("payload")
                    .getJSONObject("payment")
                    .getJSONObject("entity");

            String paymentId = paymentEntity.getString("id");
            String orderId = paymentEntity.getString("order_id");

            Payment payment = paymentRepo
                    .findByRazorpayOrderId(orderId)
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Payment not found"));

            switch (event) {

                case "payment.captured" -> {

                    if (payment.getPaymentStatus()
                            == PaymentStatus.SUCCESS) {
                        return;
                    }

                    payment.setRazorpayPaymentId(paymentId);
                    payment.setPaymentStatus(
                            PaymentStatus.SUCCESS);

                    paymentRepo.save(payment);

                    bookingClient.confirmBooking(
                            payment.getBookingCode());
                }

                case "payment.failed" -> {

                    if (payment.getPaymentStatus()
                            == PaymentStatus.FAILED) {
                        return;
                    }

                    payment.setPaymentStatus(
                            PaymentStatus.FAILED);

                    paymentRepo.save(payment);

                    bookingClient.cancelBooking(
                            payment.getBookingCode());
                }

                default -> {
                    log.info(
                            "Ignoring webhook event: {}",
                            event);
                }
            }

        } catch (Exception e) {

            log.error(
                    "Webhook processing failed",
                    e);

            throw new RuntimeException(e);
        }
    }
}
