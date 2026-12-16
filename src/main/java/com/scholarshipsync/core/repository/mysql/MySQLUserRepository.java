
package com.scholarshipsync.core.repository.mysql;

import com.scholarshipsync.common.exception.DatabaseException;
import com.scholarshipsync.core.model.domain.Student;
import com.scholarshipsync.core.model.domain.Staff;
import com.scholarshipsync.core.model.domain.User;
import com.scholarshipsync.core.model.enums.Role;
import com.scholarshipsync.core.repository.interfaces.UserRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MySQLUserRepository extends JdbcRepositorySupport implements UserRepository {

    @Override
    public User findById(String userId) {
        String sql = "SELECT u.user_id, u.full_name, u.email, u.role, " +
                     "s.academic_program FROM users u " +
                     "LEFT JOIN students s ON s.user_id = u.user_id " +
                     "WHERE u.user_id = ? AND u.is_active = 1";

        try (Connection c = openConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setString(1, userId);

            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) {
                    return null;
                }

                return new User(
                    r.getString("user_id"),
                    r.getString("full_name"),
                    r.getString("email"),
                    Role.valueOf(r.getString("role")),
                    r.getString("academic_program")
                );
            }

        } catch (SQLException e) {
            throw new DatabaseException("Could not retrieve user.", e);
        }
    }

    @Override
    public String findPasswordHashById(String userId) {
        String sql = "SELECT password_hash FROM users " +
                     "WHERE user_id = ? AND is_active = 1";

        try (Connection c = openConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setString(1, userId);

            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    return r.getString("password_hash");
                }
                return null;
            }

        } catch (SQLException e) {
            throw new DatabaseException("Could not retrieve password hash.", e);
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        String sql = "SELECT 1 FROM users WHERE email = ?";

        try (Connection c = openConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setString(1, email);

            try (ResultSet r = p.executeQuery()) {
                return r.next();
            }

        } catch (SQLException e) {
            throw new DatabaseException("Could not check account email.", e);
        }
    }

    @Override
    public void saveAccount(User user, String passwordHash) {

        String userSql = "INSERT INTO users " +
                "(user_id, full_name, email, password_hash, role) " +
                "VALUES (?, ?, ?, ?, ?)";

        String studentSql = "INSERT INTO students " +
                "(user_id, academic_program, current_cgpa, family_income, scholarship_status) " +
                "VALUES (?, ?, ?, ?, ?)";

        String staffSql = "INSERT INTO staff (user_id, designation) VALUES (?, ?)";

        try (Connection c = openConnection()) {

            c.setAutoCommit(false);

            try {
                try (PreparedStatement p = c.prepareStatement(userSql)) {
                    p.setString(1, user.getId());
                    p.setString(2, user.getName());
                    p.setString(3, user.getEmail());
                    p.setString(4, passwordHash);
                    p.setString(5, user.getRole().name());
                    p.executeUpdate();
                }

                if (user instanceof Student) {
                    Student student = (Student) user;

                    try (PreparedStatement p = c.prepareStatement(studentSql)) {
                        p.setString(1, student.getId());
                        p.setString(2, student.getProgram());
                        p.setDouble(3, student.getCgpa());
                        p.setDouble(4, student.getFamilyIncome());
                        p.setString(5, student.getScholarshipStatus());
                        p.executeUpdate();
                    }

                } else if (user instanceof Staff) {
                    Staff staff = (Staff) user;

                    try (PreparedStatement p = c.prepareStatement(staffSql)) {
                        p.setString(1, staff.getId());
                        p.setString(2, staff.getDesignation());
                        p.executeUpdate();
                    }

                } else {
                    throw new SQLException("Unsupported account type.");
                }

                c.commit();

            } catch (SQLException | RuntimeException e) {
                try {
                    c.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }

        } catch (SQLException e) {
            throw new DatabaseException("Could not save the new account.", e);
        }
    }
}
