package utn.frc.edu.backend.domain;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "LIQUIDACIONES")
public class Liquidacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "ID_TARJETA", nullable = false)
    private Tarjeta tarjeta;

    @Column(name = "MES", nullable = false)
    private int mes;

    @Column(name = "ANIO", nullable = false)
    private int anio;

    @Column(name = "TOTAL_A_PAGAR", nullable = false)
    private Float totalAPagar;

    @Column(name = "TOTAL_CONSUMOS", nullable = false)
    private Float totalConsumos;

    @Column(name = "TOTAL_IMPUESTOS", nullable = false)
    private Float totalImpuestos;

    @Column(name = "TOTAL_DESCUENTOS", nullable = false)
    private Float totalDescuentos;

    // Constructor vacío requerido por JPA
    public Liquidacion() {
    }

    // Constructor completo sin ID
    public Liquidacion(Tarjeta tarjeta, int mes, int anio, Float totalAPagar, Float totalConsumos, Float totalImpuestos, Float totalDescuentos) {
        this.tarjeta = tarjeta;
        this.mes = mes;
        this.anio = anio;
        this.totalAPagar = totalAPagar;
        this.totalConsumos = totalConsumos;
        this.totalImpuestos = totalImpuestos;
        this.totalDescuentos = totalDescuentos;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Tarjeta getTarjeta() {
        return tarjeta;
    }

    public void setTarjeta(Tarjeta tarjeta) {
        this.tarjeta = tarjeta;
    }

    public int getMes() {
        return mes;
    }

    public void setMes(int mes) {
        this.mes = mes;
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public Float getTotalAPagar() {
        return totalAPagar;
    }

    public void setTotalAPagar(Float totalAPagar) {
        this.totalAPagar = totalAPagar;
    }

    public Float getTotalConsumos() {
        return totalConsumos;
    }

    public void setTotalConsumos(Float totalConsumos) {
        this.totalConsumos = totalConsumos;
    }

    public Float getTotalImpuestos() {
        return totalImpuestos;
    }

    public void setTotalImpuestos(Float totalImpuestos) {
        this.totalImpuestos = totalImpuestos;
    }

    public Float getTotalDescuentos() {
        return totalDescuentos;
    }

    public void setTotalDescuentos(Float totalDescuentos) {
        this.totalDescuentos = totalDescuentos;
    }

    // Métodos estándar
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Liquidacion that = (Liquidacion) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Liquidacion{" +
                "id=" + id +
                ", periodo=" + mes + "/" + anio +
                ", totalAPagar=" + totalAPagar +
                ", totalConsumos=" + totalConsumos +
                '}';
    }
}