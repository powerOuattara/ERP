package in.bushansirgur.authify.io;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import in.bushansirgur.authify.entity.ORDERSTATUS;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class OrderRequest {

    private Long customerId;

    private List<OrderItemRequest> orderItem;

    private BigDecimal totalAmount;

    private ORDERSTATUS status;

    private LocalDateTime confirmedDate;
    private LocalDateTime shippedDate;
    private LocalDateTime deliveredDate;
    private LocalDateTime cancelledDate;

}
