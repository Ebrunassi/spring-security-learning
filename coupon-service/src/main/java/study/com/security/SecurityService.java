package study.com.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;

/**
 * This is a custom login we could implement. Instead of using the default from Spring Security,
 * we could provide our own.
 */
public interface SecurityService {

    boolean login(String username, String password, HttpServletRequest request, HttpServletResponse response);

    public Authentication authenticate(String username, String password);
}
