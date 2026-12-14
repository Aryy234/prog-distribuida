package com.programacion.distribuida.customers.db;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

/**
 * Fila de la tabla 'lineitem'. Su PK es (order_id, idx): order_id viene de la
 * coleccion en PurchaseOrder e idx de @OrderColumn.
 */
@Embeddable
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class LineItem {

    private Integer quantity;

    //El libro pertenece al microservicio app-books: solo se guarda su ISBN
    @Column(name = "book_isbn")
    private String bookIsbn;
}
