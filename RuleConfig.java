// This class stores all the configuration settings for my payload pursuit game
// I have separated the game rules into their own class so that they can easily be accessed by other classes throughout the application
// This also avoids repeating the same values throughout my code

public class RuleConfig {

    // Variant D - Student ID - B01023499

    public static final int ROUNDS = 5;
    public static final int INITIAL_TARGET = 40;

    public static final int OVERSHOOT_MULTIPLIER = 3;
    public static final int PERFECT_HIT_BONUS = -5;

    public static final int UNDERSHOOT_SHIFT = 5;
    public static final int OVERSHOOT_SHIFT = 5;

    public static final int SIMULATION_MIN_GUESS = 3;
    public static final int SIMULATION_MAX_GUESS = 7;
    public static final int SIMULATION_SECOND_OFFSET = 1;
}