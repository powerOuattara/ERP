package in.bushansirgur.authify.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.bushansirgur.authify.entity.OrderItemEntity;

public interface LigneCommandeRepository extends JpaRepository<OrderItemEntity, Long> {


    List<OrderItemEntity> findByOrderId(Long orderId);

    List<OrderItemEntity> findByProductId(Long productId);


}
