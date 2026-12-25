package com.elleined.pointofsaleapi.service.product;

import com.elleined.pointofsaleapi.exception.resource.ResourceNotFoundException;
import com.elleined.pointofsaleapi.mapper.product.ProductMapper;
import com.elleined.pointofsaleapi.model.product.Category;
import com.elleined.pointofsaleapi.model.product.Product;
import com.elleined.pointofsaleapi.repository.product.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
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
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    void getAll_byCategory_delegatesToRepository() {
        // Arrange
        Category category = Category.builder().id(1).build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> expected = new PageImpl<>(List.of(Product.builder().id(1).name("Coffee").build()));
        when(productRepository.findAll(any(Category.class), any(Pageable.class))).thenReturn(expected);

        // Act
        Page<Product> result = productService.getAll(category, pageable);

        // Assert
        assertThat(result).isEqualTo(expected);
        verify(productRepository).findAll(eq(category), eq(pageable));
    }

    @Test
    void save_validProduct_mapsAndPersists() {
        // Arrange
        Category category = Category.builder().id(1).build();
        BigDecimal price = new BigDecimal("49.50");
        Product product = Product.builder()
                .id(12)
                .name("Espresso")
                .description("Double shot")
                .image("espresso.png")
                .price(price)
                .category(category)
                .build();
        when(productMapper.toEntity(anyString(), anyString(), anyString(), any(BigDecimal.class), any(Category.class)))
                .thenReturn(product);

        // Act
        Product result = productService.save(category, "Espresso", "Double shot", "espresso.png", price);

        // Assert
        assertThat(result).isSameAs(product);
        verify(productMapper).toEntity(eq("Espresso"), eq("Double shot"), eq("espresso.png"), eq(price), eq(category));
        verify(productRepository).save(eq(product));
    }

    @Test
    void update_validDetails_updatesAllFieldsAndSaves() {
        // Arrange
        Product product = Product.builder()
                .id(12)
                .name("Old")
                .description("Old desc")
                .image("old.png")
                .price(BigDecimal.ONE)
                .build();
        BigDecimal updatedPrice = new BigDecimal("99.99");

        // Act
        productService.update(product, "New", "New desc", "new.png", updatedPrice);

        // Assert
        assertThat(product.getName()).isEqualTo("New");
        assertThat(product.getDescription()).isEqualTo("New desc");
        assertThat(product.getImage()).isEqualTo("new.png");
        assertThat(product.getPrice()).isEqualByComparingTo(updatedPrice);
        verify(productRepository).save(eq(product));
    }

    @Test
    void getById_missingProduct_throwsResourceNotFoundException() {
        // Arrange
        when(productRepository.findById(55)).thenReturn(Optional.empty());

        // Act
        Throwable thrown = catchThrowable(() -> productService.getById(55));

        // Assert
        assertThat(thrown)
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("55");
    }
}
