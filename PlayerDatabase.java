import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// This class manages persistent player information.
// I have separated file handling from the player class.
// This follows the single responsibility principle because Player manages player information, while PlayerDatabase manages storing and retrieving that information.
// Player information is stored in player.txt.

public class PlayerDatabase {

    // File used to store player records.
    private final Path filePath = Path.of("players.txt");

    // Stores all players loaded from the file.
    private List<Player> players = new ArrayList<>();

    // This method loads player records from the text file.
    // Each line contains a player's name, matches played and match wins, separated by the | character.
    public void loadPlayers() {
        players.clear();

        // Check whether the file already exists.
        if (!Files.exists(filePath)) {
            return;
        }

        try {
            List<String> lines = Files.readAllLines(filePath);

            // Read each player's record.
            for (String line : lines) {
                String[] data = line.split("\\|", -1);
                if (data.length != 3) {
                    continue;
                }

                try {
                    String name = data[0].trim();
                    int matches = Integer.parseInt(data[1]);
                    int wins = Integer.parseInt(data[2]);
                    if (name.isEmpty()
                            || matches < 0
                            || wins < 0
                            || wins > matches) {
                        continue;
                    }

                    players.add(new Player(name, matches, wins));
                }

                catch (NumberFormatException e) {
                    System.out.println("Skipping an invalid player record.");
                }
            }

            System.out.println("Player records loaded: " + players.size());
        }

        catch (IOException e) {
            System.out.println("Unable to load player records.");
        }
    }

    // This method searches for an existing player.
    // If the player exists, their previous statistics are retained.
    // If they do not exist, a new Player object is created.
    public Player findOrCreatePlayer(String name) {
        for (Player player : players) {
            if (player.getName().equalsIgnoreCase(name)) {
                return player;
            }
        }

        Player newPlayer = new Player(name);
        players.add(newPlayer);
        return newPlayer;
    }

    // This method saves all player statistics to a file.
    // I use loop to process every Player object.
    // The information is converted into text and written to players.txt.
    public void savePlayers() {
        List<String> lines = new ArrayList<>();
        for (Player player : players) {
            String record = player.getName()
                    + "|" + player.getMatchesPlayed()
                    + "|" + player.getMatchWins();
            lines.add(record);
        }

        try {
            Files.write(
                    filePath,
                    lines,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );

            System.out.println("Player records saved successfully.");
        }

        catch (IOException e) {
            System.out.println("Unable to save player records.");
        }
    }

    // This method creates a leaderboard by sorting players according to their match wins.
    // If two players have the same number of wins, their win percentages are compared.
    // I use Java's Comparator to organize the players without having to write a sorting algorithm manually.
    public void displayLeaderboard() {
        if (players.isEmpty()) {
            System.out.println("\nNo player records available.");
            return;
        }

        // Create a separate list so the original player collection is not rearranged.
        List<Player> rankedPlayers = new ArrayList<>(players);

        // Sort by wins, then win percentage.
        rankedPlayers.sort(
                Comparator.comparingInt(Player::getMatchWins)
                        .reversed()
                        .thenComparing(
                                Comparator.comparingDouble(
                                        Player::getWinPercentage
                                ).reversed()
                        )
        );

        System.out.println("\n-----------------------------");
        System.out.println("       LEADERBOARD");
        System.out.println("-----------------------------");

        for (int i = 0; i < rankedPlayers.size(); i++) {
            Player player = rankedPlayers.get(i);
            System.out.printf(
                    "%d. %-15s WINS: %d | WIN RATE: %.1f%%%n",
                    i + 1,
                    player.getName(),
                    player.getMatchWins(),
                    player.getWinPercentage()
            );
        }
    }
}
