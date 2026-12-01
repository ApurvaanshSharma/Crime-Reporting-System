package dao;

import model.Citizen;
import model.PoliceOfficer;
import model.Person;
import Util.DatabaseUtil;
import Util.PasswordHasher;

import java.sql.*;

public class Userdao {

    /** Self-registration always creates a Citizen. Police accounts are promoted by a DB admin (see README). */
    public static final String SELF_REGISTER_ROLE = "Citizen";

    public static Person login(String username, char[] password) throws SQLException {
        String query = "SELECT name, role, password FROM users WHERE username = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next() || !PasswordHasher.verify(password, rs.getString("password"))) {
                    return null;
                }
                String name = rs.getString("name");
                // Only an explicit "Police" role grants officer access; anything else is a Citizen.
                if ("Police".equals(rs.getString("role"))) {
                    return new PoliceOfficer(username, name);
                }
                return new Citizen(username, name);
            }
        }
    }

    /** Returns true on success, false if the username is taken or the database is unavailable. */
    public static boolean registerUser(String name, String username, char[] password) {
        String query = "INSERT INTO users (name, username, password, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, name);
            stmt.setString(2, username);
            stmt.setString(3, PasswordHasher.hash(password));
            stmt.setString(4, SELF_REGISTER_ROLE);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Registration error: " + e.getMessage());
            return false;
        }
    }
}
