package com.distrilink.order.controller;

import com.distrilink.order.dto.OrderRequest;
import com.distrilink.order.dto.OrderResponse;
import com.distrilink.order.exception.OrderConflictException;
import com.distrilink.order.exception.OrderNotFoundException;
import com.distrilink.order.model.OrderStatus;
import com.distrilink.order.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    private static final String VALID_JSON = """
            {
              "customerId": 15,
              "distributorId": 20,
              "createdAt": "2026-11-28T12:00:00",
              "status": "PENDING",
              "total": 12500.25
            }
            """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private OrderService service;

    @Test
    void createsWithPublicFieldsAndStandardEnvelope() throws Exception {
        when(service.create(any(OrderRequest.class))).thenReturn(response("PENDING"));

        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/orders/1"))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.customerId").value(15))
                .andExpect(jsonPath("$.data.distributorId").value(20))
                .andExpect(jsonPath("$.data.createdAt").value("2026-11-28T12:00:00"))
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.total").value(12500.25))
                .andExpect(jsonPath("$.data.clienteId").doesNotExist())
                .andExpect(jsonPath("$.error").value(nullValue()))
                .andExpect(jsonPath("$.meta.timestamp").exists())
                .andExpect(jsonPath("$.meta.apiVersion").value("v1.0"));
    }

    @Test
    void listsOrdersMatchingFilters() throws Exception {
        when(service.findAll(15L, 20L, OrderStatus.PENDING)).thenReturn(List.of(response("PENDING")));

        mvc.perform(get("/api/orders").param("customerId", "15").param("distributorId", "20")
                        .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(1));
    }

    @Test
    void returnsValidationErrorsForEveryInvalidField() throws Exception {
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":0,\"total\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.data").value(nullValue()))
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.error.details.customerId").exists())
                .andExpect(jsonPath("$.error.details.distributorId").exists())
                .andExpect(jsonPath("$.error.details.createdAt").exists())
                .andExpect(jsonPath("$.error.details.status").exists())
                .andExpect(jsonPath("$.error.details.total").exists());
    }

    @Test
    void rejectsUnknownStatusInJson() throws Exception {
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON.replace("PENDING", "UNKNOWN")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("MALFORMED_REQUEST"));
    }

    @Test
    void rejectsInvalidPathId() throws Exception {
        mvc.perform(get("/api/orders/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_PARAMETER"));
    }

    @Test
    void missingOrderGetsStandardNotFoundResponse() throws Exception {
        when(service.findById(99L)).thenThrow(new OrderNotFoundException(99L));

        mvc.perform(get("/api/orders/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    void returnsCancelledOrder() throws Exception {
        when(service.cancel(1L)).thenReturn(response("CANCELLED"));

        mvc.perform(patch("/api/orders/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CANCELLED"));
    }

    @Test
    void reportsInvalidCancellationAsConflict() throws Exception {
        when(service.cancel(1L)).thenThrow(new OrderConflictException("Solo se pueden cancelar pedidos pendientes"));

        mvc.perform(patch("/api/orders/1/cancel"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("CONFLICT"));
    }

    @Test
    void deleteReturnsSuccessWithNullData() throws Exception {
        mvc.perform(delete("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    private OrderResponse response(String status) {
        return new OrderResponse(1L, 15L, 20L, LocalDateTime.of(2026, 11, 28, 12, 0),
                status, new BigDecimal("12500.25"));
    }
}
