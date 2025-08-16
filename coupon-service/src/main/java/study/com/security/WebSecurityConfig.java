package study.com.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.HttpBasicConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.DelegatingSecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.util.matcher.RegexRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity(jsr250Enabled = true, securedEnabled = true)       // You can make use of @PreAuthorize("hasRole('ADMIN')" for example, in methods (check the CouponRestController#create method)
public class WebSecurityConfig {

    @Autowired
    UserDetailsService userDetailsService;

    @Bean
    BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Using a custom authentication manager
     *
     * @return
     */
    @Bean
    AuthenticationManager authenticationManager() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return new ProviderManager(provider);
    }

    /**
     * This Bean is needed when we have a custom login handler (SecurityService).
     * After 3.0.0, Spring is no longer storing the context, so it won't be propagated across the user session.
     *
     * @return
     */
    @Bean
    SecurityContextRepository securityContextRepository() {
        return new DelegatingSecurityContextRepository(
                new RequestAttributeSecurityContextRepository(),
                new HttpSessionSecurityContextRepository()  // If you are using this, then you should manually enable CSRF
        );
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // By commenting it, we no longer will use the Spring login page, but the one we have configured in SecurityService
        //http.formLogin(Customizer.withDefaults());

        http.authorizeHttpRequests(authorize -> {
            authorize
                    // {code:ˆ[A-Z]*$}
                    .requestMatchers(HttpMethod.POST, "/coupon-api/coupon").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.OPTIONS, "/coupon-api/coupon").hasRole("ADMIN")

                    .requestMatchers(HttpMethod.GET, "/coupon-api/**").hasAnyRole("USER", "ADMIN")
                    //.requestMatchers(HttpMethod.GET, "/coupon-api/**").permitAll()

                    // Web page (creating coupon flow)
                    .requestMatchers(HttpMethod.GET, "/showCreateCoupon", "/createCoupon", "/createResponse").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.POST, "/saveCoupon").hasRole("ADMIN")
                    // Web page (getting coupon flow)
                    .requestMatchers(HttpMethod.GET, "/showGetCoupon", "/getCoupon").hasAnyRole("ADMIN", "USER")
                    .requestMatchers(HttpMethod.POST, "/getCoupon").hasAnyRole("ADMIN", "USER")
                    // Login page
                    .requestMatchers("/", "/login").permitAll()
                    // User register
                    .requestMatchers("/showRegister", "/registerUser").permitAll()
            ;
        });

        http.logout((logout) ->
                logout
                        .deleteCookies()
                        .invalidateHttpSession(false)
                        .logoutSuccessUrl("/")
        );
        http.securityContext((securityContext) -> securityContext.requireExplicitSave(true));

        /**
         * As I'm using CSRF, besides this configuration below, the HTML pages must have
         * <html xmlns:th="http://www.thymeleaf.org">
         * and also have thymeleaf tags in <forms></forms>, see getCoupon.html as example
         */
        http.csrf(csrfCustomizer -> {
            csrfCustomizer.ignoringRequestMatchers(
                    new RegexRequestMatcher("/login", "POST"),
                    new RegexRequestMatcher("/registerUser", "POST")
            );
        });


        http.httpBasic(Customizer.withDefaults());

        /**
         * Use this if you want to provide more detailed information to your CORS.
         * If you want something more simple, just add @CrossOrigin to your Controller class. But please note that,
         * it works only if you don't provide authentication information in the request:
         * "@CrossOrigin alone does NOT work correctly when the endpoint is protected by Spring Security
         * unless CORS is also explicitly configured inside your WebSecurityConfig."
         */
        http.cors(corsCustomizer -> {
            CorsConfigurationSource configurationSource = request -> {
                CorsConfiguration corsConfiguration = new CorsConfiguration();
                corsConfiguration.setAllowedOriginPatterns(List.of("*"));
                corsConfiguration.setAllowedMethods(List.of("GET", "POST", "OPTIONS"));
                corsConfiguration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
                corsConfiguration.setAllowCredentials(true);
                return corsConfiguration;
            };
            corsCustomizer.configurationSource(configurationSource);
        });

        return http.build();
    }
}
