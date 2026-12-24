/** One power failure report. A lower priority number is more urgent. */
public class Fault implements Comparable<Fault> {
    public enum Type {
        HOSPITAL(1), WATER_PUMP(1), SCHOOL(2), BUSINESS(3), HOME(4);
        final int priority;
        Type(int p) { priority = p; }
    }
    public enum Status { PENDING, ASSIGNED, COMPLETED }

    private final int id;
    private final String location;
    private final Type type;
    private final int customers;
    private Status status = Status.PENDING;

    public Fault(int id, String location, Type type, int customers) {
        if (id <= 0) throw new IllegalArgumentException("Fault ID must be positive");
        if (customers <= 0) throw new IllegalArgumentException("Customers must be positive");
        this.id = id; this.location = location; this.type = type; this.customers = customers;
    }
    public int getId() { return id; }
    public String getLocation() { return location; }
    public Status getStatus() { return status; }
    void setStatus(Status s) { status = s; }

    /** Priority first, then arrival order (IDs increase with time). */
    @Override public int compareTo(Fault o) {
        int c = Integer.compare(type.priority, o.type.priority);
        return c != 0 ? c : Integer.compare(id, o.id);
    }
    @Override public String toString() {
        return "F" + id + " | " + location + " | " + type + " (P" + type.priority + ") | "
                + customers + " customers | " + status;
    }
}
