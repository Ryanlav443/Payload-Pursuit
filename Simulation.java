import java.util.Random;

// This class is responsible for running automated simulations of Payload Pursuit.
// Instead of requiring two human players, the simulation creates two computer-controlled players.
// It uses random card guesses and the existing scoring system to automatically complete matches.
// This demonstrates randomization, loops, arrays, object-oriented programming and statistical analysis.

public class Simulation {

    // Random generates the computer players' card guesses.
    private Random random = new Random();

    // Reuse the existing scoring class.
    private Scoring scoring = new Scoring();

    // This method runs a specified number of automated matches.
    // It keeps track of the total scores and match wins for both computer-controlled players.
    // This allows us to compare their performance across multiple matches.
    public void runSimulation(int numberOfMatches) {
        int computerOneWins = 0;
        int computerTwoWins = 0;
        int computerOneTotal = 0;
        int computerTwoTotal = 0;
        int draws = 0;

        // Generate two different bot names between BotPlayer01 and BotPlayer10
        int botOneNumber = random.nextInt(10) + 1;
        int botTwoNumber = random.nextInt(10) + 1;

        // Make sure the two simulated players have different names
        while (botTwoNumber == botOneNumber) {
            botTwoNumber = random.nextInt(10) + 1;
        }
        String botOneName = String.format("BotPlayer%02d", botOneNumber);
        String botTwoName = String.format("BotPlayer%02d", botTwoNumber);

        // Store the highest and lowest scores achieved during the simulation.
        int highestComputerOneScore = Integer.MIN_VALUE;
        int lowestComputerOneScore = Integer.MAX_VALUE;
        int highestComputerTwoScore = Integer.MIN_VALUE;
        int lowestComputerTwoScore = Integer.MAX_VALUE;
        System.out.println("\n-------------------------------");
        System.out.println("       SIMULATION MODE");
        System.out.println("-------------------------------");
        System.out.println("Simulating " + numberOfMatches + " matches...");

        // This for loop controls how many matches the computer players will complete.
        // Every iteration represents one complete match.
        for (int match = 1; match <= numberOfMatches; match++) {

            // Reset scores at the beginning of each match
            int playerOneScore = 0;
            int playerTwoScore = 0;

            // Set the initial target.
            int target = RuleConfig.INITIAL_TARGET;

            // Randomly decide which computer starts first.
            boolean playerOneStarts = random.nextBoolean();

            // Each match contains the configured number of rounds.
            for (int round = 1; round <= RuleConfig.ROUNDS; round++) {

                // Create and shuffle a fresh deck.
                Deck deck = new Deck();
                deck.shuffle();

                // Generate the first player's random guess.
                int firstGuess = random.nextInt(RuleConfig.SIMULATION_MAX_GUESS - RuleConfig.SIMULATION_MIN_GUESS + 1) + RuleConfig.SIMULATION_MIN_GUESS;

                // The second player uses the configured offset.
                // For Variant D, the second guess is one higher than the first player's guess.
                int secondGuess = firstGuess + RuleConfig.SIMULATION_SECOND_OFFSET;

                // Make sure the second guess does not exceed the number of remaining cards.
                secondGuess = Math.min(secondGuess, deck.cardsRemaining() - firstGuess);

                // Determine which computer plays first.
                int firstPlayerTotal;
                int secondPlayerTotal;
                int firstPlayerScore;
                int secondPlayerScore;

                // Deal cards according to the starting order.
                if (playerOneStarts) {
                    firstPlayerTotal = drawAndCalculate(deck, firstGuess, target);
                    firstPlayerScore = scoring.calculateScore(firstPlayerTotal, target);
                    secondPlayerTotal = drawAndCalculate(deck, secondGuess, target);
                    secondPlayerScore = scoring.calculateScore(secondPlayerTotal, target);
                }

                else {
                    firstPlayerTotal = drawAndCalculate(deck, firstGuess, target);
                    firstPlayerScore = scoring.calculateScore(firstPlayerTotal, target);
                    secondPlayerTotal = drawAndCalculate(deck, secondGuess, target);
                    secondPlayerScore = scoring.calculateScore(secondPlayerTotal, target);
                }

                // Add scores to the correct computer player.
                // The starting player changes each round.
                if (playerOneStarts) {
                    playerOneScore += firstPlayerScore;
                    playerTwoScore += secondPlayerScore;
                }

                else {
                    playerTwoScore += firstPlayerScore;
                    playerOneScore += secondPlayerScore;
                }

                // Apply the Variant D target adjustments.
                if (firstPlayerTotal < target && secondPlayerTotal < target) {
                    target += RuleConfig.UNDERSHOOT_SHIFT;
                }

                else if (firstPlayerTotal > target && secondPlayerTotal > target) {
                    target -= RuleConfig.OVERSHOOT_SHIFT;
                }

                // Alternate the starting player for the next round.
                playerOneStarts = !playerOneStarts;
            }

            // Match is complete.
            // Add both players' scores to the overall totals.
            computerOneTotal += playerOneScore;
            computerTwoTotal += playerTwoScore;

            // Update Computer Player 1's highest and lowest match scores.
            highestComputerOneScore = Math.max(highestComputerOneScore, playerOneScore);
            lowestComputerOneScore = Math.min(lowestComputerOneScore, playerOneScore);

            // Update Computer Player 2's highest and lowest match scores.
            highestComputerTwoScore = Math.max(highestComputerTwoScore, playerTwoScore);
            lowestComputerTwoScore = Math.min(lowestComputerTwoScore, playerTwoScore);


            // Identify the match winner.
            // The lowest core wins
            if (playerOneScore < playerTwoScore) {
                computerOneWins++;
            }
            else if (playerTwoScore < playerOneScore) {
                computerTwoWins++;
            }
            else {

                // Both players have the same score, so the match is a draw.
                draws++;
            }
        }

        // Once all simulation have completed, the program calculates average scores and win percentages.
        // This provides a statistical comparison of the two computer-controlled players.
        double averageOne = (double)  computerOneTotal / numberOfMatches;
        double averageTwo = (double)  computerTwoTotal / numberOfMatches;
        double winPercentageOne = (double) computerOneWins / numberOfMatches * 100;
        double winPercentageTwo = (double) computerTwoWins / numberOfMatches * 100;
        double drawPercentage = (double) draws / numberOfMatches * 100;

        // Display simulation results.
        System.out.println("\n-------------------------------");
        System.out.println("       SIMULATION RESULTS");
        System.out.println("-------------------------------");
        System.out.println(botOneName + ":");
        System.out.println("Total score: " + computerOneTotal);
        System.out.printf("Average score: %.2f%n", averageOne);
        System.out.println("Matches won:  " + computerOneWins);
        System.out.printf("Win percentage: %.2f%%%n", winPercentageOne);
        System.out.println("Highest match score: " + highestComputerOneScore);
        System.out.println("Lowest match score: " + lowestComputerOneScore);
        System.out.println(botTwoName + ":");
        System.out.println("Total score: " + computerTwoTotal);
        System.out.printf("Average score: %.2f%n", averageTwo);
        System.out.println("Matches won:  " + computerTwoWins);
        System.out.printf("Win percentage: %.2f%%%n", winPercentageTwo);
        System.out.println("Highest match score: " + highestComputerTwoScore);
        System.out.println("Lowest match score: " + lowestComputerTwoScore);
        System.out.println("\nDraw Statistics:");
        System.out.println("Matches Drawn: " + draws);
        System.out.printf("Draw percentage: %.2f%%%n", drawPercentage);


        // Identify the better-performing simulated player.
        System.out.println("\n-------------------------------");
        System.out.println("       SIMULATION WINNER");
        System.out.println("-------------------------------");

        if (computerOneWins > computerTwoWins) {
            System.out.println(botOneName + " performed better.");
        }

        else if (computerTwoWins > computerOneWins) {
            System.out.println(botTwoName + " performed better.");
        }

        else if (averageOne < averageTwo) {
            System.out.println("Both players won the same number of matches.");
            System.out.println(botOneName + " performed better with a lower average score.");
        }

        else if (averageTwo < averageOne) {
            System.out.println("Both players won the same number of matches.");
            System.out.println(botTwoName + " performed better with a lower average score.");
        }

        else {
            System.out.println("The simulation finished a draw.");
        }
    }

    // This helper method deals a hand of cards and calculates its optimized total.
    // I have separated this functionality from thr main simulation method to avoid repeating code.
    // It also reuses the existing Ace optimization algorithm.
    private int drawAndCalculate(Deck deck, int guess, int target) {

        // Create an array to store the drawn cards.
        Card[] hand = new Card[guess];

        // Draw the requested number of cards.
        for  (int i = 0; i < guess; i++) {
            hand[i] = deck.drawCard();
        }

        // Return the optimized card total.
        return scoring.optimiseAces(hand, target);
    }
}