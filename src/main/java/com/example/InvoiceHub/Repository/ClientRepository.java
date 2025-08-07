package com.example.InvoiceHub.Repository;

import com.example.InvoiceHub.entity.Client;
import com.example.InvoiceHub.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    List<Client> findByUserOrderByNameAsc(User user);

    Page<Client>  findByUser(User user, Pageable pageable);

    @Query("SELECT c FROM Client c WHERE c.user = :user AND " +
            "(LOWER(c.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(c.companyName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(c.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Client> findByUserAndSearchTerm(@Param("user") User user,
                                         @Param("searchTerm") String searchTerm,
                                         Pageable pageable);

    Optional<Client> findByIdAndUser(Long id, User user);

    boolean existsByEmailAndUser(String email, User user);
}
