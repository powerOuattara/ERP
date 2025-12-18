package in.bushansirgur.authify.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import in.bushansirgur.authify.entity.OrderEntity;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    // List<OrderEntity> findById(Long order);

    List<OrderEntity> findByCustomerId(Long customerId);

}
