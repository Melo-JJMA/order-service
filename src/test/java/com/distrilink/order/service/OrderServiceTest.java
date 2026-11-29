package com.distrilink.order.service;

import com.distrilink.order.dto.OrderRequest;
import com.distrilink.order.exception.OrderConflictException;
import com.distrilink.order.exception.OrderNotFoundException;
import com.distrilink.order.model.Order;
import com.distrilink.order.model.OrderStatus;
import com.distrilink.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 11, 28, 12, 0);

    @Mock
    private OrderRepository repository;

    @InjectMocks
    private OrderService service;

    @Test
    void createsOrderAndPreservesMoneyPrecision() {
        var total = new BigDecimal("12500.25");
        when(repository.save(any(Order.class))).thenAnswer(call -> {
            Order order = call.getArgument(0);
            assertThat(order.getId()).isNull();
            return new Order(1L, order.getCustomerId(), order.getDistributorId(), order.getCreatedAt(),
                    order.getStatus(), order.getTotal());
        });

        var result = service.create(new OrderRequest(15L, 20L, CREATED_AT, OrderStatus.PENDING, total));

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.customerId()).isEqualTo(15L);
        assertThat(result.distributorId()).isEqualTo(20L);
        assertThat(result.status()).isEqualTo("PENDING");
        assertThat(result.total()).isEqualTo(total);
    }

    @Test
    void newOrdersCannotStartAsConfirmed() {
        var request = new OrderRequest(15L, 20L, CREATED_AT, OrderStatus.CONFIRMED, BigDecimal.ONE);

        assertThatThrownBy(() -> service.create(request)).isInstanceOf(OrderConflictException.class);
        verify(repository, never()).save(any(Order.class));
    }

    @Test
    void passesCustomerDistributorAndStatusFiltersToTheRepository() {
        when(repository.findMatching(15L, 20L, "PENDING")).thenReturn(List.of(order("PENDING")));

        assertThat(service.findAll(15L, 20L, OrderStatus.PENDING)).hasSize(1);
        verify(repository).findMatching(15L, 20L, "PENDING");
    }

    @Test
    void cancelsPendingOrder() {
        Order order = order("PENDING");
        when(repository.findForUpdate(1L)).thenReturn(Optional.of(order));

        assertThat(service.cancel(1L).status()).isEqualTo("CANCELLED");
        assertThat(order.getStatus()).isEqualTo("CANCELLED");
    }

    @Test
    void repeatingCancellationKeepsTheSameResult() {
        when(repository.findForUpdate(1L)).thenReturn(Optional.of(order("CANCELLED")));

        assertThat(service.cancel(1L).status()).isEqualTo("CANCELLED");
    }

    @Test
    void rejectsCancellationAfterConfirmation() {
        Order order = order("CONFIRMED");
        when(repository.findForUpdate(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service.cancel(1L)).isInstanceOf(OrderConflictException.class);
        assertThat(order.getStatus()).isEqualTo("CONFIRMED");
    }

    @Test
    void deleteOfMissingOrderDoesNotCallRepositoryDelete() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteById(99L)).isInstanceOf(OrderNotFoundException.class);
        verify(repository, never()).delete(any(Order.class));
    }

    private Order order(String status) {
        return new Order(1L, 15L, 20L, CREATED_AT, status, new BigDecimal("12500.25"));
    }
}
