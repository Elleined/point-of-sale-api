package com.elleined.pointofsaleapi.service.receipt;

import com.elleined.pointofsaleapi.model.order.Order;
import com.elleined.pointofsaleapi.model.store.Store;
import com.elleined.pointofsaleapi.service.utils.Formatter;
import com.itextpdf.html2pdf.HtmlConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;

@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class ReceiptPDFGenerator {
    private final TemplateEngine templateEngine;

    public byte[] generate(Store store, Order order, BigDecimal cash) {
        Context context = new Context();
        context.setVariable("store", store);
        context.setVariable("order", order);
        context.setVariable("orderedProducts", order.getOrderedProducts());
        context.setVariable("createdAt", Formatter.formatDate(order.getCreatedAt()));

        context.setVariable("totalAmount", order.getTotal());
        context.setVariable("cash", cash);
        context.setVariable("change", cash.subtract(order.getTotal()));

        String html = templateEngine.process("receipt.html", context);

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            HtmlConverter.convertToPdf(html, outputStream);
            log.debug("Generating PDF success.");
            return outputStream.toByteArray();
        } catch (IOException ex) {
            throw new UncheckedIOException("Failed to generate receipt PDF", ex);
        }
    }
}
