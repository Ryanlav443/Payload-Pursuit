import java.util.Locale;

// This class represents an individual player within payload pursuit.
// I have created a separate Player class to encapsulate player information and behavior.
// This means each player object maintains its own name, scores and match statistics.

public class Player {

    // Instance variables store information belonging to each individual player.
    private String name;
    private int totalScore;
    private int matchesPlayed;
    private int matchWins;

    // Stores the combined scores from all completed matches.
    private int totalHistoricalScore;

    // Stores the lowest cumulative match score achieved by the player.
    private int bestMatchScore;

    // This constructor creates a new Player.
    // It accepts the player's name as a parameter and initializes their statistics to zero.
    public Player(String name) {
        this.name = name;
        this.totalScore = 0;
        this.matchesPlayed = 0;
        this.matchWins = 0;
        this.totalHistoricalScore = 0;
        this.bestMatchScore = Integer.MAX_VALUE;
    }

    // This overloaded constructor allows an existing player's statistics to be restored from a file.
    // Constructor overloading means having multiple constructors with different parameter lists.
    public Player(String name, int matchesPlayed, int matchWins, int totalHistoricalScore, int bestMatchScore) {
        this.name = name;
        this.totalScore = 0;
        this.matchesPlayed = matchesPlayed;
        this.matchWins = matchWins;
        this.totalHistoricalScore = 0;
        this.bestMatchScore = Integer.MAX_VALUE;
    }

    // These getter methods allow other classes to retrieve private player information.
    // This demonstrates encapsulation because the instance variables cannot be accessed directly from outside this class.
    public String getName() {
        return name;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public int getMatchesPlayed() {
        return matchesPlayed;
    }

    public int getMatchWins() {
        return matchWins;
    }

    // Returns the player's combined score across all completed matches.
    public int getTotalHistoricalScore() {
        return totalHistoricalScore;
    }

    // This method adds a player's round score to their cumulative match score.
    // It is called after each round so that the player's overall score is maintained.
    public void addRoundScore(int roundScore) {
        totalScore += roundScore;
    }

    // This method increases the number of matches played by the player.
    // It wil be useful later when implementing the leaderboard and player comparison.
    public void recordMatchPlayed() {
        matchesPlayed++;
    }

    // This method increases the player's win tally when they win a completed match.
    // These statistics wi;; eventually be used by the leaderboard system.
    public void recordWin() {
        matchWins++;
    }

    // Records the player's final score when a match is completed.
    // This allows the application to calculate historical performance.
    public void recordMatchPerformance() {

        // Add the completed match score to the historical total.
        totalHistoricalScore += totalScore;

        // Update the best score if the current score is lower.
        if (totalScore < bestMatchScore) {
            bestMatchScore = totalScore;
        }
    }

    // This method resets the cumulative score when the player starts a new match.
    // Their historical match wins and matches played are not reset.
    public void resetMatchScore() {
        totalScore = 0;
    }

    // This method calculates the player's win percentage.
    // I use double rather than int because percentages can contain decimal values.
    // The condition prevents division by zero when a player has not completed any matches.
    public double getWinPercentage() {
        if (matchesPlayed == 0) {
            return 0.0;
        }

        return ((double) matchWins / matchesPlayed) * 100;
    }

    // Calculate the average score across all completed matches.
    public double getAverageMatchScore() {
        if (matchesPlayed == 0) {
            return 0.0;
        }
        return (double) totalHistoricalScore / matchesPlayed;
    }

    // Returns the player's lowest cumulative match score.
    public int getBestMatchScore() {
        if (matchesPlayed == 0) {
            return 0;
        }
        return bestMatchScore;
    }

    // Displays a detailed summary of the player's historical performance.
    // This provides more information than the standard player toString() method.
    public void displayPerformanceAnalytics() {
        System.out.println("\n--- PERFORMANCE ANALYTICS ---");
        System.out.println("Player: " + name);
        System.out.println("Matches Played: " + matchesPlayed);
        System.out.println("Matches Won: " + matchWins);

        // Formant the win percentage to two decimal places.
        System.out.printf(Locale.UK, "Win Percentage: %.2f%%%n", getWinPercentage());

        // Display the average match score.
        System.out.printf(Locale.UK, "Average Match Score: %.2f%n", getAverageMatchScore());

        // Display the player's best match score.
        System.out.println("Best Match Score: " + getBestMatchScore());
    }

    // This method provides a readable summary of the player's information.
    // Overriding toString makes it easier to display player information in the console.
    @Override
    public String toString() {
        return "Player: " + name
                + " | Total: " + totalScore
                + " | Matches Played: " + matchesPlayed
                + " | Match Wins: " + matchWins;
    }
}