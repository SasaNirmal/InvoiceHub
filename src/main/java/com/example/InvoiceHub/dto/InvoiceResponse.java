package com.example.InvoiceHub.dto;

import com.example.InvoiceHub.entity.Invoice;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class InvoiceResponse {
    private Long id;
    private String invoiceNumber;
    private LocalDate invoiceDate;
    private LocalDate dueDate;
    private String status;
    private BigDecimal taxPercentage;
    private BigDecimal discountPercentage;
    private String notes;
    private String terms;
    private ClientResponse client;
    private List<InvoiceItemResponse> items;
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal taxAmount;
    private BigDecimal total;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static InvoiceResponse from(Invoice invoice) {
        InvoiceResponse response = new InvoiceResponse();
        response.setId(invoice.getId());
        response.setInvoiceNumber(invoice.getInvoiceNumber());
        response.setInvoiceDate(invoice.getInvoiceDate());
        response.setDueDate(invoice.getDueDate());
        response.setStatus(invoice.getStatus().name());
        response.setTaxPercentage(invoice.getTaxPercentage());
        response.setDiscountPercentage(invoice.getDiscountPercentage());
        response.setNotes(invoice.getNotes());
        response.setTerms(invoice.getTerms());
        response.setClient(ClientResponse.from(invoice.getClient()));
        response.setItems(invoice.getItems().stream()
                .map(InvoiceItemResponse::from)
                .collect(Collectors.toList()));
        response.setSubtotal(invoice.getSubtotal());
        response.setDiscountAmount(invoice.getDiscountAmount());
        response.setTaxAmount(invoice.getTaxAmount());
        response.setTotal(invoice.getTotal());
        response.setCreatedAt(invoice.getCreatedAt());
        response.setUpdatedAt(invoice.getUpdatedAt());
        return response;
    }
}

