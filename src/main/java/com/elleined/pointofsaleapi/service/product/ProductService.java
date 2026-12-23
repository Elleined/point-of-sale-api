package com.elleined.pointofsaleapi.service.product;

import com.elleined.pointofsaleapi.model.product.Category;
import com.elleined.pointofsaleapi.model.product.Product;
import com.elleined.pointofsaleapi.service.CustomService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface ProductService extends CustomService<Product> {

    Page<Product> getAll(Category category, Pageable pageable);

    Product save(Category category,
                 String name,
                 String description,
                 String image,
                 BigDecimal price);

    void update(Product product,
                String name,
                String description,
                String image,
                BigDecimal price);
}
