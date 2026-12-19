# Submission

**Name:**
**College:**
**Email:**

## 1. Status

**Works:** every `MinStack` method, every endpoint in the contract, and the full UI: push with validation, pop with the popped value, clear, size, minimum, top marker, and loading, success, error and offline feedback.

**Test results**

| Check | Result |
|---|---|
| `./make.sh test` (backend) | 61 tests pass: the 4 provided, unmodified, and 57 added |
| `npm test` in `ui/` (input validation, Node's built-in runner) | 3 pass |
| `npm run build` in `ui/` | succeeds |
| App started with `./make.sh`, UI driven in headless Chrome by a script | 14 scenarios pass |

The Chrome scenarios covered Enter to push, both ends of the 64-bit range, bad input, rapid clicks, a slow push, another client emptying the stack, a push whose reply is lost, the API being unreachable, and a 360 px wide screen. The script was a one-off check and is not in the project.

**Limitations**

- The stack lives in memory, so restarting the API empties it. The README does not ask for persistence.
- Push, pop and clear return the whole stack, as the contract requires, so response size grows with the stack even though the stack operations are O(1).
- Changes made by another client appear after the next operation or when the window regains focus, not live.
- If a push reaches the server but its reply is lost, the UI shows an error and reloads the real stack. The user must look at the stack before pushing again.
- `npm audit` reports 2 advisories in the starter's development tools. I left them because the fix needs a breaking Vite upgrade.

**With more time:** component tests committed to the project, live updates between clients, and list virtualisation for very large stacks.

## 2. Problems found in the starter code

| # | What was wrong | How it was found | How it was fixed |
|---|----------------|------------------|------------------|
| 1 | `%dev.quarkus.http.port=8090` put the API on 8090 in dev mode, but the README and Vite's proxy use 8080, so the UI could not reach it. | Reading the config, then running the starter: nothing answered on 8080. | Removed the override. |
| 2 | `PushRequest.value` was an `int`: too small for 64-bit values, and not a string. | Reading the code against the contract. | Push parses and validates a JSON string into a `long`. |
| 3 | `StackState` returned values as JSON numbers, which JavaScript rounds beyond 2^53. | Reading the code against the contract. | Values are returned as strings. |
| 4 | `GlobalExceptionMapper` turned everything into a 500, including unknown paths, wrong methods and malformed JSON. | Reading the code, then running the starter: all three returned 500. | Contract errors map to 400 and 409, other client errors keep their own status, and only real faults are 500. |
| 5 | `api.js` sent `Number(input)`, which loses precision and sends a number. | Reading the code. | The text is sent unchanged, as a string. |
| 6 | `api.js` assumed every reply is JSON. With the API down, Vite's proxy sends an empty 500, which would surface as a JSON parsing error. | Running the starter with the API unreachable. | Reported as "Could not reach the server". |
| 7 | The UI drew the bottom first and put the TOP label on index 0, which is the bottom. | Reading the code: the API sends items bottom first. | The list is reversed and the last item is marked as the top. |
| 8 | In `make.sh`, `kill 0` in the cleanup trap signals the script itself, so cleanup re-entered itself. One Ctrl+C printed "Stopping..." 2,740 times. | Interrupting the starter and reading its log. | The traps are removed at the start of cleanup. It now prints once and leaves no processes behind. |

## 3. Design decisions

**Minimum in O(1).** A second array holds, at each position, the smallest value from the bottom up to there. The current minimum is its last used entry, and popping reveals the previous one. This costs 8 extra bytes per value. Storing only new minimums would save memory but needs careful handling of duplicates.

**Growth.** The arrays start at 16 and double when full, so push is amortised O(1). Both new arrays are allocated before either is swapped in, so a failed allocation leaves the stack intact. Pop never shrinks the arrays, because the rules allow only push to be amortised. Clear replaces them, which releases the memory. The practical limit is Java's maximum array length, about 2.1 billion values.

**Concurrency.** One resource instance owns the stack, and every endpoint holds a single lock while it changes the stack and takes its snapshot. Locking each `MinStack` method separately would not be enough: another request could slip in between the pop and the snapshot, and the reply would describe someone else's change. To check that the concurrency test detects this, it was run against a copy with the locks removed, and it failed.

**Validation.** The server parses with `Long.parseLong`, then requires `Long.toString(parsed)` to equal the input. The comparison rejects `+5`, `007`, `-0` and non-ASCII digits, which `parseLong` accepts. Push reads the raw body instead of letting Quarkus bind it, because binding turns the number `42` into `"42"`, and because a missing body with a non-JSON content type would be a 415 instead of the 400 in the contract. The trade-off is that push does not check the `Content-Type` header.

**UI in step with the server.** The UI never guesses a result: it shows only states returned by the server. One operation runs at a time, guarded by a ref because two clicks can arrive before React re-renders. After any failure the UI reads the real state back. If that also fails, it greys the stack out, says it may be out of date and offers Retry. A background refresh is ignored if an operation started after it.

**UI validation.** It uses `BigInt`, so range checks are exact. Spaces around the number are trimmed as a convenience for pasted values; the API itself rejects them.

**Other errors.** The contract defines no code for 404 or 405, so those use `REQUEST_FAILED` in the same JSON shape.

**Dependencies.** None were added.

### 4. AI Usage

**Tool:** Claude Code (Claude Opus 5.5), used alongside direct interaction with the project files.

**Where it helped:** AI assistance was used to understand the starter project, clarify requirements, discuss implementation approaches, resolve technical doubts, review code, debug errors, and improve test coverage. It also assisted in analysing the issues identified in Section 2, validating implementation decisions, and preparing the documentation.

**Issues identified and how they were resolved:**

- **Push errors:** The initial implementation did not consistently return the expected JSON error responses for invalid request bodies. Contract tests revealed five failing cases involving array, numeric, and missing request bodies. The request parsing and validation logic was subsequently revised.

- **Contradictory UI messages:** The initial UI sometimes displayed success messages alongside validation errors or duplicate messages when the API was unavailable. Screenshot reviews and manual verification helped identify and resolve these issues.

- **Test command compatibility:** The initial `npm test` command used `node --test src/`, which failed under Node.js 22. After reproducing the issue, the command was corrected to `node --test`.

AI-generated suggestions and changes were reviewed, tested, and refined. Actual test results, application behaviour, and screenshots were used to verify the final implementation.