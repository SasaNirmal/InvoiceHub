package com.example.InvoiceHub.controller;

import com.example.InvoiceHub.dto.ApiResponse;
import com.example.InvoiceHub.dto.InvoiceRequest;
import com.example.InvoiceHub.dto.InvoiceResponse;
import com.example.InvoiceHub.entity.Invoice;
import com.example.InvoiceHub.entity.User;
import com.example.InvoiceHub.enums.InvoiceStatus;
import com.example.InvoiceHub.service.InvoiceService;
import com.example.InvoiceHub.service.PDFGenerationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Optional;

@RestController
@RequestMapping("/api/invoices")
@CrossOrigin(origins = "*", maxAge = 3600)
public class InvoiceController {

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private PDFGenerationService pdfGenerationService;

    @GetMapping
    public ResponseEntity<ApiResponse> getAllInvoices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String search,
            Authentication authentication) {

        try {
            User user = (User) authentication.getPrincipal();
            Sort sort = sortDir.equalsIgnoreCase("desc") ?
                    Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);

            Page<InvoiceResponse> invoices;

            if (search != null && !search.trim().isEmpty()) {
                invoices = invoiceService.searchInvoices(user, search, pageable);
            } else if (status != null) {
                InvoiceStatus invoiceStatus = InvoiceStatus.valueOf(status.toUpperCase());
                invoices = invoiceService.getInvoicesByStatus(user, invoiceStatus, pageable);
            } else if (clientId != null) {
                invoices = invoiceService.getInvoicesByClient(user, clientId, pageable);
            } else if (startDate != null && endDate != null) {
                invoices = invoiceService.getInvoicesByDateRange(user, startDate, endDate, pageable);
            } else {
                invoices = invoiceService.getAllInvoicesPaginated(user, pageable);
            }

            return ResponseEntity.ok(ApiResponse.success("Invoices retrieved successfully", invoices));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to retrieve invoices: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getInvoiceById(@PathVariable Long id, Authentication authentication) {
        try {
            User user = (User) authentication.getPrincipal();
            Optional<InvoiceResponse> invoice = invoiceService.getInvoiceById(id, user);

            return invoice.map(invoiceResponse -> ResponseEntity.ok(ApiResponse.success("Invoice retrieved successfully", invoiceResponse))).orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to retrieve invoice: " + e.getMessage()));
        }
    }

    @GetMapping("/number/{invoiceNumber}")
    public ResponseEntity<ApiResponse> getInvoiceByNumber(@PathVariable String invoiceNumber, Authentication authentication) {
        try {
            User user = (User) authentication.getPrincipal();
            Optional<InvoiceResponse> invoice = invoiceService.getInvoiceByNumber(invoiceNumber, user);

            return invoice.map(invoiceResponse -> ResponseEntity.ok(ApiResponse.success("Invoice retrieved successfully", invoiceResponse))).orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to retrieve invoice: " + e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createInvoice(@Valid @RequestBody InvoiceRequest invoiceRequest, Authentication authentication) {
        try {
            User user = (User) authentication.getPrincipal();
            InvoiceResponse createdInvoice = invoiceService.createInvoice(invoiceRequest, user);
            return ResponseEntity.ok(ApiResponse.success("Invoice created successfully", createdInvoice));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to create invoice: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateInvoice(
            @PathVariable Long id,
            @Valid @RequestBody InvoiceRequest invoiceRequest,
            Authentication authentication) {

        try {
            User user = (User) authentication.getPrincipal();
            InvoiceResponse updatedInvoice = invoiceService.updateInvoice(id, invoiceRequest, user);
            return ResponseEntity.ok(ApiResponse.success("Invoice updated successfully", updatedInvoice));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to update invoice: " + e.getMessage()));
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse> updateInvoiceStatus(
            @PathVariable Long id,
            @RequestParam String status,
            Authentication authentication) {

        try {
            User user = (User) authentication.getPrincipal();
            InvoiceStatus invoiceStatus = InvoiceStatus.valueOf(status.toUpperCase());
            InvoiceResponse updatedInvoice = invoiceService.updateInvoiceStatus(id, invoiceStatus, user);
            return ResponseEntity.ok(ApiResponse.success("Invoice status updated successfully", updatedInvoice));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to update invoice status: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteInvoice(@PathVariable Long id, Authentication authentication) {
        try {
            User user = (User) authentication.getPrincipal();
            invoiceService.deleteInvoice(id, user);
            return ResponseEntity.ok(ApiResponse.success("Invoice deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to delete invoice: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadInvoicePDF(@PathVariable Long id, Authentication authentication) {
        try {
            User user = (User) authentication.getPrincipal();
            Optional<InvoiceResponse> invoiceResponseOpt = invoiceService.getInvoiceById(id, user);

            if (invoiceResponseOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            InvoiceResponse invoiceResponse = invoiceResponseOpt.get();

            Invoice invoice = invoiceService.getInvoiceEntityById(id, user);

            if (invoice == null) {
                return ResponseEntity.notFound().build();
            }

            byte[] pdfBytes = pdfGenerationService.generateInvoicePDF(invoice);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "invoice-" + invoiceResponse.getInvoiceNumber() + ".pdf");
            headers.setContentLength(pdfBytes.length);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Dashboard endpoints
    @GetMapping("/stats/count")
    public ResponseEntity<ApiResponse> getInvoiceStats(Authentication authentication) {
        try {
            User user = (User) authentication.getPrincipal();

            Long draftCount = invoiceService.getInvoiceCountByStatus(user, InvoiceStatus.DRAFT);
            Long sentCount = invoiceService.getInvoiceCountByStatus(user, InvoiceStatus.SENT);
            Long paidCount = invoiceService.getInvoiceCountByStatus(user, InvoiceStatus.PAID);
            Long overdueCount = invoiceService.getInvoiceCountByStatus(user, InvoiceStatus.OVERDUE);
            Long cancelledCount = invoiceService.getInvoiceCountByStatus(user, InvoiceStatus.CANCELLED);

            // Calculate revenue for current month
            LocalDate firstDayOfMonth = LocalDate.now().withDayOfMonth(1);
            LocalDate lastDayOfMonth = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth());
            Long monthlyRevenue = invoiceService.getTotalRevenue(user, firstDayOfMonth, lastDayOfMonth);

            var stats = new java.util.HashMap<String, Object>();
            stats.put("draft", draftCount);
            stats.put("sent", sentCount);
            stats.put("paid", paidCount);
            stats.put("overdue", overdueCount);
            stats.put("cancelled", cancelledCount);
            stats.put("monthlyRevenue", monthlyRevenue);

            return ResponseEntity.ok(ApiResponse.success("Invoice statistics retrieved successfully", stats));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to retrieve invoice statistics: " + e.getMessage()));
        }
    }
}
