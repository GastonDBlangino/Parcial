package utn.frc.edu.backend.repository;

import jakarta.persistence.EntityManager;
import utn.frc.edu.backend.domain.Consumo;
import utn.frc.edu.backend.domain.Tarjeta;
import utn.frc.edu.backend.util.JPAUtil;

import java.util.List;

public class LiquidacionRepository {

    public List<Tarjeta> getTarjetasSinLiquidacion(int anio, int mes){
        EntityManager em = JPAUtil.getEntityManager();
        try{
            String jpql = "SELECT t FROM Tarjeta t " +
                    "WHERE t.id NOT IN (" +
                    "   SELECT l.tarjeta.id FROM Liquidacion l " +
                    "   WHERE l.anio = :anio AND l.mes = :mes" +
                    ")";
            return em.createQuery(jpql, Tarjeta.class)
                    .setParameter("anio",anio)
                    .setParameter("mes", mes)
                    .getResultList();
        }finally{
            em.close();
        }
    }
}
