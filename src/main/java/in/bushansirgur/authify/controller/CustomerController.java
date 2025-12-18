package in.bushansirgur.authify.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.bushansirgur.authify.entity.CustomerEntity;
import in.bushansirgur.authify.io.CustomerRequest;
import in.bushansirgur.authify.service.CustomerService;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService service;

    // CREATE
    @PostMapping
    public CustomerEntity create(@RequestBody CustomerRequest request) {
        return service.createCustomer(request);
    }

    // UPDATE
    @PutMapping("/{id}")
    public CustomerEntity update(
        @PathVariable Long id,
            
            @RequestBody CustomerRequest request) {
        return service.updateCustomer(id, request);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.deleteCustomer(id);
    }

}
