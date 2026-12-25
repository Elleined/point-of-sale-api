package com.elleined.pointofsaleapi.service.user.customer;

import com.elleined.pointofsaleapi.exception.resource.ResourceNotFoundException;
import com.elleined.pointofsaleapi.mapper.user.CustomerMapper;
import com.elleined.pointofsaleapi.model.store.Store;
import com.elleined.pointofsaleapi.model.user.Customer;
import com.elleined.pointofsaleapi.repository.user.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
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
class CustomerServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerMapper customerMapper;

    @InjectMocks
    private CustomerServiceImpl customerService;

    @Test
    void getAll_dateRange_delegatesToRepository() {
        // Arrange
        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 31, 23, 59);
        Pageable pageable = PageRequest.of(0, 10);
        Page<Customer> expected = new PageImpl<>(List.of(Customer.builder().id(1).name("Alice").build()));
        when(customerRepository.findAll(any(LocalDateTime.class), any(LocalDateTime.class), any(Pageable.class)))
                .thenReturn(expected);

        // Act
        Page<Customer> result = customerService.getAll(start, end, pageable);

        // Assert
        assertThat(result).isEqualTo(expected);
        verify(customerRepository).findAll(eq(start), eq(end), eq(pageable));
    }

    @Test
    void save_validCustomer_mapsAndSaves() {
        // Arrange
        Store store = Store.builder().id(1).build();
        Customer customer = Customer.builder().id(8).name("Bob").store(store).build();
        when(customerMapper.toEntity(anyString(), any(Store.class))).thenReturn(customer);

        // Act
        Customer result = customerService.save("Bob", store);

        // Assert
        assertThat(result).isSameAs(customer);
        verify(customerMapper).toEntity(eq("Bob"), eq(store));
        verify(customerRepository).save(eq(customer));
    }

    @Test
    void update_validName_updatesAndReturnsCustomer() {
        // Arrange
        Customer customer = Customer.builder().id(8).name("Old Name").build();

        // Act
        Customer result = customerService.update(customer, "New Name");

        // Assert
        assertThat(result.getName()).isEqualTo("New Name");
        verify(customerRepository).save(eq(customer));
    }

    @Test
    void getById_missingCustomer_throwsResourceNotFoundException() {
        // Arrange
        when(customerRepository.findById(42)).thenReturn(Optional.empty());

        // Act
        Throwable thrown = catchThrowable(() -> customerService.getById(42));

        // Assert
        assertThat(thrown)
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("42");
    }
}
