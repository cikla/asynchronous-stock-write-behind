package com.mertc.stock.service;

import com.mertc.stock.model.Product;
import com.mertc.stock.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SaleService {

    private final ProductRepository repository;
    private final StringRedisTemplate redisTemplate;

    @Transactional
    public void buyWithDB(Long productId) {
        Product product = repository.findByIdWithLock(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getStockCount() > 0) {
            product.setStockCount(product.getStockCount() - 1);
            repository.save(product);
            // Dashboard'un güncel kalması için Redis'i de güncelliyoruz
            // (Normalde bu DB transaction içinde yapılmaz ama demo görseli için ekledik)
            redisTemplate.opsForValue().set("stock:" + productId, String.valueOf(product.getStockCount()));
        } else {
            throw new RuntimeException("Stok bitti!");
        }
    }

    public void buyWithRedis(Long productId) {
        // Redis'teki stok değerini 1 azalt ve yeni değeri dön
        Long remainingStock = redisTemplate.opsForValue().decrement("stock:" + productId);

        if (remainingStock != null && remainingStock < 0) {
            // Stok zaten bitmişti, azalttığımızı geri ekleyelim (sıfırda sabitlemek için
            // veya negatif kalmasın diye)
            redisTemplate.opsForValue().increment("stock:" + productId);
            throw new RuntimeException("Stok bitti!");
        }
        // Başarılı satış! (Asıl DB kaydı arka planda veya daha sonra yapılabilir)
    }

    @Transactional
    public void buyWithOptimisticLock(Long productId) {
        // Standart findById (Lock yok, sadece @Version kontrolü var)
        Product product = repository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getStockCount() > 0) {
            product.setStockCount(product.getStockCount() - 1);
            repository.save(product);

            // Dashboard için opsiyonel sync (Demo amaçlı)
            try {
                redisTemplate.opsForValue().set("stock:" + productId, String.valueOf(product.getStockCount()));
            } catch (Exception e) {
                // ignore for demo
            }
        } else {
            throw new RuntimeException("Stok bitti!");
        }
    }

    public Long getStock(Long productId) {
        String stock = redisTemplate.opsForValue().get("stock:" + productId);
        return stock != null ? Long.parseLong(stock) : 0L;
    }
}
