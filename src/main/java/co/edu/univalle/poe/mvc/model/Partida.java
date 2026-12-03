package co.edu.univalle.poe.mvc.model;

import java.util.*;

/**
 * Clase encargada de gestionar la lógica y el estado de una partida del ahorcado.
 * Controla la palabra secreta, las letras probadas, el progreso del jugador,
 * la cantidad de errores cometidos y el resultado final del juego.
 */
public class Partida {

    private Set<Character> letrasProbadas;
    private EstadoPartida estadoPartida;
    private String palabraSecreta;
    private int errores;
    private Jugador jugador;
    private char[] progreso;

    private static final int MAX_ERRORES = 6;

    /**
     * Constructor para inicializar una nueva partida.
     * @param nombreJugador Nombre del jugador que participa en la partida.
     * @param palabraSecreta Palabra secreta que el jugador debe adivinar.
     * @throws IllegalArgumentException Si el nombre del jugador no es válido.
     */
    public Partida(String nombreJugador, String palabraSecreta){

        jugador = new Jugador(nombreJugador);
        errores = 0;
        estadoPartida = EstadoPartida.EN_CURSO;
        this.palabraSecreta = palabraSecreta;
        progreso = new char[this.palabraSecreta.length()];
        Arrays.fill(this.progreso, '_');
        // no permite duplicados.
        letrasProbadas = new HashSet<>();
    }

    /**
     * Metodo para evaluar una letra ingresada por el jugador y actualizar el estado de la partida.
     * @param entrada Cadena de texto con la letra ingresada.
     * @return Devuelve un valor de tipo ResultadoIntento.
     * @throws IllegalStateException Si la partida ya ha finalizado.
     */
    public ResultadoIntento probarLetra(String entrada){

        if (estaTerminada()) {
            throw new IllegalStateException("La partida ya terminó. Inicia una nueva partida.");
        }

        if (!esValida(entrada)){
            return ResultadoIntento.LETRA_INVALIDA;
        }

        char letra = entrada.toLowerCase(Locale.ROOT).charAt(0);

        if (letrasProbadas.contains(letra)){
            return ResultadoIntento.LETRA_REPETIDA;
        }

        letrasProbadas.add(letra);

        boolean acierto = false;
        //recorremos toda la palabra.
        for (int i = 0; i < palabraSecreta.length(); i++) {
            if (palabraSecreta.charAt(i) == letra) {
                //reemplazamos el indice i en progreso por la letra correspondiente.
                progreso[i] = letra;
                acierto = true;
            }
        }

        if (acierto) {
            if (palabraCompleta()) {
                estadoPartida = EstadoPartida.GANADA;
                return ResultadoIntento.PALABRA_COMPLETADA;
            }
            return ResultadoIntento.LETRA_CORRECTA;
        }

        errores++;
        if (errores >= MAX_ERRORES) {
            estadoPartida = EstadoPartida.PERDIDA;
        }

        return ResultadoIntento.LETRA_INCORRECTA;
    }

    /**
     * Metodo para verificar si la entrada corresponde a una única letra válida (a-z o ñ).
     * @param auxEntrada Cadena de texto a validar.
     * @return Devuelve true si la entrada es válida, o false en caso contrario.
     */
    public boolean esValida(String auxEntrada){
        return auxEntrada != null && auxEntrada.toLowerCase(Locale.ROOT).matches("^[a-zñ]$");
    }

    /**
     * Metodo para comprobar si la partida ya finalizó (ganada o perdida).
     * @return Devuelve true si el estado es distinto de EN_CURSO, o false si sigue activa.
     */
    public boolean estaTerminada() {
        return estadoPartida != EstadoPartida.EN_CURSO;
    }

    /**
     * Metodo para verificar si ya fueron descubiertas todas las letras de la palabra secreta.
     * @return Devuelve true si no quedan guiones bajos en el progreso, o false si faltan letras.
     */
    public boolean palabraCompleta(){
        for (char c: progreso){
            if (c == '_') {
                return false;
            }
        }
        return true;
    }

    /**
     * Metodo para contar cuántas veces aparece una letra dentro de la palabra secreta.
     * @param letra Letra a buscar en la palabra secreta.
     * @return Devuelve un entero con la cantidad de apariciones de la letra.
     */
    public int contarOcurrencias(char letra) {
        char objetivo = Character.toLowerCase(letra);
        int contador = 0;
        for (int i = 0; i < palabraSecreta.length(); i++) {
            if (palabraSecreta.charAt(i) == objetivo) {
                contador++;
            }
        }
        return contador;
    }

    /**
     * Metodo para obtener la cantidad de errores cometidos hasta el momento.
     * @return Devuelve un entero con el número de errores.
     */
    public int getErrores(){
        return errores;
    }

    /**
     * Metodo para calcular los intentos que aún le quedan al jugador.
     * @return Devuelve un entero con los intentos restantes.
     */
    public int getIntentosRestantes(){
        return MAX_ERRORES - errores;
    }

    /**
     * Metodo para obtener el conjunto de letras que el jugador ya ha probado.
     * @return Devuelve un Set de caracteres con las letras probadas.
     */
    public Set<Character> getLetrasProbadas(){
        return letrasProbadas;
    }

    /**
     * Metodo para obtener el progreso actual de la palabra en formato de texto.
     * @return Devuelve un String con las letras descubiertas y guiones bajos en las faltantes.
     */
    public String getProgresoString(){
        return new String(progreso);
    }

    /**
     * Metodo para obtener el número máximo de errores permitidos en la partida.
     * @return Devuelve un entero con el límite máximo de errores.
     */
    public int getMaxErrores(){
        return MAX_ERRORES;
    }

    /**
     * Metodo para consultar el estado actual de la partida.
     * @return Devuelve un valor de tipo EstadoPartida (EN_CURSO, GANADA o PERDIDA).
     */
    public EstadoPartida getEstadoPartida() {
        return estadoPartida;
    }

    /**
     * Metodo para obtener la palabra secreta de la partida.
     * @return Devuelve la palabra secreta de tipo String.
     */
    public String getPalabraSecreta() {
        return palabraSecreta;
    }

    /**
     * Metodo para obtener el nombre del jugador de la partida actual.
     * @return Devuelve el nombre del jugador de tipo String.
     */
    public String getNombre() {
        return jugador.getNombreJugador();
    }
}
