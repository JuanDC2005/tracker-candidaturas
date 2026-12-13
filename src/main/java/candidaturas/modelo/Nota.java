package candidaturas.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Anotacion con fecha sobre una oferta. Sustituye al campo notas que tenia Oferta en la v2.
 */
@Entity
@Table(name = "nota")
public class Nota {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_oferta", nullable = false)
    private Oferta oferta;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String contenido;

    @Column(nullable = false)
    private LocalDate fecha;

    public Nota() {}

    public Nota(Oferta oferta, String contenido, LocalDate fecha) {
        this.oferta = oferta;
        this.contenido = contenido;
        this.fecha = fecha;
    }

    public Integer getId() { return id; }
    public Oferta getOferta() { return oferta; }
    public String getContenido() { return contenido; }
    public LocalDate getFecha() { return fecha; }

    public void setId(Integer id) { this.id = id; }
    public void setOferta(Oferta oferta) { this.oferta = oferta; }
    public void setContenido(String contenido) { this.contenido = contenido; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    @Override
    public String toString() {
        return fecha + ": " + contenido;
    }
}
