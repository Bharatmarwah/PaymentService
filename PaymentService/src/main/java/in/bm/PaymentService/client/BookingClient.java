package in.bm.PaymentService.client;

import in.bm.PaymentService.responsedto.BookingPaymentDetailsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
public class BookingClient {

    private final WebClient.Builder webClientBuilder;


    public BookingPaymentDetailsResponse getPaymentResponse(String bookingCode) {
       return webClientBuilder
                .build()
                .get()
                .uri("/internal/bookings/{bookingCode}/payment-details",
                        bookingCode)
                .retrieve()
                .bodyToMono(BookingPaymentDetailsResponse.class)
                .onErrorMap(e -> new RuntimeException("Payment Response failed: " + e.getMessage(), e))
                .block();
    }

    public void confirmBooking(String bookingCode){
        webClientBuilder
                .build()
                .put()
                .uri("/internal/bookings/{bookingCode}/confirm",bookingCode)
                .retrieve()
                .toBodilessEntity()
                .block();
    }


    public void cancelBooking(String bookingCode) {
        webClientBuilder
                .build()
                .put()
                .uri("/internal/bookings/{bookingCode}/cancel",bookingCode)
                .retrieve()
                .toBodilessEntity()
                .block();
    }
}
