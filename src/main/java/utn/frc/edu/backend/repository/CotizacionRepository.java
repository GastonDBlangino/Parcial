package utn.frc.edu.backend.repository;

import jakarta.persistence.EntityManager;
import utn.frc.edu.backend.domain.Cotizacion;
import utn.frc.edu.backend.util.JPAUtil;

import java.util.List;
import java.util.Optional;

public class CotizacionRepository {

    // Buscar por ID (en este caso, el código de tres letras de la moneda)
    public Optional<Cotizacion> findById(String moneda) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Cotizacion cotizacion = em.find(Cotizacion.class, moneda);
            return Optional.ofNullable(cotizacion);
        } finally {
            em.close(); // Siempre cerrar el EntityManager para evitar fugas de memoria
        }
    }

    // Listar todas las cotizaciones utilizando JPQL
    public List<Cotizacion> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM Cotizacion c", Cotizacion.class).getResultList();
        } finally {
            em.close();
        }
    }

    // Guardar o actualizar una cotización
    public void save(Cotizacion cotizacion) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin(); // Iniciamos transacción manualmente

            // Si ya existe en el contexto de persistencia lo actualiza (merge), sino lo inserta (persist)
            if (em.find(Cotizacion.class, cotizacion.getMoneda()) != null) {
                em.merge(cotizacion);
            } else {
                em.persist(cotizacion);
            }

            em.getTransaction().commit(); // Confirmamos los cambios
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback(); // Si falla, volvemos atrás para no corromper la DB
            }
            throw e;
        } finally {
            em.close();
        }
    }
}