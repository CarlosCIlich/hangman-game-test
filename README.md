# Hangman – El Ahorcado

Aplicación de escritorio del juego *El Ahorcado*, desarrollada en Java con JavaFX y organizada bajo la arquitectura M-V-C.

El proyecto fue realizado como parte del Miniproyecto 2 de la asignatura Fundamentos de Programación 
Orientada a Eventos (FPOE) de la Universidad del Valle.

## Características

- Inicio de partidas mediante validación del nombre del jugador.
- Selección aleatoria de palabras desde "palabras.txt".
- Ingreso de letras directamente desde el teclado.
- Validación de letras repetidas e inválidas.
- Límite de seis errores por partida.
- Animaciones de video según el progreso del juego.
- Música de fondo con control de volumen.
- Registro automático de victorias y derrotas en "historial.txt".
- Consulta del historial de partidas anteriores.
- Ventana de ayuda con instrucciones del juego.

## Arquitectura MVC

El proyecto separa sus responsabilidades en tres componentes:

- *Modelo:* contiene la lógica del juego, la representación del jugador, los estados de partida y la gestión de archivos.
- *Vista:* construida con JavaFX y archivos FXML, define la interfaz gráfica y sus diferentes ventanas.
- *Controlador:* gestiona los eventos de la interfaz y comunica las acciones del usuario con el modelo.

## Herramientas

- Java
- JavaFX
- FXML
- Archivos de texto para almacenamiento de palabras e historial

## Documentación

El proyecto cuenta con documentación técnica generada mediante JavaDoc, disponible para consulta en la carpeta docs/javadoc.
Para visualizarla, abre el archivo index.html ubicado en dicha carpeta desde un navegador web.

## Archivos de texto para persistencia:

- "palabras.txt": contiene el banco de palabras utilizado para iniciar las partidas.
- "historial.txt": almacena los resultados de las partidas en el formato "nombre,palabra,resultado,errores".
