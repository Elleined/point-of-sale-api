package com.elleined.pointofsaleapi.model.order;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OrderTest {

    @Test
    void getTotal_nullOrderedProducts_returnsZero() {
        // Arrange
        Order order = Order.builder().id(1).orderedProducts(null).build();

        // Act
        BigDecimal total = order.getTotal();

        // Assert
        assertThat(total).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void getTotal_multipleItems_sumsLineAmounts() {
        // Arrange
        OrderedProduct item1 = OrderedProduct.builder()
                .quantity(2)
                .productPriceAtTheTimePurchase(new BigDecimal("15.50"))
                .build();
        OrderedProduct item2 = OrderedProduct.builder()
                .quantity(1)
                .productPriceAtTheTimePurchase(new BigDecimal("9.00"))
                .build();
        Order order = Order.builder()
                .id(2)
                .orderedProducts(List.of(item1, item2))
                .build();

        // Act
        BigDecimal total = order.getTotal();

        // Assert
        assertThat(total).isEqualByComparingTo(new BigDecimal("40.00"));
    }
}
