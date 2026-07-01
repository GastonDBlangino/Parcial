package utn.frc.edu.backend.repository;


import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import utn.frc.edu.backend.domain.Consumo;
import utn.frc.edu.backend.domain.Tarjeta;
import utn.frc.edu.backend.util.JPAUtil;

import java.util.List;

public class ConsumoRepository {
    private EntityManager em;
    private TarjetaRepository tarjetaRepository; // Solo declararlo acá

    public ConsumoRepository(EntityManager em) {
        this.em = em;
        this.tarjetaRepository = new TarjetaRepository(em); // Inicializarlo ACÁ
    }


    public List<Consumo> findByTarjetaAndPeriodo(Long idTarjeta, int anio, int mes) {

        String jpql = "SELECT c FROM Consumo c " +
                "WHERE c.tarjeta.id = :idTarjeta " +
                "AND c.anio = :anio " +
                "AND c.mes = :mes";

        return em.createQuery(jpql, Consumo.class)
                .setParameter("idTarjeta", idTarjeta)
                .setParameter("anio", anio)
                .setParameter("mes", mes)
                .getResultList();
    }

    public List<Consumo> findAllConsumo(){
        return em.createQuery("SELECT c FROM Consumo c", Consumo.class).getResultList();
    }

    public float sumarConsumos(Long idTarjeta, int mes) {

        try {
            String jpql = "SELECT SUM(c.monto) FROM Consumo c WHERE c.tarjeta.id = :idTarjeta AND c.mes = :mes";

            Double resultado = em.createQuery(jpql, Double.class)
                    .setParameter("idTarjeta", idTarjeta)
                    .setParameter("mes", mes)
                    .getSingleResult();

            if (resultado == null) {
                return 0.0f;
            }
            return resultado.floatValue();
        } catch (NoResultException e) {
            throw new IllegalArgumentException("No existe el consumo con el id: " + idTarjeta);
        }

    }

    public Consumo agregarConsumo(Long idTarjeta, float monto, int dia, int mes, int anio, String rubro, String moneda){
        Tarjeta tar = tarjetaRepository.getTarjeta(idTarjeta).orElseThrow();
        if ((sumarConsumos(tar.getId(), mes) + monto) < tar .getLimiteCredito()) {
            Consumo consumo = new Consumo();
            consumo.setTarjeta(tar);
            consumo.setMonto(monto);
            consumo.setDia(dia);
            consumo.setMes(mes);
            consumo.setAnio(anio);
            consumo.setRubro(rubro);
            consumo.setMoneda(moneda);

            try (EntityManager em = JPAUtil.getEntityManager()) {
                em.getTransaction().begin();
                em.persist(consumo);
                em.getTransaction().commit();
                return consumo;
            }
        }
        return null;
    }
}

