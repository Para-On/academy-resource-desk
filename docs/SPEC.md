# Resource Desk | Training contract

The full target behavior is described below. See [daily work](LABS.md) for what to implement. The starting branch intentionally leaves learner tasks open.


An employee needs two monitors for a project. They should know what is available, see whether a manager has decided, and receive a useful explanation if stock runs out. A manager needs to know who requested each item and how many units are left. Each company operates independently.

## What you inherit and what you change

The starter supplies sign-in, company selection for test accounts, schema routing, an authenticated user, a department lookup, navigation, shared forms and basic list components. It also supplies test runners and a sample read-only module. Build the directory, inventory and approval flow in stages. If a later ticket assumes work you have not finished, ask your mentor for the checkpoint for that day. Record the gap.

The core release tracks whole units, one resource per request. Procurement, payment, email, attachments, reservations, returns and multi-step approvals are outside the core release. A separately issued capstone can extend one rule.

## Who can do what

- **RD-01 Employee** • Browse available resources, submit as the signed-in employee and read only their own requests. The server derives employee and company from the session. Reject extra ownership or status fields.
- **RD-02 Manager** • Read the company directory, inventory and all requests for the current company. Approve or reject pending requests. Managers do not maintain stock, edit employees or submit requests in this exercise.
- **RD-03 Administrator** • Maintain the company directory and inventory and read requests. Administrators cannot decide requests. Keep employee records separate from login accounts. Only fixture accounts can sign in.
- **RD-04 Auditor** • Read the company directory, inventory, requests and event history. Never write. Only auditors and administrators can open event history.
- **RD-05 Isolation** • Apply the session company to every lookup, list, count and mutation. Never search another schema for a missing ID. Treat another employee’s private request like a missing record. A hidden button alone cannot satisfy a permission rule.

## Directory and inventory

- **RD-06 Employees** • Require a unique employee code, full name, work email and existing department. Trim all strings. Uppercase codes and lowercase email before comparison. Code is immutable after creation. Search code or name by case-insensitive substring. Sort by code. Include inactive people only when expressly requested.
- **RD-07 Deactivation** • Deactivate instead of deleting. Refuse while the employee has a pending request. Preserve history. Repeating deactivation succeeds without a second event. Inactive employees cannot submit. Reactivation is outside scope.
- **RD-08 Resources** • Require a unique immutable SKU, name and integer opening stock from 0 through 9,999. Opening stock becomes available stock. Only the name can be edited afterward. Search name or SKU and sort by SKU. Zero stock stays visible and disables submission. Never delete a resource with history.

## Request lifecycle

- **RD-09 Submit** • Require an active employee, existing resource, whole-number quantity from 1 through current availability and a trimmed purpose of 3–200 characters. Reject a second pending request by the same employee for the same resource. Another employee may request the same resource. Pending requests reserve nothing.
- **RD-10 Approve** • A manager acts only on PENDING. Recheck current stock within the write transaction. On success subtract once, store actor and UTC decision time and mark APPROVED. Insufficient stock leaves the request pending and stock unchanged. Competing approvals cannot drive stock below zero.
- **RD-11 Reject** • A manager supplies a trimmed reason of 3–200 characters. Mark REJECTED and record actor and time. Stock stays unchanged. The employee can submit a new request. Approved and rejected decisions are final. Repeating or reversing a decision returns a conflict.
- **RD-12 History** • Record one event for each successful state change, with actor, time, entity ID, entity type, action and quantity delta. A failed change leaves neither a partial write nor a success event. List newest first with descending ID as tie breaker. Request lists support an exact status filter.

## Screens and observable behavior

**Directory** • Search and department filter above a table with code, name, department, email and state. Add and edit use the same labeled form. Require confirmation for deactivation. Keep entered values after validation failure and focus the first invalid field.

