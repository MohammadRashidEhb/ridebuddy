package be.ehb.ridebuddy.core.db;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

// Eerste test, te checken als het correct werkt
public class DatabaseCheck {
    public static void main(String[] args) throws Exception {
        Database.init();
        try (Connection c = Database.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM ride")) {
            rs.next();
            System.out.println("Rides in database: " + rs.getInt(1));
        }
    }
}
