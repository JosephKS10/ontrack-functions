package ontrack.portfolio;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.junit.Before;
import org.junit.Test;

/**
 * Tests for PortfolioGrader.
 *
 * Right-BICEP property tags:
 *   R = Right, B = Boundary, I = Inverse, C = Cross-check,
 *   E = Error, P = Performance.
 *
 * The Cross-check property is the centrepiece: the grader exposes
 * two independent algorithms for the weighted average, and the tests
 * assert they agree on randomised inputs.
 */
public class PortfolioGraderTest {

	private static final double EPS = 1e-9;

	private PortfolioGrader grader;

	@Before
	public void setUp() {
		grader = new PortfolioGrader();
	}

	// =========================================================
	// R: Right -- known inputs produce known outputs
	// =========================================================

	@Test // Right-BICEP: R
	public void weightedAverageOfSingleTaskEqualsItsMark() {
		List<CompletedTask> tasks = Collections.singletonList(
				new CompletedTask("1.1P", 1.0, 80.0));
		assertEquals(80.0, grader.weightedAverage(tasks), EPS);
	}

	@Test // Right-BICEP: R
	public void weightedAverageWithEqualWeightsIsArithmeticMean() {
		List<CompletedTask> tasks = Arrays.asList(
				new CompletedTask("1.1P", 1.0, 70.0),
				new CompletedTask("1.2P", 1.0, 80.0),
				new CompletedTask("1.3P", 1.0, 90.0));
		assertEquals(80.0, grader.weightedAverage(tasks), EPS);
	}

	@Test // Right-BICEP: R
	public void weightedAverageRespectsDifferingWeights() {
		// One heavy 50-mark task, one light 100-mark task should be
		// closer to 50, not the simple average of 75.
		List<CompletedTask> tasks = Arrays.asList(
				new CompletedTask("1.1P", 4.0, 50.0),
				new CompletedTask("1.2P", 1.0, 100.0));
		// (4*50 + 1*100) / 5 = 300/5 = 60
		assertEquals(60.0, grader.weightedAverage(tasks), EPS);
	}

	@Test // Right-BICEP: R
	public void gradeAssignmentCoversAllBands() {
		assertEquals(PortfolioGrader.Grade.FAIL,             grader.assignGrade(49.99));
		assertEquals(PortfolioGrader.Grade.PASS,             grader.assignGrade(50.0));
		assertEquals(PortfolioGrader.Grade.PASS,             grader.assignGrade(64.99));
		assertEquals(PortfolioGrader.Grade.CREDIT,           grader.assignGrade(65.0));
		assertEquals(PortfolioGrader.Grade.CREDIT,           grader.assignGrade(74.99));
		assertEquals(PortfolioGrader.Grade.DISTINCTION,      grader.assignGrade(75.0));
		assertEquals(PortfolioGrader.Grade.DISTINCTION,      grader.assignGrade(84.99));
		assertEquals(PortfolioGrader.Grade.HIGH_DISTINCTION, grader.assignGrade(85.0));
		assertEquals(PortfolioGrader.Grade.HIGH_DISTINCTION, grader.assignGrade(100.0));
	}

	@Test // Right-BICEP: R
	public void progressCorrectlyReportsHalfway() {
		List<CompletedTask> done = Arrays.asList(
				new CompletedTask("1.1P", 1.0, 70.0),
				new CompletedTask("1.2P", 1.0, 70.0));
		assertEquals(0.5, grader.progress(done, 4.0), EPS);
	}

	// =========================================================
	// B: Boundary conditions
	// =========================================================

	@Test // Right-BICEP: B
	public void weightedAverageOfEmptyListIsZero() {
		assertEquals(0.0, grader.weightedAverage(Collections.emptyList()), EPS);
	}

	@Test // Right-BICEP: B
	public void weightedAverageWithAllZeroWeightsIsZero() {
		List<CompletedTask> tasks = Arrays.asList(
				new CompletedTask("1.1P", 0.0, 60.0),
				new CompletedTask("1.2P", 0.0, 80.0));
		assertEquals(0.0, grader.weightedAverage(tasks), EPS);
	}

