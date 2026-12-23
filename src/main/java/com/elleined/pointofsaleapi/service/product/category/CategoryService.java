package com.elleined.pointofsaleapi.service.product.category;

import com.elleined.pointofsaleapi.model.product.Category;
import com.elleined.pointofsaleapi.model.store.Store;
import com.elleined.pointofsaleapi.service.CustomService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CategoryService extends CustomService<Category> {
    Page<Category> getAll(Pageable pageable);

    Category save(String name, String description, Store store);

    void update(Category category,
                String name,
                String description);
}
