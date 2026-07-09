package coolbox.app.demo.entities;

public class Product {
    private int id;
    private String name;
    private String brand;
    private String category;
    private double price;
    private int stock;
    private String color;
    private int discount;
    private boolean active;
    private String image;

    public Product(int id, String name, String brand, String category, double price, int stock, String color, int discount, boolean active, String image) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.color = color;
        this.discount = discount;
        this.active = active;
        this.image = image;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getBrand() {
        return brand;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public String getColor() {
        return color;
    }

    public int getDiscount() {
        return discount;
    }

    public boolean isActive() {
        return active;
    }

    public String getImage() {
        return image;
    }
    
    
}
