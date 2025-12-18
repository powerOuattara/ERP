package in.bushansirgur.authify.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.bushansirgur.authify.io.OrderItemRequest;
import in.bushansirgur.authify.io.OrderItemResponse;
import in.bushansirgur.authify.service.OrderItemService;

@RestController
@RequestMapping("/orderItem")
public class OrderItemController {

    @Autowired
    public OrderItemService service;

    @PostMapping
    public OrderItemResponse create(OrderItemRequest request) {
        return service.addItemToOrder(request);
    }

    /*
     * @PutMapping("/{id}")
     * public OrderItemEntity update(OrderItemRequest request){
     * return service.updateOrderItem(request);
     * 
     * }
     */

    @DeleteMapping("/{id}")
    public void delete(Long id) {
        service.removeItemFromOrder(id);
    }
}
