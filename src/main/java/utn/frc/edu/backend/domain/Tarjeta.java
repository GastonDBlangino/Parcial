package utn.frc.edu.backend.domain;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "TARJETAS")
public class Tarjeta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "NUMERO", length = 16, nullable = false, unique = true)
    private String numero;

    @Column(name = "TITULAR", length = 100, nullable = false)
    private String titular;

    @Column(name = "LIMITE_CREDITO", nullable = false)
    private Float limiteCredito;

    // Constructor vacío requerido por JPA
    public Tarjeta() {
    }

    // Constructor completo sin ID (útil para instanciar y persistir nuevas tarjetas)
    public Tarjeta(String numero, String titular, Float limiteCredito) {
        this.numero = numero;
        this.titular = titular;
        this.limiteCredito = limiteCredito;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getTitular() {
        return titular;
    }

    public void setTitular(String titular) {
        this.titular = titular;
    }

    public Float getLimiteCredito() {
        return limiteCredito;
    }

    public void setLimiteCredito(Float limiteCredito) {
        this.limiteCredito = limiteCredito;
    }

    // Métodos estándar (equals, hashCode y toString)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tarjeta tarjeta = (Tarjeta) o;
        return Objects.equals(id, tarjeta.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Tarjeta{" +
                "id=" + id +
                ", numero='" + numero + '\'' +
                ", titular='" + titular + '\'' +
                ", limiteCredito=" + limiteCredito +
                '}';
    }
}