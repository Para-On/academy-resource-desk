# Resource Desk | 15 days without AI

Each day includes seven scheduled hours and one protected hour for review, debugging or retry. Do not use generative tools. Ordinary IDE completion, documentation and a debugger are welcome. Use fictional data only.

Read [the product rules](SPEC.md). Submit a private diff, commands, observed results and one limitation. The instructor supplies assessment variants and defects separately.

## Day 1

0.5 orientation · 2 diagnostic · 1.5 setup · 1 Git · 2 first PR · 1 reserve

### T01 • Complete the entry diagnostic

Work alone for 120 minutes. Trace a loop, write a validator and summarize quantities by SKU. Query a tiny employee dataset. Explain one failing assertion.

**Acceptance** • Submit your first attempt, edge cases and where you got stuck. This is ungraded placement evidence.

**Evidence** • Source, SQL and confidence note.

### T02 • Open a first pull request

Clone and run the supplied app. In docs/setup-notes.md, document a verified startup check and recovery from one local error.

**Acceptance** • Both services respond. Branch starts from main. Diff contains only the intended note and no local config. Request one review.

**Evidence** • PR, sanitized output and git status.

## Day 2

0.5 workflow · 1.5 branches · 1.5 conflict · 2.5 logic · 1 defense · 1 reserve

### T03 • Resolve two edits and recover work

Pair on a disposable practice remote: run scripts/practice-remote.sh, one author per clone. Branch from main, stash a local edit, sync, preserve both edits in one conflict, then revert a seeded shared mistake. Explain the PR. Watch a personal rebase demonstration.

**Acceptance** • Status is clean. Both authors’ changes survive, the mistake has a new revert commit and no shared history was rewritten.

**Evidence** • Graph before and after, resolved diff and review.

### T04 • Implement two pure functions

Validate an integer from one through available stock. Group pending units by SKU.

**Acceptance** • Give one true, false and boundary input for Java. Show empty and mixed groups for JavaScript. Explain a breakpoint. Use prepared numeric times where needed.

**Evidence** • Functions, assertions and debugger observation.

## Day 3

0.5 modeling · 1 ERD · 2 DDL · 2.5 SQL · 1 practical · 1 reserve

### T05 • Design the company database

Diagram the RD model. Write scratch DDL for the department lookup and employee directory only. Then run database/practice/T05-relationship-fixtures.sql for the prepared relationship and workflow fixtures.

**Acceptance** • Build from empty. Show primary and unique keys, reject one duplicate and an invalid reference using the relationship fixture where needed.

**Evidence** • ERD, ordered SQL and constraint results.

### T06 • Prove reporting and rollback

Join the directory to its lookup. Count active records including an empty group. Update and roll back. Restore database/practice/T06-sandbox-dump.sql into the sandbox catalog.

**Acceptance** • Add one empty group. Verify it appears with zero, compare the rollback value and a restored count. Complex reports and query plans are practice only.

**Evidence** • Queries, before and after results, restored counts.

## Day 4

1 Spring walkthrough · 1.5 migration · 1.5 JPA · 2 service and tests · 1 verification · 1 reserve

### T07 • Migrate employee records

Write one additive migration, V3, that creates a new practice_directory table shaped like the employee table, and map a JPA entity to it. Do not recreate or alter the reference employee table and do not edit V1 or V2. Verify fresh and populated starts. From T09 your handlers map the reference employee table the same way. If startup fails, follow "When something breaks" in the README.

**Acceptance** • Second startup applies nothing. Existing fixtures are preserved. Demonstrate one repository read and explain the key.

**Evidence** • Migration, entity, history and repository test.

### T08 • Enforce employee rules

Implement a normalized unique code check in the employee service and write a failing unit test. Trace the supplied relationship and deactivation rules.

**Acceptance** • AC01–03. Accept a fresh code, reject a normalized duplicate, and demonstrate the provided dependency guard. No write on error.

**Evidence** • JUnit tests before and after, service diff.

## Day 5

0.5 HTTP · 2 endpoints · 1 validation · 1 API checks · 1.5 filter · 1 gate · 1 reserve

### T09 • Publish directory endpoints

Complete create and list handlers with the provided DTO and error mapper. Exercise the supplied edit and deactivation routes with a saved client request.

**Acceptance** • AC01–03. Show persisted 201, duplicate 409, invalid 400 and the supplied 204 deactivation on an eligible row.

**Evidence** • Saved requests, expected codes, clean run.

