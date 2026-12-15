# Day 33: Topological Sort Task Scheduler

A menu-driven program that orders tasks so every task runs only after the
tasks it depends on — for example, `build` before `test`, and `test` before
`deploy`. It uses **Kahn's algorithm** (topological sort on a directed graph)
and reports a clear error when the dependencies contain a cycle, because then
no valid order exists.

## How it works

- Each dependency `A -> B` means "A must run before B". Tasks and their
  dependents are stored in a `HashMap` adjacency list.
- Every task tracks its **indegree**: how many prerequisites it still has.
- Kahn's algorithm repeatedly picks a task with indegree 0 (nothing left to
  wait for), adds it to the schedule, and reduces the indegree of everything
  that depends on it. A `Queue` holds the tasks that are ready to run.
- If some tasks never reach indegree 0, they are stuck in (or behind) a
  cycle, and the program names them instead of printing a wrong order.
- Alphabetical tie-breaking keeps the schedule deterministic, duplicate
  tasks/dependencies and self-dependencies are rejected politely.

## Concepts used

- Topological sort (Kahn's algorithm)
- Directed graph adjacency list with `HashMap` and `ArrayList`
- Indegree counting and `Queue` (`ArrayDeque`)
- Cycle detection
- `Map.merge` for counter updates
- Switch expressions and `Scanner` input validation

## How to run

```bash
javac TopologicalSortScheduler.java
java TopologicalSortScheduler
```

## Sample run

```text
=== Topological Sort Task Scheduler ===

1. Add a task
2. Add a dependency (A must run before B)
3. Show schedule
4. Show all tasks
5. Exit
Choose an option: 2
Must run first: build
Runs after it: test
Dependency added: build -> test

1. Add a task
2. Add a dependency (A must run before B)
3. Show schedule
4. Show all tasks
5. Exit
Choose an option: 2
Must run first: test
Runs after it: deploy
Dependency added: test -> deploy

1. Add a task
2. Add a dependency (A must run before B)
3. Show schedule
4. Show all tasks
5. Exit
Choose an option: 2
Must run first: build
Runs after it: lint
Dependency added: build -> lint

1. Add a task
2. Add a dependency (A must run before B)
3. Show schedule
4. Show all tasks
5. Exit
Choose an option: 2
Must run first: lint
Runs after it: deploy
Dependency added: lint -> deploy

1. Add a task
2. Add a dependency (A must run before B)
3. Show schedule
4. Show all tasks
5. Exit
Choose an option: 3
Schedule (run in this order):
1. build
2. lint
3. test
4. deploy

1. Add a task
2. Add a dependency (A must run before B)
3. Show schedule
4. Show all tasks
5. Exit
Choose an option: 5
Goodbye!
```

If dependencies form a cycle (for example `a -> b` and `b -> a`), option 3
prints `No valid schedule: dependencies contain a cycle.` along with the
stuck tasks.