**Inventory** • Show SKU, resource, available units and an action appropriate to the role. Show “Out of stock” at zero. The request form repeats resource and availability, accepts quantity and purpose, and disables submission while saving.

**My requests and review queue** • Show request ID, resource, quantity, submitted time and text status. Managers also see the requester and pending actions. Show the rejection reason in details. Confirm approval with quantity and remaining stock. On conflict reload the row and explain why it changed.

**All screens** • Distinguish loading, empty, no matches and failure with retry. Use keyboard-accessible controls, visible focus and labels. Check at 390 and 1280 pixels. Keep actions reachable on narrow screens. Display times in Asia/Manila. After success refresh affected lists and counts without a full browser reload.

## Worked acceptance example

Start with three monitors. Two employees each request two. Both submissions succeed and availability stays three. Approving the first leaves one. The second approval fails and the second request stays pending. Reject it with a reason, then submit a fresh request for one. The other company’s inventory never changes.

## Handling ambiguity

Treat the numbered rules as the proposed contract. Before coding, cite the rule and acceptance case in the ticket. Ask the mentor to resolve omissions. A behavior change needs an approved training revision before implementation. A defect restores the existing rule. Record the revision, tests and evidence in the PR and ticket. This exercise grants no authority over a production product.


Build for React 18 with Vite, Java 17 with Spring Boot 3, Maven, JPA and MySQL 8. Use Flyway for schema changes. Use a local disposable database only. The starter supplies the account and session layer, migrations runner, error envelope, event writer and test fixtures. The following describes the target state.

## Fixed reset data

Seed three separate training schemas. Each has department 1 Operations and 2 Finance, employee 11 Ana Cruz (E011, Operations) and 12 Ben Lim (E012, Finance). Use ana@example.test and ben@example.test. Both are active. Actor 21 is manager, 31 administrator and 41 auditor. Session accounts 11 and 12 map to employees of the same ID. Start with no requests.

- **Acacia** • Resource 101 MON Monitor has 3 units. Resource 102 HUB USB Hub has 0. Resource 103 KEY Keyboard has 10.
- **Bamboo** • Identical local IDs and codes. Resource 101 is Monitor B with 8 units. Only this company also has 199 CAM Camera with 2 units. Use 199 for absent-ID checks from Acacia.
- **Cedar** • Same people and departments, empty inventory. Expect an empty list with a zero count, never fallback data.

## Target tables per company

Use generated BIGINT primary keys named id. Required fields are non-null unless marked optional. Store times in UTC with microseconds. Use indexed foreign keys and restrict deletion. Accounts live in the supplied identity layer. Store actor references as immutable identifiers.

- **departments** • id, name VARCHAR(80) unique. Supplied lookup. One department has many employees.
- **employees** • id, code VARCHAR(12) unique, full_name VARCHAR(100), email VARCHAR(160) unique, department_id referencing departments, active BOOLEAN default true, created_at, updated_at. Codes and SKUs use 2–12 uppercase letters, digits or hyphens. Trim names to 2–100 characters. Require a valid email format.
- **resources** • id, sku VARCHAR(12) unique, name VARCHAR(100), opening_stock INT, available INT. Check 0 ≤ available ≤ opening_stock ≤ 9999. Title length 2–100. Core edits never adjust counts.
- **requests** • id, employee_id and resource_id referencing their tables, quantity INT positive, purpose VARCHAR(200), status VARCHAR(16), submitted_at, nullable decided_at, decided_by and reason VARCHAR(200). Limit state to PENDING, APPROVED or REJECTED. Index employee plus status and submission time. Enforce one pending pair under concurrent submissions, e.g. a generated nullable pending marker with a unique employee, resource and marker key.
- **events** • Supplied append-only table with id, actor_id, entity_type, entity_id, action, quantity_delta INT and occurred_at. Use zero for non-stock changes and a negative quantity for an approval. Never log credentials or full request bodies.

## Migration exercise

