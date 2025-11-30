package org.wordle;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Handles loading, saving, and updating Wordle statistics.
 * Stats are stored in a JSON file in the project root:
 * The file is created automatically if it does not exist.
 */
public class StatsManager {

    private static final String STATS_FILE = System.getProperty("user.dir") + "/wordle-stats.json";

    private int gamesPlayed = 0;
    private int wins = 0;
    private int currentStreak = 0;
    private int maxStreak = 0;

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private static class StatsObject {
        int gamesPlayed;
        int wins;
        int currentStreak;
        int maxStreak;
    }

    public StatsManager() {
        loadStats();
    }

    private void loadStats() {
        try {
            File file = new File(STATS_FILE);

            if (!file.exists()) {
                saveStats(); // first run: create file with zeros
                return;
            }

            String json = Files.readString(file.toPath()).trim();
            if (json.isEmpty()) {
                saveStats();
                return;
            }

            StatsObject obj = gson.fromJson(json, StatsObject.class);
            if (obj == null) {
                saveStats();
                return;
            }

            gamesPlayed = obj.gamesPlayed;
            wins = obj.wins;
            currentStreak = obj.currentStreak;
            maxStreak = obj.maxStreak;

        } catch (Exception e) {
            gamesPlayed = wins = currentStreak = maxStreak = 0;
            saveStats();
        }
    }

    private void saveStats() {
        StatsObject obj = new StatsObject();
        obj.gamesPlayed = gamesPlayed;
        obj.wins = wins;
        obj.currentStreak = currentStreak;
        obj.maxStreak = maxStreak;

        try (FileWriter fw = new FileWriter(STATS_FILE)) {
            fw.write(gson.toJson(obj));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void recordWin() {
        gamesPlayed++;
        wins++;
        currentStreak++;
        maxStreak = Math.max(maxStreak, currentStreak);
        saveStats();
    }

    public void recordLoss() {
        gamesPlayed++;
        currentStreak = 0;
        saveStats();
    }

    public void resetStats() {
        gamesPlayed = 0;
        wins = 0;
        currentStreak = 0;
        maxStreak = 0;
        saveStats();
    }

    public int getGamesPlayed() {
        return gamesPlayed;
    }

    public int getWins() {
        return wins;
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public int getMaxStreak() {
        return maxStreak;
    }

    public double getWinPercent() {
        return gamesPlayed == 0 ? 0.0 : (wins * 100.0 / gamesPlayed);
    }
}
