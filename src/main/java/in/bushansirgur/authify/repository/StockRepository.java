package in.bushansirgur.authify.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import in.bushansirgur.authify.entity.StockEntity;

public interface StockRepository extends JpaRepository<StockEntity,Long> {

    Optional <StockEntity> findByProductId(Long productId);
}
