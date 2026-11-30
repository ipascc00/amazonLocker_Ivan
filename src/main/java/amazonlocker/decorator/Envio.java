package amazonlocker.decorator;

import amazonlocker.composite.Tamano;

/**
 * Rol COMPONENT del patrón Decorator.
 *
 * Interfaz sencilla de un envío a un Amazon Locker. Tanto el envío básico
 * como los servicios extra (seguro, custodia ampliada, aviso por SMS)
 * la implementan, así el centro de reparto trata igual un envío decorado
 * que uno sin decorar.
 */
public interface Envio {

    String getCodigo();

    Tamano getTamano();

    /** Descripción del envío con todos los servicios contratados. */
    String getDescripcion();

    /** Coste total en euros. */
    double getCoste();

    /** Días que el paquete se guarda en el casillero antes de devolverlo. */
    int getDiasCustodia();
}
