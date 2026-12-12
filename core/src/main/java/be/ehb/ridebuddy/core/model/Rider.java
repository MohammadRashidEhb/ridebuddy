package be.ehb.ridebuddy.core.model;

// Een rijder is gewoon een naam voor nu, id blijft 0
public class Rider {

    private long id;
    private String name;

    public Rider(long id, String name) {
        // Lege namen zijn niet toegelaten
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Rider name must not be empty");
        }
        this.id = id;
        this.name = name.trim();
    }

    public long getId() {
        return id;
    }

    // De DAO gaat een id stellen nadate de database er eentje genereert
    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
}