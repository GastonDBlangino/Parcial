package utn.frc.edu.backend.repository;

import jakarta.persistence.EntityManager;
import utn.frc.edu.backend.domain.Tarjeta;
import utn.frc.edu.backend.util.JPAUtil;

public class TrajetaRepository {
    public Tarjeta getTarjeta(String id){
        EntityManager em = JPAUtil.getEntityManager();
        return em.find(Tarjeta.class, id);
    }

}
