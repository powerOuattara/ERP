package in.bushansirgur.authify.io;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemResponse {

    private Long id;

    private Double unitprice;

    private Integer quantity;

    private Double subtotal;

    private Long order;

    private Long product;
}
