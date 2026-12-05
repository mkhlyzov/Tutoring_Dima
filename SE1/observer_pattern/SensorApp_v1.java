import java.util.Random;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class SensorApp {

    // -------- Sensor (subject) --------
    static class Sensor {
        private int measurement;
        private final Random random = new Random();

        public void updateMeasurement() {
            measurement = random.nextInt(70) - 25; // [-25, 35)
            System.out.println("Sensor measurement set to: " + measurement);
        }

        public int getMeasurement() {
            return measurement;
        }
    }

    // -------- SensorLog (observer) --------
    static class SensorLog {
        private final Path logPath;

        public SensorLog() {
            logPath = Paths.get("sensor.log");
            if (!Files.exists(logPath)) {
                try {
                    Files.createFile(logPath);
                } catch (IOException exception) {
                    exception.printStackTrace();
                }
            }
        }

        public void log(int measurement) {
            String line = "Sensor data received: " + measurement + System.lineSeparator();
            try {
                Files.writeString(logPath, line, StandardOpenOption.APPEND);
            } catch (IOException exception) {
                exception.printStackTrace();
            }
        }
    }

    // -------- CurrentConditionsUI (observer) --------
    // Swing equivalent of the JavaFX StackPane-based UI
    static class CurrentConditionsUI extends JFrame {
        private final JLabel label;

        public CurrentConditionsUI() {
            super("Sensor");
            label = new JLabel("Current Conditions", JLabel.CENTER);
            add(label);
            setSize(300, 200);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);
        }

        public void setText(String text) {
            SwingUtilities.invokeLater(() -> label.setText(text));
        }
    }

    // -------- SensorAlert (observer) --------
    static class SensorAlert {
        private final JFrame parent;

        public SensorAlert(JFrame parent) {
            this.parent = parent;
        }

        public void receiveSensorData(int temperature) {
            if (temperature < -20) {
                SwingUtilities.invokeLater(() -> showAlert(temperature));
            }
        }

        private void showAlert(int measurement) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Sensor data received: " + measurement,
                    "Sensor Alert - Extreme Temperature",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // -------- Main --------
    public static void main(String[] args) {
        Sensor sensor = new Sensor();
        SensorLog sensorLog = new SensorLog();
        SensorAlert alert = new SensorAlert(null);

        CurrentConditionsUI ui = new CurrentConditionsUI();
        SwingUtilities.invokeLater(() -> ui.setVisible(true));

        // Simulated sensor loop (runs off the EDT)
        Thread sensorThread = new Thread(() -> {
            while (true) {
                sensor.updateMeasurement();
                int measurement = sensor.getMeasurement();

                // Notify observers
                sensorLog.log(measurement);
                ui.setText("Current temperature: " + measurement + "\u00B0C");
                alert.receiveSensorData(measurement);

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        sensorThread.setDaemon(true);
        sensorThread.start();
    }
}