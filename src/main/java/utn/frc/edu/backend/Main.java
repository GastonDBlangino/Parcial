package utn.frc.edu.backend;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import utn.frc.edu.backend.repository.ConsumoRepository;
import utn.frc.edu.backend.repository.CotizacionRepository;
import utn.frc.edu.backend.repository.LiquidacionRepository;
import utn.frc.edu.backend.repository.TarjetaRepository;

import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {
    public static void main(String[] args) {
        Logger.getLogger("org.hibernate").setLevel(Level.OFF);
        Logger.getLogger("org.h2").setLevel(Level.OFF);
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("utn.frc.edu.backend");
        EntityManager em = emf.createEntityManager();

        CotizacionRepository cotizacionRepository = new CotizacionRepository(em);
        LiquidacionRepository liquidacionRepository = new LiquidacionRepository();
        ConsumoRepository consumoRepository = new ConsumoRepository(em);
        TarjetaRepository tarjetaRepository = new TarjetaRepository(em);

        System.out.println(cotizacionRepository.findAll());
        System.out.println(consumoRepository.findAllConsumo());

    }
}
