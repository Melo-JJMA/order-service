package com.distrilink.order.service;

import com.distrilink.order.dto.OrderRequest;
import com.distrilink.order.dto.OrderResponse;
import com.distrilink.order.exception.OrderNotFoundException;
import com.distrilink.order.model.Order;
import com.distrilink.order.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<OrderResponse> findAll() {
        return orderRepository.findAll().stream()
                .map(OrderResponse::from)
                .toList();
    }

    public OrderResponse findById(Long id) {
        return OrderResponse.from(requireOrder(id));
    }

    public OrderResponse create(OrderRequest request) {
        Order order = new Order(null, request.customerId(), request.distributorId(),
                request.createdAt(), request.status().name(), request.total());
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional
    public void deleteById(Long id) {
        orderRepository.delete(requireOrder(id));
    }

    private Order requireOrder(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }
}
