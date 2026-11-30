package amazonlocker.strategy;

import amazonlocker.builder.ArbolLockerBuilder;
import amazonlocker.builder.DirectorLocker;
import amazonlocker.composite.Casillero;
import amazonlocker.composite.CentroReparto;
import amazonlocker.composite.Columna;
import amazonlocker.composite.ElementoLocker;
import amazonlocker.composite.Tamano;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EstrategiaAsignacionTest {

    /** Red con dos taquillas estándar: T1 y T2 (4 pequeños, 3 medianos, 2 grandes cada una). */
    private ElementoLocker red;

    @BeforeEach
    void setUp() {
        ArbolLockerBuilder builder = new ArbolLockerBuilder();
        new DirectorLocker(builder).construirRed("Red León", "Campus", "Estación");
        red = builder.getResultado();
    }

    // ---------------- Context ----------------

    @Test
    void elCentroUsaPrimerLibrePorDefecto() {
        assertInstanceOf(AsignacionPrimerLibre.class, new CentroReparto().getEstrategia());
    }

    @Test
    void noAdmiteEstrategiaNula() {
        assertThrows(IllegalArgumentException.class, () -> new CentroReparto(null));
        assertThrows(IllegalArgumentException.class, () -> new CentroReparto().setEstrategia(null));
    }

    @Test
    void laEstrategiaSeCambiaEnTiempoDeEjecucion() {
        CentroReparto centro = new CentroReparto();
        assertEquals("T1-A1", centro.asignarPaquete(red, "P1", Tamano.PEQUENO).getId());

        centro.setEstrategia(new AsignacionEquilibrada());
        assertEquals("T2-A1", centro.asignarPaquete(red, "P2", Tamano.PEQUENO).getId());
    }

    @Test
    void laEstrategiaSoloEligeNoDeposita() {
        Casillero elegido = new AsignacionPrimerLibre().elegirCasillero(red, Tamano.GRANDE);
        assertTrue(elegido.estaLibre());
        assertEquals(18, red.getCasillerosLibres());
    }

    // ---------------- Primer libre ----------------

    @Test
    void primerLibreLlenaLaPrimeraTaquilla() {
        CentroReparto centro = new CentroReparto(new AsignacionPrimerLibre());
        assertEquals("T1-C1", centro.asignarPaquete(red, "P1", Tamano.GRANDE).getId());
        assertEquals("T1-C2", centro.asignarPaquete(red, "P2", Tamano.GRANDE).getId());
        assertEquals("T2-C1", centro.asignarPaquete(red, "P3", Tamano.GRANDE).getId());
    }

    @Test
    void primerLibreNoUsaOtroTamano() {
        Columna columna = new Columna("Col");
        columna.add(new Casillero("G1", Tamano.GRANDE));
        assertNull(new AsignacionPrimerLibre().elegirCasillero(columna, Tamano.PEQUENO));
    }

    // ---------------- Tamaño superior ----------------

    @Test
    void tamanoSuperiorPrefiereElTamanoExacto() {
        assertEquals("T1-A1", new AsignacionTamanoSuperior().elegirCasillero(red, Tamano.PEQUENO).getId());
    }

    @Test
    void tamanoSuperiorSubeDeTamanoSiNoHayHueco() {
        Columna columna = new Columna("Col");
        Casillero p1 = new Casillero("P1", Tamano.PEQUENO);
        Casillero g1 = new Casillero("G1", Tamano.GRANDE);
        columna.add(p1);
        columna.add(g1);
        p1.depositar("X");

        EstrategiaAsignacion estrategia = new AsignacionTamanoSuperior();
        assertSame(g1, estrategia.elegirCasillero(columna, Tamano.PEQUENO));
        assertSame(g1, estrategia.elegirCasillero(columna, Tamano.MEDIANO));
    }

    @Test
    void tamanoSuperiorNuncaBajaDeTamano() {
        Columna columna = new Columna("Col");
        columna.add(new Casillero("P1", Tamano.PEQUENO));
        assertNull(new AsignacionTamanoSuperior().elegirCasillero(columna, Tamano.GRANDE));
    }

    // ---------------- Equilibrada ----------------

    @Test
    void equilibradaAlternaEntreTaquillas() {
        CentroReparto centro = new CentroReparto(new AsignacionEquilibrada());
        assertEquals("T1-A1", centro.asignarPaquete(red, "P1", Tamano.PEQUENO).getId());
        assertEquals("T2-A1", centro.asignarPaquete(red, "P2", Tamano.PEQUENO).getId());
        assertEquals("T1-A2", centro.asignarPaquete(red, "P3", Tamano.PEQUENO).getId());
        assertEquals("T2-A2", centro.asignarPaquete(red, "P4", Tamano.PEQUENO).getId());
    }

    @Test
    void equilibradaEligeLaTaquillaMenosOcupada() {
        CentroReparto centro = new CentroReparto(new AsignacionEquilibrada());
        ElementoLocker t1 = red.getHijo(0);
        centro.asignarPaquete(t1, "P1", Tamano.PEQUENO);     // T1 algo ocupada
        assertEquals("T2-C1", centro.asignarPaquete(red, "P2", Tamano.GRANDE).getId());
    }

    @Test
    void equilibradaDevuelveNullSiNoHayHueco() {
        CentroReparto centro = new CentroReparto(new AsignacionEquilibrada());
        for (int i = 0; i < 4; i++) {
            assertNotNull(centro.asignarPaquete(red, "G" + i, Tamano.GRANDE));
        }
        assertNull(centro.asignarPaquete(red, "G4", Tamano.GRANDE));
    }

    @Test
    void equilibradaFuncionaSobreUnCasilleroSuelto() {
        Casillero suelto = new Casillero("S1", Tamano.MEDIANO);
        assertSame(suelto, new AsignacionEquilibrada().elegirCasillero(suelto, Tamano.MEDIANO));
    }
}
