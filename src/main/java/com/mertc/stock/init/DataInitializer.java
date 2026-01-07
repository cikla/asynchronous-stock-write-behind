package com.mertc.stock.init;

import com.mertc.stock.model.Product;
import com.mertc.stock.repository.ProductRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final ProductRepository productRepository;
    private final StringRedisTemplate redisTemplate;

    @PostConstruct
    @Transactional
    public void init() {
        // Initialize DB
        Product product = new Product(1L, "iPhone 15", 100, 0L);
        productRepository.save(product);

        // Initialize Redis
        redisTemplate.delete("stock:1");
        redisTemplate.opsForValue().set("stock:1", "100");

        System.out.println("Data Initialized: iPhone 15 with 100 stock in DB and Redis.");
    }
}
