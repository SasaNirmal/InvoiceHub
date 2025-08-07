package com.example.InvoiceHub.Repository;

import com.example.InvoiceHub.entity.Invoice;
import com.example.InvoiceHub.entity.User;
import com.example.InvoiceHub.entity.Client;
import com.example.InvoiceHub.enums.InvoiceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Page<Invoice> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);

    Page<Invoice> findByUserAndStatusOrderByCreatedAtDesc(User user, InvoiceStatus status, Pageable pageable);

    Page<Invoice> findByUserAndClientOrderByCreatedAtDesc(User user, Client client, Pageable pageable);

    @Query("SELECT i FROM Invoice i WHERE i.user = :user AND " +
            "i.invoiceDate BETWEEN :startDate AND :endDate " +
            "ORDER BY i.createdAt DESC")
    Page<Invoice> findByUserAndDateRange(@Param("user") User user,
                                         @Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate,
                                         Pageable pageable);

    @Query("SELECT i FROM Invoice i WHERE i.user = :user AND " +
            "(LOWER(i.invoiceNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(i.client.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(i.client.companyName) LIKE LOWER(CONCAT('%', :search, '%'))) " +
            "ORDER BY i.createdAt DESC")
    Page<Invoice> findByUserAndSearchTerm(@Param("user") User user,
                                          @Param("search") String search,
                                          Pageable pageable);

    Optional<Invoice> findByIdAndUser(Long id, User user);

    Optional<Invoice> findByInvoiceNumberAndUser(String invoiceNumber, User user);

    boolean existsByInvoiceNumber(String invoiceNumber);

    @Query("SELECT COUNT(i) FROM Invoice i WHERE i.user = :user AND YEAR(i.invoiceDate) = :year")
    Long countByUserAndYear(@Param("user") User user, @Param("year") int year);

    @Query("SELECT COUNT(i) FROM Invoice i WHERE i.user = :user AND i.status = :status")
    Long countByUserAndStatus(@Param("user") User user, @Param("status") InvoiceStatus status);

    @Query("SELECT SUM(" +
            "(SELECT COALESCE(SUM(item.quantity * item.unitPrice), 0) " +
            "FROM InvoiceItem item WHERE item.invoice = i)) " +
            "FROM Invoice i WHERE i.user = :user AND i.status = 'PAID' AND " +
            "i.invoiceDate BETWEEN :startDate AND :endDate")
    Long getTotalRevenueByUserAndDateRange(@Param("user") User user,
                                           @Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate);
}