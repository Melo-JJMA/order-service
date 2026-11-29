package com.distrilink.order.exception;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(Long id) {
        super("No existe el pedido con id " + id);
    }
}
