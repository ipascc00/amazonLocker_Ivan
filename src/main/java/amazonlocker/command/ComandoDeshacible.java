package amazonlocker.command;

/**
 * Comando que además se puede deshacer y rehacer.
 *
 * Se separa de {@link Comando} porque no todas las operaciones tienen
 * vuelta atrás (por ejemplo, mostrar el estado del locker). La consola solo
 * guarda en el historial los comandos de este tipo.
 */
public interface ComandoDeshacible extends Comando {

    /** Devuelve el receptor al estado que tenía antes de {@link #ejecutar()}. */
    void deshacer();

    /** Vuelve a aplicar la operación después de un {@link #deshacer()}. */
    void rehacer();
}
