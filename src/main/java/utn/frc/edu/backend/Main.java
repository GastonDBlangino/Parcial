package utn.frc.edu.backend;

import utn.frc.edu.backend.domain.Cotizacion;
import utn.frc.edu.backend.repository.CotizacionRepository;
import utn.frc.edu.backend.util.JPAUtil;

import java.util.List;
import java.util.Optional;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Iniciando Aplicación e Inicializando Base de Datos ===");

        // Al interactuar por primera vez con JPAUtil, Hibernate leerá el persistence.xml,
        // ejecutará schema.sql (drop-and-create) y cargará data.sql automáticamente.
        CotizacionRepository repository = new CotizacionRepository();

        // 1. Probar la lectura de los datos precargados por tu data.sql
        System.out.println("\n--- Leyendo cotizaciones iniciales de data.sql ---");
        List<Cotizacion> cotizacionesIniciales = repository.findAll();
        cotizacionesIniciales.forEach(c ->
                System.out.println("Moneda: " + c.getMoneda() + " | Tasa: " + c.getTasaCambio())
        );

        // 2. Buscar una cotización específica (Ej: el Dólar)
        System.out.println("\n--- Buscando la cotización del USD ---");
        Optional<Cotizacion> usd = repository.findById("USD");
        usd.ifPresent(c -> System.out.println("Encontrado: " + c.getMoneda() + " vale " + c.getTasaCambio() + " ARS."));

        // 3. Insertar una nueva cotización en caliente
        System.out.println("\n--- Insertando una nueva moneda (GBP - Libra Esterlina) ---");
        Cotizacion libra = new Cotizacion("GBP", 1850.00);
        repository.save(libra);

        // 4. Verificar que se haya guardado correctamente
        Optional<Cotizacion> gbpGuardada = repository.findById("GBP");
        gbpGuardada.ifPresent(c -> System.out.println("Verificación exitosa: " + c.getMoneda() + " guardada con tasa " + c.getTasaCambio()));

        // Al finalizar cerramos la fábrica de conexiones
        JPAUtil.close();
        System.out.println("\n=== Aplicación Finalizada de forma segura ===");
    }
}
