package be.ehb.ridebuddy.api;

import be.ehb.ridebuddy.core.dao.ParticipantDao;
import be.ehb.ridebuddy.core.dao.RideDao;
import be.ehb.ridebuddy.core.db.Database;
import be.ehb.ridebuddy.core.model.Ride;
import be.ehb.ridebuddy.core.model.Rider;
import io.javalin.Javalin;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Om de webserver op te starten en de adressen te definiëren
public class ApiApp {

    private static final RideDao rideDao = new RideDao();
    private static final ParticipantDao participantDao = new ParticipantDao();

    public static void main(String[] args) {
        // Hier ga ik tabellen aanmaken als ze er nog niet zijn
        Database.init();

        // in javalin7 moeten de routes in config.routes staan bij het aanmaken
        Javalin.create(config -> {
            config.routes.get("/api/rides", ctx -> ctx.json(getRides()));
        }).start(7070);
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