package Entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


// Entidad Curso - Demuestra relación Many-to-Many
@Entity
public class Curso implements Serializable {
    @Id @GeneratedValue
    private Long id;

    private String nombre;
    private String codigo;
    private int creditos;

    @ManyToMany(mappedBy = "cursos")
    private List<Estudiante> estudiantes = new ArrayList<>();

    public Curso() {}

    public Curso(String nombre, String codigo, int creditos) {
        this.nombre = nombre;
        this.codigo = codigo;
        this.creditos = creditos;
    }

    // Getters y Setters
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public int getCreditos() { return creditos; }
    public void setCreditos(int creditos) { this.creditos = creditos; }
    public List<Estudiante> getEstudiantes() { return estudiantes; }

    @Override
    public String toString() {
        return String.format("%s (%s) - %d créditos - %d estudiantes",
                nombre, codigo, creditos, estudiantes.size());
    }
}