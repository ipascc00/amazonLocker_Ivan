package amazonlocker.factorymethod;

import amazonlocker.builder.ArbolLockerBuilder;
import amazonlocker.builder.DirectorLocker;
import amazonlocker.composite.Casillero;
import amazonlocker.composite.CentroReparto;
import amazonlocker.composite.Columna;
import amazonlocker.composite.ElementoLocker;
import amazonlocker.composite.Tamano;
import amazonlocker.decorator.AvisoSmsDecorator;
import amazonlocker.decorator.Envio;
import amazonlocker.decorator.EnvioBasico;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ServicioEnvioTest {

    private static final double DELTA = 1e-9;

    private CentroReparto centro;
    private ElementoLocker taquilla;

    @BeforeEach
    void setUp() {
        centro = new CentroReparto();
        ArbolLockerBuilder builder = new ArbolLockerBuilder();
        new DirectorLocker(builder).construirTaquillaEstandar("T1", "Campus");
        taquilla = builder.getResultado();
    }

    // ---------------- ConcreteCreator: estándar ----------------

    @Test
    void elServicioEstandarCreaUnEnvioBasico() {
        Envio envio = new ServicioEnvioEstandar(centro).crearEnvio("PKG-1", Tamano.MEDIANO);
        assertEquals(EnvioBasico.class, envio.getClass());
        assertEquals(2.50, envio.getCoste(), DELTA);
    }

    // ---------------- ConcreteCreator: premium ----------------

    @Test
    void elServicioPremiumCreaUnEnvioConSeguroYSms() {
        Envio envio = new ServicioEnvioPremium(centro, "600123456").crearEnvio("PKG-2", Tamano.MEDIANO);
        assertInstanceOf(AvisoSmsDecorator.class, envio);
        assertEquals("Envío PKG-2 (MEDIANO) + seguro (100,00 €) + aviso SMS".replace(",", sep()),
                envio.getDescripcion());
        assertEquals(2.50 + 2.00 + 0.25, envio.getCoste(), DELTA);
    }

    @Test
    void elServicioPremiumValidaElTelefono() {
        assertThrows(IllegalArgumentException.class, () -> new ServicioEnvioPremium(centro, "123"));
    }

    // ---------------- Creator: anOperation() usa el método factoría ----------------

    @Test
    void enviarCreaElEnvioYLoDepositaEnUnCasillero() {
        ServicioEnvio servicio = new ServicioEnvioPremium(centro, "600123456");
        Envio envio = servicio.enviar(taquilla, "PKG-3", Tamano.GRANDE);

        Casillero casillero = centro.localizarPaquete(taquilla, "PKG-3");
        assertNotNull(casillero);
        assertEquals(Tamano.GRANDE, casillero.getTamano());
        assertEquals(envio.getCodigo(), casillero.getPaquete());
    }

    @Test
    void elCreatorTrabajaIgualConCualquierServicio() {
        ServicioEnvio[] servicios = {
                new ServicioEnvioEstandar(centro), new ServicioEnvioPremium(centro, "600123456")
        };
        int n = 0;
        for (ServicioEnvio servicio : servicios) {
            servicio.enviar(taquilla, "PKG-" + n++, Tamano.PEQUENO);
        }
        assertEquals(7, taquilla.getCasillerosLibres());
    }

    @Test
    void enviarFallaSiNoHayHueco() {
        Columna columna = new Columna("C");
        columna.add(new Casillero("C1", Tamano.PEQUENO));
        ServicioEnvio servicio = new ServicioEnvioEstandar(centro);
        servicio.enviar(columna, "PKG-1", Tamano.PEQUENO);
        assertThrows(IllegalStateException.class, () -> servicio.enviar(columna, "PKG-2", Tamano.PEQUENO));
    }

    @Test
    void elServicioNecesitaUnCentro() {
        assertThrows(IllegalArgumentException.class, () -> new ServicioEnvioEstandar(null));
    }

    /** Separador decimal del locale por defecto (String.format lo usa). */
    private static String sep() {
        return String.format("%.1f", 0.5).substring(1, 2);
    }
}
