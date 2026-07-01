package utn.frc.edu.backend;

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


        CotizacionRepository cotizacionRepository = new CotizacionRepository();
        LiquidacionRepository liquidacionRepository = new LiquidacionRepository();
        ConsumoRepository consumoRepository = new ConsumoRepository();
        TarjetaRepository tarjetaRepository = new TarjetaRepository();

        System.out.println(cotizacionRepository.findAll());
        System.out.println(consumoRepository.findAllConsumo());

    }
}
