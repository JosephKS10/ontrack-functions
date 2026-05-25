package ontrack.portfolio;

import java.util.List;
import java.util.Objects;

/**
 * Computes a student's weighted portfolio average and assigns a target grade.
 *
 * This class deliberately exposes TWO independent algorithms for the
 * weighted average:
 *   - weightedAverageSumOfProducts: classic Sigma(w*m) / Sigma(w)
 *   - weightedAverageRunningMean:   incremental mean a la Welford
 *
 * Both must return the same answer for any input. The test suite uses
 * this to satisfy the Cross-check property of Right-BICEP.
 */
public class PortfolioGrader {

	public enum Grade { FAIL, PASS, CREDIT, DISTINCTION, HIGH_DISTINCTION }

	// Grade thresholds (inclusive lower bounds on weighted average).
	public static final double PASS_THRESHOLD              = 50.0;
	public static final double CREDIT_THRESHOLD            = 65.0;
	public static final double DISTINCTION_THRESHOLD       = 75.0;
	public static final double HIGH_DISTINCTION_THRESHOLD  = 85.0;

	/**
	 * Weighted average using sum-of-products / sum-of-weights.
	 * Returns 0.0 if there are no tasks or all weights are zero.
	 */
	public double weightedAverageSumOfProducts(List<CompletedTask> tasks) {
		Objects.requireNonNull(tasks, "tasks must not be null");
		if (tasks.isEmpty()) return 0.0;

		double sumWeightedMarks = 0.0;
		double sumWeights = 0.0;
		for (CompletedTask t : tasks) {
			sumWeightedMarks += t.getWeight() * t.getMark();
			sumWeights += t.getWeight();
		}
		if (sumWeights == 0.0) return 0.0;
		return sumWeightedMarks / sumWeights;
	}

	/**
	 * Same weighted average computed by maintaining a running mean.
	 * Mathematically equivalent to sum-of-products / sum-of-weights but
	 * implemented through different arithmetic, so the two functions
	 * cross-check each other.
	 */
	public double weightedAverageRunningMean(List<CompletedTask> tasks) {
		Objects.requireNonNull(tasks, "tasks must not be null");
		if (tasks.isEmpty()) return 0.0;

		double mean = 0.0;
		double cumulativeWeight = 0.0;
		for (CompletedTask t : tasks) {
			double newWeight = cumulativeWeight + t.getWeight();
			if (newWeight == 0.0) continue;
			mean = mean + (t.getWeight() / newWeight) * (t.getMark() - mean);
			cumulativeWeight = newWeight;
		}
		return mean;
	}

	/**
	 * Convenience: pick one canonical algorithm to expose externally.
	 */
	public double weightedAverage(List<CompletedTask> tasks) {
		return weightedAverageSumOfProducts(tasks);
	}

	/**
	 * Convert a weighted average to an OnTrack target grade.
	 */
	public Grade assignGrade(double weightedAverage) {
		if (weightedAverage >= HIGH_DISTINCTION_THRESHOLD) return Grade.HIGH_DISTINCTION;
		if (weightedAverage >= DISTINCTION_THRESHOLD)      return Grade.DISTINCTION;
		if (weightedAverage >= CREDIT_THRESHOLD)           return Grade.CREDIT;
		if (weightedAverage >= PASS_THRESHOLD)             return Grade.PASS;
		return Grade.FAIL;
	}

	/**
	 * Progress as a fraction of weight completed out of an expected total.
	 * Clamped to [0.0, 1.0].
	 */
	public double progress(List<CompletedTask> completed, double expectedTotalWeight) {
		Objects.requireNonNull(completed, "completed must not be null");
		if (expectedTotalWeight <= 0.0) {
			throw new IllegalArgumentException("expectedTotalWeight must be > 0");
		}
		double done = 0.0;
		for (CompletedTask t : completed) {
			done += t.getWeight();
		}
		double ratio = done / expectedTotalWeight;
		if (ratio < 0.0) return 0.0;
		if (ratio > 1.0) return 1.0;
		return ratio;
	}
}
