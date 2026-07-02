package com.mechanicfinder.service;

import com.mechanicfinder.entity.Payment;
import com.mechanicfinder.repository.PaymentRepository;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceService {

    private final TemplateEngine templateEngine;
    private final PaymentRepository paymentRepository;

    @Value("${app.upload.dir:uploads}")
    private String baseUploadDir;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MMM dd, yyyy");

    /**
     * Generate PDF invoice for a completed payment.
     * Returns the URL path to the generated PDF.
     */
    public String generateInvoice(Payment payment) {
        try {
            // Prepare Thymeleaf context
            Context ctx = new Context(Locale.ENGLISH);
            ctx.setVariable("invoiceNo", payment.getReceiptNumber());
            ctx.setVariable("transactionId", payment.getTransactionId());
            ctx.setVariable("date", payment.getPaidAt() != null ? payment.getPaidAt().format(DATE_FMT) : "—");
            ctx.setVariable("customerName", payment.getUser().getFullName());
            ctx.setVariable("customerEmail", payment.getUser().getEmail());
            ctx.setVariable("customerPhone", payment.getUser().getPhone());
            ctx.setVariable("shopName", payment.getMechanic().getShopName());
            ctx.setVariable("shopAddress",
                    String.format("%s, %s, %s", 
                        payment.getMechanic().getAddress() != null ? payment.getMechanic().getAddress() : "",
                        payment.getMechanic().getCity() != null ? payment.getMechanic().getCity() : "",
                        payment.getMechanic().getState() != null ? payment.getMechanic().getState() : ""));
            ctx.setVariable("shopPhone", payment.getMechanic().getPhone());
            ctx.setVariable("serviceDescription",
                    payment.getBooking().getDescription() != null ? payment.getBooking().getDescription() : "Mechanic Service");
            ctx.setVariable("amount", payment.getAmount());
            ctx.setVariable("paymentMethod", payment.getPaymentMethod().name());
            ctx.setVariable("paymentStatus", payment.getPaymentStatus().name());

            // Render HTML
            String html = templateEngine.process("invoice", ctx);

            // Generate PDF
            String filename = "invoice_" + payment.getReceiptNumber() + ".pdf";
            Path invoiceDir = Paths.get(baseUploadDir, "invoices");
            Files.createDirectories(invoiceDir);
            Path pdfPath = invoiceDir.resolve(filename);

            try (OutputStream os = Files.newOutputStream(pdfPath)) {
                PdfRendererBuilder builder = new PdfRendererBuilder();
                builder.withHtmlContent(html, null);
                builder.toStream(os);
                builder.run();
            }

            String url = "/api/uploads/invoices/" + filename;
            log.info("Invoice PDF generated: {} for payment {}", url, payment.getId());
            return url;

        } catch (Exception e) {
            log.error("Failed to generate invoice for payment {}: {}", payment.getId(), e.getMessage());
            throw new RuntimeException("Failed to generate invoice PDF", e);
        }
    }

    /**
     * Generate invoice HTML (without PDF conversion) for preview.
     */
    public String generateInvoiceHtml(Payment payment) {
        Context ctx = new Context(Locale.ENGLISH);
        ctx.setVariable("invoiceNo", payment.getReceiptNumber());
        ctx.setVariable("transactionId", payment.getTransactionId());
        ctx.setVariable("date", payment.getPaidAt() != null ? payment.getPaidAt().format(DATE_FMT) : "—");
        ctx.setVariable("customerName", payment.getUser().getFullName());
        ctx.setVariable("customerEmail", payment.getUser().getEmail());
        ctx.setVariable("customerPhone", payment.getUser().getPhone());
        ctx.setVariable("shopName", payment.getMechanic().getShopName());
        ctx.setVariable("shopAddress",
                String.format("%s, %s, %s",
                    payment.getMechanic().getAddress() != null ? payment.getMechanic().getAddress() : "",
                    payment.getMechanic().getCity() != null ? payment.getMechanic().getCity() : "",
                    payment.getMechanic().getState() != null ? payment.getMechanic().getState() : ""));
        ctx.setVariable("shopPhone", payment.getMechanic().getPhone());
        ctx.setVariable("serviceDescription",
                payment.getBooking().getDescription() != null ? payment.getBooking().getDescription() : "Mechanic Service");
        ctx.setVariable("amount", payment.getAmount());
        ctx.setVariable("paymentMethod", payment.getPaymentMethod().name());
        ctx.setVariable("paymentStatus", payment.getPaymentStatus().name());

        return templateEngine.process("invoice", ctx);
    }
}
