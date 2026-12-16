public class PetriTests {
    private static int passed = 0, failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) { passed++; System.out.println("PASS " + name); }
        else           { failed++; System.out.println("FAIL " + name); }
    }

    public static void main(String[] args) {
        // Normal cases (6)
        Microbe m1 = new Microbe("Olzhas", "E.coli");
        check("two-arg constructor sets defaults",
                m1.getName().equals("Olzhas")
                        && m1.getSpecies().equals("E.coli")
                        && m1.getEnergy() == 50
                        && m1.getSize() == 1.0
                        && m1.getGeneration() == 1
                        && m1.isAlive());

        boolean ate = m1.eat(20);
        check("eat increases energy normally", ate && m1.getEnergy() == 70);

        Microbe mSize1 = new Microbe("S1", "Bacillus", 50, 1.0);
        Microbe mSize15 = new Microbe("S15", "Bacillus", 50, 1.5);
        Microbe mSize2 = new Microbe("S2", "Bacillus", 50, 2.0);
        check("metabolism rounds up size * 3",
                mSize1.metabolism() == 3
                        && mSize15.metabolism() == 5
                        && mSize2.metabolism() == 6);

        Microbe bob = new Microbe("Bob", "E.coli", 90, 1.5);
        Microbe daughter = bob.divide();
        check("divide halves energy and creates daughter",
                daughter != null
                        && bob.getEnergy() == 45
                        && daughter.getName().equals("Bob-g2")
                        && daughter.getSpecies().equals("E.coli")
                        && daughter.getEnergy() == 45
                        && daughter.getSize() == 1.5
                        && daughter.getGeneration() == 2);

        PetriDish dish = new PetriDish("Lab", 5);
        Microbe ready = new Microbe("Ready", "Lacto", 85, 1.0);
        dish.add(ready);
        int born = dish.tick();
        check("tick runs live before divide and adds daughter",
                dish.getTickNumber() == 1
                        && born == 1
                        && dish.getCount() == 2
                        && ready.getEnergy() == 41
                        && dish.get(1).getName().equals("Ready-g2"));

        PetriDish cleanupDish = new PetriDish("Cleanup", 5);
        Microbe a = new Microbe("A", "E.coli", 1, 1.0);
        Microbe b = new Microbe("B", "E.coli", 50, 1.0);
        Microbe c = new Microbe("C", "E.coli", 2, 1.0);
        Microbe d = new Microbe("D", "E.coli", 60, 1.0);
        cleanupDish.add(a);
        cleanupDish.add(b);
        cleanupDish.add(c);
        cleanupDish.add(d);
        cleanupDish.tick();
        int removed = cleanupDish.removeDead();
        check("removeDead compacts living microbes in order",
                removed == 2
                        && cleanupDish.getCount() == 2
                        && cleanupDish.get(0) == b
                        && cleanupDish.get(1) == d
                        && cleanupDish.get(2) == null);

        // Boundary cases (7)
        Microbe zeroEnergy = new Microbe("Zero", "E.coli", 0, 1.0);
        boolean aliveBefore = zeroEnergy.isAlive();
        zeroEnergy.live();
        check("energy 0 stays alive until first live",
                aliveBefore && !zeroEnergy.isAlive() && zeroEnergy.getEnergy() == 0);

        Microbe capped = new Microbe("Cap", "E.coli", 90, 1.0);
        capped.eat(Integer.MAX_VALUE);
        check("energy is capped at 100 without overflow", capped.getEnergy() == 100);

        Microbe border79 = new Microbe("B79", "E.coli", 79, 1.0);
        Microbe border80 = new Microbe("B80", "E.coli", 80, 1.0);
        Microbe odd81 = new Microbe("Odd", "E.coli", 81, 1.0);
        Microbe oddDaughter = odd81.divide();
        check("canDivide threshold 79/80 and odd division 81 -> 40",
                !border79.canDivide()
                        && border80.canDivide()
                        && oddDaughter != null
                        && odd81.getEnergy() == 40
                        && oddDaughter.getEnergy() == 40);

        Microbe bounds = new Microbe("Bounds", "E.coli", 50, 1.0);
        boolean minOk = bounds.setSize(0.5);
        boolean maxOk = bounds.setSize(10.0);
        check("setSize accepts exact boundaries 0.5 and 10.0",
                minOk && maxOk && bounds.getSize() == 10.0);

        PetriDish fullDish = new PetriDish("Full", 1);
        Microbe parentFull = new Microbe("Parent", "E.coli", 90, 1.0);
        fullDish.add(parentFull);
        boolean addedExtra = fullDish.add(new Microbe("Extra", "E.coli"));
        int addedInFull = fullDish.tick();
        check("full dish rejects add and drops daughter while parent halves energy",
                !addedExtra && addedInFull == 0 && parentFull.getEnergy() == 43);

        PetriDish statsDish = new PetriDish("Stats", 4);
        Microbe tie1 = new Microbe("First", "E.coli", 60, 1.0);
        Microbe tie2 = new Microbe("Second", "E.coli", 60, 1.0);
        statsDish.add(tie1);
        statsDish.add(tie2);
        boolean firstTieWins = statsDish.strongest() == tie1;
        PetriDish deadDish = new PetriDish("DeadOnly", 2);
        Microbe dying = new Microbe("Dying", "E.coli", 1, 1.0);
        deadDish.add(dying);
        deadDish.tick();
        check("strongest picks first on tie and empty stats return null/0.0",
                firstTieWins
                        && deadDish.strongest() == null
                        && deadDish.averageEnergy() == 0.0);

        PetriDish tickOrderDish = new PetriDish("Order", 4);
        Microbe mom = new Microbe("Mom", "E.coli", 90, 1.0);
        tickOrderDish.add(mom);
        tickOrderDish.tick();
        Microbe newborn = tickOrderDish.get(1);
        check("daughter does not run live in its birth tick",
                newborn != null && mom.getEnergy() == 43 && newborn.getEnergy() == 43);

        // Invalid cases (7)
        Microbe bad = new Microbe("   ", null, -1, 0.4);
        Microbe badHigh = new Microbe(null, "", 101, Double.NaN);
        check("constructor replaces invalid fields with defaults",
                bad.getName().equals("microbe")
                        && bad.getSpecies().equals("unknown")
                        && bad.getEnergy() == 50
                        && bad.getSize() == 1.0
                        && badHigh.getName().equals("microbe")
                        && badHigh.getSpecies().equals("unknown")
                        && badHigh.getEnergy() == 50
                        && badHigh.getSize() == 1.0);

        Microbe nameGuard = new Microbe("ValidName", "E.coli");
        check("setName rejects null and blank without changing name",
                !nameGuard.setName(null)
                        && !nameGuard.setName("   ")
                        && nameGuard.getName().equals("ValidName"));

        Microbe sizeGuard = new Microbe("SizeGuard", "E.coli", 50, 2.5);
        check("setSize rejects out-of-range and NaN without changing size",
                !sizeGuard.setSize(0.49)
                        && !sizeGuard.setSize(10.01)
                        && !sizeGuard.setSize(Double.NaN)
                        && sizeGuard.getSize() == 2.5);

        Microbe dead = new Microbe("Dead", "E.coli", 1, 1.0);
        dead.live();
        Microbe aliveFood = new Microbe("FoodCheck", "E.coli", 40, 1.0);
        check("eat rejects zero, negative, and dead microbe",
                !aliveFood.eat(0)
                        && !aliveFood.eat(-10)
                        && aliveFood.getEnergy() == 40
                        && !dead.eat(20)
                        && dead.getEnergy() == 0);

        PetriDish badDishLow = new PetriDish(null, 0);
        PetriDish badDishHigh = new PetriDish("   ", 101);
        check("PetriDish constructor replaces blank label and bad capacity",
                badDishLow.getLabel().equals("dish")
                        && badDishLow.getCapacity() == 10
                        && badDishHigh.getLabel().equals("dish")
                        && badDishHigh.getCapacity() == 10);

        PetriDish nullAddDish = new PetriDish("NullAdd", 3);
        check("add(null) returns false without changing count",
                !nullAddDish.add(null) && nullAddDish.getCount() == 0);

        PetriDish boundsDish = new PetriDish("Bounds", 3);
        boundsDish.add(new Microbe("One", "E.coli"));
        check("get rejects out-of-bounds indices with null",
                boundsDish.get(-1) == null && boundsDish.get(1) == null);

        System.out.println("Passed: " + passed + ", Failed: " + failed);
    }
}
