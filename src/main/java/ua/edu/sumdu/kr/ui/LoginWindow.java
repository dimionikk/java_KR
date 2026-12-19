package ua.edu.sumdu.kr.ui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import ua.edu.sumdu.kr.dao.Database;

import java.sql.SQLException;

public class LoginWindow {
    private final TextField hostField = new TextField("localhost");
    private final TextField portField = new TextField("5432");
    private final TextField databaseField = new TextField("scott");
    private final TextField userField = new TextField("postgres");
    private final PasswordField passwordField = new PasswordField();

    public void show(Stage stage) {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        grid.addRow(0, new Label("Хост:"), hostField);
        grid.addRow(1, new Label("Порт:"), portField);
        grid.addRow(2, new Label("База даних:"), databaseField);
        grid.addRow(3, new Label("Користувач:"), userField);
        grid.addRow(4, new Label("Пароль:"), passwordField);

        Button connectButton = new Button("Підключитися");
        connectButton.setDefaultButton(true);
        connectButton.setOnAction(event -> connect(stage));
        grid.add(connectButton, 1, 5);

        stage.setTitle("Підключення до бази даних");
        stage.setScene(new Scene(grid));
        stage.show();
    }

    private void connect(Stage stage) {
        String host = hostField.getText().trim();
        String portText = portField.getText().trim();
        String database = databaseField.getText().trim();
        String user = userField.getText().trim();
        String password = passwordField.getText();

        if (host.isEmpty() || portText.isEmpty() || database.isEmpty() || user.isEmpty()) {
            Messages.showError("Некоректні дані", "Заповніть хост, порт, базу даних і користувача.");
            return;
        }

        int port;
        try {
            port = Integer.parseInt(portText);
        } catch (NumberFormatException e) {
            Messages.showError("Некоректні дані", "Порт має бути цілим числом.");
            return;
        }
        if (port < 1 || port > 65535) {
            Messages.showError("Некоректні дані", "Порт має бути в діапазоні від 1 до 65535.");
            return;
        }

        try {
            Database.connect(host, port, database, user, password);
        } catch (SQLException e) {
            Messages.showError("Не вдалося підключитися", e.getMessage());
            return;
        }

        new MainWindow().show(stage);
    }
}