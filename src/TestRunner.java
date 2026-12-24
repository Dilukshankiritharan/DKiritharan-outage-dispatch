/** Task 3.1 test report. Prints one row per test case. */
public class TestRunner {
    private static int passed, total;

    private interface Action { String run() throws Exception; }

    private static void test(String desc, String input, String expected, Action a) {
        String actual;
        try { actual = a.run(); }
        catch (Exception e) { actual = e.getMessage(); }
        boolean ok = actual.contains(expected);
        total++; if (ok) passed++;
        System.out.printf("TC%02d | %s | input: %s | expected: %s | actual: %s | %s%n",
                total, desc, input, expected, actual, ok ? "PASS" : "FAIL");
    }

    public static void main(String[] args) {
        RoadNetwork net = RoadNetwork.borella();
        DispatchSystem s = new DispatchSystem(net);
        test("Empty queue", "dispatch", "queue is empty", s::dispatchNext);
        test("Unknown location", "XYZ", "Unknown location",
                () -> s.register("XYZ", Fault.Type.HOME, 1).toString());
        test("Invalid customers", "-5", "must be positive",
                () -> s.register("COT", Fault.Type.HOME, -5).toString());
        s.register("COT", Fault.Type.HOME, 20);
        s.register("CSH", Fault.Type.HOSPITAL, 300);
        test("No crew", "dispatch with no crews", "No available crew", s::dispatchNext);
        s.addCrew("C1", "BOR");
        s.addCrew("C2", "NAR");
        test("Priority and nearest crew", "home then hospital", "C1 -> F2", s::dispatchNext);
        test("Undo", "undo", "released from F2", s::undo);
        test("Re-dispatch after undo", "dispatch", "C1 -> F2", s::dispatchNext);
        test("Flooded road avoided", "BOR to CSH", "[BOR, COT, RAJ, CSH], minutes=16",
                () -> net.dijkstra("BOR", "CSH").toString());
        test("Algorithms agree", "BOR to CSH", "true", () -> String.valueOf(
                net.dijkstra("BOR", "CSH").minutes() == net.bellmanFord("BOR", "CSH", false).minutes()));
        test("Search missing fault", "99", "No fault with ID", () -> s.find(99).toString());
        test("Wrong crew completes", "F2, C2", "not assigned",
                () -> { s.complete(2, "C2"); return "completed"; });
        test("Complete repair", "F2, C1", "completed",
                () -> { s.complete(2, "C1"); return "completed"; });
        System.out.println(passed + "/" + total + " tests passed");
    }
}
