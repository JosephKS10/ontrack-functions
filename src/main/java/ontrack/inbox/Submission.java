package ontrack.inbox;

import java.util.Objects;

/**
 * A student's submission for a single OnTrack task.
 * Immutable data holder.
 */
public final class Submission {

	private final String submissionId;
	private final String studentId;
	private final String tutorId;
	private final String taskAbbrev;       // e.g. "1.1P", "6.2D"
	private final String taskTitle;
	private final long submittedAtEpochMillis;

	public Submission(String submissionId, String studentId, String tutorId,
			String taskAbbrev, String taskTitle, long submittedAtEpochMillis) {
		this.submissionId = submissionId;
		this.studentId = studentId;
		this.tutorId = tutorId;
		this.taskAbbrev = taskAbbrev;
		this.taskTitle = taskTitle;
		this.submittedAtEpochMillis = submittedAtEpochMillis;
	}

	public String getSubmissionId()           { return submissionId; }
	public String getStudentId()              { return studentId; }
	public String getTutorId()                { return tutorId; }
	public String getTaskAbbrev()             { return taskAbbrev; }
	public String getTaskTitle()              { return taskTitle; }
	public long getSubmittedAtEpochMillis()   { return submittedAtEpochMillis; }

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof Submission)) return false;
		Submission s = (Submission) o;
		return Objects.equals(submissionId, s.submissionId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(submissionId);
	}

	@Override
	public String toString() {
		return "Submission{" + submissionId + ", " + studentId + ", " + taskAbbrev + "}";
	}
}
