package study.com.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import study.com.entity.Role;
import study.com.entity.User;
import study.com.repository.UserRepository;
import study.com.security.SecurityService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

@Controller
public class UserController {

    @Autowired
    private SecurityService securityService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder encoder;

    @GetMapping("/")
    public String showLoginPage() {
        return "login";
    }

    @GetMapping("/showRegister")
    public String showRegistrationPage() {
        return "registerUser";
    }

    @PostMapping("/registerUser")
    public String register(User user) {

        Set<Role> roles = new HashSet<Role>();
        Role role = new Role();
        role.setId(2L);
        roles.add(role);
        user.setRoles(roles);

        user.setPassword(encoder.encode(user.getPassword()));
        userRepository.save(user);
        return "login";
    }

    /**
     * It will use the custom security service we have created
     *
     * @param email
     * @param password
     * @return
     */
    @PostMapping("/login")
    public String login(String email, String password, HttpServletRequest request, HttpServletResponse response) {
        boolean isAuthenticated = securityService.login(email, password, request, response);
        if (isAuthenticated) {
            return "index";
        }
        return "login";
    }
}
