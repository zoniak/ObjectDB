package Entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;

// Entidad Calificación - Demuestra relación Many-to-One
@Entity
public class Calificacion implements Serializable {
    @Id @GeneratedValue
    private Long id;

    private String asignatura;
    private double nota;

    @Temporal(TemporalType.DATE)
    private Date fecha;

    @ManyToOne
    private Estudiante estudiante;

    public Calificacion() {}

    public Calificacion(String asignatura, double nota, Date fecha) {
        this.asignatura = asignatura;
        this.nota = nota;
        this.fecha = fecha;
    }

    // Getters y Setters
    public Long getId() { return id; }
    public String getAsignatura() { return asignatura; }
    public void setAsignatura(String asignatura) { this.asignatura = asignatura; }
    public double getNota() { return nota; }
    public void setNota(double nota) { this.nota = nota; }
    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }
    public Estudiante getEstudiante() { return estudiante; }
    public void setEstudiante(Estudiante est) { this.estudiante = est; }

    @Override
    public String toString() {
        return String.format("%s: %.2f (Fecha: %tF)", asignatura, nota, fecha);
    }
}
