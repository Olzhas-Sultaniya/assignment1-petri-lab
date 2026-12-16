public class Microbe {
    private String name;
    private final String species;
    private int energy;
    private double size;
    private int generation;
    private boolean alive;

    public Microbe(String name, String species, int energy, double size) {
        this.name = (name == null || name.isBlank()) ? "microbe" : name;
        this.species = (species == null || species.isBlank()) ? "unknown" : species;
        this.energy = (energy >= 0 && energy <= 100) ? energy : 50;
        this.size = (size >= 0.5 && size <= 10.0) ? size : 1.0;
        this.generation = 1;
        this.alive = true;
    }

    public Microbe(String name, String species) {
        this(name, species, 50, 1.0);
    }

    public String getName() {
        return name;
    }

    public String getSpecies() {
        return species;
    }

    public int getEnergy() {
        return energy;
    }

    public double getSize() {
        return size;
    }

    public int getGeneration() {
        return generation;
    }

    public boolean isAlive() {
        return alive;
    }

    public boolean setName(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }
        this.name = name;
        return true;
    }

    public boolean setSize(double size) {
        if (size >= 0.5 && size <= 10.0) {
            this.size = size;
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return String.format("%-14s %-10s gen %d | energy %3d | size %.1f | %s",
                name, species, generation, energy, size, alive ? "alive" : "dead");
    }
}
