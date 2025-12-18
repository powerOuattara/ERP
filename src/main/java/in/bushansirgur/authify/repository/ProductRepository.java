package in.bushansirgur.authify.repository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import in.bushansirgur.authify.entity.ProductEntity;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {

    Optional<ProductEntity> findByName(String name);

    @Query("SELECT SUM(p.stock.quantityAvailable) FROM ProductEntity p")
    int getTotalStock();

    @Query("SELECT p FROM ProductEntity p WHERE p.stock.quantityAvailable < :limit")
    List<ProductEntity> findLowStock(int limit);

}
