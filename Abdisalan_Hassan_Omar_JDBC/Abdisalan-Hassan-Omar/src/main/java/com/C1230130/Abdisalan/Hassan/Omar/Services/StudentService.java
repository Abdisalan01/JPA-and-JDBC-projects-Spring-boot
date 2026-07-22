package com.C1230130.Abdisalan.Hassan.Omar.Services;

import com.C1230130.Abdisalan.Hassan.Omar.Exception.ExistingEmail;
import com.C1230130.Abdisalan.Hassan.Omar.Exception.ExistingUsername;
import com.C1230130.Abdisalan.Hassan.Omar.Exception.StudentNotFoundException;
import com.C1230130.Abdisalan.Hassan.Omar.dto.StudentRequest;
import com.C1230130.Abdisalan.Hassan.Omar.dto.StudentResponse;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedJdbcTemplate;

    public StudentService(
            JdbcTemplate jdbcTemplate,
            NamedParameterJdbcTemplate namedJdbcTemplate
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedJdbcTemplate = namedJdbcTemplate;
    }

    public List<StudentResponse> findAllStudents() {
        String sql = """
                SELECT id, name, email
                FROM student
                ORDER BY id
                """;

        return jdbcTemplate.query(
                sql,
                new DataClassRowMapper<>(StudentResponse.class)
        );
    }

    public StudentResponse findStudentById(int id) {
        String sql = """
                SELECT id, name, email
                FROM student
                WHERE id = :id
                """;

        MapSqlParameterSource parameters =
                new MapSqlParameterSource("id", id);

        try {
            return namedJdbcTemplate.queryForObject(
                    sql,
                    parameters,
                    new DataClassRowMapper<>(StudentResponse.class)
            );
        } catch (EmptyResultDataAccessException exception) {
            throw new StudentNotFoundException(
                    "Student with id " + id + " was not found"
            );
        }
    }

    @Transactional
    public StudentResponse createStudent(StudentRequest request) {
        validateUniqueCredentials(request);

        String sql = """
                INSERT INTO student (name, email, username, password)
                VALUES (:name, :email, :username, :password)
                RETURNING id, name, email
                """;

        MapSqlParameterSource parameters = createStudentParameters(request);

        return namedJdbcTemplate.queryForObject(
                sql,
                parameters,
                new DataClassRowMapper<>(StudentResponse.class)
        );
    }

    @Transactional
    public StudentResponse modifyStudent(
            int id,
            StudentRequest request
    ) {
        ensureStudentExists(id);
        validateUniqueCredentialsForUpdate(id, request);

        String sql = """
                UPDATE student
                SET name = :name,
                    email = :email,
                    username = :username,
                    password = :password
                WHERE id = :id
                RETURNING id, name, email
                """;

        MapSqlParameterSource parameters = createStudentParameters(request)
                .addValue("id", id);

        return namedJdbcTemplate.queryForObject(
                sql,
                parameters,
                new DataClassRowMapper<>(StudentResponse.class)
        );
    }

    @Transactional
    public String removeStudent(int id) {
        String sql = """
                DELETE FROM student
                WHERE id = :id
                """;

        MapSqlParameterSource parameters =
                new MapSqlParameterSource("id", id);

        int affectedRows = namedJdbcTemplate.update(sql, parameters);

        if (affectedRows == 0) {
            throw new StudentNotFoundException(
                    "Student with id " + id + " was not found"
            );
        }

        return "Student deleted successfully";
    }

    public boolean studentExists(int id) {
        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM student
                    WHERE id = :id
                )
                """;

        Boolean exists = namedJdbcTemplate.queryForObject(
                sql,
                new MapSqlParameterSource("id", id),
                Boolean.class
        );

        return Boolean.TRUE.equals(exists);
    }

    public boolean isExistingEmail(String email) {
        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM student
                    WHERE LOWER(email) = LOWER(:email)
                )
                """;

        Boolean exists = namedJdbcTemplate.queryForObject(
                sql,
                new MapSqlParameterSource("email", email),
                Boolean.class
        );

        return Boolean.TRUE.equals(exists);
    }

    public boolean isExistingUsername(String username) {
        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM student
                    WHERE LOWER(username) = LOWER(:username)
                )
                """;

        Boolean exists = namedJdbcTemplate.queryForObject(
                sql,
                new MapSqlParameterSource("username", username),
                Boolean.class
        );

        return Boolean.TRUE.equals(exists);
    }

    private boolean isExistingEmailForOtherStudent(String email, int id) {
        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM student
                    WHERE LOWER(email) = LOWER(:email)
                      AND id <> :id
                )
                """;

        Boolean exists = namedJdbcTemplate.queryForObject(
                sql,
                new MapSqlParameterSource("email", email)
                        .addValue("id", id),
                Boolean.class
        );

        return Boolean.TRUE.equals(exists);
    }

    private boolean isExistingUsernameForOtherStudent(String username, int id) {
        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM student
                    WHERE LOWER(username) = LOWER(:username)
                      AND id <> :id
                )
                """;

        Boolean exists = namedJdbcTemplate.queryForObject(
                sql,
                new MapSqlParameterSource("username", username)
                        .addValue("id", id),
                Boolean.class
        );

        return Boolean.TRUE.equals(exists);
    }

    private void ensureStudentExists(int id) {
        if (!studentExists(id)) {
            throw new StudentNotFoundException(
                    "Student with id " + id + " was not found"
            );
        }
    }

    private void validateUniqueCredentials(StudentRequest request) {
        if (isExistingEmail(request.email())) {
            throw new ExistingEmail("Email already exists");
        }

        if (isExistingUsername(request.username())) {
            throw new ExistingUsername("Username already exists");
        }
    }

    private void validateUniqueCredentialsForUpdate(
            int id,
            StudentRequest request
    ) {
        if (isExistingEmailForOtherStudent(request.email(), id)) {
            throw new ExistingEmail("Email already exists");
        }

        if (isExistingUsernameForOtherStudent(request.username(), id)) {
            throw new ExistingUsername("Username already exists");
        }
    }

    private MapSqlParameterSource createStudentParameters(
            StudentRequest request
    ) {
        return new MapSqlParameterSource()
                .addValue("name", request.name())
                .addValue("email", request.email())
                .addValue("username", request.username())
                .addValue("password", request.password());
    }
}
