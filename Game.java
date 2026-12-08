import java.util.Random;
import java.util.Scanner;

// This class controls the main gameplay of Payload Pursuit
// It connects the Player, Deck, Card and Scoring classes to create a complete playable match.
// I have used a separate Game class to keep the gameplay logic separate from the Main class.

public class Game {

    // Scanner allows the program to receive player input.
    private Scanner scanner;

    // Scoring object handles all scoring calculations.
    private Scoring scoring;

    // Stores the previous player's guess so a bot can use it
    private int lastGuess;

    // The constructor initializes the Scanner and Scoring objects that are needed throughout the match.
    public Game(Scanner scanner) {
        this.scanner = scanner;
        this.scoring = new Scoring();
    }

    // This method controls the complete five-round match.
    // It accepts two Player objects as parameters.
    // It manages the target, turn order, card dealing, scoring and final winner.
    public MatchRecord playMatch(Player player1, Player player2) {

        // Reset the scores before starting a new match
        player1.resetMatchScore();
        player2.resetMatchScore();

        // Initialize the target using Variant D settings.
        int target = RuleConfig.INITIAL_TARGET;

        // Randomly select player goes first.
        Random random = new Random();
        Player firstPlayer;
        if (random.nextBoolean()) {
            firstPlayer = player1;
        } else  {
            firstPlayer = player2;
        }

        System.out.println("\n-----------------------------");
        System.out.println("       MATCH STARTED");
        System.out.println("-----------------------------");
        System.out.println("\n" + firstPlayer.getName() + " will go first");

        // I use a for loop to control the number of rounds in the match.
        // The number of rounds comes from RuleConfig rather than being hard-coded into the loop.

        for (int round = 1; round <= RuleConfig.ROUNDS; round++) {
            System.out.println("\n-----------------------------");
            System.out.println("ROUND " + round);
            System.out.println("-----------------------------");
            System.out.println("Current target: " + target);

            // A new Deck object is created at the beginning of every round.
            // This ensures that each round starts with a complete, freshly shuffled 52-card deck.
            Deck deck = new Deck();
            deck.shuffle();

            // Identify the second player.
            Player secondPlayer;
            if (firstPlayer == player1) {
                secondPlayer = player2;
            } else {
                secondPlayer = player1;
            }

            // Reset the previous guess at the beginning of each round
            lastGuess = 0;

            // First player's turn.
            System.out.println("\n--- FIRST PLAYER ----");
            int firstTotal = playPlayerTurn(
                    firstPlayer, deck, target,
                    deck.cardsRemaining() - 1
            );

            // Second player's turn.
            // The second player sees the first player's result before making their decision.
            System.out.println("--- SECOND PLAYER ----");
            System.out.println(firstPlayer.getName() + " finished with: " + firstTotal);
            int secondTotal = playPlayerTurn(
                    secondPlayer, deck, target,
                    deck.cardsRemaining()
            );

            // After both players have completed their turns, the program checks whether both undershoot or both overshot the
            // current target.
            // The target is adjusted using Variant D values.
            if (firstTotal < target && secondTotal < target) {
                target += RuleConfig.UNDERSHOOT_SHIFT;
                System.out.println("\nBoth players undershot!");
                System.out.println("Target increased by " + RuleConfig.UNDERSHOOT_SHIFT);
            }

            else if (firstTotal > target && secondTotal > target) {
                target -= RuleConfig.OVERSHOOT_SHIFT;
                System.out.println("\nBoth players overshot");
                System.out.println("Target decreased by " + RuleConfig.OVERSHOOT_SHIFT);
            }

            else {
                System.out.println("\nTarget remains unchanged.");
            }

            System.out.println("Next round target: " + target);

            // At the end of each round, I swap the player references so that the other player goes first in the next round.
            // This alternates te starting player fairly.
            firstPlayer = secondPlayer;
        }

        // Match complete.
        System.out.println("\n-----------------------------");
        System.out.println("       MATCH COMPLETE");
        System.out.println("-----------------------------");

        // Record that both players have completed a match.
        player1.recordMatchPlayed();
        player2.recordMatchPlayed();
        player1.recordMatchPerformance();
        player2.recordMatchPerformance();

        // Display final scores.
        System.out.println("\nFINAL SCORES:");
        System.out.println(player1.getName() + ": " + player1.getTotalScore());
        System.out.println(player2.getName() + ": " + player2.getTotalScore());

        // Store the winner's name so it can be saved in the match history.
        String winner;

        // The player with the lowest cumulative score wins the match.
        // Negative scores are possible because a perfect hit awards -5 points.
        if (player1.getTotalScore() < player2.getTotalScore()) {
            winner = player1.getName();
            System.out.println("\nWINNER: " + winner);
            player1.recordWin();
        }

        else if (player2.getTotalScore() < player1.getTotalScore()) {
            winner = player2.getName();
            System.out.println("\nWINNER: " + winner);
            player2.recordWin();
        }

        else {
            winner = "Draw";
            System.out.println("\nThe match is a DRAW");
        }

        // Display the updated player statistics
        System.out.println("\nPLAYER STATISTICS:");
        System.out.println(player1);
        System.out.println(player2);

        // Create a record containing the completed match details.
        //This will allow Main.java to save the result to match_history.txt.
        return new MatchRecord(player1.getName(), player2.getName(), player1.getTotalScore(), player2.getTotalScore(), winner, java.time.LocalDateTime.now());
    }

