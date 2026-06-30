package utn.frc.edu.backend.repository;

import jakarta.persistence.EntityManager;
import utn.frc.edu.backend.domain.Consumo;
import utn.frc.edu.backend.util.JPAUtil;

import java.util.List;
import java.util.Optional;

public class ConsumoRepository {
    public List<Consumo> findByTarjetaAndPeriodo(Long idTarjeta, int anio, int mes) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = "SELECT c FROM Consumo c " +
                    "WHERE c.tarjeta.id = :idTarjeta " +
                    "AND c.anio = :anio " +
                    "AND c.mes = :mes";

            return em.createQuery(jpql, Consumo.class)
                    .setParameter("idTarjeta", idTarjeta)
                    .setParameter("anio", anio)
                    .setParameter("mes", mes)
                    .getResultList();
        } finally {
            em.close(); // Garantiza el cierre del EntityManager
        }
    }




}
