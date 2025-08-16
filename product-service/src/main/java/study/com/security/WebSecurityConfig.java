package study.com.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.DelegatingSecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
public class WebSecurityConfig {

    @Autowired
    private UserDetailsService userDetailsService;

    @Bean
    BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Let's use a custom Authentication Manager to perform our validation.
     * Remember that it follows the following flow:
     *      1. It receives an unauthenticated "Authentication" object from AuthenticationFilter.
     *      2. AuthenticationManager: coordinator of the authentication process, delegates the authentication logic
     * to one or more AuthenticationProvider. If all validation is successful, it updates the SecurityContext
     * and set the authenticated Authentication object to it.
     *      3. AuthenticationProvider: responsible for the authentication logic. Validates the credentials provided
     * in the Authentication object and returns an authenticated Authentication object if successful. It
     * interacts with UserDetailsService to do that.
     *
     * Please note that SecurityContext is managed by SecurityContextHolder, and it's thread-local. It's updated
     * by the AuthenticationFilter after the AuthenticationManager completes the authentication.
     *
     * Request → AuthenticationFilter → AuthenticationManager → AuthenticationProvider (validates!)
     *           ↓                          ↓
     *        SecurityContext ← authenticated Authentication object
     */
    @Bean
    AuthenticationManager authenticationManager() {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
        authenticationProvider.setUserDetailsService(userDetailsService);
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return new ProviderManager(authenticationProvider);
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
                new HttpSessionSecurityContextRepository()
        );
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        //http.httpBasic(Customizer.withDefaults());

        http.authorizeHttpRequests(authorize -> {
            authorize
                    //.requestMatchers("/index").hasAnyRole("USER", "ADMIN")
                    .requestMatchers(HttpMethod.GET, "/product-api/products/**").hasAnyRole("USER", "ADMIN")
                    .requestMatchers(HttpMethod.POST, "/product-api/product").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.GET, "/showGetProduct").hasAnyRole("USER", "ADMIN")
                    .requestMatchers("/", "/login").permitAll()
            ;
        });
        http.csrf(csrf -> csrf.disable());
        http.securityContext((securityContext) -> securityContext.requireExplicitSave(true));

        return http.build();
    }
}
