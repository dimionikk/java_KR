package ua.edu.sumdu.kr.ui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ua.edu.sumdu.kr.dao.DepartmentDao;
import ua.edu.sumdu.kr.dao.EmployeeDao;
import ua.edu.sumdu.kr.model.Department;
import ua.edu.sumdu.kr.model.Employee;

import java.sql.SQLException;

public class MainWindow {
    private final EmployeeDao employeeDao = new EmployeeDao();
    private final DepartmentDao departmentDao = new DepartmentDao();
    private final TableView<Employee> employeeTable = new TableView<>();
    private final TableView<Department> departmentTable = new TableView<>();

    public void show(Stage stage) {
        Tab employeeTab = new Tab("Працівники", createEmployeePane());
        Tab departmentTab = new Tab("Підрозділи", createDepartmentPane());
        TabPane tabPane = new TabPane(employeeTab, departmentTab);
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        stage.setTitle("Працівники та підрозділи");
        stage.setScene(new Scene(tabPane, 900, 550));
        stage.show();

        loadAll();
    }

    private VBox createEmployeePane() {
        addEmployeeColumn("Номер", "empno");
        addEmployeeColumn("Ім'я", "ename");
        addEmployeeColumn("Посада", "job");
        addEmployeeColumn("Керівник", "mgr");
        addEmployeeColumn("Дата прийняття", "hiredate");
        addEmployeeColumn("Зарплата", "sal");
        addEmployeeColumn("Комісійні", "comm");
        addEmployeeColumn("Підрозділ", "deptno");

        Button addButton = new Button("Додати");
        addButton.setOnAction(event -> addEmployee());

        Button editButton = new Button("Редагувати");
        editButton.setOnAction(event -> editEmployee());

        Button deleteButton = new Button("Видалити");
        deleteButton.setOnAction(event -> deleteEmployee());

        Button refreshButton = new Button("Оновити");
        refreshButton.setOnAction(event -> loadAll());

        HBox buttons = new HBox(10, addButton, editButton, deleteButton, refreshButton);
        VBox pane = new VBox(10, buttons, employeeTable);
        pane.setPadding(new Insets(10));
        VBox.setVgrow(employeeTable, Priority.ALWAYS);
        return pane;
    }

    private VBox createDepartmentPane() {
        addDepartmentColumn("Номер", "deptno");
        addDepartmentColumn("Назва", "dname");
        addDepartmentColumn("Місто", "loc");
        addDepartmentColumn("Кількість працівників", "employeeCount");

        Button addButton = new Button("Додати");
        addButton.setOnAction(event -> addDepartment());

        Button editButton = new Button("Редагувати");
        editButton.setOnAction(event -> editDepartment());

        Button deleteButton = new Button("Видалити");
        deleteButton.setOnAction(event -> deleteDepartment());

        Button refreshButton = new Button("Оновити");
        refreshButton.setOnAction(event -> loadAll());

        HBox buttons = new HBox(10, addButton, editButton, deleteButton, refreshButton);
        VBox pane = new VBox(10, buttons, departmentTable);
        pane.setPadding(new Insets(10));
        VBox.setVgrow(departmentTable, Priority.ALWAYS);
        return pane;
    }

    private void addEmployeeColumn(String title, String property) {
        TableColumn<Employee, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        employeeTable.getColumns().add(column);
    }

    private void addDepartmentColumn(String title, String property) {
        TableColumn<Department, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        departmentTable.getColumns().add(column);
    }

    private void loadAll() {
        loadEmployees();
        loadDepartments();
    }

    private void loadEmployees() {
        try {
            employeeTable.getItems().setAll(employeeDao.findAll());
        } catch (SQLException e) {
            Messages.showError("Не вдалося завантажити працівників", e.getMessage());
        }
    }

    private void loadDepartments() {
        try {
            departmentTable.getItems().setAll(departmentDao.findAll());
        } catch (SQLException e) {
            Messages.showError("Не вдалося завантажити підрозділи", e.getMessage());
        }
    }

    private void addEmployee() {
        try {
            EmployeeForm form = new EmployeeForm(departmentDao.findAll(), employeeDao.nextEmpno());
            form.showAndWait();
            loadAll();
        } catch (SQLException e) {
            Messages.showError("Не вдалося відкрити форму", e.getMessage());
        }
    }

    private void editEmployee() {
        Employee selected = employeeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Messages.showError("Працівника не вибрано", "Виберіть працівника в таблиці.");
            return;
        }
        try {
            EmployeeForm form = new EmployeeForm(selected, departmentDao.findAll());
            form.showAndWait();
            loadAll();
        } catch (SQLException e) {
            Messages.showError("Не вдалося відкрити форму", e.getMessage());
        }
    }

    private void deleteEmployee() {
        Employee selected = employeeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Messages.showError("Працівника не вибрано", "Виберіть працівника в таблиці.");
            return;
        }
        try {
            String text = "Видалити працівника " + selected.getEname() + "?";
            int subordinates = employeeDao.countDirectSubordinates(selected.getEmpno());
            if (subordinates > 0) {
                text = text + "\nУ нього є прямі підлеглі (" + subordinates + "). "
                        + "Вони і всі їхні підлеглі теж будуть видалені.";
            }
            if (!Messages.confirm(text)) {
                return;
            }
            employeeDao.delete(selected.getEmpno());
            loadAll();
        } catch (SQLException e) {
            Messages.showError("Не вдалося видалити працівника", e.getMessage());
        }
    }

    private void addDepartment() {
        DepartmentForm form = new DepartmentForm();
        form.showAndWait();
        loadAll();
    }

    private void editDepartment() {
        Department selected = departmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Messages.showError("Підрозділ не вибрано", "Виберіть підрозділ у таблиці.");
            return;
        }
        DepartmentForm form = new DepartmentForm(selected);
        form.showAndWait();
        loadAll();
    }

    private void deleteDepartment() {
        Department selected = departmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Messages.showError("Підрозділ не вибрано", "Виберіть підрозділ у таблиці.");
            return;
        }
        if (!Messages.confirm("Видалити підрозділ " + selected.getDname() + "?")) {
            return;
        }
        try {
            departmentDao.delete(selected.getDeptno());
            loadAll();
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                Messages.showError("Не вдалося видалити підрозділ",
                        "У підрозділі є працівники. Спочатку переведіть їх в інший підрозділ або видаліть.");
            } else {
                Messages.showError("Не вдалося видалити підрозділ", e.getMessage());
            }
        }
    }
}