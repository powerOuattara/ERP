package in.bushansirgur.authify.repository;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import in.bushansirgur.authify.entity.CustomerEntity;
@Repository
public interface CustomerRepository extends JpaRepository <CustomerEntity, Long> {


    Optional <CustomerEntity> findByEmail(String email);

    List <CustomerEntity> findByName(String name);

    
}
