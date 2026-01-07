package com.mertc.stock.controller;

import com.mertc.stock.service.SaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sale")
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;

    @PostMapping("/db/{id}")
    public ResponseEntity<String> buyWithDB(@PathVariable Long id) {
        saleService.buyWithDB(id);
        return ResponseEntity.ok("Satış başarılı (DB)");
    }

    @PostMapping("/redis/{id}")
    public ResponseEntity<String> buyWithRedis(@PathVariable Long id) {
        saleService.buyWithRedis(id);
        return ResponseEntity.ok("Satış başarılı (Redis)");
    }

    @PostMapping("/optimistic/{id}")
    public ResponseEntity<String> buyWithOptimistic(@PathVariable Long id) {
        try {
            saleService.buyWithOptimisticLock(id);
            return ResponseEntity.ok("Satış başarılı (Optimistic)");
        } catch (org.springframework.orm.ObjectOptimisticLockingFailureException e) {
            // İstemciye 409 Conflict veya özel mesaj dönülebilir
            return ResponseEntity.status(409).body("Çakışma: Başka biri sizden önce davrandı!");
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    @GetMapping("/stock/{id}")
    public Long getStock(@PathVariable Long id) {
        return saleService.getStock(id);
    }
}
