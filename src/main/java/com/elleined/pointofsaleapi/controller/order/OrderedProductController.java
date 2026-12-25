package com.elleined.pointofsaleapi.controller.order;

import com.elleined.pointofsaleapi.controller.util.PageableUtil;
import com.elleined.pointofsaleapi.dto.order.OrderedProductDTO;
import com.elleined.pointofsaleapi.mapper.order.OrderedProductMapper;
import com.elleined.pointofsaleapi.model.order.Order;
import com.elleined.pointofsaleapi.model.order.OrderedProduct;
import com.elleined.pointofsaleapi.model.product.Product;
import com.elleined.pointofsaleapi.service.order.OrderService;
import com.elleined.pointofsaleapi.service.order.OrderedProductService;
import com.elleined.pointofsaleapi.service.product.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/orders/{orderId}/products")
@RequiredArgsConstructor
public class OrderedProductController {
    private final OrderedProductService orderedProductService;
    private final OrderedProductMapper orderedProductMapper;

    private final OrderService orderService;
    private final ProductService productService;

    @GetMapping
    public Page<OrderedProductDTO> getAll(@PathVariable("orderId") int orderId,
                                          @RequestParam(required = false, defaultValue = "1", value = "pageNumber") int pageNumber,
                                          @RequestParam(required = false, defaultValue = "5", value = "pageSize") int pageSize,
                                          @RequestParam(required = false, defaultValue = "ASC", value = "sortDirection") Sort.Direction direction,
                                          @RequestParam(required = false, defaultValue = "id", value = "sortBy") String sortBy) {

        Order order = orderService.getById(orderId);

        Pageable pageable = PageableUtil.of(pageNumber, pageSize, direction, sortBy);
        return orderedProductService.getAll(order, pageable)
                .map(orderedProductMapper::toDTO);
    }

    @PostMapping
    public OrderedProductDTO save(@PathVariable("orderId") int orderId,
                                  @RequestParam("productId") int productId,
                                  @RequestParam("quantity") int quantity) {

        Order order = orderService.getById(orderId);
        Product product = productService.getById(productId);

        Optional<OrderedProduct> existing = orderedProductService.getByProduct(order, product);
        if (existing.isPresent()) {
            OrderedProduct orderedProduct = existing.get();
            int nextQuantity = quantity == 0
                    ? orderedProduct.getQuantity() + 1
                    : quantity;

            orderedProductService.updateQuantity(orderedProduct, nextQuantity);
            return orderedProductMapper.toDTO(orderedProduct);
        }

        int initialQuantity = quantity == 0 ? 1 : quantity;
        OrderedProduct orderedProduct = orderedProductService.save(order, product, initialQuantity);
        return orderedProductMapper.toDTO(orderedProduct);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("orderId") int orderId,
                       @PathVariable("id") int id) {

        Order order = orderService.getById(orderId);
        OrderedProduct orderedProduct = orderedProductService.getById(id);

        orderedProductService.delete(order, orderedProduct);
    }

    @GetMapping("/{id}")
    public OrderedProductDTO getById(@PathVariable("id") int id) {
        OrderedProduct orderedProduct = orderedProductService.getById(id);
        return orderedProductMapper.toDTO(orderedProduct);
    }
}
