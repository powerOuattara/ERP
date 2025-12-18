package in.bushansirgur.authify.io;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemRequest {

    @NotBlank
    private Double unitprice;

    @NotBlank
    private Integer quantity;

    @NotBlank
    private Double subtotal;

    @NotBlank
    private Long orderid;

    @NotBlank
    private Long productid;

}
