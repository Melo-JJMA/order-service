package com.distrilink.order.controller;

import com.distrilink.order.dto.ApiResponse;
import com.distrilink.order.dto.OrderRequest;
import com.distrilink.order.dto.OrderResponse;
import com.distrilink.order.model.OrderStatus;
import com.distrilink.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Pedidos", description = "Consulta y gestión de pedidos de DistriLink")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    @Operation(summary = "Listar pedidos", description = "Filtra por cliente, distribuidor o estado")
    public ApiResponse<List<OrderResponse>> getAllOrders(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long distributorId,
            @RequestParam(required = false) OrderStatus status) {
        return ApiResponse.ok(orderService.findAll(customerId, distributorId, status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un pedido por ID")
    public ApiResponse<OrderResponse> getOrderById(@PathVariable Long id) {
        return ApiResponse.ok(orderService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Crear un pedido")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Pedido creado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(@Valid @RequestBody OrderRequest request) {
        OrderResponse created = orderService.create(request);
        return ResponseEntity.created(URI.create("/api/orders/" + created.id()))
                .body(ApiResponse.ok(created));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancelar un pedido pendiente")
    public ApiResponse<OrderResponse> cancelOrder(@PathVariable Long id) {
        return ApiResponse.ok(orderService.cancel(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un pedido", description = "Responde 200 con data=null")
    public ApiResponse<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteById(id);
        return ApiResponse.ok();
    }
}
