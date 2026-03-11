package com.hospital.hms.module.lab.service;

import com.hospital.hms.module.lab.entity.LabOrder;
import com.hospital.hms.module.lab.entity.LabOrderItem;
import com.hospital.hms.module.lab.entity.LabResult;
import com.hospital.hms.module.lab.entity.LabResultParameter;
import com.hospital.hms.module.lab.repository.LabOrderRepository;
import com.hospital.hms.module.lab.repository.LabResultParameterRepository;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.io.font.constants.StandardFonts;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class LabPdfService {

    private final LabOrderRepository labOrderRepository;
    private final LabResultParameterRepository labResultParameterRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    @Transactional(readOnly = true)
        public byte[] generateLabResultPdf(Long orderId) {
            LabOrder order = labOrderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Lab order not found"));

            try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                PdfWriter writer = new PdfWriter(baos);
                PdfDocument pdf = new PdfDocument(writer);
                Document document = new Document(pdf);

                // Header
                addHeader(document, order);

                // Patient Info
                addPatientInfo(document, order);

                // Test Results
                addTestResults(document, order);

                // Footer
                addFooter(document, order);

                document.close();
                return baos.toByteArray();
            } catch (Exception e) {
                log.error("Error generating PDF for order: {}", orderId, e);
                throw new RuntimeException("Failed to generate PDF", e);
            }
        }

    private void addHeader(Document document, LabOrder order) {
        try {
            PdfFont boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            Paragraph title = new Paragraph("LABORATORY REPORT")
                    .setFont(boldFont)
                    .setFontSize(20)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(10);
            document.add(title);
        } catch (Exception e) {
            log.error("Error creating header", e);
        }

        Paragraph orderInfo = new Paragraph("Order Number: " + order.getOrderNumber())
                .setFontSize(12)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        document.add(orderInfo);
    }

    private void addPatientInfo(Document document, LabOrder order) {
        try {
            PdfFont boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            Table table = new Table(UnitValue.createPercentArray(new float[]{1, 1}))
                    .useAllAvailableWidth()
                    .setMarginBottom(20);

            DeviceRgb headerColor = new DeviceRgb(240, 240, 240);

            Cell headerCell = new Cell(1, 2).add(new Paragraph("Patient Information").setFont(boldFont).setFontSize(11));
            if (headerColor != null) {
                headerCell.setBackgroundColor(headerColor);
            }
            headerCell.setPadding(5);
            table.addCell(headerCell);
            table.addCell(createCell("Patient Name:", false, null));
            table.addCell(createCell(order.getPatient().getFirstName() + " " + order.getPatient().getLastName(), false, null));
            table.addCell(createCell("UHID:", false, null));
            table.addCell(createCell(order.getPatient().getUhid(), false, null));
            table.addCell(createCell("Age/Gender:", false, null));
            String age = order.getPatient().getDateOfBirth() != null ? 
                    String.valueOf(java.time.Period.between(order.getPatient().getDateOfBirth(), java.time.LocalDate.now()).getYears()) : "N/A";
            table.addCell(createCell(age + " / " + order.getPatient().getGender(), false, null));
            table.addCell(createCell("Order Date:", false, null));
            table.addCell(createCell(order.getOrderDate().format(DATE_FORMATTER), false, null));
            table.addCell(createCell("Ordered By:", false, null));
            table.addCell(createCell(order.getOrderedBy().getFirstName() + " " + order.getOrderedBy().getLastName(), false, null));

            document.add(table);
        } catch (Exception e) {
            log.error("Error adding patient info", e);
        }
    }

    private void addTestResults(Document document, LabOrder order) {
        for (LabOrderItem item : order.getItems()) {
            if (item.getLabResult() != null) {
                addSingleTestResult(document, item);
            }
        }
    }

    private void addSingleTestResult(Document document, LabOrderItem item) {
        try {
            PdfFont boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            PdfFont italicFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_OBLIQUE);
            
            LabResult result = item.getLabResult();
            
            // Test Header
            Paragraph testHeader = new Paragraph(item.getTestTemplate().getTestName())
                    .setFont(boldFont)
                    .setFontSize(14)
                    .setMarginTop(10)
                    .setMarginBottom(5);
            document.add(testHeader);

            // Parameters Table
            Table table = new Table(UnitValue.createPercentArray(new float[]{3, 2, 2, 2, 1}))
                    .useAllAvailableWidth()
                    .setMarginBottom(15);

            DeviceRgb headerColor = new DeviceRgb(240, 240, 240);
            
            table.addCell(createCell("Parameter", true, headerColor));
            table.addCell(createCell("Value", true, headerColor));
            table.addCell(createCell("Unit", true, headerColor));
            table.addCell(createCell("Normal Range", true, headerColor));
            table.addCell(createCell("Flag", true, headerColor));

            List<LabResultParameter> parameters = labResultParameterRepository.findByLabResultId(result.getId());
            
            for (LabResultParameter param : parameters) {
                table.addCell(createCell(param.getParameterName(), false, null));
                
                // Value cell with critical highlighting
                Cell valueCell = createCell(param.getValue() != null ? param.getValue() : "-", false, null);
                if (Boolean.TRUE.equals(param.getIsCritical())) {
                    valueCell.setBackgroundColor(new DeviceRgb(255, 200, 200));
                    valueCell.setFont(boldFont);
                }
                table.addCell(valueCell);
                
                table.addCell(createCell(param.getUnit() != null ? param.getUnit() : "-", false, null));
                table.addCell(createCell(param.getNormalRange() != null ? param.getNormalRange() : "-", false, null));
                
                String flag = "";
                if (Boolean.TRUE.equals(param.getIsCritical())) {
                    flag = "CRITICAL";
                } else if (Boolean.TRUE.equals(param.getIsAbnormal())) {
                    flag = "ABNORMAL";
                }
                Cell flagCell = createCell(flag, false, null);
                if (Boolean.TRUE.equals(param.getIsCritical())) {
                    flagCell.setFontColor(ColorConstants.RED).setFont(boldFont);
                } else if (Boolean.TRUE.equals(param.getIsAbnormal())) {
                    flagCell.setFontColor(new DeviceRgb(255, 140, 0));
                }
                table.addCell(flagCell);
            }

            document.add(table);

            // Interpretation
            if (result.getInterpretation() != null && !result.getInterpretation().isEmpty()) {
                Paragraph interpretation = new Paragraph("Interpretation: " + result.getInterpretation())
                        .setFont(italicFont)
                        .setFontSize(10)
                        .setMarginBottom(5);
                document.add(interpretation);
            }

            // Notes
            if (result.getNotes() != null && !result.getNotes().isEmpty()) {
                Paragraph notes = new Paragraph("Notes: " + result.getNotes())
                        .setFontSize(10)
                        .setMarginBottom(10);
                document.add(notes);
            }
        } catch (Exception e) {
            log.error("Error adding test result", e);
        }
    }

    private void addFooter(Document document, LabOrder order) {
        try {
            PdfFont boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            
            document.add(new Paragraph("\n"));
            
            Table signatureTable = new Table(UnitValue.createPercentArray(new float[]{1, 1}))
                    .useAllAvailableWidth()
                    .setMarginTop(30);

            signatureTable.addCell(createCell("Performed By:", false, null).setBorder(Border.NO_BORDER));
            signatureTable.addCell(createCell("Verified By:", false, null).setBorder(Border.NO_BORDER));

            // Get first result for signature info
            LabResult firstResult = order.getItems().stream()
                    .filter(item -> item.getLabResult() != null)
                    .map(LabOrderItem::getLabResult)
                    .findFirst()
                    .orElse(null);

            if (firstResult != null) {
                String performedBy = firstResult.getPerformedBy() != null ?
                        firstResult.getPerformedBy().getFirstName() + " " + firstResult.getPerformedBy().getLastName() : "-";
                String verifiedBy = firstResult.getVerifiedBy() != null ?
                        firstResult.getVerifiedBy().getFirstName() + " " + firstResult.getVerifiedBy().getLastName() : "-";
                
                signatureTable.addCell(createCell(performedBy, false, null).setBorder(Border.NO_BORDER));
                signatureTable.addCell(createCell(verifiedBy, false, null).setBorder(Border.NO_BORDER));

                if (firstResult.getVerifiedAt() != null) {
                    signatureTable.addCell(createCell("", false, null).setBorder(Border.NO_BORDER));
                    signatureTable.addCell(createCell("Date: " + firstResult.getVerifiedAt().format(DATETIME_FORMATTER), false, null)
                            .setBorder(Border.NO_BORDER)
                            .setFontSize(9));
                }
            }

            document.add(signatureTable);

            // Critical values warning
            boolean hasCritical = order.getItems().stream()
                    .filter(item -> item.getLabResult() != null)
                    .flatMap(item -> labResultParameterRepository.findByLabResultId(item.getLabResult().getId()).stream())
                    .anyMatch(param -> Boolean.TRUE.equals(param.getIsCritical()));

            if (hasCritical) {
                Paragraph warning = new Paragraph("⚠ CRITICAL VALUES DETECTED - Immediate attention required")
                        .setFont(boldFont)
                        .setFontSize(10)
                        .setFontColor(ColorConstants.RED)
                        .setTextAlignment(TextAlignment.CENTER)
                        .setMarginTop(20);
                document.add(warning);
            }

            // Report generation info
            Paragraph generated = new Paragraph("Report generated on: " + java.time.LocalDateTime.now().format(DATETIME_FORMATTER))
                    .setFontSize(8)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginTop(10);
            document.add(generated);
        } catch (Exception e) {
            log.error("Error adding footer", e);
        }
    }

    private Cell createCell(String content, boolean isHeader, DeviceRgb backgroundColor) {
        try {
            PdfFont boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            Cell cell = new Cell().add(new Paragraph(content).setFontSize(isHeader ? 11 : 10));
            if (isHeader) {
                cell.setFont(boldFont);
            }
            if (backgroundColor != null) {
                cell.setBackgroundColor(backgroundColor);
            }
            cell.setPadding(5);
            return cell;
        } catch (Exception e) {
            log.error("Error creating cell", e);
            Cell cell = new Cell().add(new Paragraph(content).setFontSize(isHeader ? 11 : 10));
            if (backgroundColor != null) {
                cell.setBackgroundColor(backgroundColor);
            }
            cell.setPadding(5);
            return cell;
        }
    }
}
