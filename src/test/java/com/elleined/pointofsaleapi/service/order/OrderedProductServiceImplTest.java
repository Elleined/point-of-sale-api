package com.elleined.pointofsaleapi.service.order;

import com.elleined.pointofsaleapi.exception.resource.ResourceNotFoundException;
import com.elleined.pointofsaleapi.exception.resource.ResourceNotOwnedException;
import com.elleined.pointofsaleapi.mapper.order.OrderedProductMapper;
import com.elleined.pointofsaleapi.model.order.Order;
import com.elleined.pointofsaleapi.model.order.OrderedProduct;
import com.elleined.pointofsaleapi.model.product.Product;
import com.elleined.pointofsaleapi.repository.order.OrderedProductRepository;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderedProductServiceImplTest {

    @Mock
    private OrderedProductRepository orderedProductRepository;

    @Mock
    private OrderedProductMapper orderedProductMapper;

    @InjectMocks
    private OrderedProductServiceImpl orderedProductService;

    @Test
    void getAll_byOrder_delegatesToRepository() {
        // Arrange
        Order order = Order.builder().id(1).build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<OrderedProduct> expected = new PageImpl<>(List.of(OrderedProduct.builder().id(1).build()));
        when(orderedProductRepository.findAll(any(Order.class), any(Pageable.class))).thenReturn(expected);

        // Act
        Page<OrderedProduct> result = orderedProductService.getAll(order, pageable);

        // Assert
        assertThat(result).isEqualTo(expected);
        verify(orderedProductRepository).findAll(eq(order), eq(pageable));
    }

    @Test
    void save_validProduct_usesCurrentProductPriceAndPersists() {
        // Arrange
        Order order = Order.builder().id(1).build();
        BigDecimal price = new BigDecimal("25.00");
        Product product = Product.builder().id(3).price(price).build();
        OrderedProduct mapped = OrderedProduct.builder()
                .id(10)
                .order(order)
                .product(product)
                .quantity(2)
                .productPriceAtTheTimePurchase(price)
                .build();
        when(orderedProductMapper.toEntity(any(BigDecimal.class), any(Product.class), any(Order.class), anyInt()))
                .thenReturn(mapped);

        // Act
        OrderedProduct result = orderedProductService.save(order, product, 2);

        // Assert
        assertThat(result).isSameAs(mapped);
        verify(orderedProductMapper).toEntity(eq(price), eq(product), eq(order), eq(2));
        verify(orderedProductRepository).save(eq(mapped));
    }

    @Test
    void delete_ownedOrderedProduct_removesFromOrderAndDeletes() {
        // Arrange
        OrderedProduct orderedProduct = OrderedProduct.builder().id(10).build();
        List<OrderedProduct> items = new ArrayList<>(List.of(orderedProduct));
        Order order = Order.builder().id(1).orderedProducts(items).build();

        // Act
        orderedProductService.delete(order, orderedProduct);

        // Assert
        assertThat(order.getOrderedProducts()).doesNotContain(orderedProduct);
        verify(orderedProductRepository).delete(eq(orderedProduct));
    }

    @Test
    void delete_unownedOrderedProduct_throwsResourceNotOwnedException() {
        // Arrange
        OrderedProduct foreignProduct = OrderedProduct.builder().id(99).build();
        Order order = Order.builder().id(1).orderedProducts(new ArrayList<>()).build();

        // Act
        Throwable thrown = catchThrowable(() -> orderedProductService.delete(order, foreignProduct));

        // Assert
        assertThat(thrown).isInstanceOf(ResourceNotOwnedException.class);
        verify(orderedProductRepository, never()).delete(any(OrderedProduct.class));
    }

    @Test
    void updateQuantity_validQuantity_updatesAndSaves() {
        // Arrange
        OrderedProduct orderedProduct = OrderedProduct.builder().id(10).quantity(1).build();

        // Act
        orderedProductService.updateQuantity(orderedProduct, 5);

        // Assert
        assertThat(orderedProduct.getQuantity()).isEqualTo(5);
        verify(orderedProductRepository).save(eq(orderedProduct));
    }

    @Test
    void getByProduct_matchingProduct_returnsOptionalPresent() {
        // Arrange
        Product product = Product.builder().id(3).name("Latte").build();
        OrderedProduct orderedProduct = OrderedProduct.builder().id(10).product(product).build();
        Order order = Order.builder().id(1).orderedProducts(List.of(orderedProduct)).build();

        // Act
        Optional<OrderedProduct> result = orderedProductService.getByProduct(order, product);

        // Assert
        assertThat(result).containsSame(orderedProduct);
    }

    @Test
    void getByProduct_absentProduct_returnsEmptyOptional() {
        // Arrange
        Product product = Product.builder().id(3).name("Latte").build();
        Product other = Product.builder().id(4).name("Tea").build();
        OrderedProduct orderedProduct = OrderedProduct.builder().id(10).product(other).build();
        Order order = Order.builder().id(1).orderedProducts(List.of(orderedProduct)).build();

        // Act
        Optional<OrderedProduct> result = orderedProductService.getByProduct(order, product);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void getById_missingOrderedProduct_throwsResourceNotFoundException() {
        // Arrange
        when(orderedProductRepository.findById(123)).thenReturn(Optional.empty());

        // Act
        Throwable thrown = catchThrowable(() -> orderedProductService.getById(123));

        // Assert
        assertThat(thrown)
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("123");
    }
}
