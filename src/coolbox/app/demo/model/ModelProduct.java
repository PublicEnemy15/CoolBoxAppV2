
package coolbox.app.demo.model;

import javax.swing.Icon;

public class ModelProduct {
    private final String id;
    private final String nombre;
    private final String marca;
    private final String color;
    private final String descripcion;
    private Icon icon;

    public ModelProduct(String id, String nombre, String marca, String color, String descripcion) {
        this.id = id;
        this.nombre = nombre;
        this.marca = marca;
        this.color = color;
        this.descripcion = descripcion;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getMarca() { return marca; }
    public String getColor() { return color; }
    public String getDescripcion() { return descripcion; }
    public Icon getIcon() { return icon; }
    public void setIcon(Icon icon) { this.icon = icon; }
}