### T10 • Filter employees independently

Extend the employee query with q and departmentId. Use the supplied Paging.page helper and test records. Explain filter placement.

**Acceptance** • AC04. Both filters together narrow the result. Verify blank search and a page beyond the end.

**Evidence** • Gate 1 PR, test output and live walkthrough.

## Day 6

1 React demo · 2 list and state · 2 form · 1 interaction test · 1 review · 1 reserve

### T11 • Build the directory list

Render code, name, department, email and status from fixtures. Add search, department filter and clear.

**Acceptance** • AC04 and AC15. Keyboard works at both widths. Loading, no matches and retry are distinguishable.

**Evidence** • Screens at two widths and component test.

### T12 • Build the employee form

Reuse one form for add and edit. Validate required values. Make code read-only on edit. Confirm deactivation.

**Acceptance** • AC01–03 with mock responses. Duplicate errors retain values. Cancel leaves original record unchanged.

**Evidence** • UI diff and keyboard demonstration.

## Day 7

0.5 trace · 2 list and create · 1.5 edit · 1 error states · 1 debugging · 1 PR · 1 reserve

### T13 • Connect list and save

Connect the list, create and edit form to the supplied HTTP client. Exercise the existing deactivation and refresh behavior.

**Acceptance** • AC01 and AC15. Changes survive reload. One click produces one mutation. Deactivated row leaves the default list.

**Evidence** • Redacted network trace and persisted row.

### T14 • Recover after a rejected save

Exercise duplicate email and a failed list load. Locate the failure through the browser, controller and database.

**Acceptance** • AC02 and AC04. Display the field error, preserve edits and recover list on retry. No duplicate rows.

**Evidence** • Regression test and fault diagnosis.

## Day 8

0.5 spec · 0.5 plan · 1 failing test · 4 related feature · 1 review · 1 reserve

### T15 • Specify the inventory change

Map AC05 and AC06 to the resource create slice and the supplied edit path. Record one clarification or confirmed assumption, estimate the change and start a failing test.

**Acceptance** • Record one failing creation case and explain which protection the supplied edit path already enforces.

**Evidence** • Ticket note and failing test output.

### T16 • Add resource inventory

Finish one resource create path in the provided form and API. Add one constraint migration. Enforce a nonnegative opening count and normalized SKU uniqueness. Run the existing edit and dependency checks.

**Acceptance** • AC05–06. Verify create persists, repeat conflicts and invalid input fails. Demonstrate supplied updates without implementing an extra workflow.

**Evidence** • Migration, PR, API run and UI proof.

## Day 9

0.5 design · 1 unit · 1.5 integration · 1 component · 1.5 Playwright · 1.5 mutation check · 1 reserve

### T17 • Test stock boundaries

Write one parameterized unit test and one database-backed API test of the resource rules. Use LabData.reset() and the prepared Fixtures builders.

**Acceptance** • AC05–06. Assert both response and stored effect. Run twice from clean data.

**Evidence** • Case map, JUnit and integration output.

### T18 • Detect a UI regression

Write one Vitest interaction and one Playwright create-to-reload script. Use signIn and unique from e2e/lab.js. Catch the one-line behavior change your mentor supplies.

**Acceptance** • AC15. Show a meaningful failing assertion and restored pass without fixed sleeps. No extra scripts for unrelated cases.

**Evidence** • Scripts, failing assertion and passing rerun.

## Day 10

0.5 model · 1.5 submission · 2.5 decision · 1.5 verification · 1 gate · 1 reserve

### T19 • Submit a request

Validate quantity against availability. Complete this validation in the scaffolded submit path. Exercise the supplied identity, duplicate and persistence checks.

**Acceptance** • AC07–08. Prove one allowed submission, one boundary failure and a duplicate denial. Explain the supplied checks.

**Evidence** • Service tests, browser and database proof.

### T20 • Decide a pending request

Approve a pending request only when enough units remain. Lock the request and its stock, refuse with 409 INSUFFICIENT_STOCK when too few units remain, then call the supplied writer. It only writes the deduction, the decision and the event. Wire one existing UI control. Add one success and one refusal assertion. Remove @Disabled from the prepared race and rollback checks in DecisionChecksTest, run them and demonstrate the supplied secondary action.

**Acceptance** • AC09–11. Stock 3 and two approvals for 2 leave 1 unit and one approval. Explain the atomic boundary and verify no partial write on failure. Stock writer, duplicate-pair constraint and decline action. These helpers are provided.

