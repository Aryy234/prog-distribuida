package com.programacion.distribuida.customers.db;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "purchaseorder")
@Getter
@Setter
@ToString
public class PurchaseOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "placedon")
    private LocalDateTime placedOn;

    @Column(name = "deliveredon")
    private LocalDateTime deliveredOn;

    @Enumerated(EnumType.ORDINAL)
    private OrderStatus status;

    private Integer total;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    @ToString.Exclude
    private Customer customer;

    @ElementCollection
    @CollectionTable(name = "lineitem", joinColumns = @JoinColumn(name = "order_id"))
    @OrderColumn(name = "idx")
    @ToString.Exclude
    private List<LineItem> lineItems = new ArrayList<>();

    @Version
    private Integer version;
}
