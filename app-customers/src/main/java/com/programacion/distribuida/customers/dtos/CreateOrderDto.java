package com.programacion.distribuida.customers.dtos;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * Peticion para crear una orden: POST /customers/{id}/orders
 * { "items": [ { "bookIsbn": "978-...", "quantity": 2 } ] }
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
public class CreateOrderDto {

    private List<Item> items;

    @Getter
    @Setter
    @ToString
    @NoArgsConstructor
    public static class Item {
        private String bookIsbn;
        private Integer quantity;
    }
}
