package com.municipal.redressal.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.municipal.redressal.entity.Complaint;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class ReceiptPdfService {

    public byte[] generateReceipt(Complaint c) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

            Paragraph title = new Paragraph("MUNICIPAL CIVIC GRIEVANCE ACKNOWLEDGEMENT RECEIPT", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(12);
            doc.add(title);

            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10);

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            addRow(table, "Ticket Number", c.getTicketNo());
            addRow(table, "Citizen Name", c.getCitizen().getFullName());
            addRow(table, "Citizen Email", c.getCitizen().getEmail());
            addRow(table, "Ward / Zone", c.getWard().getWardCode() + " - " + c.getWard().getZoneName());
            addRow(table, "Category", c.getCategory().getCategoryName());
            addRow(table, "Priority", c.getPriority().name());
            addRow(table, "Landmark", c.getLandmark());
            addRow(table, "Description", c.getDescription());
            addRow(table, "Current Status", c.getStatus().name());
            addRow(table, "Submitted At", c.getCreatedAt() != null ? c.getCreatedAt().format(fmt) : "-");
            addRow(table, "SLA Target Deadline", c.getSlaDeadline() != null ? c.getSlaDeadline().format(fmt) : "-");

            doc.add(table);

            Paragraph footer = new Paragraph("\nGenerated on: " + LocalDateTime.now().format(fmt) +
                    "\nKeep this ticket number for future tracking.", subFont);
            doc.add(footer);

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF receipt", e);
        }
    }

    private void addRow(PdfPTable table, String label, String value) {
        table.addCell(new Phrase(label, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11)));
        table.addCell(new Phrase(value != null ? value : "-", FontFactory.getFont(FontFactory.HELVETICA, 11)));
    }
}
