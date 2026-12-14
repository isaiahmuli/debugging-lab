package com.training.debuglab.product;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.training.debuglab.common.NotFoundException;
import com.training.debuglab.config.CacheConfig;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listProducts() {
        return productRepository.findAll(Sort.by("id")).stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Cacheable(CacheConfig.PRODUCTS_CACHE)
    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long id) {
        log.debug("Loading product {} from the database", id);
        Product product = findProduct(id);
        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse updatePrice(Long id, BigDecimal newPrice) {
        Product product = findProduct(id);
        log.info("Changing price of {} from {} to {}", product.getSku(), product.getPrice(), newPrice);
        product.setPrice(newPrice);
        return ProductResponse.from(product);
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product " + id + " not found"));
    }
}
