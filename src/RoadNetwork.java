import java.util.*;

/** Weighted undirected graph (adjacency list). Weight = travel minutes. */
public class RoadNetwork {
    private record Edge(String to, int minutes) {}
    public record Route(List<String> path, int minutes) {}
    private final Map<String, List<Edge>> graph = new LinkedHashMap<>();
    private final Set<String> closed = new HashSet<>();

    public void addLocation(String code) { graph.putIfAbsent(code, new ArrayList<>()); }

    public void addRoad(String a, String b, int minutes) {
        require(a); require(b);
        if (minutes <= 0) throw new IllegalArgumentException("Travel time must be positive");
        graph.get(a).add(new Edge(b, minutes));
        graph.get(b).add(new Edge(a, minutes));
    }
    public void closeRoad(String a, String b) { require(a); require(b); closed.add(key(a, b)); }
    private String key(String a, String b) { return a.compareTo(b) < 0 ? a + "-" + b : b + "-" + a; }
    private boolean open(String a, String b) { return !closed.contains(key(a, b)); }

    public void require(String code) {
        if (!graph.containsKey(code)) throw new IllegalArgumentException("Unknown location: " + code);
    }
    public Set<String> locations() { return graph.keySet(); }

    public Route dijkstra(String from, String to) { return dijkstra(from, to, false); }

    public Route dijkstra(String from, String to, boolean trace) {
        require(from); require(to);
        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();
        Set<String> done = new HashSet<>();
        PriorityQueue<Map.Entry<String, Integer>> pq =
                new PriorityQueue<>(Map.Entry.comparingByValue());
        dist.put(from, 0);
        pq.add(Map.entry(from, 0));
        if (trace) header("Settled");
        while (!pq.isEmpty()) {
            String u = pq.poll().getKey();
            if (!done.add(u)) continue;          // skip stale queue entries
            for (Edge e : graph.get(u)) {
                if (!open(u, e.to()) || done.contains(e.to())) continue;
                int alt = dist.get(u) + e.minutes();
                if (alt < dist.getOrDefault(e.to(), Integer.MAX_VALUE)) {
                    dist.put(e.to(), alt);
                    prev.put(e.to(), u);
                    pq.add(Map.entry(e.to(), alt));
                }
            }
            if (trace) row(u, dist);
            if (!trace && u.equals(to)) break;
        }
        return build(from, to, dist, prev);
    }

    public Route bellmanFord(String from, String to, boolean trace) {
        require(from); require(to);
        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();
        dist.put(from, 0);
        if (trace) header("Pass");
        for (int pass = 1; pass < graph.size(); pass++) {
            boolean changed = false;
            for (String u : graph.keySet()) {
                if (!dist.containsKey(u)) continue;
                for (Edge e : graph.get(u)) {
                    if (!open(u, e.to())) continue;
                    int alt = dist.get(u) + e.minutes();
                    if (alt < dist.getOrDefault(e.to(), Integer.MAX_VALUE)) {
                        dist.put(e.to(), alt);
                        prev.put(e.to(), u);
                        changed = true;
                    }
                }
            }
            if (trace) row(String.valueOf(pass), dist);
            if (!changed) break;                 // early exit: nothing improved
        }
        return build(from, to, dist, prev);
    }

    private Route build(String from, String to, Map<String, Integer> dist, Map<String, String> prev) {
        if (!dist.containsKey(to)) throw new IllegalStateException("No open route from " + from + " to " + to);
        LinkedList<String> path = new LinkedList<>();
        for (String at = to; at != null; at = prev.get(at)) path.addFirst(at);
        return new Route(path, dist.get(to));
    }
    private void header(String first) {
        System.out.printf("%-8s", first);
        graph.keySet().forEach(c -> System.out.printf("%5s", c));
        System.out.println();
    }
    private void row(String label, Map<String, Integer> dist) {
        System.out.printf("%-8s", label);
        graph.keySet().forEach(c -> System.out.printf("%5s", dist.containsKey(c) ? dist.get(c) : "INF"));
        System.out.println();
    }

    /** Borella (Colombo 08) network. Times are estimates; check and adjust. */
    public static RoadNetwork borella() {
        RoadNetwork n = new RoadNetwork();
        for (String c : "BOR PUN MAR DEM LRH CSH RAJ COT KAN NAR".split(" ")) n.addLocation(c);
        n.addRoad("BOR", "PUN", 4); n.addRoad("PUN", "MAR", 6); n.addRoad("BOR", "LRH", 3);
        n.addRoad("LRH", "DEM", 7); n.addRoad("MAR", "DEM", 8); n.addRoad("BOR", "DEM", 11);
        n.addRoad("BOR", "CSH", 5); n.addRoad("CSH", "RAJ", 6); n.addRoad("BOR", "COT", 3);
        n.addRoad("COT", "RAJ", 7); n.addRoad("BOR", "KAN", 4); n.addRoad("KAN", "NAR", 6);
        n.addRoad("COT", "NAR", 11);
        n.closeRoad("BOR", "CSH");   // one flooded road: student ID ends in 4
        return n;
    }
}
