package org.wordle;

import java.util.*;

public class WordleGame {

    private final String secret;
    private final Set<String> validWordSet; // for fast lookup

    public WordleGame(List<String> answers, List<String> allowedGuesses) {

        // Secret word only from answers
        Random random = new Random();
        this.secret = answers.get(random.nextInt(answers.size()));

        // valid words = answers + allowed guesses
        this.validWordSet = new HashSet<>();
        this.validWordSet.addAll(answers);
        this.validWordSet.addAll(allowedGuesses);
    }

    public boolean isValidWord(String word) {
        return validWordSet.contains(word.toUpperCase());
    }

    /**
     * Evaluate a 5-letter guess.
     */
    public char[] evaluateGuess(String guess) {
        char[] result = new char[5];
        char[] secretArr = secret.toCharArray();
        char[] guessArr = guess.toCharArray();

        // Frequency count of letters in secret (excluding correct positions)
        int[] freq = new int[26];

        // PASS 1: Mark greens and build frequency of remaining letters
        for (int i = 0; i < 5; i++) {
            if (guessArr[i] == secretArr[i]) {
                result[i] = 'G';
            } else {
                int idx = secretArr[i] - 'A';
                freq[idx]++;
            }
        }

        // PASS 2: Mark yellows or grays
        for (int i = 0; i < 5; i++) {
            if (result[i] == 'G')
                continue; // already handled

            int idx = guessArr[i] - 'A';

            if (idx >= 0 && idx < 26 && freq[idx] > 0) {
                result[i] = 'Y';
                freq[idx]--; // consume one instance
            } else {
                result[i] = 'X';
            }
        }

        return result;
    }

    public boolean isWin(String guess) {
        return guess.equals(secret);
    }

    public String getSecret() {
        return secret;
    }
}
