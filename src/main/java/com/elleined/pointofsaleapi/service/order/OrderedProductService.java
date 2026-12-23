package com.elleined.pointofsaleapi.service.order;

import com.elleined.pointofsaleapi.model.order.Order;
import com.elleined.pointofsaleapi.model.order.OrderedProduct;
import com.elleined.pointofsaleapi.model.product.Product;
import com.elleined.pointofsaleapi.service.CustomService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface OrderedProductService extends CustomService<OrderedProduct> {
    Page<OrderedProduct> getAll(Order order, Pageable pageable);
    OrderedProduct save(Order order, Product product, int quantity);
    void delete(Order order, OrderedProduct orderedProduct);

    void updateQuantity(OrderedProduct orderedProduct, int quantity);
    Optional<OrderedProduct> getByProduct(Order order, Product product);
}
