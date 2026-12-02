package levelGenerators.rhythm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class InputGenerator {

    public enum State {
        MOVING,
        JUMP,
        WAITING
    }

    public enum RhythmType {
        REGULAR,
        SWING,
        RANDOM
    }

    public enum Density {
        LOW(2.0f),
        MEDIUM(1.5f),
        HIGH(1.0f);

        final float gap;

        Density(float gap) {
            this.gap = gap;
        }
    }

    public record InputState(
            State state,
            float startTime,
            float endTime
    ) {}

    public record RhythmGroup(
            RhythmType type,
            Density density,
            float startTime,
            float endTime,
            int beats
    ) {}

    private static final float TILES_PER_SECOND = 5.0f;

    private static final float INITIAL_MOVE_TIME = 2.0f;
    private static final float FINAL_MOVE_TIME = 2.0f;
    private static final float RECOVERY_TIME = 1.0f;

    private static final float SHORT_JUMP = 0.5f;
    private static final float LONG_JUMP = 1.0f;

    private static final float STEP = 0.5f;

    private static final int MIN_BEATS = 2;
    private static final int MAX_BEATS = 5;

    private static final float MIN_REST = 1.5f;
    private static final float MAX_REST = 3.0f;

    private static final double WAIT_CHANCE = 0.15;
    private static final double WAIT_CHANCE_AFTER_HIGH = 0.20;

    private static final float EPSILON = 1e-4f;

    private final int levelWidth;
    private final Random random;

    private final List<InputState> states = new ArrayList<>();
    private final List<InputState> jumps = new ArrayList<>();
    private final List<RhythmGroup> groups = new ArrayList<>();

    private float currentTime = 0.0f;
    private float distance = 0.0f;
    private float targetDistance;

    public InputGenerator(int levelWidth) {
        this(levelWidth, new Random());
    }

    public InputGenerator(int levelWidth, long seed) {
        this(levelWidth, new Random(seed));
    }

    private InputGenerator(int levelWidth, Random random) {
        this.levelWidth = levelWidth;
        this.random = random;
        generate();
    }

    private void generate() {
        targetDistance = levelWidth - FINAL_MOVE_TIME * TILES_PER_SECOND;

        move(Math.min(INITIAL_MOVE_TIME, levelWidth / TILES_PER_SECOND));

        RhythmType last = null;
        RhythmType secondLast = null;

        while (remainingTime() > EPSILON) {
            float progress = progress();

            Density density = pickDensity(progress);
            RhythmType type = pickRhythmType(progress, last, secondLast);

            if (!addRhythmGroup(type, density)) {
                move(remainingTime());
                break;
            }

            secondLast = last;
            last = type;

            addRest(progress, density);
        }

        float finalDuration = Math.max(
                0.0f,
                (levelWidth - distance) / TILES_PER_SECOND
        );
        move(finalDuration);
    }

    private boolean addRhythmGroup(RhythmType type, Density density) {
        int beats = random.nextInt(MIN_BEATS, MAX_BEATS + 1);

        float baseJump = random.nextBoolean() ? SHORT_JUMP : LONG_JUMP;

        float groupStart = currentTime;
        int placed = 0;

        for (int i = 0; i < beats; i++) {
            float jumpLength = switch (type) {
                case REGULAR -> baseJump;
                case SWING -> (i % 2 == 0) ? baseJump : otherJump(baseJump);
                case RANDOM -> random.nextBoolean() ? SHORT_JUMP : LONG_JUMP;
            };

            if (jumpLength + RECOVERY_TIME > remainingTime()) {
                break;
            }

            jump(jumpLength);
            placed++;

            if (i < beats - 1) {
                float gap = (type == RhythmType.RANDOM)
                        ? jitter(density.gap)
                        : density.gap;
                move(Math.min(gap, remainingTime()));
            }
        }

        if (placed == 0) {
            return false;
        }

        groups.add(new RhythmGroup(
                type, density, groupStart, currentTime, placed
        ));
        return true;
    }

    private void addRest(float progress, Density density) {
        float maxRest = MAX_REST - (MAX_REST - MIN_REST) * progress;
        float rest = randomStep(MIN_REST, maxRest);

        move(Math.min(rest, remainingTime()));

        double waitChance = WAIT_CHANCE
                + (density == Density.HIGH ? WAIT_CHANCE_AFTER_HIGH : 0.0);

        if (remainingTime() >= RECOVERY_TIME
                && random.nextDouble() < waitChance) {
            addWait((float) random.nextInt(1, 3));
            move(Math.min(randomStep(1.0f, 2.0f), remainingTime()));
        }
    }

    private Density pickDensity(float progress) {
        return weightedPick(
                Density.values(),
                new double[] {
                        1.0 - progress,
                        0.5,
                        progress
                }
        );
    }

    private RhythmType pickRhythmType(
            float progress,
            RhythmType last,
            RhythmType secondLast
    ) {
        RhythmType[] types = RhythmType.values();
        double[] weights = {
                1.0 - 0.6 * progress,
                0.5,
                0.2 + 0.6 * progress
        };

        if (last != null && last == secondLast) {
            weights[last.ordinal()] = 0.0;
        }

        return weightedPick(types, weights);
    }

    private <T> T weightedPick(T[] options, double[] weights) {
        double total = 0.0;
        for (double w : weights) {
            total += w;
        }

        double roll = random.nextDouble() * total;
        for (int i = 0; i < options.length; i++) {
            roll -= weights[i];
            if (roll < 0) {
                return options[i];
            }
        }
        return options[options.length - 1];
    }

    private float otherJump(float jumpLength) {
        return jumpLength == SHORT_JUMP ? LONG_JUMP : SHORT_JUMP;
    }

    private float jitter(float gap) {
        float shifted = gap + (random.nextInt(3) - 1) * STEP;
        return Math.max(RECOVERY_TIME, shifted);
    }

    private float randomStep(float min, float max) {
        if (max <= min) {
            return min;
        }
        int steps = Math.round((max - min) / STEP);
        return min + random.nextInt(steps + 1) * STEP;
    }

    private float remainingTime() {
        return Math.max(0.0f, (targetDistance - distance) / TILES_PER_SECOND);
    }

    private float progress() {
        if (targetDistance <= 0) {
            return 1.0f;
        }
        return Math.min(1.0f, Math.max(0.0f, distance / targetDistance));
    }

    private void move(float duration) {
        if (duration <= EPSILON) {
            return;
        }
        states.add(new InputState(
                State.MOVING, currentTime, currentTime + duration
        ));
        currentTime += duration;
        distance += duration * TILES_PER_SECOND;
    }

    private void jump(float duration) {
        jumps.add(new InputState(
                State.JUMP, currentTime, currentTime + duration
        ));
        move(duration);
    }

    private void addWait(float duration) {
        states.add(new InputState(
                State.WAITING, currentTime, currentTime + duration
        ));
        currentTime += duration;
    }

    public List<InputState> getStates() {
        return states;
    }

    public List<InputState> getJumps() {
        return jumps;
    }

    public List<RhythmGroup> getRhythmGroups() {
        return Collections.unmodifiableList(groups);
    }
}