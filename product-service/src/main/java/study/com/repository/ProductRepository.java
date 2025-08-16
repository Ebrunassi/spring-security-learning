package study.com.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import study.com.entity.Product;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

}
