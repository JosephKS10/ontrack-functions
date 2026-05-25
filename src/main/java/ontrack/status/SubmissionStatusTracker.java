package ontrack.status;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Tracks a single submission's status through OnTrack's lifecycle and
 * enforces valid transitions.
 *
 * Allowed transitions:
 *   NOT_STARTED        -> WORKING_ON_IT
 *   WORKING_ON_IT      -> NEED_HELP, READY_FOR_FEEDBACK
 *   NEED_HELP          -> WORKING_ON_IT
 *   READY_FOR_FEEDBACK -> DISCUSS, DEMONSTRATE, RESUBMIT, COMPLETE
 *   DISCUSS            -> COMPLETE, RESUBMIT
 *   DEMONSTRATE        -> COMPLETE, RESUBMIT
 *   RESUBMIT           -> WORKING_ON_IT
 *   COMPLETE           -> (terminal; no outgoing transitions)
 */
public class SubmissionStatusTracker {

	private static final Map<TaskStatus, Set<TaskStatus>> ALLOWED = buildAllowedMap();

	private TaskStatus current;
	private int transitionCount;

	public SubmissionStatusTracker() {
		this.current = TaskStatus.NOT_STARTED;
		this.transitionCount = 0;
	}

	public TaskStatus getCurrentStatus() {
		return current;
	}

	public int getTransitionCount() {
		return transitionCount;
	}

	/** True if the submission has reached the terminal COMPLETE state. */
	public boolean isComplete() {
		return current == TaskStatus.COMPLETE;
	}

	/**
	 * Attempt to move the submission to {@code next}.
	 *
	 * @throws NullPointerException if next is null
	 * @throws IllegalStateException if the transition is not allowed
	 */
	public void transitionTo(TaskStatus next) {
		Objects.requireNonNull(next, "next status must not be null");
		Set<TaskStatus> allowed = ALLOWED.get(current);
		if (!allowed.contains(next)) {
			throw new IllegalStateException(
					"Illegal transition from " + current + " to " + next);
		}
		current = next;
		transitionCount++;
	}

	/** Convenience: report whether a transition would be permitted. */
	public boolean canTransitionTo(TaskStatus next) {
		if (next == null) return false;
		return ALLOWED.get(current).contains(next);
	}

	private static Map<TaskStatus, Set<TaskStatus>> buildAllowedMap() {
		Map<TaskStatus, Set<TaskStatus>> m = new EnumMap<>(TaskStatus.class);
		m.put(TaskStatus.NOT_STARTED, set(TaskStatus.WORKING_ON_IT));
		m.put(TaskStatus.WORKING_ON_IT,
				set(TaskStatus.NEED_HELP, TaskStatus.READY_FOR_FEEDBACK));
		m.put(TaskStatus.NEED_HELP, set(TaskStatus.WORKING_ON_IT));
		m.put(TaskStatus.READY_FOR_FEEDBACK, set(
				TaskStatus.DISCUSS, TaskStatus.DEMONSTRATE,
				TaskStatus.RESUBMIT, TaskStatus.COMPLETE));
		m.put(TaskStatus.DISCUSS, set(TaskStatus.COMPLETE, TaskStatus.RESUBMIT));
		m.put(TaskStatus.DEMONSTRATE, set(TaskStatus.COMPLETE, TaskStatus.RESUBMIT));
		m.put(TaskStatus.RESUBMIT, set(TaskStatus.WORKING_ON_IT));
		m.put(TaskStatus.COMPLETE, Collections.emptySet());
		return Collections.unmodifiableMap(m);
	}

	private static Set<TaskStatus> set(TaskStatus... states) {
		return Collections.unmodifiableSet(new HashSet<>(Arrays.asList(states)));
	}
}
