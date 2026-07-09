package coolbox.app.demo.entities;

import java.sql.Timestamp;

public record ProductEntity(
    int productId,
    String productName,
    String category,
    String color,
    double price,
    int stock,
    String image,
    int maxStock,
    int minStock,
    int discount,
    boolean active,
    Timestamp created
) {
    public ProductEntity {
        if (price < 0) throw new IllegalArgumentException("El precio no puede ser negativo");
        if (stock < 0) throw new IllegalArgumentException("El stock no puede ser negativo");
        if (maxStock < minStock) throw new IllegalArgumentException("El stock máximo debe ser mayor o igual al mínimo");
    }
}
