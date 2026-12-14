package com.programacion.distribuida.customers.dtos;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * Respuesta del microservicio app-books (GET /books/{isbn}).
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
public class BookDto {
    private String isbn;
    private String title;
    private BigDecimal price;
}
