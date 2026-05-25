package ontrack.status;

/**
 * OnTrack task submission states.
 *
 * Drawn from the real OnTrack workflow:
 *   Not Started -> Working On It -> Ready For Feedback
 *                                -> Need Help (branch back to Working On It)
 *   Ready For Feedback -> Discuss / Demonstrate -> Complete
 *                      -> Resubmit -> Working On It (loop)
 *   Complete is terminal.
 */
public enum TaskStatus {
	NOT_STARTED,
	WORKING_ON_IT,
	NEED_HELP,
	READY_FOR_FEEDBACK,
	DISCUSS,
	DEMONSTRATE,
	RESUBMIT,
	COMPLETE
}
