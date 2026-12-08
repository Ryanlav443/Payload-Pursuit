import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

// This class manages persistent player information.
// Player information is stored in players.txt.
// I use an array instead of ArrayList because the coursework
// specification prohibits the Java Collections Framework.

public class PlayerDatabase {

    // File used to store player records.
    private final Path filePath = Path.of("players.txt");

    // Array used to store Player objects.
    private Player[] players = new Player[10];

    // Keeps track of how many players are currently stored.
    private int playerCount = 0;

    // This method increases the array capacity when it becomes full.
    // This allows the database to store more players without using ArrayList.
    private void increaseCapacity() {

        Player[] largerArray = new Player[players.length * 2];

        // Copy the existing players into the larger array.
        for (int i = 0; i < playerCount; i++) {
            largerArray[i] = players[i];
        }

        players = largerArray;
    }

    // This method loads player records from the text file.
    // Each line contains five values separated by the | character.
    public void loadPlayers() {

        // Reset the database before loading saved records.
        playerCount = 0;

        // Check whether the file already exists.
        if (!Files.exists(filePath)) {
            return;
        }

        // BufferedReader reads the file one line at a time.
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                // Skip records that do not contain all five values.
                if (data.length != 5) {
                    continue;
                }

                try {

                    String name = data[0].trim();
                    int matches = Integer.parseInt(data[1].trim());
                    int wins = Integer.parseInt(data[2].trim());
                    int historicalScore = Integer.parseInt(data[3].trim());
                    int bestScore = Integer.parseInt(data[4].trim());

                    // Validate the information before creating the player.
                    if (name.isEmpty()
                            || matches < 0
                            || wins < 0
                            || wins > matches) {
                        continue;
                    }

                    // Increase the array size if there is no available space.
                    if (playerCount == players.length) {
                        increaseCapacity();
                    }

                    // Create the player using their saved statistics.
                    players[playerCount] = new Player(
                            name,
                            matches,
                            wins,
                            historicalScore,
                            bestScore
                    );

                    playerCount++;

                } catch (NumberFormatException e) {

                    // Ignore records containing invalid numerical values.
                    System.out.println("Skipping an invalid player record.");
                }
            }

