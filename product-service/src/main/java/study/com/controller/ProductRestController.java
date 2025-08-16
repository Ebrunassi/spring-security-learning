package study.com.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import study.com.controller.dto.Coupon;
import study.com.entity.Product;
import study.com.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.Optional;

@RestController
@RequestMapping("/product-api")
public class ProductRestController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${couponService.url}")
    private String couponServiceUrl;

    @PostMapping("/product")
    public Product createProduct(@RequestBody Product product) {
        Coupon coupon = null;
        try {
            coupon = restTemplate.getForObject(couponServiceUrl + product.getCouponCode(), Coupon.class);
        } catch (RestClientException exception) {
            System.out.println("Error: " + exception.getCause());
        }

        if (coupon != null) {
            System.out.println("This is a valid coupon! You are getting " + coupon.getDiscount() + "% off!");
            product.setPrice(
                    product.getPrice() - BigDecimal.valueOf(product.getPrice())
                            .multiply(
                                    coupon.getDiscount().divide(BigDecimal.valueOf(100))
                            ).doubleValue()
            );
        } else {
            System.out.println("Sorry, no coupon found with this code: " + product.getCouponCode());
        }
        return productRepository.save(product);
    }

    @GetMapping("/products/{id}")
    public Product findProduct(@PathVariable Long id) {
        Optional<Product> productOptional = productRepository.findById(id);
        return productOptional.orElse(null);
    }

    @GetMapping("/hello")
    public String hello() {
        return "hello!";
    }
}
