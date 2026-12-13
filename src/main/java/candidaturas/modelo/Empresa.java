package candidaturas.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Empresa a la que se han enviado candidaturas.
 */
@Entity
@Table(name = "empresa")
public class Empresa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    private String sector;
    private String web;
    private LocalDate fechaRegistro;
    /** Numero de candidaturas de la empresa. No es una columna, se calcula con un COUNT. */
    @Transient
    private int numOfertas;

    /** Ofertas de la empresa. El lado que guarda la relacion es Oferta. */
    @OneToMany(mappedBy = "empresa")
    private List<Oferta> ofertas = new ArrayList<>();

    /** Contactos que trabajan en la empresa. */
    @OneToMany(mappedBy = "empresaActual")
    private List<Contacto> contactos = new ArrayList<>();

    public Empresa() {}

    public Empresa(Integer id, String nombre, String sector, String web, LocalDate fechaRegistro) {
        this.id = id;
        this.nombre = nombre;
        this.sector = sector;
        this.web = web;
        this.fechaRegistro = fechaRegistro;
    }

    public Integer getId() { return id; }
    public String getNombre() { return nombre; }
    public String getSector() { return sector; }
    public String getWeb() { return web; }
    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public int getNumOfertas() { return numOfertas; }
    public List<Oferta> getOfertas() { return ofertas; }
    public List<Contacto> getContactos() { return contactos; }

    public void setId(Integer id) { this.id = id; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setSector(String sector) { this.sector = sector; }
    public void setWeb(String web) { this.web = web; }
    public void setFechaRegistro(LocalDate fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    public void setNumOfertas(int numOfertas) { this.numOfertas = numOfertas; }

    /**
     * Se usa para mostrar la empresa en los ComboBox.
     */
    @Override
    public String toString() {
        return nombre;
    }
}
