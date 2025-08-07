package com.example.InvoiceHub.Util;

import com.example.InvoiceHub.Repository.InvoiceRepository;
import com.example.InvoiceHub.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class InvoiceNumberGenerator {

    @Autowired
    private InvoiceRepository invoiceRepository;

    public String generateInvoiceNumber(User user) {
        int currentYear = LocalDate.now().getYear();
        Long count = invoiceRepository.countByUserAndYear(user, currentYear);

        // Generate format: INV-YYYY-NNNN
        return String.format("INV-%d-%04d", currentYear, count + 1);
    }

    public boolean isInvoiceNumberExists(String invoiceNumber) {
        return invoiceRepository.existsByInvoiceNumber(invoiceNumber);
    }

    public String generateUniqueInvoiceNumber(User user) {
        String invoiceNumber;
        do {
            invoiceNumber = generateInvoiceNumber(user);
        } while (isInvoiceNumberExists(invoiceNumber));

        return invoiceNumber;
    }
}