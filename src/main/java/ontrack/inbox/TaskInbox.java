package ontrack.inbox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * In-memory Task Inbox.
 *
 * Per Deakin OnTrack documentation, the Task Inbox is the tutor-side
 * view of submissions awaiting feedback. This class supports both
 * the tutor view (listForTutor) and the student-side query
 * (listForStudent) used by the task brief, plus search by task title.
 *
 * Submissions are keyed by submissionId (unique). Re-adding the same
 * submissionId replaces the existing entry. listForStudent and
 * listForTutor return defensive copies sorted newest-first.
 */
public class TaskInbox {

	private final Map<String, Submission> submissionsById = new LinkedHashMap<>();

	/**
	 * Add a submission to the inbox. If a submission with the same ID
	 * already exists, it is replaced.
	 *
	 * @throws NullPointerException if submission is null
	 * @throws IllegalArgumentException if submissionId is null/blank
	 */
	public void addSubmission(Submission submission) {
		Objects.requireNonNull(submission, "submission must not be null");
		if (submission.getSubmissionId() == null
				|| submission.getSubmissionId().trim().isEmpty()) {
			throw new IllegalArgumentException("submissionId must be present");
		}
		submissionsById.put(submission.getSubmissionId(), submission);
	}

	/**
	 * Remove a submission by ID.
	 *
	 * @return true if a submission was removed, false if no such ID
	 */
	public boolean removeSubmission(String submissionId) {
		if (submissionId == null) {
			return false;
		}
		return submissionsById.remove(submissionId) != null;
	}

	/** Number of submissions currently in the inbox. */
	public int size() {
		return submissionsById.size();
	}

	/** True if the inbox holds no submissions. */
	public boolean isEmpty() {
		return submissionsById.isEmpty();
	}

	/** True if a submission with the given ID exists. */
	public boolean contains(String submissionId) {
		return submissionId != null && submissionsById.containsKey(submissionId);
	}

	/**
	 * Get a submission by ID, or null if not present.
	 */
	public Submission get(String submissionId) {
		if (submissionId == null) return null;
		return submissionsById.get(submissionId);
	}

	/**
	 * All submissions belonging to one student, newest-first.
	 * Returns an empty list if the student has none.
	 */
	public List<Submission> listForStudent(String studentId) {
		if (studentId == null) return Collections.emptyList();
		List<Submission> result = new ArrayList<>();
		for (Submission s : submissionsById.values()) {
			if (studentId.equals(s.getStudentId())) {
				result.add(s);
			}
		}
		result.sort(Comparator.comparingLong(Submission::getSubmittedAtEpochMillis).reversed());
		return result;
	}

	/**
	 * All submissions awaiting one tutor, newest-first.
	 */
	public List<Submission> listForTutor(String tutorId) {
		if (tutorId == null) return Collections.emptyList();
		List<Submission> result = new ArrayList<>();
		for (Submission s : submissionsById.values()) {
			if (tutorId.equals(s.getTutorId())) {
				result.add(s);
			}
		}
		result.sort(Comparator.comparingLong(Submission::getSubmittedAtEpochMillis).reversed());
		return result;
	}

	/**
	 * Case-insensitive substring search on task title.
	 * An empty or null query returns all submissions.
	 */
	public List<Submission> searchByTitle(String query) {
		if (query == null || query.trim().isEmpty()) {
			return new ArrayList<>(submissionsById.values());
		}
		String needle = query.toLowerCase();
		List<Submission> result = new ArrayList<>();
		for (Submission s : submissionsById.values()) {
			String title = s.getTaskTitle();
			if (title != null && title.toLowerCase().contains(needle)) {
				result.add(s);
			}
		}
		return result;
	}
}
