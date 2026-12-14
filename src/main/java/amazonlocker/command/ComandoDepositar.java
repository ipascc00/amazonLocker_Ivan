package amazonlocker.command;

import amazonlocker.composite.Casillero;
import amazonlocker.composite.CentroReparto;
import amazonlocker.composite.ElementoLocker;
import amazonlocker.composite.Tamano;

/**
 * Rol CONCRETE COMMAND del patrón Command: asignar un paquete a un casillero.
 *
 * Receptor: el {@link CentroReparto}, que elige el casillero con su
 * estrategia y deposita el paquete.
 *
 * Undo: guarda el casillero que se eligió y retira de él el paquete.
 * Redo: vuelve a depositar el paquete en ESE MISMO casillero. No se llama
 * otra vez al centro porque la estrategia podría elegir otro distinto, y
 * rehacer debe dejar exactamente el estado que había tras ejecutar.
 */
public class ComandoDepositar implements ComandoDeshacible {

    private final CentroReparto centro;
    private final ElementoLocker zona;
    private final String codigoPaquete;
    private final Tamano tamano;

    private Casillero casillero;   // estado guardado para undo/redo

    public ComandoDepositar(CentroReparto centro, ElementoLocker zona, String codigoPaquete, Tamano tamano) {
        if (centro == null || zona == null || tamano == null) {
            throw new IllegalArgumentException("Centro, zona y tamaño son obligatorios");
        }
        this.centro = centro;
        this.zona = zona;
        this.codigoPaquete = codigoPaquete;
        this.tamano = tamano;
    }

    @Override
    public void ejecutar() {
        if (casillero != null) {
            throw new IllegalStateException("El comando ya se ha ejecutado");
        }
        Casillero elegido = centro.asignarPaquete(zona, codigoPaquete, tamano);
        if (elegido == null) {
            throw new IllegalStateException("No hay casillero " + tamano + " libre en " + zona.getId());
        }
        casillero = elegido;
    }

    @Override
    public void deshacer() {
        comprobarEjecutado();
        if (!codigoPaquete.equals(casillero.getPaquete())) {
            throw new IllegalStateException("El paquete " + codigoPaquete + " ya no está en " + casillero.getId());
        }
        casillero.retirar();
    }

    @Override
    public void rehacer() {
        comprobarEjecutado();
        casillero.depositar(codigoPaquete);   // falla si alguien ha ocupado el casillero entretanto
    }

    /** Casillero donde se depositó el paquete ({@code null} si aún no se ha ejecutado). */
    public Casillero getCasillero() {
        return casillero;
    }

    @Override
    public String getDescripcion() {
        return "Depositar " + codigoPaquete + " (" + tamano + ")"
                + (casillero != null ? " en " + casillero.getId() : "");
    }

    private void comprobarEjecutado() {
        if (casillero == null) {
            throw new IllegalStateException("El comando no se ha ejecutado");
        }
    }
}
