package br.com.thiagomagdalena.shutdowntimer;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.SpinnerValueFactory.IntegerSpinnerValueFactory;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.io.IOException;

public class ShutdownTimerController {

    // --- Componentes do Painel de Configuração ---
    @FXML private VBox configVBox;
    @FXML private ComboBox<String> actionComboBox;
    @FXML private Spinner<Integer> timeSpinner;
    @FXML private Button scheduleButton;
    @FXML private Label statusLabel;

    // --- Componentes do Painel do Timer ---
    @FXML private VBox timerVBox;
    @FXML private Label actionStatusLabel;
    @FXML private Label timerLabel;
    @FXML private Button cancelButton;

    // --- Variáveis de controle ---
    private Timeline timeline;
    private String scheduledAction;
    private int timeInSeconds; // <-- MUDANÇA 1: Variável para controlar o tempo restante

    @FXML
    public void initialize() {
        actionComboBox.getItems().addAll("Desligar", "Suspender");
        IntegerSpinnerValueFactory valueFactory = new IntegerSpinnerValueFactory(1, 240, 30);
        timeSpinner.setValueFactory(valueFactory);
        resetToInitialState();
    }

    @FXML
    protected void onScheduleButtonClick() {
        scheduledAction = actionComboBox.getValue();
        Integer minutes = timeSpinner.getValue();

        if (scheduledAction == null || scheduledAction.isEmpty()) {
            statusLabel.setText("Erro: Por favor, selecione uma ação.");
            return;
        }

        switchToTimerView();
        startCountdown(minutes);
    }

    private void startCountdown(int minutes) {
        actionStatusLabel.setText(scheduledAction + " em andamento...");
        timeInSeconds = minutes * 60; // Define o tempo total em segundos

        // Atualiza o label uma vez antes de iniciar, para mostrar o tempo cheio
        updateTimerLabel(timeInSeconds);

        // --- MUDANÇA 2: Lógica da Timeline corrigida ---
        timeline = new Timeline();
        timeline.setCycleCount(Timeline.INDEFINITE); // A timeline agora roda "para sempre" até mandarmos parar
        timeline.getKeyFrames().add(
                new KeyFrame(Duration.seconds(1), event -> {
                    timeInSeconds--; // Decrementa 1 segundo
                    updateTimerLabel(timeInSeconds); // Atualiza o label na tela

                    if (timeInSeconds <= 0) {
                        timeline.stop(); // Para a timeline quando o tempo acabar
                        executeScheduledAction();
                    }
                })
        );
        timeline.play();
    }

    private void executeScheduledAction() {
        try {
            // Os comandos agora são executados com tempo 0, pois o app já esperou
            if ("Desligar".equals(scheduledAction)) {
                Runtime.getRuntime().exec("shutdown /s /t 0");
            } else if ("Suspender".equals(scheduledAction)) {
                Runtime.getRuntime().exec("rundll32.exe powrprof.dll,SetSuspendState 0,1,0");
            }
        } catch (IOException e) {
            Platform.runLater(() -> {
                resetToInitialState();
                statusLabel.setText("Erro ao executar a ação final.");
            });
        }
    }

    @FXML
    protected void onCancelButtonClick() {
        if (timeline != null) {
            timeline.stop();
        }
        resetToInitialState();
    }

    private void updateTimerLabel(int totalSeconds) {
        if (totalSeconds < 0) return;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        timerLabel.setText(String.format("%02d:%02d", minutes, seconds));
    }

    private void switchToTimerView() {
        configVBox.setVisible(false);
        timerVBox.setVisible(true);
    }

    private void resetToInitialState() {
        timerVBox.setVisible(false);
        configVBox.setVisible(true);
        statusLabel.setText("Pronto para agendar.");
        timerLabel.setText("00:00");
    }
}