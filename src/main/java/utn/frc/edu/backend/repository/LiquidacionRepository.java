package utn.frc.edu.backend.repository;



import jakarta.persistence.EntityManager;
import utn.frc.edu.backend.domain.Consumo;
import utn.frc.edu.backend.domain.Cotizacion;
import utn.frc.edu.backend.domain.Liquidacion;
import utn.frc.edu.backend.domain.Tarjeta;
import utn.frc.edu.backend.dto.LiquidacionDTO;
import utn.frc.edu.backend.util.JPAUtil;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;


public class LiquidacionRepository {

    private final ConsumoRepository consumoRepository;
    private final CotizacionRepository cotizacionRepository;
    private final TarjetaRepository tarjetaRepository;


    public LiquidacionRepository(ConsumoRepository consumoRepository, TarjetaRepository tarjetaRepository, CotizacionRepository cotizacionRepository) {
        this.consumoRepository   = consumoRepository;
        this.tarjetaRepository = tarjetaRepository;
        this.cotizacionRepository = cotizacionRepository;

    }
    public LiquidacionRepository(){

    }


    public List<String> getLiquidacionesPendientes(int anio, int mes) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = "SELECT t.numero FROM Tarjeta t " +
                    "WHERE t.id NOT IN (" +
                    "   SELECT l.tarjeta.id FROM Liquidacion l " +
                    "   WHERE l.anio = :anio AND l.mes = :mes" +
                    ")";
            return em.createQuery(jpql, String.class)
                    .setParameter("anio", anio)
                    .setParameter("mes", mes)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Liquidacion addLiquidacion(Liquidacion liquidacion) {
        EntityManager emLocal = JPAUtil.getEntityManager();
        try {
            emLocal.getTransaction().begin();
            emLocal.persist(liquidacion);
            emLocal.getTransaction().commit();
            return liquidacion;
        } catch (Exception e) {
            if (emLocal.getTransaction().isActive()) {
                emLocal.getTransaction().rollback();
            }
            throw e;
        } finally {
            if (emLocal.isOpen()) {
                emLocal.close();
            }
        }
    }

//------------------------------------------------------------------------------------------------------------
    public LiquidacionDTO generarLiquidacion(long idTarjeta, int anio, int mes)  {
        Tarjeta tarjeta = tarjetaRepository.getTarjeta(idTarjeta).orElseThrow();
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
                        float descSuper = montoEnARS * 0.2f;
                        totalDescuentos += Math.min(descSuper, 3000f);

                        break;

                    case "RESTAURANTES":
                        if (consumo.getDia() >= 10 && consumo.getDia() <= 15) {
                            totalDescuentos += montoEnARS * 0.25f;

                        }
                        break;

                    case "OTROS":
                        totalImpuestos += 0.12f;
                        break;


                }


            } else {

                totalImpuestos += 0.075f;
            }
        }

        float totalAPagar = totalConsumos + totalImpuestos - totalDescuentos;
        totalAPagar = Math.round(totalAPagar * 100.0f) / 100.0f;
        System.out.println("totalAPaeqweweqewqgar = " + totalAPagar);
        Liquidacion nuevaLiquidacion = new Liquidacion(
                tarjeta, mes, anio, totalAPagar, totalConsumos, totalImpuestos, totalDescuentos
        );

        this.addLiquidacion(nuevaLiquidacion);

        LiquidacionDTO dto = new LiquidacionDTO(nuevaLiquidacion);
        System.out.println("totalAPaeqweweqewqgar2⅔22222 = " + totalAPagar);
        return dto;
    }

//-----------------------------------------------------------------------------------------------------------------
    public Liquidacion crearLiquidacion2(int anio, int mes, Tarjeta tarjeta) {
        List<Consumo> consumos = consumoRepository.findByTarjetaAndPeriodo(tarjeta.getId(), anio, mes);

        record CalculoParcial(float monto, float impuesto, float descuento) {
        }

        CalculoParcial totales = consumos.stream()
                .map(consumo -> {
                    // A. Conversión de moneda

                    Cotizacion cot = cotizacionRepository.findById(consumo.getMoneda()).orElseThrow();
                    float montoEnARS = (float) (consumo.getMonto() * cot.getTasaCambio());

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
    public List<LiquidacionDTO> liquidarLote(String rutaArchivo) throws IOException {

        InputStream is = getClass().getResourceAsStream("/liquidaciones.csv");

        if (is == null) {
            throw new RuntimeException("No se encontró el archivo liquidaciones.csv en resources");
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {

            return br.lines()
                    .skip(1)
                    .map(linea -> {

                        String[] datos = linea.split(";");

                        Long idTarjeta = Long.parseLong(datos[0].trim());
                        int mes = Integer.parseInt(datos[1].trim());
                        int anio = Integer.parseInt(datos[2].trim());

                        Tarjeta tarjeta = tarjetaRepository.getTarjeta(idTarjeta)
                                .orElseThrow(() -> new RuntimeException("La tarjeta " + idTarjeta + " no existe."));

                        LiquidacionDTO nuevaLiq = generarLiquidacion(tarjeta.getId(), anio, mes );


                        System.out.println("Liquidacion exitosa para la tarjeta: " + idTarjeta
                                + " | Total a Pagar: $" + nuevaLiq.getTotalAPagar());

                        return nuevaLiq;
                    })
                    .toList();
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