# Lab 3: The Deadlock Escape

Full assignment: `Lab_03_The_Deadlock_Escape.md`.

## Run
```bash
javac DeadlockEscape.java && java DeadlockEscape
```
First run it AS SHIPPED (naive blocking locks) and let it hang for at
least 10s - capture a `jstack <pid>` thread dump as
`deadlock_evidence.txt`. Then complete the TODOs (`tryLock` with
timeout + randomized backoff) in `Philosopher.run()`. Success Token:
`FIVE-PHILOSOPHERS-FED`.

## Submit
1. `Lab3_Theory.pdf` (or `.md`)
2. `DeadlockEscape.java` (your fixed version)
3. `deadlock_evidence.txt` (thread dump from the broken version)
4. The Success Token from the fixed program
