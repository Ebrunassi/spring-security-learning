package study.com.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import study.com.entity.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {

}
