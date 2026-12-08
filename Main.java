// COM498 PAYLOAD PURSUIT

// Generated with help from Claude AI

// ASSIGNED VARIANT: D
// Student ID ends in 9.

// Variant D settings:
// 5 rounds per match
// Initial target 40
// Overshoot multiplier: 3
// Perfect hit bonus: -5
// Target shifts: +5 / -5

// This is the Main class, which acts as the starting point of my Java application
// The main method is executed when the program is launched.

import java.util.Scanner;

public class Main {

    // Main Method, the starting point of the Game
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Create the database object.
        // This manages loading and saving player records.
        PlayerDatabase database = new PlayerDatabase();

        // Load previously saved player records.
        database.loadPlayers();

        // Create the match history object.
        // This manages loading and saving completed match records.
        MatchHistory history = new MatchHistory();

        // Load previously saved match history when the application starts.
        history.loadHistory();

        // Create the Game object
        Game game = new Game(scanner);

        // Create the simulation object for automated matches.
        Simulation simulation = new Simulation();

        // Variable controls whether the application runs.
        boolean running = true;

        // This while loop keeps the application running until the user chooses to exit.
        // It means players can access multiple features without restarting the program.
        while (running) {
            displayMenu();
            System.out.print("Enter your choice: ");
            String choice = scanner.nextLine().trim();

            // Switch statements allow the program to select an action based on the user's choice.
            switch (choice) {
                case "1":

                    // Start a new match
                    playNewMatch(scanner, game, database, history);
                    break;

                case "2":

                    // Display the leaderboard.
                    database.displayLeaderboard();
                    break;

                case "3":

                    // Display game instructions
                    displayInstructions();
                    break;

                case "4":

                    // Simulation Mode allows the user to run automated matches without human interaction
                    // The user chooses how many matches to simulate.
                    System.out.println("\nHow many matches would you like to simulate? ");
                    String input = scanner.nextLine().trim();
                    try {
                        int numberOfMatches = Integer.parseInt(input);

                        // Validate the requested number of matches.
                        if (numberOfMatches < 1 || numberOfMatches > 10000) {
                            System.out.println("Please input a number between 1 and 10000.");
                        } else {

                            // Run the automated simulation
                            simulation.runSimulation(numberOfMatches);
                        }
                    }

                    catch (NumberFormatException e) {

                        // Handle letters or invalid numerical input.
                        System.out.println("Invalid input. Please try again.");
                    }

                    break;

                case "5":

                    // Allow the user to view or search previous matches
                    displayMatchHistory(scanner, history);
                    break;

                case "6":

                    // Allow users to search for an individual player statistics.
                    System.out.println("\nEnter a players name: ");
                    String playerName = scanner.nextLine().trim();

                    // Prevent the user from searching with an empty name.
                    if (playerName.isEmpty()) {
                        System.out.println("Invalid input. Please try again.");
                    } else {
                        database.searchPlayerStatistics(playerName);
                    }
                    break;

                case "7":
                    System.out.println("\nEnter the first player's name:");
                    String firstPlayer = scanner.nextLine().trim();
                    System.out.println("Enter the second player's name:");
                    String secondPlayer = scanner.nextLine().trim();
                    if (firstPlayer.isEmpty() || secondPlayer.isEmpty()) {
                        System.out.println("Player names cannot be empty.");
                    } else {
                        database.compareTwoPlayers(firstPlayer, secondPlayer);
                    }
                    break;

                case "8":
                    System.out.println("\nEnter the minimum number of wins:");
                    String winsInput = scanner.nextLine().trim();
                    try {
                        int minimumWins = Integer.parseInt(winsInput);
                        if (minimumWins < 0) {
                            System.out.println("Please enter zero or a positive number.");
                        } else {
                            database.listPlayersWithMoreThanWins(minimumWins);
                        }

                    } catch (NumberFormatException e) {
                        System.out.println("Please enter a valid whole number.");
                    }
                    break;

                case "9":

                    // Save player information before exiting.
                    database.savePlayers();
                    history.saveHistory();
                    System.out.println("\nThank you for playing Payload Pursuit.");
                    running = false;
                    break;
                default:

                    // Handle invalid menu selections.
                    System.out.println("\nInvalid choice. Please select an option 1 and 7.");
            }
        }

