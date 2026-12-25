package com.elleined.pointofsaleapi.controller.product;

import com.elleined.pointofsaleapi.controller.util.PageableUtil;
import com.elleined.pointofsaleapi.dto.product.CategoryDTO;
import com.elleined.pointofsaleapi.mapper.product.CategoryMapper;
import com.elleined.pointofsaleapi.model.product.Category;
import com.elleined.pointofsaleapi.model.store.Store;
import com.elleined.pointofsaleapi.service.product.category.CategoryService;
import com.elleined.pointofsaleapi.service.store.StoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;

    private final StoreService storeService;

    @GetMapping
    public Page<CategoryDTO> getAll(@RequestParam(required = false, defaultValue = "1", value = "pageNumber") int pageNumber,
                                    @RequestParam(required = false, defaultValue = "5", value = "pageSize") int pageSize,
                                    @RequestParam(required = false, defaultValue = "ASC", value = "sortDirection") Sort.Direction direction,
                                    @RequestParam(required = false, defaultValue = "id", value = "sortBy") String sortBy) {

        Pageable pageable = PageableUtil.of(pageNumber, pageSize, direction, sortBy);
        return categoryService.getAll(pageable)
                .map(categoryMapper::toDTO);
    }

    @PostMapping
    public CategoryDTO save(@RequestParam("name") String name,
                            @RequestParam("description") String description,
                            @RequestParam("storeId") int storeId) {

        Store store = storeService.getById(storeId);
        Category category = categoryService.save(name, description, store);
        return categoryMapper.toDTO(category);
    }

    @PutMapping("/{id}")
    public void update(@PathVariable("id") int id,
                       @RequestParam("name") String name,
                       @RequestParam("description") String description) {

        Category category = categoryService.getById(id);
        categoryService.update(category, name, description);
    }

    @GetMapping("/{id}")
    public CategoryDTO getById(@PathVariable("id") int id) {

        Category category = categoryService.getById(id);
        return categoryMapper.toDTO(category);
    }
}
