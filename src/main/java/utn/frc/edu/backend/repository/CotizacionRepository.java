package utn.frc.edu.backend.repository;

import jakarta.persistence.EntityManager;
import utn.frc.edu.backend.domain.Cotizacion;

import java.util.List;
import java.util.Optional;

public class CotizacionRepository {
    private EntityManager em;
    public CotizacionRepository(EntityManager em) {
        this.em = em;
    }

    // Buscar por ID (en este caso, el código de tres letras de la moneda)
    public Optional<Cotizacion> findById(String moneda) {
        Cotizacion cotizacion = em.find(Cotizacion.class, moneda);
        return Optional.ofNullable(cotizacion);
    }

    // Listar todas las cotizaciones utilizando JPQL
    public List<Cotizacion> findAll() {
        return em.createQuery("SELECT c FROM Cotizacion c", Cotizacion.class).getResultList();
    }

    // Guardar o actualizar una cotización
    public void save(Cotizacion coti) {

        em.getTransaction().begin(); // Iniciamos transacción manualmente

        // Si ya existe en el contexto de persistencia lo actualiza (merge), sino lo inserta (persist)
        if (em.find(Cotizacion.class, coti.getMoneda()) != null) {
            em.merge(coti);
        } else {
            em.persist(coti);
        }

        em.getTransaction().commit(); // Confirmamos los cambios


    }
}