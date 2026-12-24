import java.util.*;

/** Coordinates fault intake, priority dispatch, crews and undo. */
public class DispatchSystem {
    private record Dispatch(Fault fault, Crew crew) {}
    private final RoadNetwork network;
    private final LinkedQueue<Fault> intake = new LinkedQueue<>();      // arrival order
    private final PriorityQueue<Fault> pending = new PriorityQueue<>(); // urgency order
    private final Map<Integer, Fault> faults = new HashMap<>();         // fast search
    private final Map<String, Crew> crews = new LinkedHashMap<>();
    private final LinkedStack<Dispatch> history = new LinkedStack<>();  // undo
    private int nextId = 1;

    public DispatchSystem(RoadNetwork network) { this.network = network; }

    public void addCrew(String id, String base) {
        network.require(base);
        if (id.isBlank() || crews.containsKey(id))
            throw new IllegalArgumentException("Crew ID is blank or already used");
        crews.put(id, new Crew(id, base));
    }
    public Fault register(String location, Fault.Type type, int customers) {
        network.require(location);
        Fault f = new Fault(nextId, location, type, customers);
        nextId++;
        faults.put(f.getId(), f);
        intake.enqueue(f);
        return f;
    }
    /** Moves reports from the arrival queue into the priority queue, FIFO. */
    private void triage() {
        while (!intake.isEmpty()) pending.add(intake.dequeue());
    }
    public String dispatchNext() {
        triage();
        if (pending.isEmpty()) throw new IllegalStateException("The fault queue is empty");
        Fault f = pending.peek();
        Crew best = null;
        RoadNetwork.Route bestRoute = null;
        for (Crew c : crews.values()) {
            if (!c.isAvailable()) continue;
            try {
                RoadNetwork.Route r = network.dijkstra(c.getBase(), f.getLocation());
                if (bestRoute == null || r.minutes() < bestRoute.minutes()) { best = c; bestRoute = r; }
            } catch (IllegalStateException unreachable) { /* try the next crew */ }
        }
        if (best == null) throw new IllegalStateException("No available crew can reach F" + f.getId());
        pending.poll();
        f.setStatus(Fault.Status.ASSIGNED);
        best.setAvailable(false);
        history.push(new Dispatch(f, best));
        return best.getId() + " -> F" + f.getId() + " via " + String.join(" > ", bestRoute.path())
                + " (" + bestRoute.minutes() + " min)";
    }
    public String undo() {
        while (!history.isEmpty()) {
            Dispatch d = history.pop();
            if (d.fault().getStatus() != Fault.Status.ASSIGNED) continue; // already repaired
            d.fault().setStatus(Fault.Status.PENDING);
            d.crew().setAvailable(true);
            pending.add(d.fault());
            return "Undone: " + d.crew().getId() + " released from F" + d.fault().getId();
        }
        throw new IllegalStateException("Nothing to undo");
    }
    public void complete(int faultId, String crewId) {
        Fault f = find(faultId);
        Crew c = crews.get(crewId);
        if (c == null) throw new IllegalArgumentException("Unknown crew: " + crewId);
        if (f.getStatus() != Fault.Status.ASSIGNED || c.isAvailable() || !assigned(f, c))
            throw new IllegalStateException("That crew is not assigned to that fault");
        f.setStatus(Fault.Status.COMPLETED);
        c.setAvailable(true);
    }
    private boolean assigned(Fault f, Crew c) {
        LinkedStack<Dispatch> temp = new LinkedStack<>();
        boolean found = false;
        while (!history.isEmpty() && !found) {
            Dispatch d = history.pop();
            temp.push(d);
            found = d.fault() == f && d.crew() == c;
        }
        while (!temp.isEmpty()) history.push(temp.pop());
        return found;
    }
    public Fault find(int id) {
        Fault f = faults.get(id);
        if (f == null) throw new IllegalArgumentException("No fault with ID " + id);
        return f;
    }
    public List<Fault> byPriority() {
        List<Fault> list = new ArrayList<>(faults.values());
        Collections.sort(list);
        return list;
    }
    public Collection<Crew> crews() { return crews.values(); }
}
