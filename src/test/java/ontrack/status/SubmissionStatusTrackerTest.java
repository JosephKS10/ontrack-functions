package ontrack.status;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Before;
import org.junit.Test;

/**
 * Tests for SubmissionStatusTracker.
 *
 * Right-BICEP property tags:
 *   R = Right, B = Boundary, I = Inverse, C = Cross-check,
 *   E = Error, P = Performance.
 */
public class SubmissionStatusTrackerTest {

	private SubmissionStatusTracker tracker;

	@Before
	public void setUp() {
		tracker = new SubmissionStatusTracker();
	}

	// =========================================================
	// R: Right -- the documented happy path works
	// =========================================================

	@Test // Right-BICEP: R
	public void initialStatusIsNotStarted() {
		assertEquals(TaskStatus.NOT_STARTED, tracker.getCurrentStatus());
		assertEquals(0, tracker.getTransitionCount());
		assertFalse(tracker.isComplete());
	}

	@Test // Right-BICEP: R
	public void canFollowFullHappyPathToComplete() {
		tracker.transitionTo(TaskStatus.WORKING_ON_IT);
		tracker.transitionTo(TaskStatus.READY_FOR_FEEDBACK);
		tracker.transitionTo(TaskStatus.DISCUSS);
		tracker.transitionTo(TaskStatus.COMPLETE);
		assertEquals(TaskStatus.COMPLETE, tracker.getCurrentStatus());
		assertTrue(tracker.isComplete());
		assertEquals(4, tracker.getTransitionCount());
	}

	@Test // Right-BICEP: R
	public void canTakeNeedHelpDetour() {
		tracker.transitionTo(TaskStatus.WORKING_ON_IT);
		tracker.transitionTo(TaskStatus.NEED_HELP);
		tracker.transitionTo(TaskStatus.WORKING_ON_IT);
		tracker.transitionTo(TaskStatus.READY_FOR_FEEDBACK);
		assertEquals(TaskStatus.READY_FOR_FEEDBACK, tracker.getCurrentStatus());
	}

	@Test // Right-BICEP: R
	public void canTakeResubmitLoop() {
		tracker.transitionTo(TaskStatus.WORKING_ON_IT);
		tracker.transitionTo(TaskStatus.READY_FOR_FEEDBACK);
		tracker.transitionTo(TaskStatus.RESUBMIT);
		tracker.transitionTo(TaskStatus.WORKING_ON_IT);
		assertEquals(TaskStatus.WORKING_ON_IT, tracker.getCurrentStatus());
	}

	@Test // Right-BICEP: R
	public void canCompleteViaDemonstrate() {
		tracker.transitionTo(TaskStatus.WORKING_ON_IT);
		tracker.transitionTo(TaskStatus.READY_FOR_FEEDBACK);
		tracker.transitionTo(TaskStatus.DEMONSTRATE);
		tracker.transitionTo(TaskStatus.COMPLETE);
		assertTrue(tracker.isComplete());
	}

	// =========================================================
	// B: Boundary
	// =========================================================

	@Test // Right-BICEP: B  (every state's allowed transitions are reachable)
	public void canTransitionToReportsAllowedTransitions() {
		// from NOT_STARTED
		assertTrue(tracker.canTransitionTo(TaskStatus.WORKING_ON_IT));
		assertFalse(tracker.canTransitionTo(TaskStatus.COMPLETE));

		tracker.transitionTo(TaskStatus.WORKING_ON_IT);
		assertTrue(tracker.canTransitionTo(TaskStatus.READY_FOR_FEEDBACK));
		assertTrue(tracker.canTransitionTo(TaskStatus.NEED_HELP));
	}

	@Test // Right-BICEP: B
	public void canTransitionToNullIsFalse() {
		assertFalse(tracker.canTransitionTo(null));
	}

	@Test // Right-BICEP: B  (terminal state has no outgoing transitions)
	public void completeIsTerminalForEveryOtherState() {
		tracker.transitionTo(TaskStatus.WORKING_ON_IT);
		tracker.transitionTo(TaskStatus.READY_FOR_FEEDBACK);
		tracker.transitionTo(TaskStatus.COMPLETE);
		for (TaskStatus s : TaskStatus.values()) {
			assertFalse("Complete must not allow transition to " + s,
					tracker.canTransitionTo(s));
		}
	}

	@Test // Right-BICEP: B  (transitionCount increments by exactly one per legal move)
	public void transitionCountIncrementsByOne() {
		assertEquals(0, tracker.getTransitionCount());
		tracker.transitionTo(TaskStatus.WORKING_ON_IT);
		assertEquals(1, tracker.getTransitionCount());
		tracker.transitionTo(TaskStatus.READY_FOR_FEEDBACK);
		assertEquals(2, tracker.getTransitionCount());
	}

	// =========================================================
	// I: Inverse
	// =========================================================

	@Test // Right-BICEP: I  (NEED_HELP <-> WORKING_ON_IT is reversible)
	public void needHelpInverseReturnsToWorkingOnIt() {
		tracker.transitionTo(TaskStatus.WORKING_ON_IT);
		tracker.transitionTo(TaskStatus.NEED_HELP);
		tracker.transitionTo(TaskStatus.WORKING_ON_IT);
		assertEquals(TaskStatus.WORKING_ON_IT, tracker.getCurrentStatus());
	}

