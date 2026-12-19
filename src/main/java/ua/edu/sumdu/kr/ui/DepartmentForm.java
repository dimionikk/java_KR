package ua.edu.sumdu.kr.ui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import ua.edu.sumdu.kr.dao.DepartmentDao;
import ua.edu.sumdu.kr.model.Department;

import java.sql.SQLException;

public class DepartmentForm {
    private final DepartmentDao departmentDao = new DepartmentDao();
    private final Stage stage = new Stage();
    private final Department department;

    private final TextField deptnoField = new TextField();
    private final TextField dnameField = new TextField();
    private final TextField locField = new TextField();

    public DepartmentForm() {
        this.department = null;
        stage.setTitle("Новий підрозділ");
    }

    public DepartmentForm(Department department) {
        this.department = department;
        deptnoField.setText(String.valueOf(department.getDeptno()));
        deptnoField.setDisable(true);
        dnameField.setText(textOf(department.getDname()));
        locField.setText(textOf(department.getLoc()));
        stage.setTitle("Редагування підрозділу");
    }

    public void showAndWait() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        grid.addRow(0, new Label("Номер:"), deptnoField);
        grid.addRow(1, new Label("Назва:"), dnameField);
        grid.addRow(2, new Label("Місто:"), locField);

        Button saveButton = new Button("Зберегти");
        saveButton.setDefaultButton(true);
        saveButton.setOnAction(event -> save());

        Button cancelButton = new Button("Скасувати");
        cancelButton.setOnAction(event -> stage.close());

        grid.add(new HBox(10, saveButton, cancelButton), 1, 3);

        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setScene(new Scene(grid));
        stage.showAndWait();
    }

    private void save() {
        String error = validate();
        if (error != null) {
            Messages.showError("Некоректні дані", error);
            return;
        }

        int deptno = Integer.parseInt(deptnoField.getText().trim());
        String loc = locField.getText().trim();
        if (loc.isEmpty()) {
            loc = null;
        }
        Department result = new Department(deptno, dnameField.getText().trim(), loc);

        try {
            if (department == null) {
                departmentDao.insert(result);
            } else {
                departmentDao.update(result);
            }
            stage.close();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                Messages.showError("Не вдалося зберегти підрозділ", "Підрозділ з таким номером або назвою вже існує.");
            } else {
                Messages.showError("Не вдалося зберегти підрозділ", e.getMessage());
            }
        }
    }

    private String validate() {
        String deptnoText = deptnoField.getText().trim();
        int deptno;
        try {
            deptno = Integer.parseInt(deptnoText);
        } catch (NumberFormatException e) {
            return "Номер підрозділу має бути цілим числом.";
        }
        if (department == null && (deptno < 1 || deptno > 99)) {
            return "Номер нового підрозділу має бути від 1 до 99: "
                    + "у таблиці працівників номер підрозділу має не більше двох цифр.";
        }

        String dname = dnameField.getText().trim();
        if (dname.isEmpty()) {
            return "Введіть назву підрозділу.";
        }
        if (dname.length() > 14) {
            return "Назва не може бути довшою за 14 символів.";
        }

        String loc = locField.getText().trim();
        if (loc.length() > 13) {
            return "Місто не може бути довшим за 13 символів.";
        }

        return null;
    }

    private String textOf(Object value) {
        if (value == null) {
            return "";
        }
        return value.toString();
    }
}