package be.ehb.ridebuddy.core.dao;

import be.ehb.ridebuddy.core.db.Database;
import be.ehb.ridebuddy.core.model.Rider;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Deze gaat alle SQL handelen voor de rijder tabel
public class RiderDao {

    private Rider map(ResultSet row) throws SQLException {
        return new Rider(row.getLong("id"), row.getString("name"));
    }

    // Return alle rijders, een lege lijst als er geen zijn
    public List<Rider> findAll() throws SQLException {
        String sql = "SELECT id, name FROM rider ORDER BY id";
        List<Rider> riders = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                riders.add(map(rows));
            }
        }
        return riders;
    }

    // Return de rijder met deze id, of optionalempty als het niet bestaat
    public Optional<Rider> findById(long id) throws SQLException {
        String sql = "SELECT id, name FROM rider WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(map(rows)) : Optional.empty();
            }
        }
    }

    // Hier ga ik een rijder opzoeken met een naam
    public Optional<Rider> findByName(String name) throws SQLException {
        String sql = "SELECT id, name FROM rider WHERE name = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name.trim());
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(map(rows)) : Optional.empty();
            }
        }
    }

    // Insert een nieuwe rijder, en return met een id
    public Rider create(String name) throws SQLException {
        Rider input = new Rider(0, name);
        String sql = "INSERT INTO rider (name) VALUES (?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, input.getName());
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Expected one inserted rider");
            }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Rider inserted, but no generated key returned");
                }
                return new Rider(keys.getLong(1), input.getName());
            }
        }
    }

    // om te deleten
    public boolean deleteById(long id) throws SQLException {
        String sql = "DELETE FROM rider WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        }
    }
}