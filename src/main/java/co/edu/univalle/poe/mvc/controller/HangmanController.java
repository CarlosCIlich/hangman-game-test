package co.edu.univalle.poe.mvc.controller;


import co.edu.univalle.poe.mvc.HelloApplication;
import co.edu.univalle.poe.mvc.model.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import javafx.animation.PauseTransition;
import javafx.scene.media.MediaView;
import javafx.stage.Stage;
import javafx.util.Duration;

public class HangmanController {

    @FXML
    public VBox root;
    @FXML
    public TextField textFieldNombreJugador;
    @FXML
    public Button btnNuevaPartida;
    @FXML
    public HBox hboxCasillasLetras;
    @FXML
    public Label lblEstadoPalabra;
    @FXML
    public Label lblIntentos;
    @FXML
    public Label Intentostext;
    @FXML
    public Button btnVerHistorial;
    @FXML
    public HBox hboxHistorial;
    @FXML
    private MediaView mediaAhorcado;
    @FXML
    private Slider sliderVolumen;

    private boolean animandoFallo = false;

    private MediaPlayer videoPlayer;

    private MediaPlayer mediaPlayer;
    private Label lblMensajeAyuda;
    private String estiloOriginal;
    private PauseTransition timeoutAnimacion;
    private int videoToken = 0;

    private static final String ESTILO_CASILLA_VACIA =
            "-fx-min-width: 46px; -fx-min-height: 52px; -fx-background-color: #FFFFFF; " +
                    "-fx-background-radius: 11; -fx-border-color: #3B465E; -fx-border-width: 2; -fx-border-radius: 11;";

    private static final String ESTILO_CASILLA_REVELADA =
            "-fx-min-width: 46px; -fx-min-height: 52px; -fx-background-color: #DCE3F2; " +
                    "-fx-text-fill: #232B3E; -fx-font-size: 22px; -fx-font-weight: bold; " +
                    "-fx-background-radius: 11; -fx-border-color: #3B465E; -fx-border-width: 2; -fx-border-radius: 11;";

    private static final String ESTILO_CASILLA_VICTORIA =
            "-fx-min-width: 46px; -fx-min-height: 52px; -fx-background-color: #D4EDDA; " +
                    "-fx-text-fill: #1E6B38; -fx-font-size: 22px; -fx-font-weight: bold; " +
                    "-fx-background-radius: 11; -fx-border-color: #2E7D46; -fx-border-width: 2; -fx-border-radius: 11;";

    private static final Duration TIMEOUT_DE_CARGA = Duration.seconds(5);
    private static final Duration MARGEN_DE_FINALIZACION = Duration.millis(600);

    private GestorArchivos gestorArchivos = new GestorArchivos();
    private List<Label> casillas = new ArrayList<>();
    private Partida partida;

