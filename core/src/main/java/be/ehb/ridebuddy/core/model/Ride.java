package be.ehb.ridebuddy.core.model;

import java.time.LocalDate;
import java.util.List;

// Een geplande rit, id blijft nul tot database één doorgeeft
public class Ride {

    // Enkel deze difficulties zijn toegelaten
    public static final List<String> DIFFICULTIES = List.of("EASY", "MEDIUM", "HARD");

    private long id;
    private String title;
    private LocalDate date;
    private String meetingPoint;
    private String difficulty;
    private long organizerId;

    public Ride(long id, String title, LocalDate date, String meetingPoint,
                String difficulty, long organizerId) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title must not be empty");
        }
        if (date == null) {
            throw new IllegalArgumentException("Date must not be null");
        }
        if (meetingPoint == null || meetingPoint.isBlank()) {
            throw new IllegalArgumentException("Meeting point must not be empty");
        }

        if (difficulty == null || !DIFFICULTIES.contains(difficulty.trim().toUpperCase())) {
            throw new IllegalArgumentException("Difficulty must be one of " + DIFFICULTIES);
        }
        this.id = id;
        this.title = title.trim();
        this.date = date;
        this.meetingPoint = meetingPoint.trim();
        this.difficulty = difficulty.trim().toUpperCase();
        this.organizerId = organizerId;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getMeetingPoint() {
        return meetingPoint;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public long getOrganizerId() {
        return organizerId;
    }
}