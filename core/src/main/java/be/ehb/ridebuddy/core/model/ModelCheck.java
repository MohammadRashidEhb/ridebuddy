package be.ehb.ridebuddy.core.model;

import java.time.LocalDate;

// Test classe om model te testen
public class ModelCheck {
    public static void main(String[] args) {

        // Een geldige rijder en rit moet zodner fouten printen
        Rider rider = new Rider(0, "  Jeroen  ");
        System.out.println("Rider name: '" + rider.getName() + "'");

        Ride ride = new Ride(0, "Oostende", LocalDate.of(2026, 12, 20),
                "Brussel Centraal", "medium", rider.getId());
        System.out.println("Difficulty: " + ride.getDifficulty());

        // Een ongeldige difficulty moet een Exception gooien
        try {
            new Ride(0, "Bad Ride ", LocalDate.now(), "Gent", "extreme", 1);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        // Een lege naam gaat ook een Exception gooien
        try {
            new Rider(0, "   ");
        } catch (IllegalArgumentException e) {
            System.out.println("Caught: " + e.getMessage());
        }
    }
}