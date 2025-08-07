package com.cheops.UniqueID.Repositories;

import com.cheops.UniqueID.Data.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class UserRepository {
    private JdbcTemplate jdbc;

    @Autowired
    public UserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void createNew(User user) {
        jdbc.update("insert into userTable (userName, password, canCreateEmployee, canSearchEmployee, canUpdateEmployee, canManageAlias, canCreateNewUser, canImportEmployees) values (?,?,?,?,?,?,?,?)",
                user.getUserName(),
                user.getPassword(),
                user.getCanCreateEmployee().toString(),
                user.getCanSearchEmployee().toString(),
                user.getCanUpdateEmployee().toString(),
                user.getCanManageAlias().toString(),
                user.getCanCreateNewUser().toString(),
                user.getCanImportEmployees().toString());
    }

    public Optional<User> findUserByName(String userName) {
        List<User> users = jdbc.query("select userName, password, canCreateEmployee, canSearchEmployee, canUpdateEmployee, canManageAlias, canCreateNewUser, canImportEmployees from userTable " +
                "where userName = '" + userName + "' ", this::mapRowToUser);

        if(users.isEmpty()){
            return Optional.empty();
        }
        return Optional.of(users.get(0));
    }

    private User mapRowToUser(ResultSet rs, int RowNum) throws SQLException {
        return new User(
                rs.getString("userName"),
                rs.getString("password"),
                Boolean.parseBoolean(rs.getString("canCreateEmployee")),
                Boolean.parseBoolean(rs.getString("canSearchEmployee")),
                Boolean.parseBoolean(rs.getString("canUpdateEmployee")),
                Boolean.parseBoolean(rs.getString("canManageAlias")),
                Boolean.parseBoolean(rs.getString("canCreateNewUser")),
                Boolean.parseBoolean(rs.getString("canImportEmployees")));
    }
}
