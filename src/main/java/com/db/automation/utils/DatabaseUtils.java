package com.db.automation.utils;

import com.db.automation.connection.DatabaseManager;
import com.db.automation.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseUtils {

    private static final Logger logger =
            LoggerFactory.getLogger(DatabaseUtils.class);

    private final Connection connection;

    public DatabaseUtils() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    // ── User Operations ───────────────────────────────────────

    public List<User> getAllUsers() throws SQLException {
        logger.info("Fetching all users");
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users";

        try (Statement stmt = connection.createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {
            while (rs.next()) {
                users.add(mapUser(rs));
            }
        }

        logger.info("Found {} users", users.size());
        return users;
    }

    public User getUserById(int id) throws SQLException {
        logger.info("Fetching user by id: {}", id);
        String sql = "SELECT * FROM users WHERE id = ?";

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    public User getUserByEmail(String email) throws SQLException {
        logger.info("Fetching user by email: {}", email);
        String sql = "SELECT * FROM users WHERE email = ?";

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    public int insertUser(User user) throws SQLException {
        logger.info("Inserting user: {}", user.getName());
        String sql = "INSERT INTO users (name, email, age, grade) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getName());
            stmt.setString(2, user.getEmail());
            stmt.setInt(3, user.getAge());
            stmt.setString(4, user.getGrade());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    logger.info("Inserted user with id: {}", id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean updateUser(int id, String name) throws SQLException {
        logger.info("Updating user id={} name={}", id, name);
        String sql = "UPDATE users SET name = ? WHERE id = ?";

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setInt(2, id);
            int rows = stmt.executeUpdate();
            logger.info("Updated {} row(s)", rows);
            return rows > 0;
        }
    }

    public boolean deleteUser(int id) throws SQLException {
        logger.info("Deleting user id={}", id);

        // Delete orders first due to foreign key constraint
        String deleteOrders = "DELETE FROM orders WHERE user_id = ?";
        try (PreparedStatement stmt =
                     connection.prepareStatement(deleteOrders)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }

        String deleteUser = "DELETE FROM users WHERE id = ?";
        try (PreparedStatement stmt =
                     connection.prepareStatement(deleteUser)) {
            stmt.setInt(1, id);
            int rows = stmt.executeUpdate();
            logger.info("Deleted {} row(s)", rows);
            return rows > 0;
        }
    }

    public int getUserCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM users";
        try (Statement stmt = connection.createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    public List<User> getUsersByGrade(String grade)
            throws SQLException {
        logger.info("Fetching users by grade: {}", grade);
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE grade = ?";

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql)) {
            stmt.setString(1, grade);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    users.add(mapUser(rs));
                }
            }
        }

        logger.info("Found {} users with grade {}",
                users.size(), grade);
        return users;
    }

    // ── Helpers ───────────────────────────────────────────────

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setAge(rs.getInt("age"));
        user.setGrade(rs.getString("grade"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        return user;
    }
}