            System.out.println("Player records loaded: " + playerCount);

        } catch (IOException e) {

            System.out.println("Unable to load player records.");
        }
    }

    // This method searches for an existing player.
    // If the player exists, their previous statistics are retained.
    // Otherwise, a new Player object is created.
    public Player findOrCreatePlayer(String name) {

        // Search through the players currently stored in the array.
        for (int i = 0; i < playerCount; i++) {

            if (players[i].getName().equalsIgnoreCase(name)) {
                return players[i];
            }
        }

        // Increase capacity if the array is full.
        if (playerCount == players.length) {
            increaseCapacity();
        }

        // Create and store a new player.
        Player newPlayer = new Player(name);

        players[playerCount] = newPlayer;
        playerCount++;

        return newPlayer;
    }

    // This method saves all player statistics to a file.
    // BufferedWriter writes each player's information as a separate line.
    public void savePlayers() {

        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {

            for (int i = 0; i < playerCount; i++) {

                Player player = players[i];

                // Convert the player's information into a text record.
                String record = player.getName()
                        + "|" + player.getMatchesPlayed()
                        + "|" + player.getMatchWins()
                        + "|" + player.getTotalHistoricalScore()
                        + "|" + player.getBestMatchScore();

                writer.write(record);
                writer.newLine();
            }

            System.out.println("Player records saved successfully.");

        } catch (IOException e) {

            System.out.println("Unable to save player records.");
        }
    }

    // This method creates a leaderboard by sorting players.
    // Players are ranked by wins first and win percentage second.
    // I use a manual sorting algorithm instead of Comparator.
    public void displayLeaderboard() {

        if (playerCount == 0) {
            System.out.println("\nNo player records available.");
            return;
        }

        // Create a separate array so the original database order is preserved.
        Player[] rankedPlayers = new Player[playerCount];

        for (int i = 0; i < playerCount; i++) {
            rankedPlayers[i] = players[i];
        }

        // Use a bubble sort to rank the players.
        // Players with more wins are placed before players with fewer wins.
        for (int i = 0; i < playerCount - 1; i++) {

            for (int j = 0; j < playerCount - 1 - i; j++) {

                Player first = rankedPlayers[j];
                Player second = rankedPlayers[j + 1];

                boolean shouldSwap = false;

                // Compare the number of match wins.
                if (first.getMatchWins() < second.getMatchWins()) {

                    shouldSwap = true;

                }
                // If wins are equal, compare win percentages.
                else if (first.getMatchWins() == second.getMatchWins()
                        && first.getWinPercentage() < second.getWinPercentage()) {

                    shouldSwap = true;
                }

                // Swap the players if they are in the wrong order.
                if (shouldSwap) {

                    rankedPlayers[j] = second;
                    rankedPlayers[j + 1] = first;
                }
            }
        }

        // Display the completed leaderboard.
        System.out.println("\n-----------------------------");
        System.out.println("       LEADERBOARD");
        System.out.println("-----------------------------");

        for (int i = 0; i < playerCount; i++) {

            Player player = rankedPlayers[i];

            System.out.printf(
                    "%n%d. %s%n",
                    i + 1,
                    player.getName()
            );

            System.out.println("   Matches Played: " + player.getMatchesPlayed());
            System.out.println("   Matches Won: " + player.getMatchWins());
            System.out.printf("   Win Percentage: %.2f%%%n", player.getWinPercentage());
            System.out.println("   Average Match Score: " + player.getAverageMatchScore());
            System.out.println("   Best Match Score: " + player.getBestMatchScore());
        }
    }

    // Searches for a player using their name.
    // The search ignores differences between uppercase and lowercase letters.
    public void searchPlayerStatistics(String name) {

        for (int i = 0; i < playerCount; i++) {

            if (players[i].getName().equalsIgnoreCase(name)) {

                // Display the selected player's performance information.
                players[i].displayPerformanceAnalytics();
                return;
            }
        }

        // Display a message if no matching player was found.
        System.out.println("\nNo player with that name found.");
    }

    // Searches the database for a player using their name.
    // Returns the Player object if found, otherwise returns null.
    private Player findPlayerByName(String name) {

        // Search through the players stored in the array.
        for (int i = 0; i < playerCount; i++) {

            // Ignore differences between upper and lower case letters
            if (players[i].getName().equalsIgnoreCase(name)) {
                return players[i];
            }
        }

        // Return null of no matching player exists
        return null;
    }

    // Compares the performance statistics of two players.
    // Displays matches played, total wins and win percentage.
    public void compareTwoPlayers(String name1, String name2) {

        // Find both players in the database
        Player player1 = findPlayerByName(name1);
        Player player2 = findPlayerByName(name2);

        // Check whether both players exist.
        if (player1 == null || player2 == null) {
            System.out.println("\nOne or both players could not be found.");
            return;
        }

        // Prevent comparing a player against themselves
        if (player1.getName().equalsIgnoreCase(player2.getName())) {
            System.out.println("\nPlease enter two different players.");
            return;
        }

        // Display the comparison results.
        System.out.println("\n---------- PLAYER COMPARISON ----------");
        System.out.println("\n" + player1.getName());
        System.out.println("Matches Played: " + player1.getMatchesPlayed());
        System.out.println("Total Wins: " + player1.getMatchWins());
        System.out.printf("Win Percentage: %.2f%%%n", player1.getWinPercentage());
        System.out.println("\n" + player2.getName());
        System.out.println("Matches Played: " + player2.getMatchesPlayed());
        System.out.println("Total Wins: " + player2.getMatchWins());
        System.out.printf("Win Percentage: %.2f%%%n", player2.getWinPercentage());
        System.out.println("---------------------------------------");
    }


    // Displays players who have achieved more than a specified
    // number of match wins.
    public void listPlayersWithMoreThanWins(int minimumWins) {

        // Tracks whether any players meet the requirement.
        boolean foundPlayer = false;
        System.out.println("\n------ PLAYERS WITH MORE THAN "
                + minimumWins + " WINS ------");

        // Search through every player in the database.
        for (int i = 0; i < playerCount; i++) {
            Player player = players[i];

            // Only display players whose wins exceed the threshold.
            if (player.getMatchWins() > minimumWins) {
                foundPlayer = true;
                System.out.println("\nPlayer: " + player.getName());
                System.out.println("Matches Played: " + player.getMatchesPlayed());
                System.out.println("Total Wins: " + player.getMatchWins());
                System.out.printf("Win Percentage: %.2f%%%n", player.getWinPercentage());
            }
        }

        // Display a message if nobody meets the requirement.
        if (!foundPlayer) {
            System.out.println("No players found with more than " + minimumWins + " wins.");
        }
        System.out.println("---------------------------------------");
    }

}