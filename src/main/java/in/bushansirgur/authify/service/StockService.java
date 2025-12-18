package in.bushansirgur.authify.service;

import in.bushansirgur.authify.entity.StockEntity;
import in.bushansirgur.authify.repository.StockRepository;
import jakarta.persistence.EntityNotFoundException;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;

    public StockEntity getStockQuantity(Long ProductId) {
        return stockRepository.findByProductId(ProductId)
                .orElseThrow(() -> new EntityNotFoundException("Stock inexistant"));

    }

    public Double getQuantity(Long ProductId) {
        StockEntity stock = getStockQuantity(ProductId);

        return stock.getQuantityAvailable();

    }

    public boolean isAvailable(Long productId, Integer quantityRequested) {
        if (quantityRequested <= 0) {
            throw new IllegalArgumentException("Requested quantity must be positive.");
        }

        // 1. Récupérer le stock (lève une exception si le produit n'a pas
        // d'enregistrement de stock)
        StockEntity stock = getStockQuantity(productId);

        // 2. Vérification
        return stock.getQuantityAvailable() >= quantityRequested;
    }

    public StockEntity addStock(Long id, Double quantity) {

        StockEntity p1 = getStockQuantity(id);

        Double newStock = p1.getQuantityAvailable() + quantity;

        p1.setQuantityAvailable(newStock);

        return stockRepository.save(p1);
    }

    public boolean alert(Long id) {
        StockEntity p1 = getStockQuantity(id);

        return p1.getQuantityAvailable() > p1.getMinimumStockLevel();
    }

    public StockEntity reserveStock(Long productId, Integer quantityRequested) {

        if (!isAvailable(productId, quantityRequested)) {
            throw new EntityNotFoundException("Stock insuffisant");
        }

        StockEntity stock = getStockQuantity(productId);

        Double newQuantity = stock.getQuantityAvailable() - quantityRequested;

        stock.setQuantityAvailable(newQuantity);

        return stockRepository.save(stock);

    }

    public StockEntity cancelReservation(Long productId, int quantity) {

        if (quantity <= 0) {
            throw new EntityNotFoundException("Stock insuffisant");
        }

        StockEntity stock = getStockQuantity(productId);

        Double newQuantity = stock.getQuantityAvailable() + quantity;

        stock.setQuantityAvailable(newQuantity);

        return stockRepository.save(stock);

    }

    public List<StockEntity> getAllStocks() {
        return stockRepository.findAll();
    }

}
