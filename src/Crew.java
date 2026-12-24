/** A repair crew and the location where it currently is. */
public class Crew {
    private final String id;
    private final String base;
    private boolean available = true;

    public Crew(String id, String base) { this.id = id; this.base = base; }
    public String getId() { return id; }
    public String getBase() { return base; }
    public boolean isAvailable() { return available; }
    void setAvailable(boolean a) { available = a; }

    @Override public String toString() {
        return id + " | base " + base + " | " + (available ? "AVAILABLE" : "BUSY");
    }
}
