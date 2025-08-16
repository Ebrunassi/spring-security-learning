package study.com.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import study.com.entity.Coupon;

import java.util.Optional;

public interface CouponRepository extends JpaRepository<Coupon, Long> {
    Optional<Coupon> findByCode(String code);
}
