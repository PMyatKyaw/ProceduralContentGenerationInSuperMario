package levelGenerators.rhythm.tests;

import java.util.List;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.GeometryGrammar;
import levelGenerators.rhythm.GrammarSymbol;
import levelGenerators.rhythm.InputGenerator;

public class InputGeneratorAndGrammarTest {
	private final GeometryGrammar geometryGrammar;
	private final InputGenerator inputGenerator;

	public InputGeneratorAndGrammarTest(MarioLevelModel model) {
		this.geometryGrammar = new GeometryGrammar();
		this.inputGenerator = new InputGenerator(model.getWidth());
	}

	public static void main(String[] args) {
		//new InputGeneratorAndGrammarTest().run();
	}

	private void run() {
		System.out.println("\nMOVE STATES");
		List<InputGenerator.InputState> move_states = this.inputGenerator.getStates();
		System.out.println(move_states);

		float previous_end_time = 0f;
		for (InputGenerator.InputState move_state : move_states) {
			if (move_state.startTime() > previous_end_time) {
				GrammarSymbol waitGeometry = this.geometryGrammar.expand(GrammarSymbol.WAITING);
				System.out.printf("WAIT %.2f -> %.2f => %s\n", previous_end_time, move_state.startTime(), waitGeometry);
			}

			GrammarSymbol moveGeometry = this.geometryGrammar.expand(GrammarSymbol.MOVING);
			System.out.printf("MOVE %.2f -> %.2f => %s\n", move_state.startTime(), move_state.endTime(), moveGeometry);

			previous_end_time = move_state.endTime();
		}

		System.out.println("\nJUMP STATES");
		List<InputGenerator.InputState> jump_states = this.inputGenerator.getJumps();
		System.out.println(jump_states);

		for (InputGenerator.InputState jump_state : jump_states) {
			GrammarSymbol jumpGeometry = this.geometryGrammar.expand(GrammarSymbol.JUMPING);
			System.out.printf("JUMP %.2f -> %.2f => %s\n", jump_state.startTime(), jump_state.endTime(), jumpGeometry);
		}
	}
}
