package study.com.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import study.com.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByEmail(String email);
}
