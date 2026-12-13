package be.ehb.ridebuddy.core.dao;

import be.ehb.ridebuddy.core.db.Database;
import be.ehb.ridebuddy.core.model.Rider;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Hier ga ik alle SQL handelen voor de koppeltabel ride_participant
public class ParticipantDao {

    // Kijkt of deze rijder al meegaat met deze rit
    public boolean isParticipant(long rideId, long riderId) throws SQLException {
        String sql = "SELECT 1 FROM ride_participant WHERE ride_id = ? AND rider_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, rideId);
            statement.setLong(2, riderId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    // Meld een rijder aan voor een rit, false als hij al aangemeld was
    public boolean join(long rideId, long riderId) throws SQLException {
        // De primaire sleutel laat dubbele koppelingen niet toe, hier ga ik dus controlerenn
        if (isParticipant(rideId, riderId)) {
            return false;
        }
        String sql = "INSERT INTO ride_participant (ride_id, rider_id) VALUES (?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, rideId);
            statement.setLong(2, riderId);
            return statement.executeUpdate() == 1;
        }
    }

    // meld een rijder af voor een rit en geeft true als er een koppeling is verwijderd
    public boolean leave(long rideId, long riderId) throws SQLException {
        String sql = "DELETE FROM ride_participant WHERE ride_id = ? AND rider_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, rideId);
            statement.setLong(2, riderId);
            return statement.executeUpdate() > 0;
        }
    }

    // Return alle rijders die meegaan met een rit, een lege lijst als er geen zijn
    public List<Rider> findRidersByRide(long rideId) throws SQLException {
        // Hier haal ik de rijdergegevens op via de koppeltabel
        String sql = "SELECT r.id, r.name FROM rider r "
                + "JOIN ride_participant rp ON rp.rider_id = r.id "
                + "WHERE rp.ride_id = ? ORDER BY r.name";
        List<Rider> riders = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, rideId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    riders.add(new Rider(rows.getLong("id"), rows.getString("name")));
                }
            }
        }
        return riders;
    }
}