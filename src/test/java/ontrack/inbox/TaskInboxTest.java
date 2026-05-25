package ontrack.inbox;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.List;

import org.junit.Before;
import org.junit.Test;

/**
 * Tests for TaskInbox. Each test is tagged with the Right-BICEP
 * property it demonstrates so the mapping is visible to the reader.
 *
 *   R = Right (correct results for expected inputs)
 *   B = Boundary conditions
 *   I = Inverse relationships
 *   C = Cross-check with an independent oracle
 *   E = Error conditions
 *   P = Performance characteristics
 */
public class TaskInboxTest {

	private TaskInbox inbox;

	@Before
	public void setUp() {
		inbox = new TaskInbox();
	}

	private Submission sub(String id, String student, String tutor,
			String abbrev, String title, long at) {
		return new Submission(id, student, tutor, abbrev, title, at);
	}

	// =========================================================
	// R: Right -- happy paths produce correct results
	// =========================================================

	@Test // Right-BICEP: R
	public void newInboxIsEmpty() {
		assertTrue(inbox.isEmpty());
		assertEquals(0, inbox.size());
	}

	@Test // Right-BICEP: R
	public void addThenSizeIsOne() {
		inbox.addSubmission(sub("s1", "stu1", "tut1", "1.1P", "Intro", 1000L));
		assertEquals(1, inbox.size());
		assertFalse(inbox.isEmpty());
	}

	@Test // Right-BICEP: R
	public void getReturnsTheSubmissionInstance() {
		Submission s = sub("s1", "stu1", "tut1", "1.1P", "Intro", 1000L);
		inbox.addSubmission(s);
		assertSame(s, inbox.get("s1"));
	}

	@Test // Right-BICEP: R
	public void listForStudentSortsNewestFirst() {
		inbox.addSubmission(sub("s1", "stu1", "tut1", "1.1P", "Intro", 100L));
		inbox.addSubmission(sub("s2", "stu1", "tut1", "1.2P", "Two",   500L));
		inbox.addSubmission(sub("s3", "stu1", "tut1", "1.3P", "Three", 300L));

		List<Submission> list = inbox.listForStudent("stu1");
		assertEquals(3, list.size());
		assertEquals("s2", list.get(0).getSubmissionId()); // 500
		assertEquals("s3", list.get(1).getSubmissionId()); // 300
		assertEquals("s1", list.get(2).getSubmissionId()); // 100
	}

	@Test // Right-BICEP: R
	public void listForTutorFiltersByTutorId() {
		inbox.addSubmission(sub("s1", "stuA", "tut1", "1.1P", "Intro", 100L));
		inbox.addSubmission(sub("s2", "stuB", "tut2", "1.2P", "Two",   200L));
		inbox.addSubmission(sub("s3", "stuC", "tut1", "1.3P", "Three", 300L));

		List<Submission> tut1 = inbox.listForTutor("tut1");
		assertEquals(2, tut1.size());
		assertEquals("s3", tut1.get(0).getSubmissionId()); // newer first
		assertEquals("s1", tut1.get(1).getSubmissionId());
	}

	@Test // Right-BICEP: R
	public void searchMatchesSubstringCaseInsensitively() {
		inbox.addSubmission(sub("s1", "stu1", "tut1", "1.1P", "Introduction to Java", 1L));
		inbox.addSubmission(sub("s2", "stu1", "tut1", "1.2P", "Advanced topics",      2L));
		inbox.addSubmission(sub("s3", "stu1", "tut1", "1.3P", "intro to selenium",    3L));

		List<Submission> hits = inbox.searchByTitle("INTRO");
		assertEquals(2, hits.size());
	}

	// =========================================================
	// B: Boundary conditions
	// =========================================================

	@Test // Right-BICEP: B
	public void listForStudentWithNoMatchesReturnsEmpty() {
		inbox.addSubmission(sub("s1", "stu1", "tut1", "1.1P", "x", 1L));
		assertTrue(inbox.listForStudent("nobody").isEmpty());
	}

	@Test // Right-BICEP: B
	public void listForStudentNullArgReturnsEmpty() {
		assertTrue(inbox.listForStudent(null).isEmpty());
	}

	@Test // Right-BICEP: B
	public void listForTutorNullArgReturnsEmpty() {
		assertTrue(inbox.listForTutor(null).isEmpty());
	}

	@Test // Right-BICEP: B
	public void searchWithEmptyQueryReturnsAll() {
		inbox.addSubmission(sub("s1", "stu1", "tut1", "1.1P", "a", 1L));
		inbox.addSubmission(sub("s2", "stu1", "tut1", "1.2P", "b", 2L));
		assertEquals(2, inbox.searchByTitle("").size());
		assertEquals(2, inbox.searchByTitle("   ").size());
		assertEquals(2, inbox.searchByTitle(null).size());
	}

	@Test // Right-BICEP: B
	public void searchWithNoMatchesReturnsEmptyList() {
		inbox.addSubmission(sub("s1", "stu1", "tut1", "1.1P", "Introduction", 1L));
		assertTrue(inbox.searchByTitle("zzzzz").isEmpty());
	}

	@Test // Right-BICEP: B
	public void addingSameIdReplacesExisting() {
		inbox.addSubmission(sub("s1", "stu1", "tut1", "1.1P", "first",  1L));
		inbox.addSubmission(sub("s1", "stu1", "tut1", "1.1P", "second", 2L));
		assertEquals(1, inbox.size());
		assertEquals("second", inbox.get("s1").getTaskTitle());
	}

	@Test // Right-BICEP: B
	public void containsHandlesNullAndMissing() {
		assertFalse(inbox.contains(null));
		assertFalse(inbox.contains("missing"));
	}

