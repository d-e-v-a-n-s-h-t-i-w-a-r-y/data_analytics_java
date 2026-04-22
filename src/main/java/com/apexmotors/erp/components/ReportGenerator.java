package com.apexmotors.erp.components;

import com.opencsv.CSVWriter;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.layout.element.Image;

import java.io.File;
import java.io.FileWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.logging.Logger;

public class ReportGenerator {
    private static final Logger logger = Logger.getLogger("erp_analytics.reports");

    public static void generate(Map<String, Object> kpis, String outputDir, int timeoutSeconds) {
        new File(outputDir).mkdirs();
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String csvPath = outputDir + "/kpi_report_" + ts + ".csv";
        String pdfPath = outputDir + "/kpi_report_" + ts + ".pdf";

        // Generate CSV
        try (CSVWriter writer = new CSVWriter(new FileWriter(csvPath))) {
            writer.writeNext(new String[]{"KPI", "Value"});
            for (Map.Entry<String, Object> entry : kpis.entrySet()) {
                if (!(entry.getValue() instanceof Map) && !(entry.getValue() instanceof java.util.List)) {
                    writer.writeNext(new String[]{entry.getKey().replace("_", " "), String.valueOf(entry.getValue())});
                }
            }
            logger.info("CSV report written to " + csvPath);
        } catch (Exception e) {
            logger.warning("Failed to generate CSV: " + e.getMessage());
        }

        // Generate PDF
        try {
            PdfWriter writer = new PdfWriter(pdfPath);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);
            
            document.add(new Paragraph("ERP Analytics KPI Report").setBold().setFontSize(16));
            document.add(new Paragraph("Generated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
            
            Table table = new Table(2);
            for (Map.Entry<String, Object> entry : kpis.entrySet()) {
                if (!(entry.getValue() instanceof Map) && !(entry.getValue() instanceof java.util.List)) {
                    table.addCell(entry.getKey().replace("_", " "));
                    table.addCell(String.valueOf(entry.getValue()));
                }
            }
            document.add(table);
            
            // 2. Generate and Embed Charts
            Dashboard.render(kpis, outputDir);
            
            String[] chartFiles = {"sales_by_region.png", "customers_by_segment.png", "revenue_trend.png"};
            for (String chartFile : chartFiles) {
                File imgFile = new File(outputDir + "/" + chartFile);
                if (imgFile.exists()) {
                    Image img = new Image(ImageDataFactory.create(imgFile.getAbsolutePath()));
                    img.setAutoScale(true);
                    document.add(new Paragraph("\n"));
                    document.add(img);
                }
            }

            document.close();
            logger.info("PDF report written to " + pdfPath);
        } catch (Exception e) {
            logger.warning("Failed to generate PDF: " + e.getMessage());
        }
    }
}
