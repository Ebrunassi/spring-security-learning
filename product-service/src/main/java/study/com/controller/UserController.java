package study.com.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import study.com.security.SecurityService;
import study.com.security.UserDetailServiceImpl;

@Controller
public class UserController {

    @Autowired
    private SecurityService securityService;

    @Autowired
    private PasswordEncoder encoder;

    @GetMapping("/")
    public String showLoginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(String email, String password, HttpServletRequest request, HttpServletResponse response) {
        boolean isAuthenticated = securityService.login(email, password, request, response);
        if (isAuthenticated) {
            return "index";
        }
        return "login";
    }

}
