package utn.frc.edu.backend.repository;

import jakarta.persistence.EntityManager;
import utn.frc.edu.backend.domain.Tarjeta;

import java.util.Optional;

public class TarjetaRepository {
    private final EntityManager em;
    public TarjetaRepository(EntityManager em) {
        this.em = em;
    }
    public Optional<Tarjeta> getTarjeta(Long id) {
        Tarjeta tarjeta = em.find(Tarjeta.class, id);
        return Optional.ofNullable(tarjeta);
    }

}