On day 3 use a scratch schema. On day 4 convert the employee definition into the next unused Flyway version in the training module. Inspect history first. Apply on an empty tenant and again on a populated fixture. Add a new optional field, backfill, validate, then tighten its constraint in a later migration if needed. A second startup must be clean. Never rewrite an applied migration. Demonstrate recovery on a disposable copy using a verified backup or corrective migration. Compare row counts, relationships and one sample value.

## HTTP contract

Prefix every route with /api. JSON property names use camelCase. Return ISO 8601 UTC timestamps, numeric IDs, booleans and whole quantities. Lists return items, total, page and size. Pages start at 0 with size 20 by default, 1–100 permitted. Apply company and role scope before count or pagination. Filter combinations use AND. A page beyond the last yields an empty items array.

- **GET /departments** • Return available departments for directory forms. GET /employees accepts q, departmentId and includeInactive. GET /employees/{id} returns one record. POST /employees accepts code, fullName, email and departmentId. PUT /employees/{id} accepts fullName, email and departmentId. DELETE /employees/{id} deactivates and returns 204.
- **GET /resources** • Optional q filter. GET /resources/{id} returns detail. POST /resources accepts sku, name and openingStock. PUT /resources/{id} accepts name only. Return available on reads. Expose no stock override on update.
- **GET /requests** • Optional status. GET /requests/{id} observes the same scope. POST /requests accepts resourceId, quantity and purpose. Return employeeId from the session, status, submittedAt and the three nullable decision fields with the submitted data and id.
- **POST /requests/{id}/approve** • Empty body. Lock or conditionally update the pending row and stock in one transaction. **POST /requests/{id}/reject** accepts reason. Both return the updated request. GET /events returns scoped events newest first.
- **Response codes** • 200 read, edit or decision. 201 create with persisted record. 204 deactivate. 400 INVALID_INPUT for malformed input, unknown fields, invalid IDs in a body or missing department. 401 SIGN_IN_REQUIRED for absent session. 403 FORBIDDEN for disallowed role or inactive submitter. 404 NOT_FOUND for missing path record, invisible request or unknown requested resource.
- **409 conflicts** • DUPLICATE_CODE, DUPLICATE_EMAIL, DUPLICATE_SKU, OPEN_REQUEST on deactivation, DUPLICATE_PENDING, INSUFFICIENT_STOCK or ALREADY_DECIDED. Check session and role first, then input and visibility, then state or duplicate, then stock. Return code, message and fieldErrors keyed by field. Do not return stack traces.

## Example exchange

Signed in as Acacia employee 11, POST /api/requests with {"resourceId":101,"quantity":2,"purpose":"Project desk"}. Expect 201, a new ID and PENDING. Read resource 101 and verify three available. As manager 21 approve that ID. Expect 200 and APPROVED. Read one unit and one approval event with delta −2. A second approval gives 409 ALREADY_DECIDED and no further change.


Reset before each case unless steps say otherwise. Use Acacia by default. Save the case ID, fixture, actor, action, expected and actual result, run command, commit and evidence. When a case lists variants, isolate each one. Do not use shared customer data or credentials.

## Directory and resource cases

- **AC01 • RD-06** • As admin create E013, Cam Yu, cam@example.test, department 1. Expect 201 and a new ID. Read by ID and verify the same department after restart. Change the name only with a complete edit payload. Code remains E013.
- **AC02 • RD-06** • Try “ e011 ” with a new email, then a new code with “ ANA@example.test ”. Each returns 409 with its own conflict code. Department 999 or blank name returns 400. No extra row.
- **AC03 • RD-07** • Deactivate Ben twice as admin. Both return 204, with one event. Default search excludes him. Include inactive finds him. With an open request instead, expect 409 and the row remains active.
- **AC04 • RD-06** • Manager searches “aN” in Operations on the reset data. Only Ana appears. List page 1 size 1 without filters shows Ben with total 2. Nonexistent query yields zero matches. Failure shows retry, never “no employees”.
- **AC05 • RD-08** • Admin adds MUG, Desk Mug, opening stock 0. Expect 201, visible row and disabled request action. Repeat SKU in lower case for 409. Negative, fractional, missing or 10000 stock returns 400. Accept 9999.
- **AC06 • RD-08** • Rename MON and reload. Counts remain 3. Supplying available or changing SKU returns 400. Employee writes return 403. Search by new name finds one record.

