# Campus Logistics and Emergency Dispatch Engine

CSCI 2304 Java console project for campus delivery and emergency requests.

## Team and proposed responsibilities

| Member | ID | Responsibility allocation | Weight |
|---|---|---|---:|
| Murad Musali | 23344 | Dispatcher (20), graph/Dijkstra (17), testing share (3) | 40 |
| Jeyhun Naghiyev | 21070 | FIFO queue (8), emergency heap (12), AVL bonus (10), service-window bonus (10) | 40 |
| Nazim Aliyev | 19937 | Interface/state model (10), base BST (10), vehicle list (8), audit log (5), testing share (7) | 40 |

This is the proposed workload split; confirm actual contributions before submission.
Weights balance responsibilities, not individual awarded marks. BST and AVL work
share `Models/BinarySearchTree.java`.

## Build and run

Requires a JDK (verified with **JDK 25.0.2**). No external libraries or JUnit required.
With `java` and `javac` on PATH, open a terminal in the project root.

Compile:

```text
javac -encoding UTF-8 -sourcepath . -d build Main.java Scenarios.java Models/*.java Dispatcher/*.java View/*.java
```

Run the application:

```text
java -cp build Main
```

Run the executable tests:

```text
java -cp build Scenarios
```

Recompile after changing Java files. You can also use VS Code's **Run** button
above `main()` when its Java extension has loaded the project.

## Menu commands

Enter a menu number, then each requested value on a separate line. Press Enter
at the continuation prompt.

| Command | Action | Input |
|---|---|---|
| 0 | Exit | None |
| 1 | Show campus map | None |
| 2 | Show vehicles | None |
| 3 | Show package tree | None |
| 4 | Add routine request | Request ID, package ID |
| 5 | Add emergency request | Request ID, package ID, urgency 1-5 |
| 6 | Show routine requests | None |
| 7 | Show emergency requests | None |
| 8 | Process next request | None |
| 9 | Show audit log | None |
| 10 | Plan service windows | Vehicle ID, window count, then ID/start/end for each window |

Request IDs are case-sensitive and truncated to six characters. Duplicate request
IDs are checked within each current queue. Package input is converted to uppercase.
Both request types reference a package and use its destination.

## Structures and behavior

- Custom AVL-balanced package BST, singly linked vehicle roster, linked routine
  FIFO queue, and array-backed emergency binary heap.
- Emergency priority: urgency descending, then arrival sequence ascending.
- Submission assigns the first available vehicle when possible. Command 8
  processes an emergency before a routine request, calculates its route, moves
  and frees its assigned vehicle, then may assign a pending routine request.
- Custom adjacency matrix and Dijkstra routing return path and cost. Invalid
  vertices/sizes and negative/null weights are rejected; zero-cost roads work.
  Absent roads use `null`; repeated road insertion replaces its weight.
  Unreachable routes return cost `-1` and an empty path. Matrix inspection returns
  a copy; costs exceeding the Integer range are rejected by the cost method.
- Append-only custom doubly linked audit list stores message, success status and
  increasing event number. Entries are displayed chronologically without clock timestamps.

## Initial sample

`Main.java` initializes the data; vertices 0-5 represent A-F.

- Roads: A-C:4, A-D:10, A-F:1, B-C:1, C-D:8, C-F:2, D-E:2.
- Available vehicles: V1:A, V2:D, V3:F, V4:C.
- Package destinations: P01:E, P02:C, P03:D, P04:F, P05:B, P06:C, P07:A.
- Example: command `4`, request `R1`, package `P01`.

## Bonuses

- **B-1: AVL package index.** Insert/delete balancing is in `BinarySearchTree.java`.
  Test 06 demonstrates LL, RR, LR and RL insertion rotations.
- **B-4: Greedy service windows.** Command 10 selects compatible fixed intervals
  using earliest finish time. Equal finish times keep input order; touching
  endpoints are allowed (`start >= previous finish`). Require `0 <= start < end`.
  This proposes a schedule without changing request or vehicle states.

B-4 example: enter `10`, `V1`, `4`, then A/0/6, B/1/3, C/3/5, D/5/7,
with each value on a separate line. Expected: **B 1-3, C 3-5, D 5-7; 3 of 4**.

## Executable tests

After compiling as shown above, run:

```text
java -cp build Scenarios
```

Alternatively, run `Scenarios.main()` in your IDE with the application classes
included. The Java driver checks expected results, prints PASS/FAIL and a total,
and exits with code 1 if any scenario fails. Last verified: **10/10 passed**.

| Test | Coverage and expected result |
|---|---|
| 01 | Package lookup, duplicate rejection, empty/leaf/one-child/two-child deletion; surviving records preserved |
| 02 | Vehicle duplicates, lookup, status and end-node deletion; appending still works |
| 03 | Routine FIFO/cancellation: R1 then R3; duplicate rejected; empty operations return null |
| 04 | Heap urgency/ties: EARLY, LATE, LOW; cancellation and resizing preserve priority |
| 05 | Reference A-B-C-D route costs 7; unreachable cost -1/empty path; zero-cost roads and validation work |
| 06 | Four AVL insertion rotation cases produce root P2 with children P1/P3 |
| 07 | Current dispatcher flow: assigns on submission, processes emergency first, moves/frees vehicles, handles empty dispatch |
| 08 | Invalid/duplicate requests rejected; success/error audit messages present; repeated log display identical |
| 09 | Pending completion and assigned cancellation rejected; assigned completion succeeds; backward state transition rejected |
| 10 | B-4 selects B/C/D; stable ties, touching endpoints, empty input and validation checked |
