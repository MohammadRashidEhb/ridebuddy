package be.ehb.ridebuddy.api;

import be.ehb.ridebuddy.core.dao.ParticipantDao;
import be.ehb.ridebuddy.core.dao.RideDao;
import be.ehb.ridebuddy.core.db.Database;
import be.ehb.ridebuddy.core.model.Ride;
import be.ehb.ridebuddy.core.model.Rider;
import io.javalin.Javalin;
import be.ehb.ridebuddy.core.dao.RiderDao;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Om de webserver op te starten en de adressen te definiëren
public class ApiApp {

    private static final RideDao rideDao = new RideDao();
    private static final ParticipantDao participantDao = new ParticipantDao();
    private static final RiderDao riderDao = new RiderDao();

    public static void main(String[] args) {
        // Hier ga ik tabellen aanmaken als ze er nog niet zijn
        Database.init();

        // in javalin7 moeten de routes in config.routes staan bij het aanmaken
        Javalin.create(config -> {
            config.routes.get("/api/rides", ctx -> ctx.json(getRides()));
            config.routes.post("/api/riders", ctx -> createRider(ctx));
            config.routes.post("/api/rides", ctx -> createRide(ctx));
        }).start(7070);

    }

    // hier ga ik een nieuwe rijder aanmaken aan vanuit de JSON body
    private static void createRider(io.javalin.http.Context ctx) {
        try {
            NewRider body = ctx.bodyAsClass(NewRider.class);
            Rider rider = riderDao.create(body.name);
            ctx.status(201).json(Map.of("id", rider.getId(), "name", rider.getName()));
        } catch (IllegalArgumentException e) {
            // als het een ongeldige invoer is
            ctx.status(400).json(Map.of("error", e.getMessage()));
        } catch (SQLException e) {
            // Als het naam al bestaat
            ctx.status(409).json(Map.of("error", "Rider could not be saved (name may already exist)"));
        }
    }

    // Hier ga ik een nieuwe rit aanmaken vanuit de JSON body
    private static void createRide(io.javalin.http.Context ctx) throws Exception {
        NewRide body = ctx.bodyAsClass(NewRide.class);
        try {
            // De organisator moet bestaan
            if (riderDao.findById(body.organizerId).isEmpty()) {
                ctx.status(400).json(Map.of("error", "Organizer does not exist"));
                return;
            }
            LocalDate date = LocalDate.parse(body.date);
            Ride ride = rideDao.create(body.title, date, body.meetingPoint,
                    body.difficulty, body.organizerId);
            ctx.status(201).json(Map.of("id", ride.getId(), "title", ride.getTitle()));
        } catch (DateTimeParseException e) {
            ctx.status(400).json(Map.of("error", "Date must look like 2026-12-20"));
        } catch (IllegalArgumentException | NullPointerException e) {
            // Ongeldige invoer of ontbrekend veld
            ctx.status(400).json(Map.of("error", "Invalid or missing ride data"));
        }
    }

    // Dit is de vorm van de JSON die de client stuurt
    public static class NewRider {
        public String name;
    }

    public static class NewRide {
        public String title;
        public String date;
        public String meetingPoint;
        public String difficulty;
        public long organizerId;
    }


    // Hier maak ik voor elke rit een Map met de gegevens en de namen van de deelnemers
    private static List<Map<String, Object>> getRides() throws Exception {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Ride ride : rideDao.findAll()) {
            List<String> participants = new ArrayList<>();
            for (Rider rider : participantDao.findRidersByRide(ride.getId())) {
                participants.add(rider.getName());
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", ride.getId());
            item.put("title", ride.getTitle());
            // de datum als tekst
            item.put("date", ride.getDate().toString());
            item.put("meetingPoint", ride.getMeetingPoint());
            item.put("difficulty", ride.getDifficulty());
            item.put("participants", participants);
            result.add(item);
        }
        return result;
    }
}