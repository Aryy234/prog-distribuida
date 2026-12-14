package com.programacion.distribuida.customers.db;

/**
 * Se persiste como ORDINAL (columna integer 'status').
 * 0=PLACED, 1=PAID, 2=SHIPPED, 3=DELIVERED, 4=CANCELLED
 */
public enum OrderStatus {
    PLACED,
    PAID,
    SHIPPED,
    DELIVERED,
    CANCELLED
}
