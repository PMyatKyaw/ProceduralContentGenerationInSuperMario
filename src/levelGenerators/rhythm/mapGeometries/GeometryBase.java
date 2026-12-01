package levelGenerators.rhythm.mapGeometries;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import engine.core.MarioLevelModel;

public abstract class GeometryBase {
	private final List<Double> weights;
	private final Random random;

	protected GeometryBase(Random random) {
		this.random = random;
		this.weights = new ArrayList<>();
	}

	public void buildGeometry(MarioLevelModel model, int x, int y) {
		int variantNum = this.pickVariant();
		this.buildVariant(variantNum, model, x, y);
	}

	protected abstract void buildVariant(int variantNum, MarioLevelModel model, int x, int y);

	// Weight must be greater than 0
	protected final void addVariant(double weight) {
		if (!(weight > 0)) {
			throw new IllegalArgumentException("weight must be > 0, got " + weight);
		}

		this.weights.add(weight);
	}

	// Weighted Random Selection
	private int pickVariant() {
		double total = 0;
		for (double w : this.weights) {
			total += w;
		}

		// 0 <= r <= total
		double r = this.random.nextDouble() * total;

		for (int i = 0; i < this.weights.size(); i++) {
			r -= this.weights.get(i);
			if (r < 0) {
				return i;
			}
		}

		return this.weights.size() - 1; // guards against rounding error
	}

}
