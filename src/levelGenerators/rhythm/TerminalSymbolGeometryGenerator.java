package levelGenerators.rhythm;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import engine.core.MarioLevelModel;
import levelGenerators.rhythm.mapGeometries.*;

public class TerminalSymbolGeometryGenerator {
	// let's assume we have a level filled with ground, mario-start,
	// and mario-finish already

	private final InputGenerator inputGenerator;
	private final GeometryGrammar geometryGrammar;
	// One geometry object per terminal symbol, created once and reused
	private final Map<GrammarSymbol, GeometryBase> geometries;
	private MarioLevelModel model;

	public TerminalSymbolGeometryGenerator(MarioLevelModel model) {
		this.model = model;
		this.inputGenerator = new InputGenerator();
		this.geometryGrammar = new GeometryGrammar();

		// all geometries share one Random
		Random random = new Random();
		this.geometries = new EnumMap<>(GrammarSymbol.class);
		this.geometries.put(GrammarSymbol.REST_PLATFORM, new GeometryRestPlatform(random));
		this.geometries.put(GrammarSymbol.SMALL_GAP, new GeometrySmallGap(random));
		this.geometries.put(GrammarSymbol.MEDIUM_GAP, new GeometryMediumGap(random));
		this.geometries.put(GrammarSymbol.LARGE_GAP, new GeometryLargeGap(random));
		this.geometries.put(GrammarSymbol.SHORT_PIPE, new GeometryShortPipe(random));
		this.geometries.put(GrammarSymbol.TALL_PIPE, new GeometryTallPipe(random));
		this.geometries.put(GrammarSymbol.GOOMBA, new GeometryGoomba(random));
		this.geometries.put(GrammarSymbol.KOOPA, new GeometryKoopa(random));
		this.geometries.put(GrammarSymbol.LOW_LEDGE, new GeometryLowLedge(random));
		this.geometries.put(GrammarSymbol.HIGH_LEDGE, new GeometryHighLedge(random));
	}

	public void run() {
		int height = this.model.getHeight();
		int groundY = height - 2;

		System.out.println("\nMOVE STATES");
		List<InputGenerator.InputState> move_states = this.inputGenerator.getStates();

		float previous_end_time = 0f;
		for (InputGenerator.InputState move_state : move_states) {
			if (move_state.startTime() > previous_end_time) {
				GrammarSymbol waitGeometry = this.geometryGrammar.expand(GrammarSymbol.WAITING);
				System.out.printf("WAIT %.2f -> %.2f => %s\n", previous_end_time, move_state.startTime(), waitGeometry);

				// TODO: We may or amy not need to fix how x is inputted
				this.buildGeometry(waitGeometry, (int) previous_end_time * 5, groundY);
			}

			GrammarSymbol moveGeometry = this.geometryGrammar.expand(GrammarSymbol.MOVING);
			System.out.printf("MOVE %.2f -> %.2f => %s\n", move_state.startTime(), move_state.endTime(), moveGeometry);

			// TODO: We may or amy not need to fix how x is inputted
			this.buildGeometry(moveGeometry, (int) move_state.startTime() * 5, groundY);

			previous_end_time = move_state.endTime();
		}

		System.out.println("\nJUMP STATES");
		List<InputGenerator.InputState> jump_states = this.inputGenerator.getJumps();
		System.out.println(jump_states);

		for (InputGenerator.InputState jump_state : jump_states) {
			GrammarSymbol jumpGeometry = this.geometryGrammar.expand(GrammarSymbol.JUMPING);
			System.out.printf("JUMP %.2f -> %.2f => %s\n", jump_state.startTime(), jump_state.endTime(), jumpGeometry);

			// TODO: We may or amy not need to fix how x is inputted
			this.buildGeometry(jumpGeometry, (int) jump_state.startTime() * 5, groundY);
		}
	}

	// y must be inputted as groundY
	private void buildGeometry(GrammarSymbol type, int x, int y) {
		GeometryBase geometry = this.geometries.get(type);
		if (geometry == null) { // FLAT_GROUND: do nothing
			return;
		}
		geometry.buildGeometry(this.model, x, y + this.yOffset(type));
	}

	// some geometry expects its own "y" (see the comments in each geometry class)
	private int yOffset(GrammarSymbol type) {
		switch (type) {
		case GOOMBA:
		case KOOPA:
			return -1; // groundY - 1
		case LOW_LEDGE:
			return -2; // groundY - 2
		case HIGH_LEDGE:
			return -4; // groundY - 4
		default:
			return 0; // groundY
		}
	}
}
