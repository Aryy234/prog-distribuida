package com.programacion.distribuida.customers.services.impl;

import com.programacion.distribuida.customers.clients.BookRestClient;
import com.programacion.distribuida.customers.db.LineItem;
import com.programacion.distribuida.customers.db.OrderStatus;
import com.programacion.distribuida.customers.db.PurchaseOrder;
import com.programacion.distribuida.customers.dtos.BookDto;
import com.programacion.distribuida.customers.dtos.CreateOrderDto;
import com.programacion.distribuida.customers.dtos.LineItemDto;
import com.programacion.distribuida.customers.dtos.PurchaseOrderDto;
import com.programacion.distribuida.customers.repo.CustomerRepository;
import com.programacion.distribuida.customers.repo.PurchaseOrderRepository;
import com.programacion.distribuida.customers.services.interfaces.PurchaseOrderService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

@ApplicationScoped
@Transactional
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    private final PurchaseOrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final BookRestClient bookRestClient;

    @Inject
    public PurchaseOrderServiceImpl(PurchaseOrderRepository orderRepository,
                                    CustomerRepository customerRepository,
                                    @RestClient BookRestClient bookRestClient) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.bookRestClient = bookRestClient;
    }

    /**
     * Consulta el libro en app-books. Si el servicio no esta disponible
     * o el libro no existe, la linea se devuelve sin detalle del libro.
     */
    private BookDto findBook(String isbn) {
        try {
            return bookRestClient.findByIsbn(isbn);
        } catch (Exception ex) {
            System.out.printf("No se pudo obtener el libro %s desde app-books: %s%n", isbn, ex.getMessage());
            return null;
        }
    }

    private PurchaseOrderDto toDto(PurchaseOrder o) {
        List<LineItem> items = o.getLineItems();

        List<LineItemDto> lineItems = IntStream.range(0, items.size())
                .mapToObj(i -> LineItemDto.builder()
                        .idx(i)
                        .quantity(items.get(i).getQuantity())
                        .bookIsbn(items.get(i).getBookIsbn())
                        .book(findBook(items.get(i).getBookIsbn()))
                        .build())
                .toList();

        return PurchaseOrderDto.builder()
                .id(o.getId())
                .placedOn(o.getPlacedOn())
                .deliveredOn(o.getDeliveredOn())
                .status(o.getStatus() != null ? o.getStatus().name() : null)
                .total(o.getTotal())
                .version(o.getVersion())
                .customer(o.getCustomer() != null ? CustomerServiceImpl.toDto(o.getCustomer()) : null)
                .lineItems(lineItems)
                .build();
    }

    @Override
    public List<PurchaseOrderDto> findAll() {
        return orderRepository.listAll().stream().map(this::toDto).toList();
    }

    @Override
    public Optional<PurchaseOrderDto> findById(Long id) {
        return orderRepository.findByIdOptional(id).map(this::toDto);
    }

    @Override
    public List<PurchaseOrderDto> findByCustomer(Long customerId) {
        return orderRepository.findByCustomer(customerId).stream().map(this::toDto).toList();
    }

    @Override
    public Optional<PurchaseOrderDto> create(Long customerId, CreateOrderDto request) {
        if (request == null || request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("La orden debe tener al menos un item");
        }

        return customerRepository.findByIdOptional(customerId)
                .map(customer -> {
                    PurchaseOrder order = new PurchaseOrder();
                    order.setCustomer(customer);
                    order.setPlacedOn(LocalDateTime.now());
                    order.setStatus(OrderStatus.PLACED);

                    BigDecimal total = BigDecimal.ZERO;
                    List<LineItem> lineItems = new ArrayList<>();

                    for (CreateOrderDto.Item item : request.getItems()) {
                        if (item.getQuantity() == null || item.getQuantity() <= 0) {
                            throw new IllegalArgumentException("Cantidad invalida para " + item.getBookIsbn());
                        }
                        //Validacion contra app-books (cliente REST + Stork)
                        BookDto book = findBook(item.getBookIsbn());
                        if (book == null) {
                            throw new NotFoundException("Libro no encontrado en app-books: " + item.getBookIsbn());
                        }
                        if (book.getPrice() != null) {
                            total = total.add(book.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                        }
                        lineItems.add(new LineItem(item.getQuantity(), item.getBookIsbn()));
                    }

                    order.setLineItems(lineItems);
                    //La columna 'total' es integer en el modelo
                    order.setTotal(total.setScale(0, RoundingMode.HALF_UP).intValue());

                    orderRepository.persist(order);
                    return toDto(order);
                });
    }

    @Override
    public Optional<PurchaseOrderDto> updateStatus(Long id, String status) {
        OrderStatus newStatus = OrderStatus.valueOf(status.toUpperCase());

        return orderRepository.findByIdOptional(id)
                .map(order -> {
                    order.setStatus(newStatus);
                    if (newStatus == OrderStatus.DELIVERED) {
                        order.setDeliveredOn(LocalDateTime.now());
                    }
                    orderRepository.flush();
                    return toDto(order);
                });
    }
}
