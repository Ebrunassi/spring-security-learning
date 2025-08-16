package study.com.controller;

import io.getunleash.Unleash;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import study.com.entity.Coupon;
import study.com.repository.CouponRepository;

@RestController
@RequestMapping("/coupon-api")
@CrossOrigin
public class CouponRestController {

    @Autowired
    private CouponRepository couponRepository;
    @Autowired
    private Unleash unleash;

    @GetMapping("/hello")
    public void helloWorld() {
        System.out.println("Hello world!");
    }

    @PostMapping("/coupon")
    @PreAuthorize("hasRole('ADMIN')")
    public Coupon create(@RequestBody Coupon coupon) {

        couponRepository.save(coupon);
        return coupon;
    }

    @GetMapping("/coupons/{code}")
    @PostAuthorize("returnObject.body.discount < 60") // Spring is smart enough to understand that "returnObject" is a Coupon object
    //@PreAuthorize("hasAnyRule('USER', 'ADMIN')")
    public ResponseEntity<Coupon> fetch(@PathVariable String code) {

        if (unleash.isEnabled("feature_flag_test")) {
            System.out.println("TRUE!");
        } else {
            System.out.println("FALSE!");
        }

        if (couponRepository.findByCode(code).isPresent()) {
            return ResponseEntity.ok().body(couponRepository.findByCode(code).get());
        }
        return ResponseEntity.notFound().build();
    }


}
