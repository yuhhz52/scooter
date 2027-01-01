package com.yuhecom.shopecom.mapper;

import com.yuhecom.shopecom.dto.OrderDetails;
import com.yuhecom.shopecom.dto.OrderItemDetail;
import com.yuhecom.shopecom.entity.Order;
import com.yuhecom.shopecom.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {ProductMapper.class, ProductVariantMapper.class, UsersMapper.class})
public interface OrderMapper {

    @Mapping(source = "shipmentTrackingNumber", target = "shipmentNumber")
    OrderDetails toDto(Order order);

    List<OrderDetails> toDtoList(List<Order> orders);

    OrderItemDetail toOrderItemDetail(OrderItem orderItem);

    List<OrderItemDetail> toOrderItemDetailList(List<OrderItem> orderItems);
}
