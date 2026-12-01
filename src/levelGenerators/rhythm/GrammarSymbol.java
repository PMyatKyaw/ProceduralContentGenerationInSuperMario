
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

    // Terminal ground and resting geometries
    FLAT_GROUND(true),
    REST_PLATFORM(true),

    // Terminal gap geometries
    SMALL_GAP(true),
    MEDIUM_GAP(true),
    LARGE_GAP(true),

    // Terminal pipe geometries
    SHORT_PIPE(true),
    TALL_PIPE(true),

    // Terminal enemy geometries
    GOOMBA(true),
    KOOPA(true),

    // Terminal elevated platform geometries
    LOW_LEDGE(true),
    HIGH_LEDGE(true),

    // Terminal movement and reward geometries
    COIN_TRAIL(true),
    OVERHEAD_BRICKS(true),
    QUESTION_BLOCK(true);

    private final boolean terminal;

    GrammarSymbol(boolean terminal) {
        this.terminal = terminal;
    }

    /**
     * Determines whether this symbol represents a
     * terminal geometry that requires no further expansion.
     */
    public boolean isTerminal() {
        return terminal;
    }
}
