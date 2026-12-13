package be.ehb.ridebuddy.core.dao;

import be.ehb.ridebuddy.core.db.Database;
import be.ehb.ridebuddy.core.model.Rider;

// Test classe om riderdao te testen
public class RiderDaoCheck {
    public static void main(String[] args) throws Exception {
        Database.init();
        RiderDao dao = new RiderDao();

        // Een unieke naam
        String name = "Tester" + System.currentTimeMillis();
        Rider created = dao.create(name);
        System.out.println("Created: " + created.getId() + " " + created.getName());

        System.out.println("Found by id: " + dao.findById(created.getId()).isPresent());
        System.out.println("Found by name: " + dao.findByName(name).isPresent());
        System.out.println("Missing id 99999: " + dao.findById(99999).isPresent());
        System.out.println("All riders: " + dao.findAll().size());

        System.out.println("Deleted: " + dao.deleteById(created.getId()));
        System.out.println("Found after delete: " + dao.findById(created.getId()).isPresent());
    }
}