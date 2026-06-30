package utn.frc.edu.backend.domain;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "CONSUMOS")
public class Consumo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "ID_TARJETA", nullable = false)
    private Tarjeta tarjeta;

    @Column(name = "MONTO", nullable = false)
    private Float monto;

    @Column(name = "DIA", nullable = false)
    private int dia;

    @Column(name = "MES", nullable = false)
    private int mes;

    @Column(name = "ANIO", nullable = false)
    private int anio;

    @Column(name = "RUBRO", length = 20, nullable = false)
    private String rubro;

    @Column(name = "MONEDA", length = 3, nullable = false)
    private String moneda;

    // Constructor vacío requerido por JPA
    public Consumo() {
    }

    // Constructor completo sin ID (para creación de nuevos registros)
    public Consumo(Tarjeta tarjeta, Float monto, int dia, int mes, int anio, String rubro, String moneda) {
        this.tarjeta = tarjeta;
        this.monto = monto;
        this.dia = dia;
        this.mes = mes;
        this.anio = anio;
        this.rubro = rubro;
        this.moneda = moneda;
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

    public Float getMonto() {
        return monto;
    }

    public void setMonto(Float monto) {
        this.monto = monto;
    }

    public int getDia() {
        return dia;
    }

    public void setDia(int dia) {
        this.dia = dia;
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

    public String getRubro() {
        return rubro;
    }

    public void setRubro(String rubro) {
        this.rubro = rubro;
    }

    public String getMoneda() {
        return moneda;
    }

    public void setMoneda(String moneda) {
        this.moneda = moneda;
    }

    // Métodos estándar
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Consumo consumo = (Consumo) o;
        return Objects.equals(id, consumo.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Consumo{" +
                "id=" + id +
                ", monto=" + monto +
                ", fecha=" + dia + "/" + mes + "/" + anio +
                ", rubro='" + rubro + '\'' +
                ", moneda='" + moneda + '\'' +
                '}';
    }
}