// This class is responsible for calculating scores within Payload Pursuit.
// I have separated scoring from the player and Game classes to keep the program modular.
// It also contains the Ace optimization algorithm, which is an important requirement of the assignment.

public class Scoring {

    // This method calculates the player's final card total after considering Ace optimization.
    // It receives an array of Card objects and the current target as parameters.
    public int optimiseAces(Card[] hand, int target) {
        int initialTotal = 0;
        int aceCount = 0;

        // Calculate the original card total and count Aces.
        for (Card card : hand) {
            initialTotal += card.getValue();
            if (card.getRank().equalsIgnoreCase("A")
                    || card.getRank().equalsIgnoreCase("Ace")) {
                aceCount++;
            }
        }

        // Initially keep all Aces at 11.
        int bestTotal = initialTotal;

        // Calculate the original distance from the target.
        int bestDifference = Math.abs(initialTotal - target);

        // Test reducing each possible number of Aces.
        for (int reducedAces = 1;
             reducedAces <= aceCount;
             reducedAces++) {

            // Every Ace reduced from 11 to 1 decreases
            // the total by 10.
            int candidateTotal =
                    initialTotal - (reducedAces * 10);
            int candidateDifference =
                    Math.abs(candidateTotal - target);

            // Keep the total closest to the target.
            if (candidateDifference < bestDifference) {
                bestDifference = candidateDifference;
                bestTotal = candidateTotal;
            }
        }

        // Return the best card total.
        return bestTotal;
    }

    // This method calculates the player's round score using the assigned Variant D rules.
    // I use conditional statements to identify whether the player undershot, overshot or achieved a perfect hit.
    public int calculateScore(int roundTotal, int target) {

        // Undershooting the target
        if (roundTotal < target) {
            return target - roundTotal;
        }

        // Overshooting the target
        else if (roundTotal > target) {
            int difference = roundTotal - target;
            return difference * RuleConfig.OVERSHOOT_MULTIPLIER;
        }

        // Achieving an exact match
        else {
            return RuleConfig.PERFECT_HIT_BONUS;
        }
    }
}