**Evidence** • Gate 2 PR, stock snapshots and live trace.

## Day 11

0.5 method · 1 navigation · 1.5 UI · 1.5 API · 1.5 SQL · 1 regressions · 1 reserve

### T21 • Triage three assigned defects

Reproduce the three day 11 defects your mentor assigns, one per layer. Your mentor adds them to your board or private copy that morning. State fixture, expected result, actual result and first failing boundary.

**Acceptance** • One UI, one API and one SQL failure reproduced. Each cites an acceptance case and a hypothesis.

**Evidence** • Three short reports and failing checks.

### T22 • Repair and prevent recurrence

Make one focused repair per assigned defect. Add a failing regression before each fix. Retest one nearby path.

**Acceptance** • All three regressions turn green without disabling checks. An adjacent case passes. Explain each cause.

**Evidence** • Three diffs, root causes and repeatable commands.

## Day 12

1 role and tenant tracing · 1.5 permission · 1.5 scope · 2 scripts · 1 defense · 1 reserve

### T23 • Enforce manager actions

Complete one server role guard on the primary action. Exercise the matching supplied UI and full role matrix. Enable the prepared role check in DecisionChecksTest and add one allowed direct API check.

**Acceptance** • AC12. Demonstrate all four roles and anonymous access. No unauthorized event or stock write.

**Evidence** • Role matrix and integration script.

### T24 • Separate company and personal data

Repair one scoped repository query. Add a missing or private record test. Run existing checks on counts, audit, another company and Cedar.

**Acceptance** • AC13–14. Company-only record 199 stays hidden. No changes cross companies. Explain scoped totals and event order. Use an empty directory or workflow for Cedar.

**Evidence** • Scoped tests and before and after values.

## Day 13

0.5 kickoff · 1.5 pair work · 1.5 review and merge · 1 CI · 1 build · 1.5 deploy and recover · 1 reserve

### T25 • Review and integrate a pair change

Pair on the queue your mentor adds to a shared private copy. One person binds a prepared count, the other binds a filter. Resolve a shared heading conflict, review both changes and correct one seeded CI failure. Obtain mentor approval.

**Acceptance** • Count uses the same authorized scope. Both changes survive. Explain the CI failure, correct it and obtain mentor approval.

**Evidence** • Both PRs, review reply, green run and merge ID.

### T26 • Rehearse a release and recovery

Operate scripts/release.sh and scripts/recover.sh locally, as the README lab kit describes. Record image and schema compatibility first. Rotate operator and verifier.

**Acceptance** • AC16. Show health, signed-in read, one persisted action and successful recovery with the same data. No cloud deployment.

**Evidence** • Version IDs, schema version, checks and recovery log.

## Day 14

0.5 clarify · 0.5 design · 2.5 database and API · 1.5 UI · 1.5 tests · 0.5 PR · 1 reserve

### T27 • Plan the sealed feature

Read the single private brief issued by your assessor. Resolve business questions. Draw the table change and map all allowed and denied outcomes.

**Acceptance** • Scope includes a migration, one write action, one UI change and named tests. First test fails for the intended reason.

**Evidence** • Plan, estimate, case IDs and first failing assertion.

### T28 • Deliver the independent slice

Implement one small persisted action in the prepared screen. Submit one migration, one endpoint and one UI entry point. Write a unit, real API and UI check. Open a focused PR.

**Acceptance** • Show the assigned rule, denied access, persistence after reload and isolation. Run the supplied race and role checks where applicable. Record gaps.

**Evidence** • PR, migration proof, scripts, limitations.

## Day 15

1 finish · 1.5 rule change · 1 unseen defect · 1 Git and SQL · 1.5 defense · 1 feedback · 1 reserve

### T29 • Adapt and debug live

Complete the baseline, then receive one revised rule. Predict impact, add a regression and implement. Diagnose a separate unfamiliar bug.

**Acceptance** • Original and revised expectations reconciled. Show a failing test before the fix, a passing run after and unchanged unrelated behavior.

**Evidence** • Two focused diffs and reasoning.

### T30 • Defend and hand over

Complete unseen Git and SQL tasks. Demonstrate the feature, explain one decision at every layer and record operational limits.

**Acceptance** • Gate 3. Recover work, verify data with a query, explain access boundaries and reproduce the feature from the handover.

**Evidence** • Final links, test outcomes and recovery instructions.
