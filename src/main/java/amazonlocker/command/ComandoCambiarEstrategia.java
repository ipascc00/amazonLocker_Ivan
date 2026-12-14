package amazonlocker.command;

import amazonlocker.composite.CentroReparto;
import amazonlocker.strategy.EstrategiaAsignacion;

/**
 * Rol CONCRETE COMMAND del patrón Command: cambiar la estrategia de
 * asignación del centro de reparto (patrón Strategy).
 *
 * Receptor: el {@link CentroReparto}.
 *
 * Undo: guarda la estrategia que había antes de ejecutar y la restaura.
 * Redo: vuelve a poner la estrategia nueva.
 */
public class ComandoCambiarEstrategia implements ComandoDeshacible {

    private final CentroReparto centro;
    private final EstrategiaAsignacion nueva;

    private EstrategiaAsignacion anterior;   // estado guardado para undo

    public ComandoCambiarEstrategia(CentroReparto centro, EstrategiaAsignacion nueva) {
        if (centro == null || nueva == null) {
            throw new IllegalArgumentException("Centro y estrategia son obligatorios");
        }
        this.centro = centro;
        this.nueva = nueva;
    }

    @Override
    public void ejecutar() {
        anterior = centro.getEstrategia();
        centro.setEstrategia(nueva);
    }

    @Override
    public void deshacer() {
        if (anterior == null) {
            throw new IllegalStateException("El comando no se ha ejecutado");
        }
        centro.setEstrategia(anterior);
    }

    @Override
    public void rehacer() {
        if (anterior == null) {
            throw new IllegalStateException("El comando no se ha ejecutado");
        }
        centro.setEstrategia(nueva);
    }

    @Override
    public String getDescripcion() {
        return "Cambiar estrategia a \"" + nueva.getNombre() + "\"";
    }
}
