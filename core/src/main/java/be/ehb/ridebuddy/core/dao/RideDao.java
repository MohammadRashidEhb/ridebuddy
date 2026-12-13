package be.ehb.ridebuddy.core.dao;

import be.ehb.ridebuddy.core.db.Database;
import be.ehb.ridebuddy.core.model.Ride;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Deze gaat alle SQL handelen voor de rit tabel
public class RideDao {

    // Om de huidige rij van de resultSet om te zetten naar een Ride object
    private Ride map(ResultSet row) throws SQLException {
        return new Ride(
                row.getLong("id"),
                row.getString("title"),
                // LocalDate rechtstreeks lezen
                row.getObject("ride_date", LocalDate.class),
                row.getString("meeting_point"),
                row.getString("difficulty"),
                row.getLong("organizer_id"));
    }

    // Return alle ritten gesorteerd op datum, een lege lijst als er geen zijn
    public List<Ride> findAll() throws SQLException {
        String sql = "SELECT id, title, ride_date, meeting_point, difficulty, organizer_id "
                + "FROM ride ORDER BY ride_date, id";
        List<Ride> rides = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                rides.add(map(rows));
            }
        }
        return rides;
    }

    // Return de rit met deze id, of Optional.empty als het niet bestaat
    public Optional<Ride> findById(long id) throws SQLException {
        String sql = "SELECT id, title, ride_date, meeting_point, difficulty, organizer_id "
                + "FROM ride WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(map(rows)) : Optional.empty();
            }
        }
    }

    // insert een nieuwe rit en return die met de id die de database heeft gegenereerd
    public Ride create(String title, LocalDate date, String meetingPoint,
                       String difficulty, long organizerId) throws SQLException {
        // om invoer te valideren
        Ride input = new Ride(0, title, date, meetingPoint, difficulty, organizerId);
        String sql = "INSERT INTO ride (title, ride_date, meeting_point, difficulty, organizer_id) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, input.getTitle());
            statement.setObject(2, input.getDate());
            statement.setString(3, input.getMeetingPoint());
            statement.setString(4, input.getDifficulty());
            statement.setLong(5, input.getOrganizerId());
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Expected one inserted ride");
            }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Ride inserted, but no generated key returned");
                }
                return new Ride(keys.getLong(1), input.getTitle(), input.getDate(),
                        input.getMeetingPoint(), input.getDifficulty(), input.getOrganizerId());
            }
        }
    }

    // om het verwijderen vna een rit
    public boolean deleteById(long id) throws SQLException {
        String sql = "DELETE FROM ride WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        }
    }
}