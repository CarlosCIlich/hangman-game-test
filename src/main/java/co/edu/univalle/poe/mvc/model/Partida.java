package co.edu.univalle.poe.mvc.model;

import java.lang.reflect.Array;
import java.util.*;

public class Partida {

    private Set<Character> letrasProbadas;
    private EstadoPartida estadoPartida;
    private String palabraSecreta;
    private int errores;
    private Jugador jugador;
    private char[] progreso;

    private static final int MAX_ERRORES = 6;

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

    public boolean esValida(String auxEntrada){
        return auxEntrada != null && auxEntrada.toLowerCase(Locale.ROOT).matches("^[a-zñ]$");
    }

    public boolean estaTerminada() {
        return estadoPartida != EstadoPartida.EN_CURSO;
    }

    public boolean palabraCompleta(){
        for (char c: progreso){
            if (c == '_') {
                return false;
            }
        }
        return true;
    }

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

    public int getErrores(){
        return errores;
    }

    public int getIntentosRestantes(){
        return MAX_ERRORES - errores;
    }

    public Set<Character> getLetrasProbadas(){
        return letrasProbadas;
    }

    public String getProgresoString(){
        return new String(progreso);
    }

    public int getMaxErrores(){
        return MAX_ERRORES;
    }

    public EstadoPartida getEstadoPartida() {
        return estadoPartida;
    }

    public String getPalabraSecreta() {
        return palabraSecreta;
    }

    public String getNombre() {
        return jugador.getNombreJugador();
    }
}
