package coolbox.app.demo.entities;

import java.sql.Timestamp;

public record SaleEntity(
    int saleId,
    double amountPayed,
    String method,
    int sellerId,
    Timestamp created
) {}
