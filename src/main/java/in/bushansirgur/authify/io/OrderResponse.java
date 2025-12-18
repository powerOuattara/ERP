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
public class OrderResponse {

    private Long id;
    private LocalDateTime orderDate;
    private BigDecimal totalAmount;
    private ORDERSTATUS status;
    private LocalDateTime confirmedDate;
    private LocalDateTime shippedDate;
    private LocalDateTime deliveredDate;
    private LocalDateTime cancelledDate;
    private Long customerId;
    private Long userId;
    private List<OrderItemResponse> orderItem;

}
