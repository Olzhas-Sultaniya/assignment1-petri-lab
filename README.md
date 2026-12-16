# Petri Lab: Grow Your First Colony

## 1. Overview

Petri Lab is a Java console simulation of a microbial colony growing inside a Petri dish. The `Microbe` class models an individual organism with validated attributes, feeding, size-based metabolism, binary division, and starvation death. The `PetriDish` class stores microbes in a fixed-size array and advances the simulation one tick at a time, updating living cells, placing daughters into free slots, and compacting out dead microbes. Every constructor and setter enforces invariant checks so invalid input never corrupts an object's state.

## 2. How to Compile and Run

Requires **Java 17** or newer. Run the following commands from the repository root:

```bash
javac -d out src/*.java
java -cp out Main
java -cp out PetriTests
```

## 3. Class Diagram and Screenshots

### UML Class Diagram

![Class Diagram](docs/classes.png)

### Main Simulation Output

![Main Output](docs/screenshots/main-output.png)

### Test Suite Output

![PetriTests Output](docs/screenshots/tests-output.png)

## 4. Reflection Questions

- **Why is there no setter for `species`, `energy`, and `generation`?**
  A microbe's `species` is its biological identity and cannot mutate during its lifetime (`final`), so changing it externally would break domain rules. `energy` and `generation` represent internal lifecycle state that must only change through controlled simulation actions (`eat()`, `live()`, and `divide()`), ensuring energy stays within `0–100`, dead microbes cannot gain energy, and generation only increments on division.

- **Why does `tick()` save `before`, even though a daughter (`energy <= 50`) could not divide in its first tick anyway?**
  `PetriDish.tick()` should not depend on `Microbe`'s internal constants (max energy `100` and division threshold `80`). If those rules ever change—for example, if the division threshold is lowered—iterating up to a growing `count` would let newborn daughters divide immediately in the same tick and potentially trigger a chain reaction. Saving `int before = count;` before the loops also avoids mutating the loop bound while iterating and skips unnecessary `divide()` calls on newborns, keeping the rule explicit that daughters only participate starting from the next tick (while running `live()` before `divide()` ensures they do not call `live()` in their birth tick).

- **One bug encountered and how it was fixed:**
  In `eat(int food)`, adding `energy + food` directly can overflow `int` when `food` is very large (for example `Integer.MAX_VALUE`), wrapping around to a negative value instead of capping at `100`. I fixed this by computing `int room = 100 - energy;` and comparing `food >= room` before adding, so energy safely caps at `100` without overflow.

## 5. AI Use

None.
