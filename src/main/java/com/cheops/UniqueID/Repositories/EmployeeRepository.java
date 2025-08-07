package com.cheops.UniqueID.Repositories;

import com.cheops.UniqueID.Data.Employee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class EmployeeRepository {
    private JdbcTemplate jdbc;

    @Autowired
    public EmployeeRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void createNew(Employee employee) {
        jdbc.update("insert into employee ( no, employeeType, firstName, lastName, companyName, inServiceDate, creationDate) values (?,?,?,?,?,?,?)",
                employee.getNo(),
                employee.getEmployeeType(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getCompanyName(),
                employee.getInServiceDate(),
                employee.getCreationDate());
    }

    public void updateEmployee(Employee employee) {
        jdbc.update("update employee " +
                    " set employeeType = ?," +
                    "     firstName = ?," +
                    "     lastName = ?," +
                    "     companyName = ?," +
                    "     inServiceDate = ?" +
                    " where no = ?",
                employee.getEmployeeType(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getCompanyName(),
                employee.getInServiceDate(),
                employee.getNo());
    }

    public List<Employee> findEmployeeBasedOnNameAndNo(String employeeNo, String firstName, String lastName){
        return jdbc.query("select no, employeeType, firstName, lastName, companyName, inServiceDate, creationDate from employee " +
                "where no like '%" + employeeNo + "%' and " +
                "firstName like '%" + firstName + "%' and " +
                "lastName like '%" + lastName + "%'", this::mapRowToEmployee);
    }

    public Optional<Employee> findEmployeeByNo(String employeeNo){
        Optional<Employee> result = Optional.empty();
        List<Employee> employees = jdbc.query("select no, employeeType, firstName, lastName, companyName, inServiceDate, creationDate from employee " +
                "where no = '" + employeeNo + "'", this::mapRowToEmployee);

        if(!employees.isEmpty()){
            return Optional.of(employees.get(0));
        }
        return result;
    }

    private Employee mapRowToEmployee(ResultSet rs, int RowNum) throws SQLException {
        return new Employee(
                rs.getString("employeeType"),
                rs.getString("firstName"),
                rs.getString("lastName"),
                rs.getString("companyName"),
                rs.getDate("inServiceDate"),
                rs.getString("no"),
                rs.getDate("creationDate"));
    }

    public Optional<List<Employee>> findEmployeesByLetterCombination(String letterCombination){
        Optional<List<Employee>> result = Optional.empty();
        List<Employee> employees = jdbc.query("select no, employeeType, firstName, lastName, companyName, inServiceDate, creationDate from employee " +
                "where no like '" + letterCombination + "-%'", this::mapRowToEmployee);
        if(!employees.isEmpty()){
            return Optional.of(employees);
        }
        return result;
    }
}