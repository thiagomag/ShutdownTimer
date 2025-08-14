package br.com.thiagomagdalena.shutdowntimer;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

public class ShutdownTimerApplication extends Application {
    // --- LOGGING ---
    private static void writeToLog(String message) {
        // Encontra a pasta 'home' do utilizador de forma segura
        String userHome = System.getProperty("user.home");
        Path logPath = Paths.get(userHome, "shutdowntimer_debug.log");

        try (FileWriter fw = new FileWriter(logPath.toString(), true);
             PrintWriter pw = new PrintWriter(fw)) {
            pw.println(LocalDateTime.now() + " - " + message);
        } catch (IOException e) {
            // Se isto falhar, não há muito a fazer, mas podemos imprimir para o terminal
            e.printStackTrace();
        }
    }
    // --- FIM DO LOGGING ---


    @Override
    public void start(Stage stage) {
        writeToLog("Metodo start() iniciado. Tentando carregar FXML...");
        try {
            // Usando o caminho absoluto para o FXML - esta parte está correta.
            FXMLLoader fxmlLoader = new FXMLLoader(ShutdownTimerApplication.class.getResource("/br/com/thiagomagdalena/shutdowntimer/shutdown-timer-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 320, 350);
            stage.setTitle("Shutdown Timer");
            stage.setScene(scene);
            stage.show();
            writeToLog("SUCESSO: Janela exibida.");
        } catch (Exception e) {
            // Se houver um erro a carregar o FXML, vamos registá-lo no ficheiro
            writeToLog("ERRO CRITICO no metodo start(): " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        // A primeira coisa que o programa faz é registar que começou
        writeToLog("---------------- NOVO INICIO ----------------");
        writeToLog("Metodo main() iniciado. A iniciar JavaFX com launch()...");
        launch(args);
    }
}