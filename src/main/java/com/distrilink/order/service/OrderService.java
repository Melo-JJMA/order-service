package com.distrilink.order.service;

import com.distrilink.order.dto.OrderRequest;
import com.distrilink.order.dto.OrderResponse;
import com.distrilink.order.exception.OrderConflictException;
import com.distrilink.order.exception.OrderNotFoundException;
import com.distrilink.order.model.Order;
import com.distrilink.order.model.OrderStatus;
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

    public List<OrderResponse> findAll(Long customerId, Long distributorId, OrderStatus status) {
        String statusName = status == null ? null : status.name();
        return orderRepository.findMatching(customerId, distributorId, statusName).stream()
                .map(OrderResponse::from)
                .toList();
    }

    public OrderResponse findById(Long id) {
        return OrderResponse.from(requireOrder(id));
    }

    public OrderResponse create(OrderRequest request) {
        if (request.status() != OrderStatus.PENDING) {
            throw new OrderConflictException("Un pedido nuevo debe estar pendiente");
        }
        Order order = new Order(null, request.customerId(), request.distributorId(),
                request.createdAt(), OrderStatus.PENDING.name(), request.total());
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse cancel(Long id) {
        Order order = orderRepository.findForUpdate(id).orElseThrow(() -> new OrderNotFoundException(id));
        if (OrderStatus.CANCELLED.name().equals(order.getStatus())) {
            return OrderResponse.from(order);
        }
        if (!OrderStatus.PENDING.name().equals(order.getStatus())) {
            throw new OrderConflictException("Solo se pueden cancelar pedidos pendientes");
        }
        order.cancel();
        return OrderResponse.from(order);
    }

    @Transactional
    public void deleteById(Long id) {
        orderRepository.delete(requireOrder(id));
    }

    private Order requireOrder(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }
}
