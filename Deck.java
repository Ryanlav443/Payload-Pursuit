import java.util.Random;

// This class manages the complete deck of playing cards.
// It is responsible for creating all 52 cards, shuffling the deck and dealing cards to players.
// I have separated this functionality from the Card class to give each class its own responsibility.

public class Deck {

    // Array to store the 52 cards, An array is suitable here because the deck has a fixed capacity.
    private Card[] cards;

    // Keeps track of the next card to deal
    private int cardsDealt;

    // Constructor, automatically creates a complete deck whenever a Deck object is made.
    public Deck() {

        cards = new Card[52];

        // The four suits in a standard deck.
        String[] suits = {
                "Hearts",
                "Diamonds",
                "Spades",
                "Clubs",
        };

        // The thirteen possible card ranks
        String[] ranks = {
                "Ace", "2", "3", "4", "5",
                "6", "7", "8", "9",  "10",
                "Jack", "Queen", "King"
        };

        int index = 0;

        // Create all 52 cards, these nested enhanced for loops generate every possible combination of rank and suit.
        // There are 13 ranks and 4 suits producing a total of 52 individual cards.
        for (String suit : suits) {
            for (String rank : ranks) {
                cards[index] = new Card(rank, suit);
                index++;
            }
        }
        cardsDealt = 0;
    }

    // Shuffle the deck, this method shuffles the deck using the Fisher-Yates shuffle algorithm.
    // The algorithm works backwards through the array and randomly selects another position to swap the current card with.
    // This ensures that the deck is shuffled randomly creating additional cards.
    public void shuffle() {
        Random random = new Random();
        for (int i = cards.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Card temp = cards[i];
            cards[i] = cards[j];
            cards[j] = temp;

        }

        // Reset the deck
        cardsDealt = 0;
    }

    // Deal one card, the cardsDealt variable identifies the next available position in the array.
    // I have also included a condition to prevent the program from trying to deal cards when the deck is empty.
    public Card drawCard() {
        if (cardsDealt >= cards.length) {
            return null;
        }

        Card drawnCard = cards[cardsDealt];
        cardsDealt++;
        return drawnCard;
    }

    // Returns the number of remaining cards
    // It subtracts the number of cards already dealt from the total deck size.
    public int cardsRemaining() {
        return cards.length - cardsDealt;
    }
}