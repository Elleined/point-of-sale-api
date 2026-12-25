package com.elleined.pointofsaleapi.service.order;

import com.elleined.pointofsaleapi.exception.resource.ResourceNotFoundException;
import com.elleined.pointofsaleapi.mapper.order.OrderMapper;
import com.elleined.pointofsaleapi.model.order.Order;
import com.elleined.pointofsaleapi.model.user.Customer;
import com.elleined.pointofsaleapi.model.user.Staff;
import com.elleined.pointofsaleapi.repository.order.OrderRepository;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void getAll_byCustomer_delegatesToRepository() {
        // Arrange
        Customer customer = Customer.builder().id(1).build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> expected = new PageImpl<>(List.of(Order.builder().id(1).build()));
        when(orderRepository.findAll(any(Customer.class), any(Pageable.class))).thenReturn(expected);

        // Act
        Page<Order> result = orderService.getAll(customer, pageable);

        // Assert
        assertThat(result).isEqualTo(expected);
        verify(orderRepository).findAll(eq(customer), eq(pageable));
    }

    @Test
    void getAll_byStaff_delegatesToRepository() {
        // Arrange
        Staff staff = Staff.builder().id(2).build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> expected = new PageImpl<>(List.of(Order.builder().id(2).build()));
        when(orderRepository.findAll(any(Staff.class), any(Pageable.class))).thenReturn(expected);

        // Act
        Page<Order> result = orderService.getAll(staff, pageable);

        // Assert
        assertThat(result).isEqualTo(expected);
        verify(orderRepository).findAll(eq(staff), eq(pageable));
    }

    @Test
    void save_validStaffAndCustomer_createsPendingOrder() {
        // Arrange
        Staff staff = Staff.builder().id(1).build();
        Customer customer = Customer.builder().id(2).build();
        Order order = Order.builder().id(9).status(Order.Status.PENDING).staff(staff).customer(customer).build();
        when(orderMapper.toEntity(any(Order.Status.class), any(Customer.class), any(Staff.class)))
                .thenReturn(order);

        // Act
        Order result = orderService.save(staff, customer);

        // Assert
        assertThat(result).isSameAs(order);
        verify(orderMapper).toEntity(eq(Order.Status.PENDING), eq(customer), eq(staff));
        verify(orderRepository).save(eq(order));
    }

    @Test
    void delete_existingOrder_deletesFromRepository() {
        // Arrange
        Order order = Order.builder().id(9).build();

        // Act
        orderService.delete(order);

        // Assert
        verify(orderRepository).delete(eq(order));
    }

    @Test
    void updateStatus_validStatus_updatesAndSaves() {
        // Arrange
        Order order = Order.builder().id(9).status(Order.Status.PENDING).build();

        // Act
        orderService.updateStatus(order, Order.Status.COMPLETED);

        // Assert
        assertThat(order.getStatus()).isEqualTo(Order.Status.COMPLETED);
        verify(orderRepository).save(eq(order));
    }

    @Test
    void getById_missingOrder_throwsResourceNotFoundException() {
        // Arrange
        when(orderRepository.findById(88)).thenReturn(Optional.empty());

        // Act
        Throwable thrown = catchThrowable(() -> orderService.getById(88));

        // Assert
        assertThat(thrown)
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("88");
    }
}
