package ua.edu.sumdu.kr.dao;

import ua.edu.sumdu.kr.model.Employee;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDao {

    public List<Employee> findAll() throws SQLException {
        String sql = "SELECT empno, ename, job, mgr, hiredate, sal, comm, deptno "
                + "FROM emp ORDER BY empno";
        List<Employee> employees = new ArrayList<>();
        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                employees.add(readEmployee(resultSet));
            }
        }
        return employees;
    }

    public List<Employee> findByDepartment(int deptno) throws SQLException {
        String sql = "SELECT empno, ename, job, mgr, hiredate, sal, comm, deptno "
                + "FROM emp WHERE deptno = ? ORDER BY empno";
        List<Employee> employees = new ArrayList<>();
        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            statement.setInt(1, deptno);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    employees.add(readEmployee(resultSet));
                }
            }
        }
        return employees;
    }

    public int nextEmpno() throws SQLException {
        String sql = "SELECT COALESCE(MAX(empno), 0) + 1 AS next_empno FROM emp";
        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            resultSet.next();
            return resultSet.getInt("next_empno");
        }
    }

    public int countDirectSubordinates(int empno) throws SQLException {
        String sql = "SELECT COUNT(*) AS subordinate_count FROM emp WHERE mgr = ?";
        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            statement.setInt(1, empno);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt("subordinate_count");
            }
        }
    }

    public void insert(Employee employee) throws SQLException {
        String sql = "INSERT INTO emp (empno, ename, job, mgr, hiredate, sal, comm, deptno) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            statement.setInt(1, employee.getEmpno());
            statement.setString(2, employee.getEname());
            statement.setString(3, employee.getJob());
            setNullableInt(statement, 4, employee.getMgr());
            statement.setObject(5, employee.getHiredate());
            statement.setBigDecimal(6, employee.getSal());
            statement.setBigDecimal(7, employee.getComm());
            setNullableInt(statement, 8, employee.getDeptno());
            statement.executeUpdate();
        }
    }

    public void update(Employee employee) throws SQLException {
        String sql = "UPDATE emp SET ename = ?, job = ?, mgr = ?, hiredate = ?, "
                + "sal = ?, comm = ?, deptno = ? WHERE empno = ?";
        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            statement.setString(1, employee.getEname());
            statement.setString(2, employee.getJob());
            setNullableInt(statement, 3, employee.getMgr());
            statement.setObject(4, employee.getHiredate());
            statement.setBigDecimal(5, employee.getSal());
            statement.setBigDecimal(6, employee.getComm());
            setNullableInt(statement, 7, employee.getDeptno());
            statement.setInt(8, employee.getEmpno());
            statement.executeUpdate();
        }
    }

    public void delete(int empno) throws SQLException {
        String sql = "DELETE FROM emp WHERE empno = ?";
        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            statement.setInt(1, empno);
            statement.executeUpdate();
        }
    }

    private Employee readEmployee(ResultSet resultSet) throws SQLException {
        return new Employee(
                resultSet.getInt("empno"),
                resultSet.getString("ename"),
                resultSet.getString("job"),
                getNullableInt(resultSet, "mgr"),
                resultSet.getObject("hiredate", LocalDate.class),
                resultSet.getBigDecimal("sal"),
                resultSet.getBigDecimal("comm"),
                getNullableInt(resultSet, "deptno"));
    }

    private Integer getNullableInt(ResultSet resultSet, String column) throws SQLException {
        int value = resultSet.getInt(column);
        if (resultSet.wasNull()) {
            return null;
        }
        return value;
    }

    private void setNullableInt(PreparedStatement statement, int index, Integer value) throws SQLException {
        if (value == null) {
            statement.setNull(index, Types.NUMERIC);
        } else {
            statement.setInt(index, value);
        }
    }
}