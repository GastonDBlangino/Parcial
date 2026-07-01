package utn.frc.edu.backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;



@Entity
@Table(name = "COTIZACIONES")
public class Cotizacion {

    @Id
    @Column(name = "MONEDA", length = 3)
    private String moneda; // Ej: "USD", "ARS", "EUR"

    @Column(name = "TASA_CAMBIO", nullable = false)
    private Double tasaCambio;

    public Cotizacion() {}
    public Cotizacion(String moneda, Double tasaCambio) {
        this.moneda = moneda;
        this.tasaCambio = tasaCambio;
    }
    public String getMoneda() {
        return moneda;
    }
    public void setMoneda(String moneda) {
        this.moneda = moneda;
    }
    public Double getTasaCambio() {
        return tasaCambio;
    }
    public void setTasaCambio(Double tasaCambio) {
        this.tasaCambio = tasaCambio;
    }
}