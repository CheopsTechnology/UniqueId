package com.cheops.UniqueID.Repositories;

import com.cheops.UniqueID.Data.EmployeeAlias;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class EmployeeAliasRepository {
    private JdbcTemplate jdbc;

    @Autowired
    public EmployeeAliasRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void createNewAlias(EmployeeAlias alias) {
        jdbc.update("insert into employeeAlias(employeeNo, aliasName) values(?,?)",
                alias.getEmployeeNo(),
                alias.getAlias());
    }

    public List<EmployeeAlias> findAllAliases(String employeeNo) {
        return jdbc.query("select employeeNo, aliasName from employeeAlias where employeeNo='" + employeeNo + "'", this::mapRowToEmployeeAlias);
    }

    private EmployeeAlias mapRowToEmployeeAlias(ResultSet rs, int RowNum) throws SQLException {
        return new EmployeeAlias(rs.getString("employeeNo"),
                rs.getString("aliasName"));
    }

}
