package in.bushansirgur.authify.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.bushansirgur.authify.entity.CustomerEntity;
import in.bushansirgur.authify.entity.ORDERSTATUS;
import in.bushansirgur.authify.entity.OrderEntity;
import in.bushansirgur.authify.io.OrderRequest;
import in.bushansirgur.authify.io.OrderResponse;
import in.bushansirgur.authify.repository.CustomerRepository;
import in.bushansirgur.authify.repository.OrderRepository;
import jakarta.persistence.EntityNotFoundException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {
    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemService orderItemService;

    /**
     * COptional<CustomerEntity>réer une nouvelle commande vide
     */
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        OrderEntity order = new OrderEntity();
        CustomerEntity customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(
                        () -> new EntityNotFoundException("Customer not found with ID: " + request.getCustomerId()));
        order.setCustomer(customer);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(request.getStatus());
        order.setTotalAmount(request.getTotalAmount());

        OrderEntity saved = orderRepository.save(order);
        return mapToResponse(saved);
    }

    /**
     * Récupérer une commande par ID
     */
    public OrderResponse getOrder(Long id) {
        OrderEntity order = orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with ID: " + id));
        return mapToResponse(order);
    }

    /**
     * Récupérer toutes les commandes d'un client
     */
    
    public List<OrderResponse> getOrdersByCustomer(Long customerId) {
        List<OrderEntity> orders = orderRepository.findByCustomerId(customerId);
        return orders.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }


    /**
     * Calculer et mettre à jour le montant total de la commande
     */

    @Transactional
    public void updateOrderTotal(Long orderId) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with ID: " + orderId));

        BigDecimal total = order.getOrderitem().stream()
                .map(item -> BigDecimal.valueOf(item.getSubtotal()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        order.setTotalAmount(total);
        orderRepository.save(order);
    }

    /**
     * Confirmer une commande
     * NOTE: Le stock a déjà été déduit lors de l'ajout des articles
     */
    @Transactional
    public OrderResponse confirmOrder(Long orderId) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with ID: " + orderId));

        if (order.getStatus() != ORDERSTATUS.PENDING) {
            throw new IllegalStateException("Only pending orders can be confirmed");
        }

        if (order.getOrderitem().isEmpty()) {
            throw new IllegalStateException("Cannot confirm an empty order");
        }

        // Le stock a déjà été déduit, on confirme juste la commande
        order.setStatus(ORDERSTATUS.CONFIRMED);
        order.setConfirmedDate(LocalDateTime.now());
        OrderEntity saved = orderRepository.save(order);

        return mapToResponse(saved);
    }

    /**
     * Annuler une commande complète et restaurer le stock
     */
    @Transactional
    public void cancelOrder(Long orderId) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with ID: " + orderId));

        if (order.getStatus() == ORDERSTATUS.SHIPPED || order.getStatus() == ORDERSTATUS.DELIVERED) {
            throw new IllegalStateException("Cannot cancel a shipped or delivered order");
        }

        // Restaurer le stock de tous les articles
        order.getOrderitem().forEach(item -> {
            orderItemService.releaseStock(item.getId());
        });

        order.setStatus(ORDERSTATUS.CANCELLED);
        orderRepository.save(order);
    }

    /**
     * Changer le statut d'une commande
     */
    @Transactional
    public OrderResponse updateStatus(Long orderId, ORDERSTATUS newStatus) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with ID: " + orderId));

        validateStatusTransition(order.getStatus(), newStatus);

        order.setStatus(newStatus);
        if (newStatus == ORDERSTATUS.SHIPPED) {
            order.setShippedDate(LocalDateTime.now());
        } else if (newStatus == ORDERSTATUS.DELIVERED) {
            order.setDeliveredDate(LocalDateTime.now());
        }

        OrderEntity saved = orderRepository.save(order);
        return mapToResponse(saved);
    }

    /**
     * Valider la transition de statut
     */
    private void validateStatusTransition(ORDERSTATUS current, ORDERSTATUS next) {
        // Logique de validation des transitions autorisées
        if (current == ORDERSTATUS.CANCELLED) {
            throw new IllegalStateException("Cannot change status of a cancelled order");
        }

        if (current == ORDERSTATUS.DELIVERED) {
            throw new IllegalStateException("Cannot change status of a delivered order");
        }

        // Ajouter d'autres règles selon vos besoins
    }

    /**
     * Mapper l'entité vers le DTO de réponse
     */
    private OrderResponse mapToResponse(OrderEntity order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setCustomerId(order.getCustomer().getId());
        response.setOrderDate(order.getOrderDate());
        response.setStatus(order.getStatus());
        response.setTotalAmount(order.getTotalAmount());
        response.setConfirmedDate(order.getConfirmedDate());
        response.setShippedDate(order.getShippedDate());
        response.setDeliveredDate(order.getDeliveredDate());
        return response;
    }
}
