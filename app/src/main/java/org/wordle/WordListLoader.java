package org.wordle;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class WordListLoader {

    public static List<String> loadAnswers() {
        return loadFile("/wordle-answers-alphabetical.txt");
    }

    public static List<String> loadAllowedGuesses() {
        return loadFile("/wordle-allowed-guesses.txt");
    }

    private static List<String> loadFile(String filename) {
        List<String> words = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(
                        WordListLoader.class.getResourceAsStream(filename)))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim().toUpperCase();
                if (line.length() == 5) {
                    words.add(line);
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading: " + filename);
        }

        return words;
    }
}
