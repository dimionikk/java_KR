package ua.edu.sumdu.kr.ui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import ua.edu.sumdu.kr.dao.EmployeeDao;
import ua.edu.sumdu.kr.model.Department;
import ua.edu.sumdu.kr.model.Employee;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class EmployeeForm {
    private final EmployeeDao employeeDao = new EmployeeDao();
    private final Stage stage = new Stage();
    private final Employee employee;

    private final TextField empnoField = new TextField();
    private final TextField enameField = new TextField();
    private final TextField jobField = new TextField();
    private final TextField mgrField = new TextField();
    private final DatePicker hiredatePicker = new DatePicker();
    private final TextField salField = new TextField();
    private final TextField commField = new TextField();
    private final ComboBox<Department> departmentBox = new ComboBox<>();

    public EmployeeForm(List<Department> departments, int nextEmpno) {
        this.employee = null;
        departmentBox.getItems().setAll(departments);
        empnoField.setText(String.valueOf(nextEmpno));
        stage.setTitle("Новий працівник");
    }

    public EmployeeForm(Employee employee, List<Department> departments) {
        this.employee = employee;
        departmentBox.getItems().setAll(departments);

        empnoField.setText(String.valueOf(employee.getEmpno()));
        empnoField.setDisable(true);
        enameField.setText(textOf(employee.getEname()));
        jobField.setText(textOf(employee.getJob()));
        mgrField.setText(textOf(employee.getMgr()));
        hiredatePicker.setValue(employee.getHiredate());
        salField.setText(textOf(employee.getSal()));
        commField.setText(textOf(employee.getComm()));

        if (employee.getDeptno() != null) {
            for (Department department : departments) {
                if (department.getDeptno() == employee.getDeptno()) {
                    departmentBox.setValue(department);
                }
            }
        }
        stage.setTitle("Редагування працівника");
    }

    public void showAndWait() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        grid.addRow(0, new Label("Номер:"), empnoField);
        grid.addRow(1, new Label("Ім'я:"), enameField);
        grid.addRow(2, new Label("Посада:"), jobField);
        grid.addRow(3, new Label("Номер керівника:"), mgrField);
        grid.addRow(4, new Label("Дата прийняття:"), hiredatePicker);
        grid.addRow(5, new Label("Зарплата:"), salField);
        grid.addRow(6, new Label("Комісійні:"), commField);
        grid.addRow(7, new Label("Підрозділ:"), departmentBox);

        Button saveButton = new Button("Зберегти");
        saveButton.setDefaultButton(true);
        saveButton.setOnAction(event -> save());

        Button cancelButton = new Button("Скасувати");
        cancelButton.setOnAction(event -> stage.close());

        grid.add(new HBox(10, saveButton, cancelButton), 1, 8);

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

        Employee result = buildEmployee();
        try {
            if (employee == null) {
                employeeDao.insert(result);
            } else {
                employeeDao.update(result);
            }
            stage.close();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                Messages.showError("Не вдалося зберегти працівника", "Працівник з таким номером уже існує.");
            } else if ("23503".equals(e.getSQLState())) {
                Messages.showError("Не вдалося зберегти працівника", "Керівника з таким номером не існує.");
            } else {
                Messages.showError("Не вдалося зберегти працівника", e.getMessage());
            }
        }
    }

    private String validate() {
        String empnoText = empnoField.getText().trim();
        if (!isInteger(empnoText)) {
            return "Номер працівника має бути цілим числом.";
        }
        int empno = Integer.parseInt(empnoText);
        if (empno < 1 || empno > 9999) {
            return "Номер працівника має бути від 1 до 9999.";
        }

        String ename = enameField.getText().trim();
        if (ename.isEmpty()) {
            return "Введіть ім'я.";
        }
        if (ename.length() > 20) {
            return "Ім'я не може бути довшим за 20 символів.";
        }

        String job = jobField.getText().trim();
        if (job.isEmpty()) {
            return "Введіть посаду.";
        }
        if (job.length() > 9) {
            return "Посада не може бути довшою за 9 символів.";
        }

        String mgrText = mgrField.getText().trim();
        if (!mgrText.isEmpty()) {
            if (!isInteger(mgrText)) {
                return "Номер керівника має бути цілим числом.";
            }
            if (Integer.parseInt(mgrText) == empno) {
                return "Працівник не може бути керівником сам собі.";
            }
        }

        LocalDate hiredate = hiredatePicker.getValue();
        if (hiredate == null) {
            return "Виберіть дату прийняття.";
        }
        if (hiredate.isAfter(LocalDate.now())) {
            return "Дата прийняття не може бути в майбутньому.";
        }

        String salText = salField.getText().trim();
        if (salText.isEmpty()) {
            return "Введіть зарплату.";
        }
        if (!isMoney(salText)) {
            return "Зарплата має бути числом від 0 до 99999.99, не більше двох знаків після крапки.";
        }

        String commText = commField.getText().trim();
        if (!commText.isEmpty() && !isMoney(commText)) {
            return "Комісійні мають бути числом від 0 до 99999.99, не більше двох знаків після крапки.";
        }

        Department department = departmentBox.getValue();
        if (department != null && department.getDeptno() > 99) {
            return "До підрозділу з номером більше 99 не можна додати працівника: "
                    + "у таблиці працівників номер підрозділу має не більше двох цифр.";
        }

        return null;
    }

    private Employee buildEmployee() {
        int empno = Integer.parseInt(empnoField.getText().trim());

        Integer mgr = null;
        String mgrText = mgrField.getText().trim();
        if (!mgrText.isEmpty()) {
            mgr = Integer.parseInt(mgrText);
        }

        BigDecimal sal = toMoney(salField.getText().trim());

        BigDecimal comm = null;
        String commText = commField.getText().trim();
        if (!commText.isEmpty()) {
            comm = toMoney(commText);
        }

        Integer deptno = null;
        Department department = departmentBox.getValue();
        if (department != null) {
            deptno = department.getDeptno();
        }

        return new Employee(empno, enameField.getText().trim(), jobField.getText().trim(),
                mgr, hiredatePicker.getValue(), sal, comm, deptno);
    }

    private boolean isInteger(String text) {
        try {
            Integer.parseInt(text);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isMoney(String text) {
        try {
            BigDecimal value = toMoney(text);
            return value.signum() >= 0
                    && value.scale() <= 2
                    && value.compareTo(new BigDecimal("99999.99")) <= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private BigDecimal toMoney(String text) {
        return new BigDecimal(text.replace(',', '.'));
    }

    private String textOf(Object value) {
        if (value == null) {
            return "";
        }
        return value.toString();
    }
}