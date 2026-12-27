package com.elleined.pointofsaleapi.controller.receipt;

import com.elleined.pointofsaleapi.model.order.Order;
import com.elleined.pointofsaleapi.model.store.Store;
import com.elleined.pointofsaleapi.service.order.OrderService;
import com.elleined.pointofsaleapi.service.receipt.ReceiptPDFGenerator;
import com.elleined.pointofsaleapi.service.store.StoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/generate/receipt")
@RequiredArgsConstructor
public class ReceiptPDFGeneratorController {

    private final ReceiptPDFGenerator receiptPDFGenerator;

    private final StoreService storeService;
    private final OrderService orderService;

    @GetMapping(produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> generate(@RequestParam("storeId") int storeId,
                                           @RequestParam("orderId") int orderId,
                                           @RequestParam("cash") BigDecimal cash) {

        Store store = storeService.getById(storeId);
        Order order = orderService.getById(orderId);

        byte[] pdfBytes = receiptPDFGenerator.generate(store, order, cash);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.inline().filename("receipt-" + orderId + ".pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdfBytes);
    }
}
