package com.elleined.pointofsaleapi.controller.order;

import com.elleined.pointofsaleapi.dto.order.OrderDTO;
import com.elleined.pointofsaleapi.mapper.order.OrderMapper;
import com.elleined.pointofsaleapi.model.order.Order;
import com.elleined.pointofsaleapi.model.user.Customer;
import com.elleined.pointofsaleapi.model.user.Staff;
import com.elleined.pointofsaleapi.service.order.OrderService;
import com.elleined.pointofsaleapi.service.user.customer.CustomerService;
import com.elleined.pointofsaleapi.service.user.staff.StaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    private final OrderMapper orderMapper;

    private final CustomerService customerService;
    private final StaffService staffService;

    @PostMapping
    public OrderDTO save(@RequestHeader("Authorization") String jwt,
                         @RequestParam("customerId") int customerId) {

        Staff staff = staffService.getByJWT(jwt );
        Customer customer = customerService.getById(customerId);

        Order order = orderService.save(staff, customer);
        return orderMapper.toDTO(order);
    }

    @PatchMapping("/{id}")
    public void updateStatus(@PathVariable("id") int id,
                             @RequestParam("status") Order.Status status) {

        Order order = orderService.getById(id);
        orderService.updateStatus(order, status);
    }

    @GetMapping("/{id}")
    public OrderDTO getById(@PathVariable("id") int id) {

        Order order = orderService.getById(id);
        return orderMapper.toDTO(order);
    }
}
