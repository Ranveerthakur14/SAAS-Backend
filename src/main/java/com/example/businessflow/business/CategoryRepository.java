package com.example.businessflow.business;





import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByCodeIgnoreCase(String code);

    Optional<Category> findByCodeAndActiveTrue(String code);
    List<Category> findByActiveTrue();


}