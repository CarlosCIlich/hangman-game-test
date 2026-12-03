package co.edu.univalle.poe.mvc.controller;

import co.edu.univalle.poe.mvc.model.EstadoArchivo;
import co.edu.univalle.poe.mvc.model.GestorArchivos;
import co.edu.univalle.poe.mvc.model.InfoJugador;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

import java.util.Collections;
import java.util.List;

/**
 * Controlador encargado de gestionar la vista del historial de partidas.
 * Carga los registros almacenados y los muestra en la tabla del mas reciente
 * al mas antiguo, o presenta un aviso si ocurre un error o no hay datos.
 */
public class HistorialController {

    @FXML
    private GridPane tablaHistorial;

    private final GestorArchivos gestorArchivos = new GestorArchivos();

    /**
     * Metodo de inicializacion invocado automaticamente por JavaFX al cargar la vista.
     * Ejecuta la carga inicial del historial de partidas.
     */
    @FXML
    private void initialize(){
        cargarHistorial();
    }

    /**
     * Metodo para leer los registros desde GestorArchivos y armar la tabla de historial.
     * Muestra un mensaje informativo si falla la lectura o si todavia no existen registros.
     */
    private void cargarHistorial(){
        List<InfoJugador> historial = gestorArchivos.leerHistorial();
        if (gestorArchivos.getEstado() == EstadoArchivo.CARGADO_ERROR) {
            agregarMensaje("No se pudo leer el archivo historial.txt.");
            return;
        }
        if (historial.isEmpty()) {
            agregarMensaje("Todavía no hay registros.");
            return;
        }
        Collections.reverse(historial);
        for (int i = 0; i < historial.size(); i++) {
            InfoJugador registro = historial.get(i);
            int fila = i + 1;

            agregarCelda(registro.getNombre(), 0, fila);
            agregarCelda(registro.getPalabraSecreta(), 1, fila);
            agregarCelda(registro.getResultado(), 2, fila);
            agregarCelda(String.valueOf(registro.getErrores()), 3, fila);
        }
    }

    /**
     * Metodo para crear y añadir una celda con estilo en una posicion especifica de la tabla.
     * @param texto Contenido de texto que se mostrara dentro de la celda.
     * @param columna Indice de la columna donde se ubicara la celda.
     * @param fila Indice de la fila donde se ubicara la celda.
     */
    private void agregarCelda(String texto, int columna, int fila) {
        Label celda = new Label(texto);
        celda.setWrapText(true);
        celda.setMaxWidth(Double.MAX_VALUE);
        celda.setAlignment(Pos.CENTER_LEFT);
        celda.setStyle(
                "-fx-background-color: #FFFFFF;" +
                        "-fx-text-fill: #232B3E;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 12;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #B4C0D3;" +
                        "-fx-border-radius: 8;" +
                        "-fx-border-width: 1;"
        );

        GridPane.setHgrow(celda, Priority.ALWAYS);
        tablaHistorial.add(celda, columna, fila);
    }

    /**
     * Metodo para mostrar un mensaje informativo que ocupa todo el ancho de la tabla.
     * @param texto Mensaje que se desplegara en la vista del historial.
     */
    private void agregarMensaje(String texto) {
        Label mensaje = new Label(texto);
        mensaje.setWrapText(true);
        mensaje.setMaxWidth(Double.MAX_VALUE);
        mensaje.setStyle(
                "-fx-background-color: #FFFFFF;" +
                        "-fx-text-fill: #232B3E;" +
                        "-fx-font-size: 14px;" +
                        "-fx-padding: 14 16 14 16;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: #B4C0D3;" +
                        "-fx-border-radius: 14;" +
                        "-fx-border-width: 1.5;"
        );

        GridPane.setColumnSpan(mensaje, 4);
        GridPane.setHgrow(mensaje, Priority.ALWAYS);
        tablaHistorial.add(mensaje, 0, 1);
    }

}
