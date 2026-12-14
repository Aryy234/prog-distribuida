package com.programacion.distribuida.customers.services.impl;

import com.programacion.distribuida.customers.db.Customer;
import com.programacion.distribuida.customers.dtos.CustomerDto;
import com.programacion.distribuida.customers.repo.CustomerRepository;
import com.programacion.distribuida.customers.repo.PurchaseOrderRepository;
import com.programacion.distribuida.customers.services.interfaces.CustomerService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final PurchaseOrderRepository orderRepository;

    @Inject
    public CustomerServiceImpl(CustomerRepository customerRepository, PurchaseOrderRepository orderRepository) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    static CustomerDto toDto(Customer c) {
        return CustomerDto.builder()
                .id(c.getId())
                .name(c.getName())
                .email(c.getEmail())
                .version(c.getVersion())
                .build();
    }

    @Override
    public List<CustomerDto> findAll() {
        return customerRepository.listAll().stream()
                .map(CustomerServiceImpl::toDto)
                .toList();
    }

    @Override
    public Optional<CustomerDto> findById(Long id) {
        return customerRepository.findByIdOptional(id).map(CustomerServiceImpl::toDto);
    }

    @Override
    public CustomerDto create(CustomerDto dto) {
        Customer c = new Customer();
        c.setName(dto.getName());
        c.setEmail(dto.getEmail());
        customerRepository.persist(c);
        return toDto(c);
    }

    @Override
    public Optional<CustomerDto> update(Long id, CustomerDto dto) {
        return customerRepository.findByIdOptional(id)
                .map(c -> {
                    c.setName(dto.getName());
                    c.setEmail(dto.getEmail());
                    customerRepository.flush(); //incrementa 'version'
                    return toDto(c);
                });
    }

    @Override
    public boolean delete(Long id) {
        if (orderRepository.count("customer.id", id) > 0) {
            throw new IllegalStateException("El cliente %d tiene ordenes registradas".formatted(id));
        }
        return customerRepository.deleteById(id);
    }
}