	@Test // Right-BICEP: B  (exact threshold boundaries land in higher bracket)
	public void gradeThresholdsAreInclusive() {
		assertEquals(PortfolioGrader.Grade.PASS,
				grader.assignGrade(PortfolioGrader.PASS_THRESHOLD));
		assertEquals(PortfolioGrader.Grade.CREDIT,
				grader.assignGrade(PortfolioGrader.CREDIT_THRESHOLD));
		assertEquals(PortfolioGrader.Grade.DISTINCTION,
				grader.assignGrade(PortfolioGrader.DISTINCTION_THRESHOLD));
		assertEquals(PortfolioGrader.Grade.HIGH_DISTINCTION,
				grader.assignGrade(PortfolioGrader.HIGH_DISTINCTION_THRESHOLD));
	}

	@Test // Right-BICEP: B  (just-below threshold lands in lower bracket)
	public void justBelowThresholdLandsInLowerBracket() {
		assertEquals(PortfolioGrader.Grade.PASS,
				grader.assignGrade(PortfolioGrader.CREDIT_THRESHOLD - 0.01));
		assertEquals(PortfolioGrader.Grade.CREDIT,
				grader.assignGrade(PortfolioGrader.DISTINCTION_THRESHOLD - 0.01));
	}

	@Test // Right-BICEP: B  (progress clamped to 1.0 when over-complete)
	public void progressClampsToOneWhenOverCompleted() {
		List<CompletedTask> done = Arrays.asList(
				new CompletedTask("1.1P", 5.0, 70.0));
		assertEquals(1.0, grader.progress(done, 2.0), EPS);
	}

	@Test // Right-BICEP: B  (progress with empty list is zero)
	public void progressOfEmptyListIsZero() {
		assertEquals(0.0, grader.progress(Collections.emptyList(), 10.0), EPS);
	}

	@Test // Right-BICEP: B  (CompletedTask boundary marks accepted)
	public void completedTaskAcceptsZeroAndHundredMark() {
		assertNotNull(new CompletedTask("1.1P", 1.0, 0.0));
		assertNotNull(new CompletedTask("1.1P", 1.0, 100.0));
	}

	// =========================================================
	// I: Inverse relationships
	// =========================================================

	@Test // Right-BICEP: I  (apply grade then check threshold boundary holds)
	public void assignGradeIsInverseOfThresholdLookup() {
		// For each grade band, picking any value within the band must
		// round-trip back to that grade.
		assertEquals(PortfolioGrader.Grade.FAIL,             grader.assignGrade(0.0));
		assertEquals(PortfolioGrader.Grade.FAIL,             grader.assignGrade(49.99));
		assertEquals(PortfolioGrader.Grade.PASS,             grader.assignGrade(55.0));
		assertEquals(PortfolioGrader.Grade.CREDIT,           grader.assignGrade(70.0));
		assertEquals(PortfolioGrader.Grade.DISTINCTION,      grader.assignGrade(80.0));
		assertEquals(PortfolioGrader.Grade.HIGH_DISTINCTION, grader.assignGrade(95.0));
	}

	@Test // Right-BICEP: I  (progress over expected = 1.0 when all completed)
	public void progressIsOneWhenAllExpectedWeightCompleted() {
		List<CompletedTask> done = Arrays.asList(
				new CompletedTask("1.1P", 2.0, 70.0),
				new CompletedTask("1.2P", 3.0, 80.0));
		assertEquals(1.0, grader.progress(done, 5.0), EPS);
	}

	// =========================================================
	// C: Cross-check  (the headline RightBICEP test)
	// =========================================================

	@Test // Right-BICEP: C
	public void twoAlgorithmsAgreeOnKnownInputs() {
		List<CompletedTask> tasks = Arrays.asList(
				new CompletedTask("1.1P", 4.0, 50.0),
				new CompletedTask("1.2P", 1.0, 100.0),
				new CompletedTask("1.3P", 2.5, 72.5));
		double a = grader.weightedAverageSumOfProducts(tasks);
		double b = grader.weightedAverageRunningMean(tasks);
		assertEquals("Two independent algorithms must produce the same average",
				a, b, 1e-9);
	}

