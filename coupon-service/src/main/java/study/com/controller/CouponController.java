package study.com.controller;

// Endpoints used by THYMELEAF

import jakarta.annotation.security.RolesAllowed;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;
import study.com.entity.Coupon;
import study.com.repository.CouponRepository;

@Controller
@RequestMapping
public class CouponController {
    @Autowired
    private CouponRepository couponRepository;

    @GetMapping("/showCreateCoupon")
    //@PreAuthorize("hasRole('ADMIN')") // Instead of this one, we could use the one below
    @RolesAllowed("ADMIN")
    public String showCreateCoupon() {
        return "createCoupon";
    }

    @PostMapping("/saveCoupon")
    public String save(Coupon coupon) {
        couponRepository.save(coupon);
        return "createResponse";
    }

    @GetMapping("/showGetCoupon")
    public String showGetCoupon() {
        return "getCoupon";
    }

    @PostMapping("/getCoupon")
    public ModelAndView getCoupon(String code) {
        ModelAndView mav = new ModelAndView("couponDetails");
        System.out.println(code);
        couponRepository.findByCode(code)
                .map(coupon -> mav.addObject(coupon))
                .orElseGet( () -> mav.addObject("error", "Coupon not found"));  // Not a good error message.
        return mav;
    }
}
