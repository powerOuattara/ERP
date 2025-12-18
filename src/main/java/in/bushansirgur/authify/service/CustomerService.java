package in.bushansirgur.authify.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import in.bushansirgur.authify.entity.CustomerEntity;
import in.bushansirgur.authify.io.CustomerRequest;
import in.bushansirgur.authify.repository.CustomerRepository;
import jakarta.persistence.EntityNotFoundException;

@Service
public class CustomerService {


    @Autowired
    private CustomerRepository db;
    
    public CustomerEntity createCustomer(CustomerRequest request){
        
        if(db.findByEmail(request.getEmail()).isPresent()){
            throw new IllegalArgumentException("Client deja existant");
        }

        CustomerEntity customer= new CustomerEntity();

        customer.setAdresse(request.getAdresse());
        customer.setEmail(request.getEmail());
        customer.setName(request.getName());
        customer.setPhone(request.getPhone());

        return  db.save(customer);
    }
        public CustomerEntity getCustomerById(Long id) {
    // Utilise findById, qui retourne une Optional pour gérer l'absence de produit.
        return db.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Product with ID " + id + " not found"));
        
    }
    public CustomerEntity updateCustomer(Long id, CustomerRequest request){
        
        CustomerEntity customer=getCustomerById(id);

        customer.setAdresse(request.getAdresse());
        customer.setEmail(request.getEmail());
        customer.setName(request.getName());
        customer.setPhone(request.getPhone());

        return  db.save(customer);
    }
    public void deleteCustomer(Long id){
        
        db.deleteById(id);
    }
    
}
