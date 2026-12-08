import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// This class represents an individual completed match.
// It stores information about the players, their final scores, the winner and when the match took place.
// Separating match information into its own class improves organization and demonstrates encapsulation.

public class MatchRecord {
    private String playerOne;
    private String playerTwo;
    private int playerOneScore;
    private int playerTwoScore;
    private String winner;
    private LocalDateTime matchDate;

    // Constructor initializes all match information.
    public MatchRecord(String playerOne, String playerTwo, int playerOneScore, int playerTwoScore, String winner, LocalDateTime matchDate) {
        this.playerOne = playerOne;
        this.playerTwo = playerTwo;
        this.playerOneScore = playerOneScore;
        this.playerTwoScore = playerTwoScore;
        this.winner = winner;
        this.matchDate = matchDate;
    }

    // Getters allow other classes to access match information
    public String getPlayerOne() {
        return playerOne;
    }

    public String getPlayerTwo() {
        return playerTwo;
    }

    public int getPlayerOneScore() {
        return playerOneScore;
    }

    public int getPlayerTwoScore() {
        return playerTwoScore;
    }

    public String getWinner() {
        return winner;
    }

    public LocalDateTime getMatchDate() {
        return matchDate;
    }

    // This method converts the match date into a readable format for displaying in the match history.
    public String getFormattedDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return matchDate.format(formatter);
    }

    // Provides a readable representation of a match
    @Override
    public String toString() {
        return getFormattedDate() + " | " + playerOne + " (" + playerOneScore + ")" + " vs " + playerTwo + " (" + playerTwoScore + ")" + " | WINNER: " + winner;
    }
}