## Submission and decision cases

- **AC07 • RD-09** • As Ana submit quantity 1 then, after reset, 3 against MON. Expect 201, own employee ID and PENDING. Stock remains 3. For 4 or one HUB expect 409. For 0, −1, 1.5, missing or a string expect 400. Check purpose lengths 2, 3, 200 and 201 after trimming.
- **AC08 • RD-09** • Ana submits twice against MON. First 201, second 409 DUPLICATE_PENDING. Ben can request it. Repeat simultaneous Ana submissions in the supplied two-client harness. Confirm one pending pair independent of response order.
- **AC09 • RD-10** • Approve Ana’s two units as manager. Expect 200, stock 1, actor 21 and timestamp. Retry approval and try rejection with a valid reason. Both 409. Verify one approval event with delta −2.
- **AC10 • RD-11** • Reject without a reason, expect 400 and PENDING. Use “No budget” and verify 200, REJECTED, recorded reason and unchanged stock. Ana can resubmit. Attempt to approve the old ID returns 409.
- **AC11 • RD-10** • Ana and Ben each request two MON. Approve concurrently. Expect one 200 and one 409, one pending and one approved, stock 1 and one deduction. Inject a test-only failure before commit on a fresh approval. State, stock and events must all roll back.

## Isolation and release cases

- **AC12 • RD-01 to RD-05** • Check anonymous list 401. As employee, admin and auditor attempt an approval on an existing pending row. Expect 403, unchanged stock and state. Manager succeeds. Only admin and auditor can list events.
- **AC13 • RD-05** • In Acacia read Bamboo-only 199, expect 404. Approve one Acacia MON and confirm Bamboo 101 stays 8. Cedar returns zero resources. Ben cannot read Ana’s request by ID or see it in his total. Submit a forged ownership field as Ana for 400.
- **AC14 • RD-12** • Create, reject and resubmit. Filter pending, expect only the new ID. Audit shows exactly three related events for those three writes, newest first. With equal timestamps sort by descending ID.
- **AC15 • User interface** • At 390 and 1280 pixels, submit via keyboard, prevent a second click while saving, show the new row without reload and confirm persistence after refresh. Repeat with a rejected input and a simulated server failure. Check retained values, focus and retry.
- **AC16 • Release** • Record prior image, schema and counts. Start the approved training build, verify health, sign-in, directory and one request. Switch back to a compatible previous image. Verify health, seeded counts and the saved request again. If incompatible, stop and follow the mentor’s isolated restore drill.

## Scripts to write

1. **JUnit and Mockito** • Name the rule and outcome. Arrange a pending request and limited stock. Assert the conflict and verify no save, stock change or success event on refusal.
2. **Spring integration** • Run with a disposable MySQL schema and real migrations. Assert HTTP status, response code, stored record and event delta. Use independent committed transactions for the concurrent case.
3. **Vitest and Testing Library** • Render with a controlled API response. Interact by label and role. Assert loading, success or error and accessible focus. Avoid implementation details.
4. **Playwright** • Use an isolated account and unique fixture. Navigate, submit, await visible status, refresh and read again. Avoid fixed sleeps. Capture a failure trace without secrets.

On day 9 choose AC05 and AC06 plus an employee case. Add AC07–11 with the request module and AC12–14 with the access exercises. Share coverage of stress cases using mentor-provided harnesses. One automated test per risk may cover several variants. A passing count alone does not show which requirement passed.