    @FXML
    public void initialize() {
        Intentostext.setVisible(false);
        lblIntentos.setVisible(false);
        lblMensajeAyuda = new Label();
        lblMensajeAyuda.setWrapText(true);
        lblMensajeAyuda.setMaxWidth(400);
        lblMensajeAyuda.setMinHeight(Region.USE_PREF_SIZE);
        lblMensajeAyuda.setVisible(false);
        lblMensajeAyuda.setManaged(false);
        hboxHistorial.getChildren().add(lblMensajeAyuda);
        estiloOriginal = lblEstadoPalabra.getStyle();

        root.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.addEventFilter(KeyEvent.KEY_TYPED, this::manejarTecla);
            }
        });
        // para que el usuario pueda iniciar la partida presionando enter.
        textFieldNombreJugador.setOnAction(evento -> onNuevaPartida());

        iniciarMusicaFondo();
        reproducirLoopIdle(0);
    }

    public void dibujarSiguienteParte() {
        int errores = partida.getErrores();
        if (errores <= 6 && !animandoFallo) {
            reproducirAnimacionFallo(errores);
        }
    }


    private void reproducirAnimacionFallo(int numeroFallo) {
        animandoFallo = true;
        cargarVideo("/co/edu/univalle/poe/mvc/videos/convertidos/fallo" + numeroFallo + ".mp4", false, () -> {
            animandoFallo = false;
            reproducirLoopIdle(numeroFallo); // Al acabar fallo_.mp4, pasa a idle_.mp4
        });


    }

    private void reproducirLoopIdle(int estado) {
        cargarVideo("/co/edu/univalle/poe/mvc/videos/convertidos/idle" + estado + ".mp4", true, null);
    }

    private void cargarVideo(String ruta, boolean enBucle, Runnable alTerminar) {
        // Identificamos la solicitud de reproduccion (para ignorar eventos desfasados).
        int tokenActual = ++videoToken;
        limpiarReproductor();

        // Para poder modificar su contenido utilizamos un arreglo de booleanos.
        boolean[] completado = {false};
        Runnable finalizarSeguro = () -> {
            if (completado[0] || tokenActual != videoToken) {
                return;
            }
            completado[0] = true;
            detenerTimeoutAnimacion();
            if (alTerminar != null) {
                alTerminar.run();
            }
        };

        URL recurso = getClass().getResource(ruta);
        if (recurso == null) {
            System.err.println("No se encontró el video: " + ruta);
            finalizarSeguro.run();
            return;
        }

        try {
            Media media = new Media(recurso.toExternalForm());
            MediaPlayer nuevoPlayer = new MediaPlayer(media);
            videoPlayer = nuevoPlayer;

            media.setOnError(() -> {
                System.err.println("Error cargando Media (" + ruta + "): " + media.getError());
                finalizarSeguro.run();
            });

            nuevoPlayer.setOnError(() -> {
                System.err.println("Error reproduciendo (" + ruta + "): " + nuevoPlayer.getError());
                finalizarSeguro.run();
            });

            nuevoPlayer.setOnHalted(() -> {
                System.err.println("Reproductor detenido (HALTED) en: " + ruta);
                finalizarSeguro.run();
            });

            if (enBucle) {
                nuevoPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            } else {
                nuevoPlayer.setOnEndOfMedia(finalizarSeguro);
                programarTimeoutAnimacion(TIMEOUT_DE_CARGA, finalizarSeguro);
            }

            // Esperamos a que JavaFX prepare el video para iniciar la reproduccion.
            nuevoPlayer.setOnReady(() -> {
                if (tokenActual != videoToken) {
                    return;
                }
                if (!enBucle) {
                    Duration duracion = media.getDuration();
                    if (duracion != null && !duracion.isUnknown() && !duracion.isIndefinite()) {
                        programarTimeoutAnimacion(duracion.add(MARGEN_DE_FINALIZACION), finalizarSeguro);
                    }
                }
                nuevoPlayer.play();
            });

            mediaAhorcado.setMediaPlayer(nuevoPlayer);
        } catch (Exception e) {
            System.err.println("Excepción al inicializar video (" + ruta + "): " + e.getMessage());
            finalizarSeguro.run();
        }
    }

    private void limpiarReproductor(){
        detenerTimeoutAnimacion();
        mediaAhorcado.setMediaPlayer(null);
        if (videoPlayer != null) {
            videoPlayer.setOnReady(null);
            videoPlayer.setOnEndOfMedia(null);
            videoPlayer.setOnError(null);
            videoPlayer.setOnHalted(null);
            videoPlayer.stop();
            videoPlayer.dispose();
            videoPlayer = null;
        }
    }

    private void programarTimeoutAnimacion(Duration tiempo, Runnable accion) {
        detenerTimeoutAnimacion();
        timeoutAnimacion = new PauseTransition(tiempo);
        timeoutAnimacion.setOnFinished(e -> accion.run());
        timeoutAnimacion.play();
    }

    private void detenerTimeoutAnimacion() {
        if (timeoutAnimacion != null) {
            timeoutAnimacion.stop();
            timeoutAnimacion = null;
        }
    }

    @FXML
    private void onAbrirAyuda(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/co/edu/univalle/poe/mvc/view/help-view.fxml"));
            Stage stage = new Stage();
            stage.getIcons().add(new Image(Objects.requireNonNull(
                    HelloApplication.class.getResourceAsStream("images/icon.png")
            )));
            stage.setTitle("Cómo jugar");
            stage.setScene(new Scene(loader.load()));
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            mostrarMensaje("No se pudo cargar la ventana de ayuda.", "#000000");
        }
    }

    private void iniciarMusicaFondo() {
        URL recurso = getClass().getResource("/co/edu/univalle/poe/mvc/music/backgroundmusic.mp3");
        if (recurso != null) {
            Media media = new Media(recurso.toExternalForm());
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.volumeProperty().bind(sliderVolumen.valueProperty()); //se relaciona directamente con el volumen del slider
            mediaPlayer.setOnEndOfMedia(() -> {// fuerza el reinicio desde el segundo 0 cada vez que termina la pista
                mediaPlayer.seek(Duration.ZERO);
                mediaPlayer.play();
            });

            mediaPlayer.play();
        }
    }

    @FXML
    public void onNuevaPartida() {
        String nombre = textFieldNombreJugador.getText();
        //Verificamos el nombre antes de buscar la palabra Secreta.
        try{
            new Jugador(nombre);
        } catch (IllegalArgumentException e){
            mostrarMensaje(e.getMessage(), "#000000");
            return;
        }
        String palabraSecreta;
        try {
            palabraSecreta = gestorArchivos.seleccionarPalabraAleatoria();
        } catch (IOException e) {
            mostrarMensaje("No se pudo iniciar la partida, error en palabras.txt: " + e.getMessage(), "#000000");
            return;
        }

        partida = new Partida(nombre, palabraSecreta);
        lblEstadoPalabra.setText("Palabra secreta");
        textFieldNombreJugador.setDisable(true);
        lblEstadoPalabra.setStyle(estiloOriginal);

        animandoFallo = false;
        reproducirLoopIdle(0);

        construirCasillas(palabraSecreta.length());
        lblIntentos.setVisible(true);
        Intentostext.setVisible(true);
        lblIntentos.setText(partida.getIntentosRestantes() + " de " + partida.getMaxErrores());
        actualizarColorIntentos(partida.getIntentosRestantes());
        ocultarMensaje();
        root.requestFocus();

    }

    @FXML
    public void onVerHistorial() {
        try{
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/co/edu/univalle/poe/mvc/view/record-view.fxml")
            );

            Stage stage = new Stage();
            stage.getIcons().add(new Image(Objects.requireNonNull(
                    HelloApplication.class.getResourceAsStream("images/icon.png")
            )));
            stage.setTitle("Historial de partidas");
            stage.setScene(new Scene(loader.load()));
            stage.show();
        } catch (IOException e) {
            mostrarMensaje("No se pudo cargar la ventana del historial.", "#000000");
        }
    }

    private void construirCasillas(int longitud){
        hboxCasillasLetras.getChildren().clear();
        casillas.clear();

        for(int i = 0; i < longitud; i++){
            Label casilla = new Label("");
            casilla.setAlignment(Pos.CENTER);
            casilla.setStyle(ESTILO_CASILLA_VACIA);
            casillas.add(casilla);
            hboxCasillasLetras.getChildren().add(casilla);
        }
    }

    private void mostrarMensaje(String mensaje, String color) {
        lblMensajeAyuda.setStyle("-fx-font-size: 18px;" + "-fx-text-fill: " + color + ";");
        lblMensajeAyuda.setText(mensaje);
        lblMensajeAyuda.setManaged(true);
        lblMensajeAyuda.setVisible(true);
    }

    private void ocultarMensaje() {
        lblMensajeAyuda.setVisible(false);
        lblMensajeAyuda.setManaged(false);
    }

    private void manejarTecla(KeyEvent event) {
        // Permitir al usuario escribir el nombre sin gastar intentos.
        if (textFieldNombreJugador.isFocused()) {
            return;
        }

        if (animandoFallo) {
            return;
        }

        // No realizar acciones si la partida no esta en curso.
        if (partida == null || partida.estaTerminada()) {
            return;
        }

        String entrada = event.getCharacter();
        if (entrada == null || entrada.isEmpty()) {
            return;
        }

        // Ignoramos las teclas de control.
        if (Character.isISOControl(entrada.charAt(0))) {
            return;
        }
        event.consume();

        // probamos la letra.
        ResultadoIntento resultadoIntento = partida.probarLetra(entrada);
        char letraMayus = Character.toUpperCase(entrada.charAt(0));

        switch (resultadoIntento) {

            case LETRA_CORRECTA -> {
                actualizarProgreso();
                int veces = partida.contarOcurrencias(entrada.toLowerCase(Locale.ROOT).charAt(0));
                String textoVeces = (veces == 1) ? "1 vez." : veces + " veces.";
                mostrarMensaje("La letra " + letraMayus + " aparece " + textoVeces, "#000000");
            }
            case PALABRA_COMPLETADA -> {
                actualizarProgreso();
                finalizarPartida(true);
            }
            case LETRA_INCORRECTA -> {
                lblIntentos.setText(partida.getIntentosRestantes() + " de " + partida.getMaxErrores());
                actualizarColorIntentos(partida.getIntentosRestantes());
                dibujarSiguienteParte();
                if (partida.getEstadoPartida() == EstadoPartida.PERDIDA) {
                    finalizarPartida(false);
                } else {
                    mostrarMensaje("La letra " + letraMayus + " no está en la palabra.", "#D9534F");
                }
            }
            case LETRA_REPETIDA ->
                    mostrarMensaje("Ya probaste la letra " + letraMayus + ". Tus intentos no cambian.", "#D9534F");

            case LETRA_INVALIDA ->
                    mostrarMensaje("Dato inválido ('" + entrada + "'). Ingresa solo letras (A-Z, Ñ).", "#D9534F");
        }
    }

    private void actualizarProgreso() {
        String progreso = partida.getProgresoString();

        for (int i = 0; i < progreso.length(); i++) {
            char c = progreso.charAt(i);
            Label casilla = casillas.get(i);

            if (c != '_') {
                casilla.setText(String.valueOf(Character.toUpperCase(c)));
                casilla.setStyle(ESTILO_CASILLA_REVELADA);
            }
        }
    }

    private void revelarPalabra(){
        String palabra = partida.getPalabraSecreta();

        for (int i = 0; i < palabra.length(); i++){
            Label casilla = casillas.get(i);
            casilla.setText(String.valueOf(Character.toUpperCase(palabra.charAt(i))));
            casilla.setStyle(ESTILO_CASILLA_REVELADA);
        }
    }

    private void finalizarPartida(boolean victoria){
        textFieldNombreJugador.setDisable(false);
        revelarPalabra();
        if (victoria) {
            cargarVideo("/co/edu/univalle/poe/mvc/videos/convertidos/win.mp4", true, null);

            lblEstadoPalabra.setText("¡Felicitaciones, ganaste!");
            lblEstadoPalabra.setStyle("-fx-background-color: #D4EDDA; -fx-text-fill: #1E6B38; -fx-font-size: 18px; -fx-font-weight: bold; -fx-padding: 6 28 6 28; -fx-background-radius: 16;");

            for (Label casilla : casillas) {
                casilla.setStyle(ESTILO_CASILLA_VICTORIA);
            }
        } else {
            lblEstadoPalabra.setText("¡Perdiste!");
            lblEstadoPalabra.setStyle("-fx-background-color: #F2B1B1; -fx-text-fill: #D9534F; -fx-font-size: 18px; -fx-font-weight: bold; -fx-padding: 6 28 6 28; -fx-background-radius: 16;");
        }
        String resultado = victoria ? "Victoria" : "Derrota";
        String mensajeFinal = victoria ? "¡Victoria! Descubriste la palabra: " + partida.getPalabraSecreta().toUpperCase()
                                        : "Derrota. La palabra secreta era: " + partida.getPalabraSecreta().toUpperCase();
        String color = victoria ? "#1E6B38" : "#D9534F";
        mostrarMensaje(mensajeFinal, color);

        InfoJugador registro = new InfoJugador(
                partida.getNombre(),
                partida.getPalabraSecreta(),
                resultado,
                partida.getErrores()
        );

        EstadoArchivo estadoGuardado = gestorArchivos.guardarPuntaje(registro);
        if (estadoGuardado == EstadoArchivo.GUARDADO_ERROR) {
            mostrarMensaje(mensajeFinal + " | Error: no se pudo guardar en historial.txt.", "#000000");
        }

    }

    private void actualizarColorIntentos(int restantes) {
        String colores;
        if (restantes >= 6) {
            colores = "-fx-background-color: #D4EDDA; -fx-text-fill: #1E6B38;";
        } else if (restantes >= 3) {
            colores = "-fx-background-color: #faff00; -fx-text-fill: #ce9300;";
        } else if (restantes == 2) {
            colores = "-fx-background-color: #FDEBD0; -fx-text-fill: #B95000;";
        } else {
            colores = "-fx-background-color: #FADBD8; -fx-text-fill: #B83B3B;";
        }
        lblIntentos.setStyle(colores + " -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 4 14 4 14; -fx-background-radius: 12;");
    }
}
