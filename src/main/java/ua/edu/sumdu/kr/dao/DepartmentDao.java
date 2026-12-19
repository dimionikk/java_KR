package ua.edu.sumdu.kr.dao;

import ua.edu.sumdu.kr.model.Department;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDao {

    public List<Department> findAll() throws SQLException {
        String sql = "SELECT d.deptno, d.dname, d.loc, COUNT(e.empno) AS employee_count "
                + "FROM dept d LEFT JOIN emp e ON e.deptno = d.deptno "
                + "GROUP BY d.deptno, d.dname, d.loc "
                + "ORDER BY d.deptno";
        return readDepartments(sql);
    }

    public List<Department> findAllSortedByEmployeeCount() throws SQLException {
        String sql = "SELECT d.deptno, d.dname, d.loc, COUNT(e.empno) AS employee_count "
                + "FROM dept d LEFT JOIN emp e ON e.deptno = d.deptno "
                + "GROUP BY d.deptno, d.dname, d.loc "
                + "ORDER BY employee_count DESC, d.deptno";
        return readDepartments(sql);
    }

    private List<Department> readDepartments(String sql) throws SQLException {
        List<Department> departments = new ArrayList<>();
        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Department department = new Department(
                        resultSet.getInt("deptno"),
                        resultSet.getString("dname"),
                        resultSet.getString("loc"));
                department.setEmployeeCount(resultSet.getInt("employee_count"));
                departments.add(department);
            }
        }
        return departments;
    }

    public void insert(Department department) throws SQLException {
        String sql = "INSERT INTO dept (deptno, dname, loc) VALUES (?, ?, ?)";
        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            statement.setInt(1, department.getDeptno());
            statement.setString(2, department.getDname());
            statement.setString(3, department.getLoc());
            statement.executeUpdate();
        }
    }

    public void update(Department department) throws SQLException {
        String sql = "UPDATE dept SET dname = ?, loc = ? WHERE deptno = ?";
        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            statement.setString(1, department.getDname());
            statement.setString(2, department.getLoc());
            statement.setInt(3, department.getDeptno());
            statement.executeUpdate();
        }
    }

    public void delete(int deptno) throws SQLException {
        String sql = "DELETE FROM dept WHERE deptno = ?";
        try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)) {
            statement.setInt(1, deptno);
            statement.executeUpdate();
        }
    }
}