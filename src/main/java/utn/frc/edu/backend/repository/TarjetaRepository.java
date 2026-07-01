package utn.frc.edu.backend.repository;

import jakarta.persistence.EntityManager;
import utn.frc.edu.backend.domain.Tarjeta;
import utn.frc.edu.backend.util.JPAUtil;

import java.util.Optional;

public class TarjetaRepository {
    public Optional<Tarjeta> getTarjeta(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Tarjeta tarjeta = em.find(Tarjeta.class, id);
            return Optional.ofNullable(tarjeta);
        } finally {
            em.close();
        }
    }

}
