package in.bm.PaymentService.repository;

import in.bm.PaymentService.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepo extends JpaRepository<Payment,Long> {

    Optional<Payment> findByRazorpayOrderId(String orderId);
}
