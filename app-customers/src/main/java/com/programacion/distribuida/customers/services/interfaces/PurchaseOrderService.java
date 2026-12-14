package com.programacion.distribuida.customers.services.interfaces;

import com.programacion.distribuida.customers.dtos.CreateOrderDto;
import com.programacion.distribuida.customers.dtos.PurchaseOrderDto;

import java.util.List;
import java.util.Optional;

public interface PurchaseOrderService {

    List<PurchaseOrderDto> findAll();

    Optional<PurchaseOrderDto> findById(Long id);

    List<PurchaseOrderDto> findByCustomer(Long customerId);

    Optional<PurchaseOrderDto> create(Long customerId, CreateOrderDto request);

    Optional<PurchaseOrderDto> updateStatus(Long id, String status);
}
