package in.bushansirgur.authify.io;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class StockRequest {

    @NotNull(message="Le champ ne dois pas rester null")
    private Double quantityAvailable;

    @NotNull(message="Le champ ne dois pas rester null")
    private Double minimumStockLevel;

    @NotNull
    private Long productId;
    



    

}