	@Test // Right-BICEP: I  (RESUBMIT cycle returns to WORKING_ON_IT)
	public void resubmitLoopReturnsToWorkingOnIt() {
		tracker.transitionTo(TaskStatus.WORKING_ON_IT);
		tracker.transitionTo(TaskStatus.READY_FOR_FEEDBACK);
		tracker.transitionTo(TaskStatus.RESUBMIT);
		tracker.transitionTo(TaskStatus.WORKING_ON_IT);
		assertEquals(TaskStatus.WORKING_ON_IT, tracker.getCurrentStatus());
	}

	// =========================================================
	// C: Cross-check
	// =========================================================

	@Test // Right-BICEP: C  (canTransitionTo and transitionTo must agree)
	public void canTransitionToAgreesWithTransitionTo() {
		// For every state, every "yes" from canTransitionTo must succeed,
		// and every "no" must throw. Cross-checking two independent code paths.
		for (TaskStatus from : TaskStatus.values()) {
			for (TaskStatus to : TaskStatus.values()) {
				SubmissionStatusTracker t = forceState(from);
				boolean predicted = t.canTransitionTo(to);
				try {
					t.transitionTo(to);
					assertTrue("transitionTo " + from + "->" + to
							+ " succeeded but canTransitionTo said no", predicted);
				} catch (IllegalStateException e) {
					assertFalse("transitionTo " + from + "->" + to
							+ " threw but canTransitionTo said yes", predicted);
				}
			}
		}
	}

	/**
	 * Helper: forcibly drive a tracker to a target state through the
	 * known happy paths. Used only inside the cross-check test.
	 */
	private SubmissionStatusTracker forceState(TaskStatus target) {
		SubmissionStatusTracker t = new SubmissionStatusTracker();
		switch (target) {
			case NOT_STARTED:
				break;
			case WORKING_ON_IT:
				t.transitionTo(TaskStatus.WORKING_ON_IT);
				break;
			case NEED_HELP:
				t.transitionTo(TaskStatus.WORKING_ON_IT);
				t.transitionTo(TaskStatus.NEED_HELP);
				break;
			case READY_FOR_FEEDBACK:
				t.transitionTo(TaskStatus.WORKING_ON_IT);
				t.transitionTo(TaskStatus.READY_FOR_FEEDBACK);
				break;
			case DISCUSS:
				t.transitionTo(TaskStatus.WORKING_ON_IT);
				t.transitionTo(TaskStatus.READY_FOR_FEEDBACK);
				t.transitionTo(TaskStatus.DISCUSS);
				break;
			case DEMONSTRATE:
				t.transitionTo(TaskStatus.WORKING_ON_IT);
				t.transitionTo(TaskStatus.READY_FOR_FEEDBACK);
				t.transitionTo(TaskStatus.DEMONSTRATE);
				break;
			case RESUBMIT:
				t.transitionTo(TaskStatus.WORKING_ON_IT);
				t.transitionTo(TaskStatus.READY_FOR_FEEDBACK);
				t.transitionTo(TaskStatus.RESUBMIT);
				break;
			case COMPLETE:
				t.transitionTo(TaskStatus.WORKING_ON_IT);
				t.transitionTo(TaskStatus.READY_FOR_FEEDBACK);
				t.transitionTo(TaskStatus.COMPLETE);
				break;
			default:
				fail("unhandled state " + target);
		}
		return t;
	}

	// =========================================================
	// E: Error conditions
	// =========================================================

	@Test(expected = NullPointerException.class) // Right-BICEP: E
	public void transitionToNullThrows() {
		tracker.transitionTo(null);
	}

	@Test(expected = IllegalStateException.class) // Right-BICEP: E
	public void illegalTransitionFromNotStartedThrows() {
		tracker.transitionTo(TaskStatus.COMPLETE);
	}

	@Test(expected = IllegalStateException.class) // Right-BICEP: E
	public void completeStateRejectsAllTransitions() {
		tracker.transitionTo(TaskStatus.WORKING_ON_IT);
		tracker.transitionTo(TaskStatus.READY_FOR_FEEDBACK);
		tracker.transitionTo(TaskStatus.COMPLETE);
		tracker.transitionTo(TaskStatus.WORKING_ON_IT); // should throw
	}

	@Test // Right-BICEP: E  (illegal transition does not corrupt state)
	public void illegalTransitionLeavesStateUnchanged() {
		tracker.transitionTo(TaskStatus.WORKING_ON_IT);
		try {
			tracker.transitionTo(TaskStatus.COMPLETE);
			fail("should have thrown");
		} catch (IllegalStateException expected) {
			// expected
		}
		assertEquals(TaskStatus.WORKING_ON_IT, tracker.getCurrentStatus());
		assertEquals(1, tracker.getTransitionCount()); // not incremented by the failed call
	}

	// =========================================================
	// P: Performance
	// =========================================================

	@Test(timeout = 1000) // Right-BICEP: P
	public void thousandsOfTransitionsAreFast() {
		// Loop the resubmit cycle many times: should still complete instantly.
		tracker.transitionTo(TaskStatus.WORKING_ON_IT);
		for (int i = 0; i < 50_000; i++) {
			tracker.transitionTo(TaskStatus.READY_FOR_FEEDBACK);
			tracker.transitionTo(TaskStatus.RESUBMIT);
			tracker.transitionTo(TaskStatus.WORKING_ON_IT);
		}
		assertEquals(TaskStatus.WORKING_ON_IT, tracker.getCurrentStatus());
		assertEquals(1 + 50_000 * 3, tracker.getTransitionCount());
	}
}
