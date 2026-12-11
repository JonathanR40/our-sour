package cl.oursour.backend.model;

import jakarta.persistence.*;

// @Entity: esta clase se convierte en la tabla "usuario" de MySQL
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // autoincremental (1, 2, 3...)
    private Long id;

    @Column(nullable = false, length = 12)
    private String rut;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(nullable = false, unique = true, length = 120)
    private String mail;

    // Contraseña cifrada con BCrypt (nunca el texto original)
    @Column(nullable = false)
    private String pass;

    // "cliente" o "admin" (los mismos textos que usa la app)
    @Column(nullable = false, length = 10)
    private String rol;

    public Usuario() {
    }

    public Usuario(String rut, String nombre, String mail, String pass, String rol) {
        this.rut = rut;
        this.nombre = nombre;
        this.mail = mail;
        this.pass = pass;
        this.rol = rol;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getMail() { return mail; }
    public void setMail(String mail) { this.mail = mail; }
    public String getPass() { return pass; }
    public void setPass(String pass) { this.pass = pass; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