	@Test // Right-BICEP: B
	public void getReturnsNullForMissingOrNullId() {
		assertNull(inbox.get(null));
		assertNull(inbox.get("missing"));
	}

	@Test // Right-BICEP: B
	public void removeMissingReturnsFalse() {
		assertFalse(inbox.removeSubmission("ghost"));
		assertFalse(inbox.removeSubmission(null));
	}

	// =========================================================
	// I: Inverse relationships
	// =========================================================

	@Test // Right-BICEP: I  (add then remove leaves inbox empty)
	public void addThenRemoveYieldsEmptyInbox() {
		Submission s = sub("s1", "stu1", "tut1", "1.1P", "x", 1L);
		inbox.addSubmission(s);
		assertTrue(inbox.removeSubmission("s1"));
		assertTrue(inbox.isEmpty());
	}

	@Test // Right-BICEP: I  (add then get returns the same submission)
	public void addThenGetReturnsSameSubmission() {
		Submission s = sub("s1", "stu1", "tut1", "1.1P", "x", 1L);
		inbox.addSubmission(s);
		assertEquals(s, inbox.get("s1"));
	}

	@Test // Right-BICEP: I  (bulk: add N submissions, remove all N, inbox is empty)
	public void bulkAddBulkRemoveLeavesEmpty() {
		int n = 50;
		for (int i = 0; i < n; i++) {
			inbox.addSubmission(sub("s" + i, "stu1", "tut1", "1.1P", "t" + i, i));
		}
		assertEquals(n, inbox.size());
		for (int i = 0; i < n; i++) {
			assertTrue(inbox.removeSubmission("s" + i));
		}
		assertTrue(inbox.isEmpty());
	}

	// =========================================================
	// C: Cross-check
	// =========================================================

	@Test // Right-BICEP: C  (size() must equal listForStudent(...).size() summed across distinct students)
	public void sizeEqualsSumOfPerStudentListSizes() {
		inbox.addSubmission(sub("a1", "alice", "t", "1.1P", "x", 1L));
		inbox.addSubmission(sub("a2", "alice", "t", "1.2P", "y", 2L));
		inbox.addSubmission(sub("b1", "bob",   "t", "1.1P", "z", 3L));
		int crossCheck = inbox.listForStudent("alice").size()
				+ inbox.listForStudent("bob").size();
		assertEquals(inbox.size(), crossCheck);
	}

	@Test // Right-BICEP: C  (searchByTitle("") and an independent full enumeration must agree)
	public void emptySearchMatchesIndependentCount() {
		for (int i = 0; i < 20; i++) {
			inbox.addSubmission(sub("s" + i, "stu", "t", "1.1P", "title-" + i, i));
		}
		int viaSearch = inbox.searchByTitle("").size();
		int viaSize   = inbox.size();
		assertEquals(viaSize, viaSearch);
	}

	// =========================================================
	// E: Error conditions
	// =========================================================

	@Test(expected = NullPointerException.class) // Right-BICEP: E
	public void addNullSubmissionThrows() {
		inbox.addSubmission(null);
	}

	@Test(expected = IllegalArgumentException.class) // Right-BICEP: E
	public void addSubmissionWithNullIdThrows() {
		inbox.addSubmission(sub(null, "stu1", "tut1", "1.1P", "x", 1L));
	}

	@Test(expected = IllegalArgumentException.class) // Right-BICEP: E
	public void addSubmissionWithBlankIdThrows() {
		inbox.addSubmission(sub("   ", "stu1", "tut1", "1.1P", "x", 1L));
	}

	// =========================================================
	// P: Performance characteristics
	// =========================================================

	@Test(timeout = 2000) // Right-BICEP: P
	public void searchOver10000SubmissionsRunsUnder2Seconds() {
		for (int i = 0; i < 10_000; i++) {
			inbox.addSubmission(sub("s" + i, "stu", "tut", "1.1P",
					"Task title number " + i, i));
		}
		long start = System.currentTimeMillis();
		List<Submission> hits = inbox.searchByTitle("number 9999");
		long elapsed = System.currentTimeMillis() - start;

		assertNotNull(hits);
		assertEquals(1, hits.size());
		if (elapsed > 500) {
			fail("Search took too long: " + elapsed + "ms");
		}
	}

	@Test(timeout = 2000) // Right-BICEP: P
	public void listForStudentOver10000SubmissionsRunsQuickly() {
		for (int i = 0; i < 10_000; i++) {
			String student = (i % 2 == 0) ? "even" : "odd";
			inbox.addSubmission(sub("s" + i, student, "tut", "1.1P", "t", i));
		}
		long start = System.currentTimeMillis();
		List<Submission> evens = inbox.listForStudent("even");
		long elapsed = System.currentTimeMillis() - start;

		assertEquals(5_000, evens.size());
		if (elapsed > 500) {
			fail("listForStudent took too long: " + elapsed + "ms");
		}
	}

	// =========================================================
	// Bonus: trivial coverage of Submission.equals/hashCode/toString
	// =========================================================

	@Test // Right-BICEP: R
	public void submissionEqualityIsByIdOnly() {
		Submission s1 = sub("id1", "a", "t", "1.1P", "x", 1L);
		Submission s2 = sub("id1", "b", "u", "9.9P", "y", 2L);
		Submission s3 = sub("id2", "a", "t", "1.1P", "x", 1L);
		assertEquals(s1, s2);
		assertEquals(s1.hashCode(), s2.hashCode());
		assertFalse(s1.equals(s3));
		assertFalse(s1.equals(null));
		assertFalse(s1.equals("not a submission"));
		assertTrue(s1.equals(s1));
		assertNotNull(s1.toString());
	}
}
