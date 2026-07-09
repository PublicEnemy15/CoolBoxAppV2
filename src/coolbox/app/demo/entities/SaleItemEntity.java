package coolbox.app.demo.entities;

public record SaleItemEntity(
    int itemId,
    int saleId,
    int productId,
    double price,
    int discount,
    double total,
    String productName
) {}
