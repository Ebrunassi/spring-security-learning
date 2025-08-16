package study.com.controller;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import study.com.entity.Coupon;
import study.com.entity.Role;
import study.com.entity.User;
import study.com.repository.CouponRepository;
import study.com.repository.RoleRepository;
import study.com.repository.UserRepository;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CouponRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeAll
    public void setup() throws InterruptedException {
        Coupon coupon = new Coupon();
        coupon.setCode("SALE100");
        coupon.setDiscount(new BigDecimal(10.0));
        coupon.setExpDate("10/10/2020");
        couponRepository.save(coupon);

        // This is to make it possible to use @WithUserDetails
        createAdminUser();
    }

    @Test
    public void testGetCouponWithoutAuthorization_Unauthorized() throws Exception {
        mockMvc.perform(get("/coupon-api/coupons/SALE100")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser // By default it uses an User with USER role
    //@WithUserDetails("evandro@brunassi.com") // It will fetch this user from database and use its configuration in the authentication
    public void testGetCouponWithoutAuthorization_Success() throws Exception {
        mockMvc.perform(get("/coupon-api/coupons/SALE100"))
                .andExpect(status().isOk())
                .andExpect(content().string("{\"id\":1,\"code\":\"SALE100\",\"discount\":10.00,\"expDate\":\"10/10/2020\"}"));
    }

    @Test
    @WithMockUser(roles = { "ADMIN" })
    public void testCreateCoupon_WithoutCSRF_Forbidden() throws Exception {
        mockMvc.perform(
                post("/coupon-api/coupons").content("{\"code\":\"SALE100\",\"discount\":10.00,\"expDate\":\"10/10/2020\"}").contentType(MediaType.APPLICATION_JSON)
                ).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = { "ADMIN" })
    public void testCreateCoupon_WithCSRF_Success() throws Exception {
        mockMvc.perform(
                post("/coupon-api/coupon").content("{\"code\":\"SALE20\",\"discount\":10.00,\"expDate\":\"10/10/2020\"}")
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(csrf().asHeader())
        ).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = { "USER" })
    public void testCreateCoupon_NonAdminUser_Forbidden() throws Exception {
        mockMvc.perform(
                post("/coupon-api/coupon").content("{\"code\":\"SALE20\",\"discount\":10.00,\"expDate\":\"10/10/2020\"}")
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(csrf().asHeader())
        ).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = { "ADMIN" })
    public void testCors() throws Exception {
        mockMvc.perform(
                options("/coupon-api/coupon")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Origin", "http://www.somewebsite.com"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Access-Control-Allow-Origin"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://www.somewebsite.com"))
                .andExpect(header().exists("Access-Control-Allow-Methods"))
                .andExpect(header().string("Access-Control-Allow-Methods", "GET,POST,OPTIONS"));
    }

    @Transactional
    private void createAdminUser() {
        // Create an ADMIN role
        Role adminRole = new Role();
        adminRole.setName("ROLE_ADMIN");

        // Save the role (assuming you have a repository for Role)
        roleRepository.save(adminRole);

        // Create a user
        User adminUser = new User();
        adminUser.setFirstName("Admin");
        adminUser.setLastName("User");
        adminUser.setEmail("evandro@brunassi.com");

        // Encrypt the password (Spring Security's PasswordEncoder)
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        adminUser.setPassword(passwordEncoder.encode("password123"));

        // Set the roles
        Set<Role> roles = new HashSet<>();
        roles.add(adminRole);
        adminUser.setRoles(roles);

        // Save the user (assuming you have a repository for User)
        userRepository.save(adminUser);

        User fetched = userRepository.findByEmail("evandro@brunassi.com");
        System.out.println(fetched.getEmail());
    }
}