        // Close the Scanner when the application finishes.
        scanner.close();
    }

    // This method displays the main menu.
    // I have created a separate method rather than placing all the menu output inside main().
    // This makes the code easier to read and maintain.
    private static void displayMenu() {
        System.out.println("--------------------------------------");
        System.out.println("           Payload Pursuit");
        System.out.println("--------------------------------------");
        System.out.println("1. Play New Match");
        System.out.println("2. View Leaderboard");
        System.out.println("3. Instructions");
        System.out.println("4. Simulation Mode");
        System.out.println("5. Match History");
        System.out.println("6. Search Player Statistics");
        System.out.println("7. Compare Two Players");
        System.out.println("8. List Players with more than X Wins");
        System.out.println("9. Exit");
        System.out.println("--------------------------------------");
    }

    // This method handles starting a new match.
    // It collects two player names and retrieves their existing records from PlayerDatabase.
    // If a player is new, a new Player is created.
    // If they already exist, their previous statistics are retained.
    public static void playNewMatch(Scanner scanner, Game game, PlayerDatabase database, MatchHistory history) {
        System.out.println("\n--- NEW MATCH ---");

        // Collect the first player's name.
        System.out.println("\nEnter Player 1 name: ");
        String name1 = scanner.nextLine().trim();
        while (name1.isEmpty()) {
            System.out.println("Name cannot be empty. Try again: ");
            name1 = scanner.nextLine().trim();
        }


        // Ask whether the player wants a human or bot opponent.
        System.out.println("\nChoose your opponent:");
        System.out.println("1. Human player");
        System.out.println("2. Computer opponent");
        String opponentChoice = scanner.nextLine().trim();

        // Validate the opponent selection.
        while (!opponentChoice.equals("1") && !opponentChoice.equals("2")) {
            System.out.println("Invalid choice. Enter 1 for Human or 2 for Computer:");
            opponentChoice = scanner.nextLine().trim();
        }
        Player player2;
        if (opponentChoice.equals("1")) {

            // Collect the second human player's name.
            System.out.println("Enter Player 2 name: ");
            String name2 = scanner.nextLine().trim();
            while (name2.isEmpty() || name2.equalsIgnoreCase(name1)) {
                if (name2.isEmpty()) {
                    System.out.println("Name cannot be empty. Try again: ");
                } else {
                    System.out.println("Names must be different. Enter another name: ");
                }
                name2 = scanner.nextLine().trim();
            }

            // Find an existing player or create a new one.
            player2 = database.findOrCreatePlayer(name2);
        }
        else {

            // Generate a random bot name between BotPlayer01 and BotPlayer10.
            int botNumber = (int) (Math.random() * 10) + 1;
            String botName = String.format("BotPlayer%02d", botNumber);

            // Ensure the bot does not have the same name as Player 1.
            while (botName.equalsIgnoreCase(name1)) {
                botNumber = (int) (Math.random() * 10) + 1;
                botName = String.format("BotPlayer%02d", botNumber);
            }
            System.out.println("Your opponent is " + botName + ".");

            // Create a temporary bot player.
            // The bot is not added to the permanent player database.
            player2 = new Player(botName);
        }

        // Find existing players or create new ones.
        Player player1 = database.findOrCreatePlayer(name1);

        // Start the match.
        MatchRecord record = game.playMatch(player1, player2);

        // Add the completed match to the history collection.
        history.addMatch(record);

        // Save the match history to the text file.
        history.saveHistory();

        // Save updated statistics after the match
        database.savePlayers();
        System.out.println("\nMatch successfully saved to history.");
    }

    // This method provides instructions to the players.
    // Keeping instructions in a separate method means they can be displayed whenever the user needs them.
    public static void displayInstructions() {
        System.out.println("\n-------------------------------");
        System.out.println("        GAME INSTRUCTIONS");
        System.out.println("-------------------------------");
        System.out.println("1. Two players compete against each other.");
        System.out.println("2. Each match contains five rounds.");
        System.out.println("3. Players guess how many cards to draw.");
        System.out.println("4. The aim is to get as close as possible to the target.");
        System.out.println("5. Aces can be valued as 1 or 11.");
        System.out.println("6. Overshooting the target receives a penalty.");
        System.out.println("7. The target can be change between rounds.");
        System.out.println("8. The player with the lowest cumulative score wins.");
        System.out.println("-------------------------------");
    }

    // This method allows users to view all previous matches or search for matches involving a particular player.
    public static void displayMatchHistory(Scanner scanner, MatchHistory history) {
        System.out.println("\n---------- MATCH HISTORY ----------");
        System.out.println("1. View All Matches");
        System.out.println("2. Search By Player Name");
        System.out.println("3. Replay a Match");
        System.out.print("Enter your choice: ");
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":

                // Display every saved match
                history.displayHistory();
                break;

            case "2":

                // Ask the user which player's matches they want to find
                System.out.println("\nEnter player name: ");
                String playerName = scanner.nextLine().trim();
                if (playerName.isEmpty()) {
                    System.out.println("Player name cannot be empty. Try again.");
                } else {
                    history.searchPlayerHistory(playerName);
                }
                break;

            case "3":

                // Display available matches before asking the user to select one.
                history.displayHistory();
                System.out.println("\nEnter the match number: ");
                String input = scanner.nextLine().trim();
                try {
                    int matchNumber = Integer.parseInt(input);

                    // Replay the selected match.
                    history.replayMatch(matchNumber);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input. Please try again.");
                }
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }
}
