package in.bushansirgur.authify.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import in.bushansirgur.authify.entity.ProductEntity;
import in.bushansirgur.authify.io.ProductRequest;
import in.bushansirgur.authify.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;

@Service
public class ProductService {

    @Autowired
    private ProductRepository db;

    // Creation de produit
    public ProductEntity createProduct(ProductRequest request) {

        if (db.findByName(request.getName()).isPresent()) {
            throw new IllegalArgumentException("Product name already exists.");
        }

        ProductEntity product = new ProductEntity();

        product.setName(request.getName());
        product.setSalePrice(request.getSalePrice());
        product.setDescription(request.getDescription());

        return db.save(product);
    }

    public ProductEntity getProductById(Long id) {
        // Utilise findById, qui retourne une Optional pour gérer l'absence de produit.
        return db.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product with ID " + id + " not found"));
    }

    // Mettre a jour un produit
    public ProductEntity updateProduct(Long id, ProductRequest request) {

        ProductEntity p1 = getProductById(id);

        // Vérifier si le nouveau nom existe déjà sur un autre produit
        db.findByName(request.getName()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new IllegalArgumentException("Product name already exists.");
            }
        });

        p1.setName(request.getName());
        p1.setDescription(request.getDescription());
        p1.setSalePrice(request.getSalePrice());

        return db.save(p1);
    }

    // delete un produit
    public void delete(Long id) {

        getProductById(id);
        db.deleteById(id);

    }

    public List<ProductEntity> getAllProducts() {
        return db.findAll();
    }

    // Ajouter produit

}
