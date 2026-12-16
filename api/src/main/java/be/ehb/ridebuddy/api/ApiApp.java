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
import io.javalin.http.staticfiles.Location;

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
            config.routes.get("/api/rides", ctx -> ctx.json(
                    getRides(ctx.queryParam("difficulty"), ctx.queryParam("date"))));
            config.routes.post("/api/riders", ctx -> createRider(ctx));
            config.routes.post("/api/rides", ctx -> createRide(ctx));
            config.routes.post("/api/rides/{id}/participants", ctx -> joinRide(ctx));
            config.routes.delete("/api/rides/{id}/participants/{riderId}", ctx -> leaveRide(ctx));
            config.staticFiles.add("/public", Location.CLASSPATH);
            config.routes.get("/api/riders", ctx -> ctx.json(getRiders()));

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

    // Daarin ga ik een rijder aanmelden voor een rit
    private static void joinRide(io.javalin.http.Context ctx) throws Exception {
        try {
            long rideId = Long.parseLong(ctx.pathParam("id"));
            NewParticipant body = ctx.bodyAsClass(NewParticipant.class);

            if (rideDao.findById(rideId).isEmpty()) {
                ctx.status(404).json(Map.of("error", "ride not found"));
                return;
            }
            if(riderDao.findById(body.riderId).isEmpty()) {
                ctx.status(404).json(Map.of("error", "rider ot found"));
                return;
            }
            if(participantDao.join(rideId, body.riderId)) {
                ctx.status(201).json(Map.of("rideId", rideId, "riderId" , body.riderId));
            } else {
                ctx.status(409).json(Map.of("error", "Rider already joined this ride"));
            }
        } catch (NumberFormatException e) {
            ctx.status(400).json(Map.of("error", "Ride id must be a number"));
        }
    }

    // Hier meld ik een rijder af voor een rit
    private static void leaveRide(io.javalin.http.Context ctx) throws Exception {
        try{
            long rideId = Long.parseLong(ctx.pathParam("id"));
            long riderId = Long.parseLong(ctx.pathParam("riderId"));
            if(participantDao.leave(rideId, riderId)) {
                ctx.status(204);
            } else {
                ctx.status(404).json(Map.of("error", "This rider was not part of this ride"));
            }
        } catch (NumberFormatException e) {
            ctx.status(400).json(Map.of("error", "Id's must be numbers"));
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

    public static class NewParticipant {
        public long riderId;
    }


    // Hier maak ik voor elke rit een Map met de gegevens en de namen van de deelnemers
    private static List<Map<String, Object>> getRides(String difficulty, String date) throws Exception {
        List<Ride> rides = rideDao.findAll().stream()
                .filter(r -> difficulty == null || difficulty.isBlank()
                || r.getDifficulty().equalsIgnoreCase(difficulty.trim()))
                .filter(r -> date == null || date.isBlank()
                || r.getDate().toString().equals(date.trim()))
                .toList();

        List<Map<String, Object>> result = new ArrayList<>();
        for (Ride ride : rides) {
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
    // Geeft alle rijders terug als lijst van id en naam
    private static List<Map<String, Object>> getRiders() throws Exception {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Rider rider : riderDao.findAll()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", rider.getId());
            item.put("name", rider.getName());
            result.add(item);
        }
        return result;
    }
}