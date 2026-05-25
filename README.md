# OnTrack Functions

SIT707 Software Quality and Testing — Distinction Task 6.2D
Right-BICEP testing and code coverage.

## Functions

Three OnTrack-shaped functions:

1. **`TaskInbox`** (`ontrack.inbox`) — tutor/student inbox supporting
   add, remove, list-for-student, list-for-tutor, and search-by-title.
2. **`SubmissionStatusTracker`** (`ontrack.status`) — state machine
   enforcing OnTrack's submission lifecycle (`NOT_STARTED → WORKING_ON_IT
   → READY_FOR_FEEDBACK → DISCUSS/DEMONSTRATE → COMPLETE`, with
   `NEED_HELP` and `RESUBMIT` branches).
3. **`PortfolioGrader`** (`ontrack.portfolio`) — computes weighted
   portfolio average and assigns target grade (FAIL / PASS / CREDIT /
   DISTINCTION / HIGH_DISTINCTION).

## Right-BICEP coverage

Every test is tagged in a comment with the Right-BICEP property it
demonstrates:

| Property         | Demonstrated by                                                      |
|------------------|----------------------------------------------------------------------|
| **R**ight        | Happy-path tests in all three suites                                 |
| **B**oundary     | Empty inputs, nulls, exact thresholds, just-below/just-above edges   |
| **I**nverse      | `add` ↔ `remove` in TaskInbox; `NEED_HELP` ↔ `WORKING_ON_IT` cycle   |
| **C**ross-check  | Two independent weighted-average algorithms in PortfolioGrader       |
| **E**rror        | Null args, illegal state transitions, invalid marks/weights          |
| **P**erformance  | 10k-submission inbox search; 50k state transitions; 100k task grading|

## Build, test, coverage

```
mvn test     # run JUnit suite + generate JaCoCo HTML report
mvn verify   # also fail the build if line coverage < 85%
```

Open `target/site/jacoco/index.html` after `mvn test` for the
coverage report.

## CI

GitHub Actions runs `mvn -B verify` on every push to `main` and
uploads the JaCoCo report as a build artifact.
