import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

// This class manages the historical records of Payload Pursuit.
// It uses a manually managed array instead of Java Collections Framework classes.
// File handling ensures match records remain available after the application closes.

public class MatchHistory {

    // File used to permanently store completed matches.
    private final Path filePath = Path.of("match_history.txt");

    // Array used to store match records in memory.
    private MatchRecord[] matches = new MatchRecord[10];

    // Tracks how many positions in the array currently contain matches.
    private int matchCount = 0;

    // This method loads previously saved match records from the text file.
    public void loadHistory() {

        // Reset the array and counter before loading saved records.
        matches = new MatchRecord[10];
        matchCount = 0;

        // Check whether the history file exists.
        if (!Files.exists(filePath)) {
            return;
        }

        // BufferedReader reads the file one line at a time.
        // This avoids using List or ArrayList.
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                // Each record must contain six values.
                if (data.length != 6) {
                    continue;
                }

                try {

                    // Reconstruct the match record from the saved information.
                    MatchRecord record = new MatchRecord(
                            data[0],
                            data[1],
                            Integer.parseInt(data[2]),
                            Integer.parseInt(data[3]),
                            data[4],
                            LocalDateTime.parse(data[5])
                    );

                    // Add the reconstructed match to the array.
                    addMatch(record);

                } catch (NumberFormatException | DateTimeParseException e) {

                    // Skip records containing invalid numbers or dates.
                    System.out.println("Skipping an invalid match record.");

                }
            }

            System.out.println("Match records loaded: " + matchCount);

        } catch (IOException e) {

            System.out.println("Error reading match history.");
        }
    }

    // Increases the array capacity when it becomes full.
    // This allows the program to store more matches without using ArrayList.
    private void increaseCapacity() {

        MatchRecord[] largerArray = new MatchRecord[matches.length * 2];

        // Copy the existing match records into the larger array.
        for (int i = 0; i < matchCount; i++) {
            largerArray[i] = matches[i];
        }

        // Replace the old array with the larger array.
        matches = largerArray;
    }

    // Adds a completed match to the array.
    public void addMatch(MatchRecord record) {

        if (record == null) {
            return;
        }

        // Check whether the array has enough available space.
        if (matchCount == matches.length) {
            increaseCapacity();
        }

        matches[matchCount] = record;
        matchCount++;
    }

    // Saves all completed matches to a text file.
    // Each match is stored on a separate line.
    public void saveHistory() {

        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {

            for (int i = 0; i < matchCount; i++) {

                MatchRecord match = matches[i];

                // Convert the match information into a text record.
                String record = match.getPlayerOne()
                        + "|" + match.getPlayerTwo()
                        + "|" + match.getPlayerOneScore()
                        + "|" + match.getPlayerTwoScore()
                        + "|" + match.getWinner()
                        + "|" + match.getMatchDate();

                writer.write(record);
                writer.newLine();
            }

            System.out.println("Match history saved successfully.");

        } catch (IOException e) {

            System.out.println("Unable to save match history.");
        }
    }

    // Displays all previously completed matches.
    public void displayHistory() {

        System.out.println("\n-------------------------------");
        System.out.println("          MATCH HISTORY");
        System.out.println("-------------------------------");

        if (matchCount == 0) {
            System.out.println("No matches found.");
            return;
        }

        // Display each match with its selection number.
        for (int i = 0; i < matchCount; i++) {
            System.out.println((i + 1) + ". " + matches[i]);
        }
    }

    // Allows the user to replay a previous match by selecting its number.
    public void replayMatch(int matchNumber) {

        // Match numbers start at 1, whereas array indexes start at 0.
        if (matchNumber < 1 || matchNumber > matchCount) {
            System.out.println("Invalid match selection.");
            return;
        }

        // Retrieve the selected match using its array index.
        MatchRecord match = matches[matchNumber - 1];

        System.out.println("\n--------------------------------");
        System.out.println("          MATCH REPLAY");
        System.out.println("--------------------------------");
        System.out.println("Date: " + match.getFormattedDate());
        System.out.println("\nPlayer 1: " + match.getPlayerOne());
        System.out.println("Final Score: " + match.getPlayerOneScore());
        System.out.println("\nPlayer 2: " + match.getPlayerTwo());
        System.out.println("Final Score: " + match.getPlayerTwoScore());
        System.out.println("\nWinner: " + match.getWinner());
        System.out.println("--------------------------------");
    }

    // Searches the match history for a particular player.
    // The search ignores differences between uppercase and lowercase letters.
    public void searchPlayerHistory(String playerName) {

        boolean found = false;

        System.out.println("\nMatches involving " + playerName + ":");

        for (int i = 0; i < matchCount; i++) {

            MatchRecord match = matches[i];

            if (match.getPlayerOne().equalsIgnoreCase(playerName)
                    || match.getPlayerTwo().equalsIgnoreCase(playerName)) {

                System.out.println((i + 1) + ". " + match);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No matches found.");
        }
    }
}