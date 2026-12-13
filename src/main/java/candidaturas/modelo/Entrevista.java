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
 * Entrevista asociada a una oferta.
 */
@Entity
@Table(name = "entrevista")
public class Entrevista {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_oferta", nullable = false)
    private Oferta oferta;

    private LocalDate fecha;
    private String tipo;

    @Column(columnDefinition = "TEXT")
    private String notas;

    private String resultado;

    public Entrevista() {}

    public Entrevista(Oferta oferta, LocalDate fecha, String tipo, String notas, String resultado) {
        this.oferta = oferta;
        this.fecha = fecha;
        this.tipo = tipo;
        this.notas = notas;
        this.resultado = resultado;
    }

    public Integer getId() { return id; }
    public Oferta getOferta() { return oferta; }
    public LocalDate getFecha() { return fecha; }
    public String getTipo() { return tipo; }
    public String getNotas() { return notas; }
    public String getResultado() { return resultado; }

    public void setId(Integer id) { this.id = id; }
    public void setOferta(Oferta oferta) { this.oferta = oferta; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public void setNotas(String notas) { this.notas = notas; }
    public void setResultado(String resultado) { this.resultado = resultado; }

    @Override
    public String toString() {
        return fecha + " - " + tipo + " (" + resultado + ")";
    }
}
