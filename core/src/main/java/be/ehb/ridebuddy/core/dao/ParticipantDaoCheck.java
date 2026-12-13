package be.ehb.ridebuddy.core.dao;

import be.ehb.ridebuddy.core.db.Database;
import be.ehb.ridebuddy.core.model.Ride;
import be.ehb.ridebuddy.core.model.Rider;

import java.time.LocalDate;

// test klasse om ParticipantDao te testen
public class ParticipantDaoCheck {
    public static void main(String[] args) throws Exception {
        Database.init();
        RiderDao riderDao = new RiderDao();
        RideDao rideDao = new RideDao();
        ParticipantDao participantDao = new ParticipantDao();

        long stamp = System.currentTimeMillis();
        Rider organizer = riderDao.create("Organizer" + stamp);
        Rider guest = riderDao.create("Guest" + stamp);
        Ride ride = rideDao.create("Join test", LocalDate.of(2026, 12, 21),
                "Antwerp", "hard", organizer.getId());

        System.out.println("Join: " + participantDao.join(ride.getId(), guest.getId()));
        System.out.println("Join again: " + participantDao.join(ride.getId(), guest.getId()));
        System.out.println("Participants: " + participantDao.findRidersByRide(ride.getId()).size());
        System.out.println("Leave: " + participantDao.leave(ride.getId(), guest.getId()));
        System.out.println("Leave again: " + participantDao.leave(ride.getId(), guest.getId()));
        System.out.println("Participants: " + participantDao.findRidersByRide(ride.getId()).size());

        // Opruimen
        rideDao.deleteById(ride.getId());
        riderDao.deleteById(guest.getId());
        riderDao.deleteById(organizer.getId());
    }
}