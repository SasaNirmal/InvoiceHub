package com.example.InvoiceHub.Repository;

import com.example.InvoiceHub.entity.Product;
import com.example.InvoiceHub.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByUserAndActiveOrderByNameAsc(User user, boolean active);

    Page<Product> findByUser(User user, Pageable pageable);

    Page<Product> findByUserAndActive(User user, Boolean active, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.user = :user AND p.active = :active AND " +
            "(LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Product> findByUserAndActiveAndSearchTerm(@Param("user") User user,
                                                   @Param("active") Boolean active,
                                                   @Param("search") String search,
                                                   Pageable pageable);

    Optional<Product> findByIdAndUser(Long id, User user);

}
