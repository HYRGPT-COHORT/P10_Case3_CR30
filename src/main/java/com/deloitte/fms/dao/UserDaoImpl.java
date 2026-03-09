package com.deloitte.fms.dao;

import com.deloitte.fms.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class UserDaoImpl implements UserDao {

    @Value("${sql.user.insert}")
    private String insertUser;

    @Value("${sql.user.findById}")
    private String findByIdSql;

    @Value("${sql.user.findByEmail}")
    private String findByEmailSql;

    @Value("${sql.user.findAll}")
    private String findAllSql;

    @Value("${sql.user.update}")
    private String updateUserSql;

    @Value("${sql.user.deleteById}")
    private String deleteByIdSql;

    @Value("${sql.user.validateLogin}")
    private String validateLoginSql;

    private final JdbcTemplate jdbcTemplate;

    public UserDaoImpl(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<User> USER_ROW_MAPPER = new RowMapper<User>() {
        @Override
        public User mapRow(ResultSet rs, int rowNum) throws SQLException {
            User user = new User();
            user.setId(rs.getLong("user_id"));
            user.setEmail(rs.getString("email"));
            user.setPassword(rs.getString("password_hash"));
            user.setRole(rs.getString("role"));
            return user;
        }
    };

    @Override
    public int save(User user) {
        return jdbcTemplate.update(insertUser, user.getEmail(), user.getPassword(), user.getRole());
    }

    @Override
    public Optional<User> findByEmail(String email) {
        try {
            User user = jdbcTemplate.queryForObject(findByEmailSql, USER_ROW_MAPPER, email);
            return Optional.ofNullable(user);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    // Used by login flow.
    public Optional<User> validateLogin(String email, String password) {
        try {
            User user = jdbcTemplate.queryForObject(validateLoginSql, USER_ROW_MAPPER, email, password);
            return Optional.ofNullable(user);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<User> findById(long id) {
        try {
            User user = jdbcTemplate.queryForObject(findByIdSql, USER_ROW_MAPPER, id);
            return Optional.ofNullable(user);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<User> findAll() {
        return jdbcTemplate.query(findAllSql, USER_ROW_MAPPER);
    }

    @Override
    public int update(User user) {
        return jdbcTemplate.update(updateUserSql, user.getEmail(), user.getPassword(), user.getRole(), user.getId());
    }

    @Override
    public int deleteById(long id) {
        return jdbcTemplate.update(deleteByIdSql, id);
    }
}