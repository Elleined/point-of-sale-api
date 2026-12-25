package com.elleined.pointofsaleapi.controller.user;

import com.elleined.pointofsaleapi.controller.util.PageableUtil;
import com.elleined.pointofsaleapi.dto.order.OrderDTO;
import com.elleined.pointofsaleapi.dto.user.CustomerDTO;
import com.elleined.pointofsaleapi.mapper.order.OrderMapper;
import com.elleined.pointofsaleapi.mapper.user.CustomerMapper;
import com.elleined.pointofsaleapi.model.store.Store;
import com.elleined.pointofsaleapi.model.user.Customer;
import com.elleined.pointofsaleapi.service.order.OrderService;
import com.elleined.pointofsaleapi.service.store.StoreService;
import com.elleined.pointofsaleapi.service.user.customer.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService customerService;
    private final CustomerMapper customerMapper;

    private final OrderService orderService;
    private final OrderMapper orderMapper;

    private final StoreService storeService;

    @GetMapping("/{id}/orders")
    public Page<OrderDTO> getAll(@PathVariable("id") int customerId,
                                 @RequestParam(required = false, defaultValue = "1", value = "pageNumber") int pageNumber,
                                 @RequestParam(required = false, defaultValue = "5", value = "pageSize") int pageSize,
                                 @RequestParam(required = false, defaultValue = "ASC", value = "sortDirection") Sort.Direction direction,
                                 @RequestParam(required = false, defaultValue = "id", value = "sortBy") String sortBy) {

        Customer customer = customerService.getById(customerId);

        Pageable pageable = PageableUtil.of(pageNumber, pageSize, direction, sortBy);
        return orderService.getAll(customer, pageable)
                .map(orderMapper::toDTO);
    }

    @GetMapping("/ranged")
    public Page<CustomerDTO> getAll(@RequestParam("start") LocalDateTime start,
                                    @RequestParam("end") LocalDateTime end,
                                    @RequestParam(required = false, defaultValue = "1", value = "pageNumber") int pageNumber,
                                    @RequestParam(required = false, defaultValue = "5", value = "pageSize") int pageSize,
                                    @RequestParam(required = false, defaultValue = "ASC", value = "sortDirection") Sort.Direction direction,
                                    @RequestParam(required = false, defaultValue = "id", value = "sortBy") String sortBy) {

        Pageable pageable = PageableUtil.of(pageNumber, pageSize, direction, sortBy);
        return customerService.getAll(start, end, pageable)
                .map(customerMapper::toDTO);
    }

    @PostMapping
    public CustomerDTO save(@RequestParam("name") String name,
                            @RequestParam("storeId") int storeId) {

        Store store = storeService.getById(storeId);
        Customer customer = customerService.save(name, store);

        return customerMapper.toDTO(customer);
    }

    @PutMapping("/{id}")
    public CustomerDTO update(@PathVariable("id") int customerId,
                              @RequestParam("name") String name) {

        Customer customer = customerService.getById(customerId);

        customerService.update(customer, name);
        return customerMapper.toDTO(customer);
    }

    @GetMapping
    public Page<CustomerDTO> getAll(@RequestParam(required = false, defaultValue = "1", value = "pageNumber") int pageNumber,
                                    @RequestParam(required = false, defaultValue = "5", value = "pageSize") int pageSize,
                                    @RequestParam(required = false, defaultValue = "ASC", value = "sortDirection") Sort.Direction direction,
                                    @RequestParam(required = false, defaultValue = "id", value = "sortBy") String sortBy) {

        Pageable pageable = PageableUtil.of(pageNumber, pageSize, direction, sortBy);
        return customerService.getAll(pageable)
                .map(customerMapper::toDTO);
    }

    @GetMapping("/{id}")
    public CustomerDTO getById(@PathVariable("id") int id) {

        Customer customer = customerService.getById(id);
        return customerMapper.toDTO(customer);
    }
}
