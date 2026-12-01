
package levelGenerators.rhythm;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class InputGenerator {

    public enum State {
        MOVING,
        JUMP,
        WAITING
    }

    public record InputState(
        State state,
        float startTime,
        float endTime
    ) {}

    private static final float TILES_PER_SECOND = 5.0f;

    private static final float INITIAL_MOVE_TIME = 2.0f;
    private static final float FINAL_MOVE_TIME = 2.0f;
    private static final float RECOVERY_TIME = 1.0f;

    private static final double MOVE_WEIGHT = 0.30;
    private static final double JUMP_WEIGHT = 0.60;
    private static final double WAIT_WEIGHT = 0.10;

    private final int levelWidth;

    private final List<InputState> states = new ArrayList<>();
    private final List<InputState> jumps = new ArrayList<>();

    public InputGenerator(int levelWidth) {
        this.levelWidth = levelWidth;
        generate();
    }

    private void generate() {
        var random = ThreadLocalRandom.current();

        float currentTime = 0.0f;
        float distance = 0.0f;

        // Reserve space for the final movement segment.
        float targetDistance = levelWidth
            - FINAL_MOVE_TIME * TILES_PER_SECOND;

        // Initial safe movement.
        float initialDuration = Math.min(
            INITIAL_MOVE_TIME,
            levelWidth / TILES_PER_SECOND
        );

        currentTime = addMovement(
            currentTime,
            initialDuration
        );

        distance += initialDuration * TILES_PER_SECOND;

        State previousState = State.MOVING;

        while (distance < targetDistance) {

            State nextState = selectNextState(previousState);

            float remainingTime =
                (targetDistance - distance)
                / TILES_PER_SECOND;

            switch (nextState) {

                case MOVING -> {
                    float duration = random.nextInt(2, 6) * 0.5f;

                    if (previousState == State.JUMP) {
                        duration = Math.max(
                            duration,
                            RECOVERY_TIME
                        );
                    }

                    duration = Math.min(
                        duration, remainingTime
                    );

                    currentTime = addMovement(
                        currentTime, duration
                    );

                    distance += duration * TILES_PER_SECOND;
                }

                case JUMP -> {
                    float duration = random.nextBoolean()
                        ? 0.5f
                        : 1.0f;

                    // Reserve room for landing and recovery.
                    if (duration + RECOVERY_TIME
                            > remainingTime) {

                        currentTime = addMovement(
                            currentTime,
                            remainingTime
                        );

                        distance = targetDistance;
                        break;
                    }

                    jumps.add(new InputState(
                        State.JUMP,
                        currentTime,
                        currentTime + duration
                    ));

                    currentTime = addMovement(
                        currentTime, duration
                    );

                    distance += duration * TILES_PER_SECOND;
                }

                case WAITING -> {
                    float duration = random.nextInt(1, 3);

                    states.add(new InputState(
                        State.WAITING,
                        currentTime,
                        currentTime + duration
                    ));

                    currentTime += duration;
                }
            }

            previousState = nextState;
        }

        // Finish with uninterrupted movement.
        float finalDuration = Math.max(
            0.0f,
            (levelWidth - distance) / TILES_PER_SECOND
        );

        if (finalDuration > 0) {
            addMovement(currentTime, finalDuration);
        }
    }

    private State selectNextState(State previousState) {

        // Require movement after jumping or waiting.
        if (previousState == State.JUMP ||
            previousState == State.WAITING) {
            return State.MOVING;
        }

        double totalWeight =
            MOVE_WEIGHT + JUMP_WEIGHT + WAIT_WEIGHT;

        double probability = ThreadLocalRandom.current()
            .nextDouble(totalWeight);

        if (probability < MOVE_WEIGHT) {
            return State.MOVING;
        }

        if (probability < MOVE_WEIGHT + JUMP_WEIGHT) {
            return State.JUMP;
        }

        return State.WAITING;
    }

    private float addMovement(
        float startTime,
        float duration
    ) {
        float endTime = startTime + duration;

        states.add(new InputState(
            State.MOVING,
            startTime,
            endTime
        ));

        return endTime;
    }

    public List<InputState> getStates() {
        return states;
    }

    public List<InputState> getJumps() {
        return jumps;
    }
}
