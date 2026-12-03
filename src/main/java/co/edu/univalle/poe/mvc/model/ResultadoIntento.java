package co.edu.univalle.poe.mvc.model;

/**
 * Enumeracion que representa los posibles resultados al evaluar una letra ingresada por el jugador.
 */
public enum ResultadoIntento {
    /** El caracter ingresado no corresponde a una letra valida (a-z, ñ). */
    LETRA_INVALIDA,
    /** La letra ya habia sido probada anteriormente en la partida actual. */
    LETRA_REPETIDA,
    /** La letra esta en la palabra secreta, pero aun faltan letras por descubrir. */
    LETRA_CORRECTA,
    /** La letra no esta en la palabra secreta y suma un error. */
    LETRA_INCORRECTA,
    /** La letra fue correcta y permitio completar toda la palabra secreta. */
    PALABRA_COMPLETADA
}
