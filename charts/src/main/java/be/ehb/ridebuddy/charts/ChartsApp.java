package be.ehb.ridebuddy.charts;

import be.ehb.ridebuddy.core.dao.RideDao;
import be.ehb.ridebuddy.core.db.Database;
import be.ehb.ridebuddy.core.model.Ride;
import tech.tablesaw.api.IntColumn;
import tech.tablesaw.api.StringColumn;
import tech.tablesaw.api.Table;
import tech.tablesaw.plotly.Plot;
import tech.tablesaw.plotly.api.VerticalBarPlot;

import java.util.List;

// Aparte app: toont een grafiek van het aantal ritten per moeilijkheidsgraad
public class ChartsApp {

    public static void main(String[] args) throws Exception {
        Database.init();
        List<Ride> rides = new RideDao().findAll();

        String[] levels = {"EASY", "MEDIUM", "HARD"};
        int[] counts = new int[levels.length];
        for (int i = 0; i < levels.length; i++) {
            String level = levels[i];
            counts[i] = (int) rides.stream()
                    .filter(r -> r.getDifficulty().equals(level))
                    .count();
        }

        // Tablesaw tabel met een tekstkolom en een getallenkolom
        Table table = Table.create("Rides per difficulty")
                .addColumns(
                        StringColumn.create("difficulty", levels),
                        IntColumn.create("rides", counts));

        System.out.println(table.print());

        // Opent de grafiek in de browser
        Plot.show(VerticalBarPlot.create("Rides per difficulty", table, "difficulty", "rides"));
    }
}