package candidaturas.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Contacto profesional que trabaja en una de las empresas.
 */
@Entity
@Table(name = "contacto")
public class Contacto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false)
    private String email;

    private String telefono;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_empresa", nullable = false)
    private Empresa empresaActual;

    private String puesto;

    /** Fecha de la ultima vez que se hablo con el contacto. */
    private LocalDate fechaContacto;

    @Column(columnDefinition = "TEXT")
    private String notas;

    public Contacto() {}

    public Integer getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public String getTelefono() { return telefono; }
    public Empresa getEmpresaActual() { return empresaActual; }
    public String getPuesto() { return puesto; }
    public LocalDate getFechaContacto() { return fechaContacto; }
    public String getNotas() { return notas; }

    public void setId(Integer id) { this.id = id; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setEmail(String email) { this.email = email; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public void setEmpresaActual(Empresa empresaActual) { this.empresaActual = empresaActual; }
    public void setPuesto(String puesto) { this.puesto = puesto; }
    public void setFechaContacto(LocalDate fechaContacto) { this.fechaContacto = fechaContacto; }
    public void setNotas(String notas) { this.notas = notas; }

    @Override
    public String toString() {
        return nombre + " (" + email + ")";
    }
}
