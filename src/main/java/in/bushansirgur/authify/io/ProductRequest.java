package in.bushansirgur.authify.io;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductRequest {


    @NotBlank
    private Long id;

    @NotBlank
    private String name;

    @NotBlank
    private int CodeStock;

    @NotBlank
    private String description;

    @NotBlank
    private int currentStock;

    @NotBlank
    private Double salePrice;


    
}
