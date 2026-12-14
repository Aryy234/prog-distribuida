package com.programacion.distribuida.customers.dtos;

import lombok.*;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LineItemDto {
    private Integer idx;
    private Integer quantity;
    private String bookIsbn;

    //Datos obtenidos de app-books mediante el cliente REST
    private BookDto book;
}
