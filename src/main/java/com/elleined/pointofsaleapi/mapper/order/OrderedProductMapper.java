package com.elleined.pointofsaleapi.mapper.order;

import com.elleined.pointofsaleapi.dto.order.OrderedProductDTO;
import com.elleined.pointofsaleapi.mapper.CustomMapper;
import com.elleined.pointofsaleapi.mapper.product.ProductMapper;
import com.elleined.pointofsaleapi.model.order.Order;
import com.elleined.pointofsaleapi.model.order.OrderedProduct;
import com.elleined.pointofsaleapi.model.product.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.math.BigDecimal;

@Mapper(
        componentModel = "spring",
        uses = {
                ProductMapper.class,
                OrderMapper.class
        }
)
public interface OrderedProductMapper extends CustomMapper<OrderedProduct, OrderedProductDTO> {

    @Override
    @Mappings({
            @Mapping(target = "id", source = "id"),
            @Mapping(target = "createdAt", source = "createdAt"),

            @Mapping(target = "quantity", source = "quantity"),
            @Mapping(target = "productPriceAtTheTimePurchase", source = "productPriceAtTheTimePurchase"),
            @Mapping(target = "productDTO", source = "product"),
            @Mapping(target = "orderDTO", source = "order")
    })
    OrderedProductDTO toDTO(OrderedProduct orderedProduct);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())"),

            @Mapping(target = "quantity", source = "quantity"),
            @Mapping(target = "productPriceAtTheTimePurchase", source = "productPriceAtTheTimePurchase"),
            @Mapping(target = "product", source = "product"),
            @Mapping(target = "order", source = "order")
    })
    OrderedProduct toEntity(BigDecimal productPriceAtTheTimePurchase,
                            Product product,
                            Order order,
                            int quantity);
}
