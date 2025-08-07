package com.example.InvoiceHub.service;

import com.example.InvoiceHub.entity.Invoice;
import com.example.InvoiceHub.entity.InvoiceItem;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

@Service
public class PDFGenerationService {

    @Value("${app.company.name:Your Company Name}")
    private String companyName;

    @Value("${app.company.address:123 Business Street, City, State 12345}")
    private String companyAddress;

    @Value("${app.company.email:info@yourcompany.com}")
    private String companyEmail;

    @Value("${app.company.phone:+1-234-567-8900}")
    private String companyPhone;

    public byte[] generateInvoicePDF(Invoice invoice) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdfDoc = new PdfDocument(writer);
        Document document = new Document(pdfDoc);

        // Add invoice header
        addInvoiceHeader(document, invoice);

        // Add company and client information
        addCompanyAndClientInfo(document, invoice);

        // Add invoice details table
        addInvoiceItemsTable(document, invoice);

        // Add totals
        addInvoiceTotals(document, invoice);

        // Add notes and terms
        addNotesAndTerms(document, invoice);

        document.close();
        return baos.toByteArray();
    }

    private void addInvoiceHeader(Document document, Invoice invoice) {
        // Title
        Paragraph title = new Paragraph("INVOICE")
                .setFontSize(28)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        document.add(title);

        // Invoice number and date
        Table headerTable = new Table(UnitValue.createPercentArray(2)).useAllAvailableWidth();
        headerTable.addCell(new Cell().add(new Paragraph("Invoice Number: " + invoice.getInvoiceNumber()).setBold()).setBorder(null));
        headerTable.addCell(new Cell().add(new Paragraph("Invoice Date: " + invoice.getInvoiceDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")))).setBorder(null).setTextAlignment(TextAlignment.RIGHT));
        headerTable.addCell(new Cell().add(new Paragraph("Due Date: " + invoice.getDueDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")))).setBorder(null));
        headerTable.addCell(new Cell().add(new Paragraph("Status: " + invoice.getStatus().name())).setBorder(null).setTextAlignment(TextAlignment.RIGHT));

        document.add(headerTable);
        document.add(new Paragraph("\n"));
    }

    private void addCompanyAndClientInfo(Document document, Invoice invoice) {
        Table infoTable = new Table(UnitValue.createPercentArray(2)).useAllAvailableWidth();

        // Company info
        Cell companyCell = new Cell()
                .add(new Paragraph("From:").setBold().setFontSize(12))
                .add(new Paragraph(companyName).setBold())
                .add(new Paragraph(companyAddress))
                .add(new Paragraph("Email: " + companyEmail))
                .add(new Paragraph("Phone: " + companyPhone))
                .setBorder(null)
                .setPaddingRight(20);

        // Client info
        String clientName = invoice.getClient().getName();
        if (invoice.getClient().getCompanyName() != null && !invoice.getClient().getCompanyName().isEmpty()) {
            clientName += " (" + invoice.getClient().getCompanyName() + ")";
        }

        Cell clientCell = new Cell()
                .add(new Paragraph("To:").setBold().setFontSize(12))
                .add(new Paragraph(clientName).setBold())
                .add(new Paragraph(invoice.getClient().getFullAddress()))
                .add(new Paragraph("Email: " + invoice.getClient().getEmail()))
                .add(new Paragraph("Phone: " + (invoice.getClient().getPhone() != null ? invoice.getClient().getPhone() : "N/A")))
                .setBorder(null);

        infoTable.addCell(companyCell);
        infoTable.addCell(clientCell);

        document.add(infoTable);
        document.add(new Paragraph("\n"));
    }

    private void addInvoiceItemsTable(Document document, Invoice invoice) {
        // Table headers
        Table table = new Table(UnitValue.createPercentArray(new float[]{3, 1, 2, 2, 2})).useAllAvailableWidth();

        // Header row
        table.addHeaderCell(new Cell().add(new Paragraph("Description").setBold()).setBackgroundColor(ColorConstants.LIGHT_GRAY));
        table.addHeaderCell(new Cell().add(new Paragraph("Qty").setBold()).setBackgroundColor(ColorConstants.LIGHT_GRAY).setTextAlignment(TextAlignment.CENTER));
        table.addHeaderCell(new Cell().add(new Paragraph("Unit").setBold()).setBackgroundColor(ColorConstants.LIGHT_GRAY).setTextAlignment(TextAlignment.CENTER));
        table.addHeaderCell(new Cell().add(new Paragraph("Rate").setBold()).setBackgroundColor(ColorConstants.LIGHT_GRAY).setTextAlignment(TextAlignment.RIGHT));
        table.addHeaderCell(new Cell().add(new Paragraph("Amount").setBold()).setBackgroundColor(ColorConstants.LIGHT_GRAY).setTextAlignment(TextAlignment.RIGHT));

        // Item rows
        for (InvoiceItem item : invoice.getItems()) {
            String description = item.getItemName();
            if (item.getDescription() != null && !item.getDescription().isEmpty()) {
                description += "\n" + item.getDescription();
            }

            table.addCell(new Cell().add(new Paragraph(description)));
            table.addCell(new Cell().add(new Paragraph(item.getQuantity().toString())).setTextAlignment(TextAlignment.CENTER));
            table.addCell(new Cell().add(new Paragraph(item.getUnit())).setTextAlignment(TextAlignment.CENTER));
            table.addCell(new Cell().add(new Paragraph("$" + item.getUnitPrice().toString())).setTextAlignment(TextAlignment.RIGHT));
            table.addCell(new Cell().add(new Paragraph("$" + item.getTotal().toString())).setTextAlignment(TextAlignment.RIGHT));
        }

        document.add(table);
    }

    private void addInvoiceTotals(Document document, Invoice invoice) {
        Table totalsTable = new Table(UnitValue.createPercentArray(new float[]{3, 1, 1})).useAllAvailableWidth();

        // Empty cell for spacing
        totalsTable.addCell(new Cell().setBorder(null));

        // Subtotal
        totalsTable.addCell(new Cell().add(new Paragraph("Subtotal:").setBold()).setBorder(null).setTextAlignment(TextAlignment.RIGHT));
        totalsTable.addCell(new Cell().add(new Paragraph("$" + invoice.getSubtotal().toString())).setBorder(null).setTextAlignment(TextAlignment.RIGHT));

        // Discount if applicable
        if (invoice.getDiscountPercentage().compareTo(BigDecimal.ZERO) > 0) {
            totalsTable.addCell(new Cell().setBorder(null));
            totalsTable.addCell(new Cell().add(new Paragraph("Discount (" + invoice.getDiscountPercentage() + "%):")).setBorder(null).setTextAlignment(TextAlignment.RIGHT));
            totalsTable.addCell(new Cell().add(new Paragraph("-$" + invoice.getDiscountAmount().toString())).setBorder(null).setTextAlignment(TextAlignment.RIGHT));
        }

        // Tax if applicable
        if (invoice.getTaxPercentage().compareTo(BigDecimal.ZERO) > 0) {
            totalsTable.addCell(new Cell().setBorder(null));
            totalsTable.addCell(new Cell().add(new Paragraph("Tax (" + invoice.getTaxPercentage() + "%):")).setBorder(null).setTextAlignment(TextAlignment.RIGHT));
            totalsTable.addCell(new Cell().add(new Paragraph("$" + invoice.getTaxAmount().toString())).setBorder(null).setTextAlignment(TextAlignment.RIGHT));
        }

        // Total
        totalsTable.addCell(new Cell().setBorder(null));
        totalsTable.addCell(new Cell().add(new Paragraph("Total:").setBold().setFontSize(14)).setBorder(null).setTextAlignment(TextAlignment.RIGHT));
        totalsTable.addCell(new Cell().add(new Paragraph("$" + invoice.getTotal().toString()).setBold().setFontSize(14)).setBorder(null).setTextAlignment(TextAlignment.RIGHT));

        document.add(totalsTable);
        document.add(new Paragraph("\n"));
    }

    private void addNotesAndTerms(Document document, Invoice invoice) {
        if (invoice.getNotes() != null && !invoice.getNotes().isEmpty()) {
            document.add(new Paragraph("Notes:").setBold().setFontSize(12));
            document.add(new Paragraph(invoice.getNotes()).setFontSize(10));
            document.add(new Paragraph("\n"));
        }

        if (invoice.getTerms() != null && !invoice.getTerms().isEmpty()) {
            document.add(new Paragraph("Terms & Conditions:").setBold().setFontSize(12));
            document.add(new Paragraph(invoice.getTerms()).setFontSize(10));
        } else {
            // Default terms
            document.add(new Paragraph("Terms & Conditions:").setBold().setFontSize(12));
            document.add(new Paragraph("Payment is due within 30 days of invoice date. Late payments may incur additional charges.").setFontSize(10));
        }
    }
}