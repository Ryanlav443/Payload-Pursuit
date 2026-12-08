// This class represents an individual playing card.
// Each card has a rank and a suit.
// I created this class to demonstrate object-oriented programming by grouping related information and behavior together.

public class Card {

    // Instance variables
    private String rank;
    private String suit;

    // Constructor, It is called whenever a new Card object is created
    // It receives them inside the object
    public Card(String rank, String suit) {
        this.rank = rank;
        this.suit = suit;
    }

    // Returns the card rank, These getter methods allow other classes to retrieve the cards information.
    // I have made the variables private to demonstrate encapsulation and prevent direct access.
    public String getRank() {
        return rank;
    }

    // Returns the card suit
    public String getSuit() {
        return suit;
    }

    // Calculates the card value
    // An ace initially receives a value of 11.
    // Face cards receive a value of 10.
    // Number cards receive their numerical value.
    // Ace optimization will be handled separately by the scoring system.
    public int getValue() {

        // Number cards
        if (rank.equals("Ace")) {
            return 11;
        }

        if (rank.equals("Jack") ||
            rank.equals("Queen") ||
            rank.equals("King")) {

            return 10;
        }

        // Convert number card rank into an integer
        return Integer.parseInt(rank);
    }

    // Displays the card, I have overridden the toString method so that cards can be displayed in a readable format instead of
    // displaying their object reference.
    @Override
    public String toString() {
        return rank + " of " + suit;
    }
}