	@Test // Right-BICEP: C
	public void twoAlgorithmsAgreeOnRandomisedInputs() {
		// Fixed seed: reproducible cross-check on 200 randomised portfolios.
		Random rng = new Random(42L);
		for (int trial = 0; trial < 200; trial++) {
			int n = 1 + rng.nextInt(20);
			List<CompletedTask> tasks = new ArrayList<>();
			for (int i = 0; i < n; i++) {
				double w = 0.1 + rng.nextDouble() * 10.0;
				double m = rng.nextDouble() * 100.0;
				tasks.add(new CompletedTask("t" + i, w, m));
			}
			double a = grader.weightedAverageSumOfProducts(tasks);
			double b = grader.weightedAverageRunningMean(tasks);
			assertEquals("Cross-check failed on trial " + trial,
					a, b, 1e-9);
		}
	}

	@Test // Right-BICEP: C  (weighted average of uniform marks must equal that mark)
	public void uniformMarksGiveThatMarkRegardlessOfWeights() {
		// Independent oracle: if every task has the same mark m, the
		// weighted average must equal m regardless of weights.
		List<CompletedTask> tasks = Arrays.asList(
				new CompletedTask("1.1P", 0.5, 73.0),
				new CompletedTask("1.2P", 4.2, 73.0),
				new CompletedTask("1.3P", 9.9, 73.0));
		assertEquals(73.0, grader.weightedAverage(tasks), EPS);
		assertEquals(73.0, grader.weightedAverageRunningMean(tasks), EPS);
	}

	// =========================================================
	// E: Error conditions
	// =========================================================

	@Test(expected = NullPointerException.class) // Right-BICEP: E
	public void weightedAverageNullListThrows() {
		grader.weightedAverage(null);
	}

	@Test(expected = NullPointerException.class) // Right-BICEP: E
	public void weightedAverageRunningMeanNullListThrows() {
		grader.weightedAverageRunningMean(null);
	}

	@Test(expected = NullPointerException.class) // Right-BICEP: E
	public void progressNullListThrows() {
		grader.progress(null, 10.0);
	}

	@Test(expected = IllegalArgumentException.class) // Right-BICEP: E
	public void progressNonPositiveExpectedWeightThrows() {
		grader.progress(Collections.emptyList(), 0.0);
	}

	@Test(expected = IllegalArgumentException.class) // Right-BICEP: E
	public void completedTaskNegativeWeightThrows() {
		new CompletedTask("1.1P", -1.0, 50.0);
	}

	@Test(expected = IllegalArgumentException.class) // Right-BICEP: E
	public void completedTaskMarkBelowZeroThrows() {
		new CompletedTask("1.1P", 1.0, -0.01);
	}

	@Test(expected = IllegalArgumentException.class) // Right-BICEP: E
	public void completedTaskMarkAboveHundredThrows() {
		new CompletedTask("1.1P", 1.0, 100.01);
	}

	// =========================================================
	// P: Performance
	// =========================================================

	@Test(timeout = 2000) // Right-BICEP: P
	public void gradingHundredThousandTasksIsFast() {
		List<CompletedTask> tasks = new ArrayList<>();
		for (int i = 0; i < 100_000; i++) {
			tasks.add(new CompletedTask("t" + i, 1.0 + (i % 5), 50.0 + (i % 50)));
		}
		long start = System.currentTimeMillis();
		double avg = grader.weightedAverage(tasks);
		long elapsed = System.currentTimeMillis() - start;
		assertNotNull(grader.assignGrade(avg));
		if (elapsed > 500) {
			fail("Grading took too long: " + elapsed + "ms");
		}
	}

	// =========================================================
	// Bonus: data-class trivial accessors (keep coverage tight)
	// =========================================================

	@Test // Right-BICEP: R
	public void completedTaskAccessorsReturnConstructorValues() {
		CompletedTask t = new CompletedTask("1.1P", 2.5, 73.0);
		assertEquals("1.1P", t.getAbbrev());
		assertEquals(2.5, t.getWeight(), EPS);
		assertEquals(73.0, t.getMark(), EPS);
	}
}
