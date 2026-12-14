package com.programacion.distribuida.customers.dtos;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseOrderDto {
    private Long id;
    private LocalDateTime placedOn;
    private LocalDateTime deliveredOn;
    private String status;
    private Integer total;
    private Integer version;

    private CustomerDto customer;
    private List<LineItemDto> lineItems;
}
