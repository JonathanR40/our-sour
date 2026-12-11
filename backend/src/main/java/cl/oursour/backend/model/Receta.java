package cl.oursour.backend.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "receta")
public class Receta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String titulo;

    // "Pisco · Limón · Jarabe Our Sour"
    @Column(length = 160)
    private String descripcion;

    // Un paso por línea
    @Column(nullable = false, length = 1000)
    private String pasos;

    // Muchas recetas usan un mismo producto Our Sour (llave foránea producto_id)
    @ManyToOne(optional = false)
    @JoinColumn(name = "producto_id")
    private Producto producto;

    // Una receta tiene varios ingredientes y un ingrediente está en varias recetas.
    // JPA crea la tabla intermedia "receta_ingrediente". Se usa List para respetar el orden.
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "receta_ingrediente",
            joinColumns = @JoinColumn(name = "receta_id"),
            inverseJoinColumns = @JoinColumn(name = "ingrediente_id"))
    @OrderColumn(name = "orden")
    private List<Ingrediente> ingredientes = new ArrayList<>();

    public Receta() {
    }

    public Receta(String titulo, String descripcion, String pasos, Producto producto, List<Ingrediente> ingredientes) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.pasos = pasos;
        this.producto = producto;
        this.ingredientes = new ArrayList<>(ingredientes);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getPasos() { return pasos; }
    public void setPasos(String pasos) { this.pasos = pasos; }
    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }
    public List<Ingrediente> getIngredientes() { return ingredientes; }
    public void setIngredientes(List<Ingrediente> ingredientes) { this.ingredientes = ingredientes; }
}
