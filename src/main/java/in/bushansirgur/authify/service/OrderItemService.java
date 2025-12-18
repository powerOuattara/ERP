package in.bushansirgur.authify.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.bushansirgur.authify.entity.OrderEntity;
import in.bushansirgur.authify.entity.OrderItemEntity;
import in.bushansirgur.authify.entity.ProductEntity;
import in.bushansirgur.authify.io.OrderItemRequest;
import in.bushansirgur.authify.io.OrderItemResponse;
import in.bushansirgur.authify.repository.LigneCommandeRepository;
import in.bushansirgur.authify.repository.OrderRepository;
import in.bushansirgur.authify.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;

@Service
public class OrderItemService {

    @Autowired
    private LigneCommandeRepository orderItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private StockService stockService;

    /**
     * Ajouter un article à une commande
     * NOTE: Le stock est déduit immédiatement, pas de réservation temporaire
     */
    @Transactional
    public OrderItemResponse addItemToOrder(OrderItemRequest request) {
        // 1. Valider l'existence du produit et de la commande
        ProductEntity product = productRepository.findById(request.getProductid())
                .orElseThrow(() -> new EntityNotFoundException("Product not found with ID: " + request.getProductid()));

        OrderEntity order = orderRepository.findById(request.getOrderid())
                .orElseThrow(() -> new EntityNotFoundException("Order not found with ID: " + request.getOrderid()));

        // 2. Vérifier l'alerte de stock minimum
        if (!stockService.alert(request.getProductid())) {
            System.out.println("Warning: Low stock alert for product: " + product.getName());
        }

        // 3. Déduire le stock (vérifie la disponibilité et déduit en une seule
        // opération)
        stockService.reserveStock(request.getProductid(), request.getQuantity());

        // 5. Créer l'OrderItem
        OrderItemEntity orderItem = new OrderItemEntity();
        orderItem.setProduct(product);
        orderItem.setOrder(order);
        orderItem.setQuantity(request.getQuantity());

        // Utiliser le prix demandé ou le prix de vente du produit
        Double unitPrice = request.getUnitprice() != null
                ? request.getUnitprice()
                : product.getSalePrice();
        orderItem.setUnitPrice(unitPrice);

        // 6. Sauvegarder
        OrderItemEntity saved = orderItemRepository.save(orderItem);

        return mapToResponse(saved);
    }

    /**
     * Modifier la quantité d'un article
     */
    @Transactional
    public OrderItemResponse updateQuantity(Long orderItemId, Integer newQuantity) {
        OrderItemEntity orderItem = orderItemRepository.findById(orderItemId)
                .orElseThrow(() -> new EntityNotFoundException("OrderItem not found with ID: " + orderItemId));

        Integer oldQuantity = orderItem.getQuantity();
        Integer difference = newQuantity - oldQuantity;

        if (difference > 0) {
            // Augmenter la quantité : réserver plus de stock
            if (!stockService.isAvailable(orderItem.getProduct().getId(), difference)) {
                throw new IllegalStateException("Insufficient stock to increase quantity");
            }
            stockService.reserveStock(orderItem.getProduct().getId(), difference);
        } else if (difference < 0) {
            // Diminuer la quantité : libérer du stock
            stockService.cancelReservation(orderItem.getProduct().getId(), Math.abs(difference));
        }

        orderItem.setQuantity(newQuantity);
        OrderItemEntity saved = orderItemRepository.save(orderItem);

        return mapToResponse(saved);
    }

    /**
     * Retirer un article d'une commande
     */
    @Transactional
    public void removeItemFromOrder(Long orderItemId) {
        OrderItemEntity orderItem = orderItemRepository.findById(orderItemId)
                .orElseThrow(() -> new EntityNotFoundException("OrderItem not found with ID: " + orderItemId));

        // Libérer le stock réservé
        stockService.cancelReservation(orderItem.getProduct().getId(), orderItem.getQuantity());

        // Supprimer l'article
        orderItemRepository.deleteById(orderItemId);
    }

    /**
     * Libérer le stock d'un article (utilisé lors de l'annulation de commande)
     */
    @Transactional
    public void releaseStock(Long orderItemId) {
        OrderItemEntity orderItem = orderItemRepository.findById(orderItemId)
                .orElseThrow(() -> new EntityNotFoundException("OrderItem not found with ID: " + orderItemId));

        stockService.cancelReservation(orderItem.getProduct().getId(), orderItem.getQuantity());
    }

    /**
     * Valider la disponibilité en stock
     */
    public boolean validateStock(Long productId, Integer quantity) {
        return stockService.isAvailable(productId, quantity);
    }

    /**
     * Récupérer un OrderItem par ID
     */
    public OrderItemResponse getOrderItem(Long id) {
        OrderItemEntity orderItem = orderItemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("OrderItem not found with ID: " + id));
        return mapToResponse(orderItem);
    }

    /**
     * Mapper l'entité vers le DTO de réponse
     */
    private OrderItemResponse mapToResponse(OrderItemEntity orderItem) {
        OrderItemResponse response = new OrderItemResponse();
        response.setId(orderItem.getId());
        response.setUnitprice(orderItem.getUnitPrice());
        response.setQuantity(orderItem.getQuantity());

        if (orderItem.getOrder() != null) {
            response.setOrder(orderItem.getOrder().getId());
        }

        if (orderItem.getProduct() != null) {
            response.setProduct(orderItem.getProduct().getId());
        }

        // Calcul du sous-total (utiliser valueOf pour éviter les problèmes de
        // précision)
        response.setSubtotal(orderItem.getUnitPrice()
                * (orderItem.getQuantity()));

        return response;
    }
}