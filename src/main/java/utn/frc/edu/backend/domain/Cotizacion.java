package utn.frc.edu.backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

@Entity
@Table(name = "COTIZACIONES")
public class Cotizacion {

    @Id
    @Column(name = "MONEDA", length = 3)
    private String moneda; // Ej: "USD", "ARS", "EUR"

    @Column(name = "TASA_CAMBIO", nullable = false)
    private Double tasaCambio;
}