package Entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;

// Entidad Estudiante - Demuestra persistencia básica y relaciones
@Entity
public class Estudiante implements Serializable {
    @Id @GeneratedValue
    private Long id;

    private String nombre;
    private String apellidos;
    private String email;

    @Temporal(TemporalType.DATE)
    private Date fechaNacimiento;

    // Relación One-to-Many: Un estudiante tiene muchas calificaciones
    @OneToMany(mappedBy = "estudiante", cascade = CascadeType.ALL)
    private List<Calificacion> calificaciones = new ArrayList<>();

    // Relación Many-to-Many: Un estudiante puede estar en varios cursos
    @ManyToMany
    private List<Curso> cursos = new ArrayList<>();

    // Constructores
    public Estudiante() {}

    public Estudiante(String nombre, String apellidos, String email, Date fechaNacimiento) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
        this.fechaNacimiento = fechaNacimiento;
    }

    // Métodos de negocio
    public void agregarCalificacion(Calificacion cal) {
        calificaciones.add(cal);
        cal.setEstudiante(this);
    }

    public void inscribirEnCurso(Curso curso) {
        cursos.add(curso);
        curso.getEstudiantes().add(this);
    }

    public double calcularPromedio() {
        if (calificaciones.isEmpty()) return 0.0;
        return calificaciones.stream()
                .mapToDouble(Calificacion::getNota)
                .average()
                .orElse(0.0);
    }

    // Getters y Setters
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Date getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(Date fecha) { this.fechaNacimiento = fecha; }
    public List<Calificacion> getCalificaciones() { return calificaciones; }
    public List<Curso> getCursos() { return cursos; }

    @Override
    public String toString() {
        return String.format("%s %s (ID: %d) - Promedio: %.2f",
                nombre, apellidos, id, calcularPromedio());
    }
}
