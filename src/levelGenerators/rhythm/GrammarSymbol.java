package levelGenerators.rhythm;

public enum GrammarSymbol {

    // Non-terminal player actions
    MOVING(false),
    JUMPING(false),
    WAITING(false),

    // Non-terminal geometry categories
    GAP(false),
    PIPE(false),
    ENEMY(false),
    ELEVATED_PLATFORM(false),

    // Terminal geometry components
    FLAT_GROUND(true),
    REST_PLATFORM(true),

    SMALL_GAP(true),
    MEDIUM_GAP(true),
    LARGE_GAP(true),

    SHORT_PIPE(true),
    TALL_PIPE(true),

    GOOMBA(true),
    KOOPA(true),

    LOW_LEDGE(true),
    HIGH_LEDGE(true);

    private final boolean terminal;

    GrammarSymbol(boolean terminal) {
        this.terminal = terminal;
    }

    public boolean isTerminal() {
        return terminal;
    }
}