    // This method manages an individual player's turn.
    // It asks the player how many cards they want, draws those cards and calculates their final score.
    // I have separated this from playMatch() to avoid repeating the same code for both players.
    private int playPlayerTurn(Player player, Deck deck, int target, int maximumGuess) {
        System.out.println("\n" + player.getName() + "'s turn.");
        System.out.println("Cards remaining in deck: " + deck.cardsRemaining());


        // Ask the player how many cards they want.
        int guess = 0;
        boolean validGuess = false;

        // Check whether this player is a simulated bot.
        boolean isBot = player.getName().startsWith("BotPlayer");

        if (isBot) {

            // If the bot is first, it randomly chooses a guess.
            if (lastGuess == 0) {
                int maximumBotGuess = Math.min(
                        RuleConfig.SIMULATION_MAX_GUESS,
                        maximumGuess
                );

                int minimumBotGuess = Math.min(
                        RuleConfig.SIMULATION_MIN_GUESS,
                        maximumBotGuess
                );

                guess = randomGuess(minimumBotGuess, maximumBotGuess);
            }

            // If the bot is second, it uses the previous guess
            // and applies the configured Variant D offset.
            else {
                guess = lastGuess + RuleConfig.SIMULATION_SECOND_OFFSET;
                guess = Math.min(guess, maximumGuess);
            }

            System.out.println(player.getName() + " chooses " + guess + " cards.");
        }

        else {

            // Human players enter their guesses manually.
            while (!validGuess) {
                System.out.print("How many cards would you like? ");

                try {
                    String input = scanner.nextLine().trim();
                    guess = Integer.parseInt(input);

                    if (guess >= 1 && guess <= maximumGuess) {
                        validGuess = true;
                    }

                    else {
                        System.out.println("Please enter a number between 1 and " + maximumGuess + ".");
                    }
                }

                catch (NumberFormatException e) {
                    System.out.println("Invalid input. Please enter a whole number.");
                }
            }
        }

        // Store this guess so the next player can use it if they are a bot.
        lastGuess = guess;


        // Create an array to store the player's hand.
        Card[] hand = new Card[guess];

        // I use an array because the player has made a specific guess about how many cards to draw.
        // The array stores the Card objects drawn during this turn.
        System.out.println("\nCards drawn:");
        for (int i = 0; i < guess; i++) {
            hand[i] = deck.drawCard();
            System.out.println(hand[i]);
        }

        // Calculate the original card total.
        int originalTotal = 0;
        for (Card card : hand) {
            originalTotal += card.getValue();
        }

        // Optimize any Aces in the player's hand
        int optimizedTotal = scoring.optimiseAces(hand, target);

        // Calculate the player's round score
        int roundScore = scoring.calculateScore(optimizedTotal, target);

        // Display the results.
        System.out.println("\nOriginal total: " + originalTotal);
        System.out.println("Optimized total: " + optimizedTotal);
        System.out.println("Target: " + target);
        System.out.println("Round Score: " + roundScore);

        // Add the round score to the player's cumulative score.
        player.addRoundScore(roundScore);
        System.out.println("Cumulative score: " + player.getTotalScore());

        // Return the optimized total so that the main match method can adjust the target.
        return optimizedTotal;
    }

    // Generates a random guess between the supplied minimum and maximum.
    private int randomGuess(int minimum, int maximum) {
        Random random = new Random();
        return random.nextInt(maximum - minimum + 1) + minimum;
    }
}