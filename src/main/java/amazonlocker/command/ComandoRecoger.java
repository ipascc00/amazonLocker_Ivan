package amazonlocker.command;

import amazonlocker.composite.Casillero;
import amazonlocker.composite.CentroReparto;
import amazonlocker.composite.ElementoLocker;

/**
 * Rol CONCRETE COMMAND del patrón Command: el cliente recoge su paquete
 * tecleando el código en la pantalla de la taquilla.
 *
 * Receptores: el {@link CentroReparto} localiza el casillero que tiene el
 * paquete y el {@link Casillero} lo retira.
 *
 * Undo: guarda el casillero y el código, y vuelve a depositar el paquete
 * (por ejemplo, si el cliente se equivocó de paquete y lo devuelve).
 * Redo: lo retira otra vez del mismo casillero.
 */
public class ComandoRecoger implements ComandoDeshacible {

    private final CentroReparto centro;
    private final ElementoLocker zona;
    private final String codigoPaquete;

    private Casillero casillero;   // estado guardado para undo/redo

    public ComandoRecoger(CentroReparto centro, ElementoLocker zona, String codigoPaquete) {
        if (centro == null || zona == null || codigoPaquete == null) {
            throw new IllegalArgumentException("Centro, zona y código son obligatorios");
        }
        this.centro = centro;
        this.zona = zona;
        this.codigoPaquete = codigoPaquete;
    }

    @Override
    public void ejecutar() {
        if (casillero != null) {
            throw new IllegalStateException("El comando ya se ha ejecutado");
        }
        Casillero encontrado = centro.localizarPaquete(zona, codigoPaquete);
        if (encontrado == null) {
            throw new IllegalArgumentException("El paquete " + codigoPaquete + " no está en " + zona.getId());
        }
        encontrado.retirar();
        casillero = encontrado;
    }

    @Override
    public void deshacer() {
        comprobarEjecutado();
        casillero.depositar(codigoPaquete);   // falla si el casillero se ha vuelto a ocupar
    }

    @Override
    public void rehacer() {
        comprobarEjecutado();
        if (!codigoPaquete.equals(casillero.getPaquete())) {
            throw new IllegalStateException("El paquete " + codigoPaquete + " ya no está en " + casillero.getId());
        }
        casillero.retirar();
    }

    /** Casillero del que se recogió el paquete ({@code null} si aún no se ha ejecutado). */
    public Casillero getCasillero() {
        return casillero;
    }

    @Override
    public String getDescripcion() {
        return "Recoger " + codigoPaquete + (casillero != null ? " de " + casillero.getId() : "");
    }

    private void comprobarEjecutado() {
        if (casillero == null) {
            throw new IllegalStateException("El comando no se ha ejecutado");
        }
    }
}
