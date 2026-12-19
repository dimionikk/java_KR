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

        loadEmployees();
        loadDepartments();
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

        Button refreshButton = new Button("Оновити");
        refreshButton.setOnAction(event -> loadEmployees());

        HBox buttons = new HBox(10, refreshButton);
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

        Button refreshButton = new Button("Оновити");
        refreshButton.setOnAction(event -> loadDepartments());

        HBox buttons = new HBox(10, refreshButton);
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
}