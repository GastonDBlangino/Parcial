package utn.frc.edu.backend.repository;

import jakarta.persistence.EntityManager;
import utn.frc.edu.backend.domain.Consumo;
import utn.frc.edu.backend.domain.Cotizacion;
import utn.frc.edu.backend.domain.Liquidacion;
import utn.frc.edu.backend.domain.Tarjeta;
import utn.frc.edu.backend.util.JPAUtil;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;

public class LiquidacionRepository {

    private final ConsumoRepository consumoRepository = new ConsumoRepository();
    private final CotizacionRepository cotizacionRepository = new CotizacionRepository();
    private final TarjetaRepository tarjetaRepository = new TarjetaRepository();

    public List<Tarjeta> getTarjetasSinLiquidacion(int anio, int mes) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = "SELECT t FROM Tarjeta t " +
                    "WHERE t.id NOT IN (" +
                    "   SELECT l.tarjeta.id FROM Liquidacion l " +
                    "   WHERE l.anio = :anio AND l.mes = :mes" +
                    ")";
            return em.createQuery(jpql, Tarjeta.class)
                    .setParameter("anio", anio)
                    .setParameter("mes", mes)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Liquidacion addLiquidacion(Liquidacion liquidacion) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(liquidacion);
            em.getTransaction().commit();
            em.close();
            return liquidacion;
        } finally {
            em.getTransaction().rollback();
        }
    }

//------------------------------------------------------------------------------------------------------------
    public Liquidacion crearLiquidacion(int anio, int mes, Tarjeta tarjeta) {
        List<Consumo> consumos = consumoRepository.findByTarjetaAndPeriodo(tarjeta.getId(), anio, mes);

        float totalConsumos = 0.0f;
        float totalImpuestos = 0.0f;
        float totalDescuentos = 0.0f;

        // 3. Iterar sobre cada consumo
        for (Consumo consumo : consumos) {

            Cotizacion cotizacion = cotizacionRepository.findById(consumo.getMoneda()).orElseThrow();
            float montoEnARS = (float) (consumo.getMonto() * cotizacion.getTasaCambio());

            totalConsumos += montoEnARS;

            if ("ARS".equals(consumo.getMoneda())) {

                switch (consumo.getRubro()) {
                    case "COMBUSTIBLE":
                        float descCombustible = montoEnARS * 0.15f;
                        totalDescuentos += Math.min(descCombustible, 750f);
                        break;

                    case "SUPERMERCADO":
                        float descSuper = montoEnARS * 0.20f;
                        totalDescuentos += Math.min(descSuper, 3000f);
                        break;

                    case "RESTAURANTES":
                        if (consumo.getDia() >= 10 && consumo.getDia() <= 15) {
                            totalDescuentos += montoEnARS * 0.25f;
                        }
                        break;

                    case "OTROS":
                        totalImpuestos += montoEnARS * 0.12f;
                        break;
                }

                totalImpuestos += montoEnARS * 0.21f;

            } else {

                totalImpuestos += montoEnARS * 0.075f;
            }
        }


        float totalAPagar = totalConsumos + totalImpuestos - totalDescuentos;

        Liquidacion nuevaLiquidacion = new Liquidacion(
                tarjeta, mes, anio, totalAPagar, totalConsumos, totalImpuestos, totalDescuentos
        );

        this.addLiquidacion(nuevaLiquidacion);
        return nuevaLiquidacion;
    }

//-----------------------------------------------------------------------------------------------------------------
    public Liquidacion crearLiquidacion2(int anio, int mes, Tarjeta tarjeta) {
        List<Consumo> consumos = consumoRepository.findByTarjetaAndPeriodo(tarjeta.getId(), anio, mes);

        record CalculoParcial(float monto, float impuesto, float descuento) {
        }

        CalculoParcial totales = consumos.stream()
                .map(consumo -> {
                    // A. Conversión de moneda

                    Cotizacion cotizacion = cotizacionRepository.findById(consumo.getMoneda()).orElseThrow();
                    float montoEnARS = (float) (consumo.getMonto() * cotizacion.getTasaCambio());

                    float impuestoParcial = 0.0f;
                    float descuentoParcial = 0.0f;

                    // B. Lógica de reglas de negocio
                    if ("ARS".equals(consumo.getMoneda())) {

                        switch (consumo.getRubro()) {
                            case "COMBUSTIBLE" -> descuentoParcial = Math.min(montoEnARS * 0.15f, 750f);
                            case "SUPERMERCADO" -> descuentoParcial = Math.min(montoEnARS * 0.20f, 3000f);
                            case "RESTAURANTES" -> {
                                if (consumo.getDia() >= 10 && consumo.getDia() <= 15) {
                                    descuentoParcial = montoEnARS * 0.25f;
                                }
                            }
                            case "OTROS" -> impuestoParcial += montoEnARS * 0.12f;
                        }

                        impuestoParcial += montoEnARS * 0.21f;

                    } else {
                        impuestoParcial += montoEnARS * 0.075f;
                    }

                    return new CalculoParcial(montoEnARS, impuestoParcial, descuentoParcial);
                })

                .reduce(
                        new CalculoParcial(0f, 0f, 0f),
                        (acc, actual) -> new CalculoParcial(
                                acc.monto() + actual.monto(),
                                acc.impuesto() + actual.impuesto(),
                                acc.descuento() + actual.descuento()
                        )
                );

        float totalAPagar = totales.monto() + totales.impuesto() - totales.descuento();

        return new Liquidacion(
                tarjeta, mes, anio,
                totalAPagar, totales.monto(), totales.impuesto(), totales.descuento()
        );
    }

//------------------------------------------------------------------------------------------------------------
    public void procesarCsvLiquidaciones() {


        InputStream is = getClass().getResourceAsStream("/liquidaciones.csv");

        if (is == null) {
            throw new RuntimeException("No se encontró el archivo liquidaciones.csv en resources");
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {

            br.lines()
                    .skip(1)
                    .forEach(linea -> {

                        String[] datos = linea.split(",");

                        Long idTarjeta = Long.parseLong(datos[0].trim());
                        int mes = Integer.parseInt(datos[1].trim());
                        int anio = Integer.parseInt(datos[2].trim());

                        Tarjeta tarjeta = tarjetaRepository.getTarjeta(idTarjeta)
                                .orElseThrow(() -> new RuntimeException("La tarjeta " + idTarjeta + " no existe."));

                        Liquidacion nuevaLiq = crearLiquidacion(anio, mes, tarjeta);
                        this.save(nuevaLiq);

                        System.out.println("Liquidacion exitosa para la tarjeta: " + idTarjeta
                                + " | Total a Pagar: $" + nuevaLiq.getTotalAPagar());
                    });

        } catch (Exception e) {
            System.err.println("Error procesando el archivo CSV: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void save(Liquidacion nuevaLiq) {
        try(EntityManager em = JPAUtil.getEntityManager()) {
            em.getTransaction().begin();
            em.persist(nuevaLiq);
            em.getTransaction().commit();
        }
    }
}