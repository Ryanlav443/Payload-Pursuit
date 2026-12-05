// This class is responsible for calculating scores within Payload Pursuit.
// I have separated scoring from the player and Game classes to keep the program modular.
// It also contains the Ace optimization algorithm, which is an important requirement of the assignment.

public class Scoring {

    // This method calculates the player's final card total after considering Ace optimization.
    // It receives an array of Card objects and the current target as parameters.
    public int optimiseAces(Card[] hand, int target) {
        int initialTotal = 0;
        int aceCount = 0;

        // I use a for-each loop to examine every card in the player's hand.
        // The loop calculates the initial card total and counts how many Aces are present.
        for(Card card : hand) {
            initialTotal += card.getValue();
            if(card.getRank().equals("Ace")) {
                aceCount++;
            }
        }

        // Variables used to store the best result.
        int bestTotal = initialTotal;
        int smallestDifference = Math.abs(initialTotal - target);
        int bestScore = calculateScore(initialTotal, target);

        // Each ace can be reduced from 11 to 1.
        // This reduces the overall card total by 10.
        // I use a loop to test every possible number of Aces that could be reduced.
        // This ensures that multiple Aces are considered rather than only one.
        for(int reducedAces = 1; reducedAces <= aceCount; reducedAces++) {
            int candidateTotal = initialTotal - (reducedAces * 10);

            // Calculate the absolute differance between the candidate total and target.
            int difference = Math.abs(candidateTotal - target);

            // Calculate the score for this option
            int candidateScore = calculateScore(candidateTotal, target);

            // I compare each possible Ace combination.
            // The algorithm first chooses the total closest to the target.
            // If two options are equally close, it selects the one with the lower score.
            if (difference < smallestDifference || (difference == smallestDifference && candidateScore < bestScore)) {
                smallestDifference = difference;
                bestScore = candidateTotal;
                bestTotal = candidateScore;

            }
        }

        // Return the best optimized card total.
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
