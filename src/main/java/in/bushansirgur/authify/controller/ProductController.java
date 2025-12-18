package in.bushansirgur.authify.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.bushansirgur.authify.entity.ProductEntity;
import in.bushansirgur.authify.io.ProductRequest;
import in.bushansirgur.authify.service.ProductService;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService service;

    @PostMapping
    public ProductEntity create(@RequestBody ProductRequest request) {
        return service.createProduct(request);

    }

    @GetMapping("/{id}")
    public ProductEntity getById(@PathVariable Long id) {
        return service.getProductById(id);

    }

    @GetMapping
    public List<ProductEntity> getAll() {
        return service.getAllProducts();
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestBody ProductRequest request) {
        System.out.println("Received ID: " + id);
        System.out.println("Received Request: " + request.getName());

        ProductEntity updated = service.updateProduct(id, request);

        return ResponseEntity.ok(Map.of(
                "message", "Updated successfully",
                "product", updated));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);

    }

}
