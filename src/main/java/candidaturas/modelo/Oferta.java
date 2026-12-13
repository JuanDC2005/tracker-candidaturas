package candidaturas.modelo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Candidatura a una oferta de empleo. Desde la v2 la empresa es un objeto.
 */
@Entity
@Table(name = "oferta")
public class Oferta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String titulo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_empresa", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, length = 20)
    private String estado;

    private LocalDate fechaPostulacion;

    @Column(length = 500)
    private String enlace;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    private Double salario;

    /** Entrevistas de la oferta. Si se borra la oferta se borran tambien. */
    @OneToMany(mappedBy = "oferta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Entrevista> entrevistas = new ArrayList<>();

    /** Notas de la oferta. Con cascade ALL se guardan y se borran junto con ella. */
    @OneToMany(mappedBy = "oferta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Nota> notas = new ArrayList<>();

    public Oferta() {}

    public Oferta(Integer id, String titulo, Empresa empresa, String estado, LocalDate fechaPostulacion,
                  String enlace, String descripcion, Double salario) {
        this.id = id;
        this.titulo = titulo;
        this.empresa = empresa;
        this.estado = estado;
        this.fechaPostulacion = fechaPostulacion;
        this.enlace = enlace;
        this.descripcion = descripcion;
        this.salario = salario;
    }

    public Integer getId() { return id; }
    public String getTitulo() { return titulo; }
    public Empresa getEmpresa() { return empresa; }
    public String getEstado() { return estado; }
    public LocalDate getFechaPostulacion() { return fechaPostulacion; }
    public String getEnlace() { return enlace; }
    public String getDescripcion() { return descripcion; }
    public Double getSalario() { return salario; }
    public List<Entrevista> getEntrevistas() { return entrevistas; }
    public List<Nota> getNotas() { return notas; }

    public void setId(Integer id) { this.id = id; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public void setEmpresa(Empresa empresa) { this.empresa = empresa; }
    public void setEstado(String estado) { this.estado = estado; }
    public void setFechaPostulacion(LocalDate fechaPostulacion) { this.fechaPostulacion = fechaPostulacion; }
    public void setEnlace(String enlace) { this.enlace = enlace; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public void setSalario(Double salario) { this.salario = salario; }

    /**
     * Anade una nota y la enlaza con esta oferta, para que los dos lados coincidan.
     *
     * @param nota nota nueva
     */
    public void addNota(Nota nota) {
        nota.setOferta(this);
        notas.add(nota);
    }

    /**
     * Nombre de la empresa, para mostrarlo en la tabla.
     *
     * @return nombre de la empresa o cadena vacia
     */
    public String getNombreEmpresa() {
        return empresa != null ? empresa.getNombre() : "";
    }

    @Override
    public String toString() {
        return "[" + id + "] " + titulo + " en " + getNombreEmpresa() + " | Estado: " + estado;
    }
}
