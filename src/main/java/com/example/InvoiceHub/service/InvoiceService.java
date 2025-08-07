package com.example.InvoiceHub.service;

import com.example.InvoiceHub.Repository.ClientRepository;
import com.example.InvoiceHub.Repository.InvoiceRepository;
import com.example.InvoiceHub.Repository.ProductRepository;
import com.example.InvoiceHub.Util.InvoiceNumberGenerator;
import com.example.InvoiceHub.dto.InvoiceItemRequest;
import com.example.InvoiceHub.dto.InvoiceRequest;
import com.example.InvoiceHub.dto.InvoiceResponse;
import com.example.InvoiceHub.entity.*;
import com.example.InvoiceHub.enums.InvoiceStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class InvoiceService {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InvoiceNumberGenerator invoiceNumberGenerator;

    public Page<InvoiceResponse> getAllInvoicesPaginated(User user, Pageable pageable) {
        return invoiceRepository.findByUserOrderByCreatedAtDesc(user, pageable)
                .map(InvoiceResponse::from);
    }

    public Page<InvoiceResponse> getInvoicesByStatus(User user, InvoiceStatus status, Pageable pageable) {
        return invoiceRepository.findByUserAndStatusOrderByCreatedAtDesc(user, status, pageable)
                .map(InvoiceResponse::from);
    }

    public Page<InvoiceResponse> getInvoicesByClient(User user, Long clientId, Pageable pageable) {
        Client client = clientRepository.findByIdAndUser(clientId, user)
                .orElseThrow(() -> new RuntimeException("Client not found with id: " + clientId));

        return invoiceRepository.findByUserAndClientOrderByCreatedAtDesc(user, client, pageable)
                .map(InvoiceResponse::from);
    }

    public Page<InvoiceResponse> getInvoicesByDateRange(User user, LocalDate startDate, LocalDate endDate, Pageable pageable) {
        return invoiceRepository.findByUserAndDateRange(user, startDate, endDate, pageable)
                .map(InvoiceResponse::from);
    }

    public Page<InvoiceResponse> searchInvoices(User user, String searchTerm, Pageable pageable) {
        return invoiceRepository.findByUserAndSearchTerm(user, searchTerm, pageable)
                .map(InvoiceResponse::from);
    }

    public Optional<InvoiceResponse> getInvoiceById(Long id, User user) {
        return invoiceRepository.findByIdAndUser(id, user)
                .map(InvoiceResponse::from);
    }

    public Optional<InvoiceResponse> getInvoiceByNumber(String invoiceNumber, User user) {
        return invoiceRepository.findByInvoiceNumberAndUser(invoiceNumber, user)
                .map(InvoiceResponse::from);
    }

    public Invoice getInvoiceEntityById(Long id, User user) {
        return invoiceRepository.findByIdAndUser(id, user).orElse(null);
    }

    @Transactional
    public InvoiceResponse createInvoice(InvoiceRequest invoiceRequest, User user) {
        // Validate client
        Client client = clientRepository.findByIdAndUser(invoiceRequest.getClientId(), user)
                .orElseThrow(() -> new RuntimeException("Client not found with id: " + invoiceRequest.getClientId()));

        // Create invoice
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(invoiceNumberGenerator.generateUniqueInvoiceNumber(user));
        invoice.setInvoiceDate(invoiceRequest.getInvoiceDate());
        invoice.setDueDate(invoiceRequest.getDueDate());
        invoice.setTaxPercentage(invoiceRequest.getTaxPercentage());
        invoice.setDiscountPercentage(invoiceRequest.getDiscountPercentage());
        invoice.setNotes(invoiceRequest.getNotes());
        invoice.setTerms(invoiceRequest.getTerms());
        invoice.setStatus(InvoiceStatus.DRAFT);
        invoice.setClient(client);
        invoice.setUser(user);

        // Create invoice items
        List<InvoiceItem> items = invoiceRequest.getItems().stream()
                .map(itemRequest -> createInvoiceItem(itemRequest, invoice, user))
                .collect(Collectors.toList());

        invoice.setItems(items);

        Invoice savedInvoice = invoiceRepository.save(invoice);
        return InvoiceResponse.from(savedInvoice);
    }

    private InvoiceItem createInvoiceItem(InvoiceItemRequest itemRequest, Invoice invoice, User user) {
        InvoiceItem item = new InvoiceItem();
        item.setInvoice(invoice);
        item.setItemName(itemRequest.getItemName());
        item.setDescription(itemRequest.getDescription());
        item.setQuantity(itemRequest.getQuantity());
        item.setUnitPrice(itemRequest.getUnitPrice());
        item.setUnit(itemRequest.getUnit());

        if (itemRequest.getProductId() != null) {
            Product product = productRepository.findByIdAndUser(itemRequest.getProductId(), user)
                    .orElseThrow(() -> new RuntimeException("Product not found with id: " + itemRequest.getProductId()));
            item.setProduct(product);
        }

        return item;
    }

    @Transactional
    public InvoiceResponse updateInvoice(Long id, InvoiceRequest invoiceRequest, User user) {
        Invoice invoice = invoiceRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("Invoice not found with id: " + id));

        // Validate client
        Client client = clientRepository.findByIdAndUser(invoiceRequest.getClientId(), user)
                .orElseThrow(() -> new RuntimeException("Client not found with id: " + invoiceRequest.getClientId()));

        // Update invoice details
        invoice.setInvoiceDate(invoiceRequest.getInvoiceDate());
        invoice.setDueDate(invoiceRequest.getDueDate());
        invoice.setTaxPercentage(invoiceRequest.getTaxPercentage());
        invoice.setDiscountPercentage(invoiceRequest.getDiscountPercentage());
        invoice.setNotes(invoiceRequest.getNotes());
        invoice.setTerms(invoiceRequest.getTerms());
        invoice.setClient(client);

        // Clear existing items and add new ones
        invoice.getItems().clear();
        List<InvoiceItem> newItems = invoiceRequest.getItems().stream()
                .map(itemRequest -> createInvoiceItem(itemRequest, invoice, user))
                .collect(Collectors.toList());
        invoice.setItems(newItems);

        Invoice updatedInvoice = invoiceRepository.save(invoice);
        return InvoiceResponse.from(updatedInvoice);
    }

    public InvoiceResponse updateInvoiceStatus(Long id, InvoiceStatus status, User user) {
        Invoice invoice = invoiceRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("Invoice not found with id: " + id));

        invoice.setStatus(status);
        Invoice updatedInvoice = invoiceRepository.save(invoice);
        return InvoiceResponse.from(updatedInvoice);
    }

    public void deleteInvoice(Long id, User user) {
        Invoice invoice = invoiceRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("Invoice not found with id: " + id));

        invoiceRepository.delete(invoice);
    }

    // Dashboard statistics
    public Long getInvoiceCountByStatus(User user, InvoiceStatus status) {
        return invoiceRepository.countByUserAndStatus(user, status);
    }

    public Long getTotalRevenue(User user, LocalDate startDate, LocalDate endDate) {
        Long revenue = invoiceRepository.getTotalRevenueByUserAndDateRange(user, startDate, endDate);
        return revenue != null ? revenue : 0L;
    }
}