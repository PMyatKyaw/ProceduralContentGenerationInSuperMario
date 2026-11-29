package levelGenerators.rhythm;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class InputGenerator {
    private enum State {
        MOVING,
        JUMP
    }

    public record InputState(State state, float startTime, float endTime) {
    }

    private final List<InputState> states = new ArrayList<>();
    private final List<InputState> jumps = new ArrayList<>();

    public InputGenerator() {
        generate();
    }

    private void generate() {
        var random = ThreadLocalRandom.current();
        var stateStartTime = 0.0f;
        var jumpStartTime = 0.0f;

        for (int i = 0; i < 10; ++i) {
            var next = random.nextBoolean();
            var list = next ? states : jumps;
            var state = next ? State.MOVING : State.JUMP;

            var stateEndTime = random.nextInt(1, 5 + 1);
            var jumpEndTime = random.nextBoolean() ? 0.5f : 1.0f;

            if (state == State.MOVING) {
                list.add(new InputState(state, stateStartTime, stateStartTime + stateEndTime));
                stateStartTime += stateEndTime;

                // adds random "waiting" inputs
                if (random.nextBoolean()) {
                    stateStartTime += random.nextInt(1, 3 + 1);
                }
            }
            else {
                list.add(new InputState(state, jumpStartTime, jumpStartTime + jumpEndTime));
                jumpStartTime += jumpEndTime;

                // make sure there are times when Mario isn't always jumping
                if (random.nextBoolean()) {
                    jumpStartTime += random.nextInt(2, 6 + 1);
                }
            }
        }
    }

    public List<InputState> getStates() {
        return states;
    }

    public List<InputState> getJumps() {
        return jumps;
    }

    static void main() {
        InputGenerator generator = new InputGenerator();

        System.out.println(generator.getJumps());
        System.out.println(generator.getStates());
    }
}
