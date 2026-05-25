package ontrack.portfolio;

/**
 * A completed task with its weight (alignment value) and the mark
 * the student achieved (0-100). Used by PortfolioGrader.
 */
public final class CompletedTask {

	private final String abbrev;     // e.g. "1.1P"
	private final double weight;     // task weight (e.g. credit points)
	private final double mark;       // 0..100

	public CompletedTask(String abbrev, double weight, double mark) {
		if (weight < 0) {
			throw new IllegalArgumentException("weight must be >= 0");
		}
		if (mark < 0 || mark > 100) {
			throw new IllegalArgumentException("mark must be in [0, 100]");
		}
		this.abbrev = abbrev;
		this.weight = weight;
		this.mark = mark;
	}

	public String getAbbrev() { return abbrev; }
	public double getWeight() { return weight; }
	public double getMark()   { return mark; }
}
