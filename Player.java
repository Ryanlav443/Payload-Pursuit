// This class represents an individual player within payload pursuit.
// I have created a separate Player class to encapsulate player information and behavior.
// This means each player object maintains its own name, scores and match statistics.

public class Player {

    // Instance variables store information belonging to each individual player.
    private String name;
    private int totalScore;
    private int matchesPlayed;
    private int matchWins;

    // This constructor crates a new Player object.
    // It accepts the player's name as a parameter and initializes their statistics to zero.
    public Player(String name) {
        this.name = name;
        this.totalScore = 0;
        this.matchesPlayed = 0;
        this.matchWins = 0;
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

    // This method resets the cumulative score when the player starts a new match.
    // Their historical match wins and matches played are not reset.
    public void resetMatchScore() {
        totalScore = 0;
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
