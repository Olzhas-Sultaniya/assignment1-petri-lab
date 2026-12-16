public class Main {
    public static void main(String[] args) {
        Microbe invalid = new Microbe("", "E.coli", 500, -3);
        System.out.println("Invalid input -> " + invalid);
        System.out.println();

        PetriDish dish = new PetriDish("Dish A", 12);
        dish.add(new Microbe("Olzhas", "E.coli", 70, 1.0));
        dish.add(new Microbe("Tiny", "E.coli", 65, 0.5));
        dish.add(new Microbe("Alpha", "Bacillus"));
        dish.add(new Microbe("Goliath", "Bacillus", 45, 5.5));
        dish.add(new Microbe("Nova", "Lacto", 60, 2.0));
        dish.add(invalid);

        dish.printReport();

        for (int t = 1; t <= 9; t++) {
            System.out.println();
            if (t <= 3) {
                dish.feedAll(15);
            }
            int born = dish.tick();
            dish.printReport();
            if (born > 0) {
                System.out.println("Daughters added: " + born);
            }
            int removed = dish.removeDead();
            if (removed > 0) {
                System.out.println("Removed dead microbes: " + removed);
            }
        }

        System.out.println();
        System.out.println(dish);
        System.out.println("Strongest: " + dish.strongest());
        System.out.printf("Average energy: %.1f%n", dish.averageEnergy());
    }
}
