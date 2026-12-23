package com.elleined.pointofsaleapi.service.order;

import com.elleined.pointofsaleapi.model.order.Order;
import com.elleined.pointofsaleapi.model.user.Customer;
import com.elleined.pointofsaleapi.model.user.Staff;
import com.elleined.pointofsaleapi.service.CustomService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService extends CustomService<Order> {
    Page<Order> getAll(Customer customer, Pageable pageable);
    Page<Order> getAll(Staff staff, Pageable pageable);
    Order save(Staff staff, Customer customer);
    void delete(Order order);
    void updateStatus(Order order, Order.Status status);
}
