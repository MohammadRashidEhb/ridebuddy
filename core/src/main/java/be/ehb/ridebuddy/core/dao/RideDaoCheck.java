package be.ehb.ridebuddy.core.dao;

import be.ehb.ridebuddy.core.db.Database;
import be.ehb.ridebuddy.core.model.Ride;
import be.ehb.ridebuddy.core.model.Rider;

import java.time.LocalDate;

// test klasse om RideDao te testen
public class RideDaoCheck {
    public static void main(String[] args) throws Exception {
        Database.init();
        RiderDao riderDao = new RiderDao();
        RideDao rideDao = new RideDao();

        // Een rit heeft een bestaande organisator nodig
        Rider organizer = riderDao.create("Organizer" + System.currentTimeMillis());

        Ride ride = rideDao.create("Test ride", LocalDate.of(2026, 12, 20),
                "Brussels Central", "easy", organizer.getId());
        System.out.println("Created: " + ride.getId() + " " + ride.getTitle()
                + " " + ride.getDate() + " " + ride.getDifficulty());

        System.out.println("Found: " + rideDao.findById(ride.getId()).isPresent());
        System.out.println("All rides: " + rideDao.findAll().size());

        System.out.println("Deleted: " + rideDao.deleteById(ride.getId()));
        System.out.println("Found after delete: " + rideDao.findById(ride.getId()).isPresent());

        // hier ga ik opruimen: de testorganisator weer verwijderen
        riderDao.deleteById(organizer.getId());
    }
}