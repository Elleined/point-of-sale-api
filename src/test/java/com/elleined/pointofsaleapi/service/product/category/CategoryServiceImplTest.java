package com.elleined.pointofsaleapi.service.product.category;

import com.elleined.pointofsaleapi.exception.resource.ResourceNotFoundException;
import com.elleined.pointofsaleapi.mapper.product.CategoryMapper;
import com.elleined.pointofsaleapi.model.product.Category;
import com.elleined.pointofsaleapi.model.store.Store;
import com.elleined.pointofsaleapi.repository.product.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Test
    void getAll_pageable_returnsPageFromRepository() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Category> expected = new PageImpl<>(List.of(Category.builder().id(1).name("Drinks").build()));
        when(categoryRepository.findAll(any(Pageable.class))).thenReturn(expected);

        // Act
        Page<Category> result = categoryService.getAll(pageable);

        // Assert
        assertThat(result).isEqualTo(expected);
        verify(categoryRepository).findAll(eq(pageable));
    }

    @Test
    void save_validCategory_mapsAndSaves() {
        // Arrange
        Store store = Store.builder().id(1).build();
        Category category = Category.builder().id(5).name("Snacks").description("Light bites").store(store).build();
        when(categoryMapper.toEntity(anyString(), anyString(), any(Store.class))).thenReturn(category);

        // Act
        Category result = categoryService.save("Snacks", "Light bites", store);

        // Assert
        assertThat(result).isSameAs(category);
        verify(categoryMapper).toEntity(eq("Snacks"), eq("Light bites"), eq(store));
        verify(categoryRepository).save(eq(category));
    }

    @Test
    void update_validDetails_updatesFieldsAndSaves() {
        // Arrange
        Category category = Category.builder().id(5).name("Old").description("Old desc").build();

        // Act
        categoryService.update(category, "New", "New desc");

        // Assert
        assertThat(category.getName()).isEqualTo("New");
        assertThat(category.getDescription()).isEqualTo("New desc");
        verify(categoryRepository).save(eq(category));
    }

    @Test
    void getById_missingCategory_throwsResourceNotFoundException() {
        // Arrange
        when(categoryRepository.findById(77)).thenReturn(Optional.empty());

        // Act
        Throwable thrown = catchThrowable(() -> categoryService.getById(77));

        // Assert
        assertThat(thrown)
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("77");
    }
}
