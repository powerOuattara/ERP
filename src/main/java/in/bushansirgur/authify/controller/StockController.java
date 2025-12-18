package in.bushansirgur.authify.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import in.bushansirgur.authify.entity.StockEntity;
import in.bushansirgur.authify.service.StockService;
import jakarta.persistence.EntityNotFoundException;

@RestController
@RequestMapping("/stock")
public class StockController {

    private static final Logger logger = LoggerFactory.getLogger(StockController.class);

    @Autowired
    private StockService stockService;

    /**
     * Récupérer tous les stocks
     * GET /stock
     */
    @GetMapping
    public ResponseEntity<List<StockEntity>> getAllStocks() {
        logger.debug("StockController: Récupération de tous les stocks");
        List<StockEntity> stocks = stockService.getAllStocks();
        return ResponseEntity.ok(stocks);
    }

    /**
     * Récupérer le stock d'un produit spécifique
     * GET /stock/{productId}
     */
    @GetMapping("/{productId}")
    public ResponseEntity<?> getStockByProductId(@PathVariable Long productId) {
        logger.debug("StockController: Récupération du stock pour le produit {}", productId);
        try {
            StockEntity stock = stockService.getStockQuantity(productId);
            return ResponseEntity.ok(stock);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Récupérer uniquement la quantité disponible
     * GET /stock/{productId}/quantity
     */
    @GetMapping("/{productId}/quantity")
    public ResponseEntity<?> getQuantity(@PathVariable Long productId) {
        try {
            Double quantity = stockService.getQuantity(productId);
            return ResponseEntity.ok(Map.of(
                    "productId", productId,
                    "quantityAvailable", quantity));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Vérifier la disponibilité d'une quantité
     * GET /stock/{productId}/available?quantity=10
     */
    @GetMapping("/{productId}/available")
    public ResponseEntity<?> checkAvailability(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {
        try {
            boolean isAvailable = stockService.isAvailable(productId, quantity);
            return ResponseEntity.ok(Map.of(
                    "productId", productId,
                    "quantityRequested", quantity,
                    "isAvailable", isAvailable));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Ajouter du stock
     * PUT /stock/{productId}/add?quantity=50
     */
    @PutMapping("/{productId}/add")
    public ResponseEntity<?> addStock(
            @PathVariable Long productId,
            @RequestParam Double quantity) {
        try {
            if (quantity <= 0) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Quantity must be positive"));
            }

            StockEntity updatedStock = stockService.addStock(productId, quantity);
            return ResponseEntity.ok(Map.of(
                    "message", "Stock added successfully",
                    "stock", updatedStock));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Vérifier l'alerte de stock (niveau minimum)
     * GET /stock/{productId}/alert
     */
    @GetMapping("/{productId}/alert")
    public ResponseEntity<?> checkStockAlert(@PathVariable Long productId) {
        try {
            boolean isAboveMinimum = stockService.alert(productId);
            StockEntity stock = stockService.getStockQuantity(productId);

            return ResponseEntity.ok(Map.of(
                    "productId", productId,
                    "isAboveMinimum", isAboveMinimum,
                    "currentQuantity", stock.getQuantityAvailable(),
                    "minimumLevel", stock.getMinimumStockLevel(),
                    "status", isAboveMinimum ? "OK" : "ALERT"));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Réserver du stock
     * PUT /stock/{productId}/reserve?quantity=10
     */
    @PutMapping("/{productId}/reserve")
    public ResponseEntity<?> reserveStock(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {
        try {
            StockEntity updatedStock = stockService.reserveStock(productId, quantity);
            return ResponseEntity.ok(Map.of(
                    "message", "Stock reserved successfully",
                    "stock", updatedStock,
                    "quantityReserved", quantity));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Annuler une réservation de stock
     * PUT /stock/{productId}/cancel?quantity=10
     */
    @PutMapping("/{productId}/cancel")
    public ResponseEntity<?> cancelReservation(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {
        try {
            StockEntity updatedStock = stockService.cancelReservation(productId, quantity);
            return ResponseEntity.ok(Map.of(
                    "message", "Reservation cancelled successfully",
                    "stock", updatedStock,
                    "quantityRestored", quantity));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
