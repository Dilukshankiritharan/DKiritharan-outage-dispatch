import java.util.*;

public class Main {
    private static final Scanner in = new Scanner(System.in);

    private static String ask(String prompt) {
        System.out.print(prompt + ": ");
        return in.nextLine().trim();
    }

    public static void main(String[] args) {
        RoadNetwork net = RoadNetwork.borella();
        DispatchSystem sys = new DispatchSystem(net);
        sys.addCrew("C1", "BOR");
        sys.addCrew("C2", "MAR");
        sys.addCrew("C3", "NAR");
        while (true) {
            System.out.println("""

                    === GridCare Dispatch: Borella ===
                    1 Register fault    2 Dispatch next    3 Undo dispatch
                    4 Complete repair   5 Search fault     6 List by priority
                    7 List crews        8 Compare routes   0 Exit""");
            if (!in.hasNextLine()) return;
            try {
                switch (in.nextLine().trim()) {
                    case "1" -> {
                        System.out.println("Locations: " + net.locations());
                        String loc = ask("Location").toUpperCase();
                        Fault.Type type = Fault.Type.valueOf(
                                ask("Type " + Arrays.toString(Fault.Type.values())).toUpperCase());
                        System.out.println("Registered " + sys.register(loc, type, Integer.parseInt(ask("Customers"))));
                    }
                    case "2" -> System.out.println(sys.dispatchNext());
                    case "3" -> System.out.println(sys.undo());
                    case "4" -> {
                        sys.complete(Integer.parseInt(ask("Fault number")), ask("Crew ID").toUpperCase());
                        System.out.println("Repair completed");
                    }
                    case "5" -> System.out.println(sys.find(Integer.parseInt(ask("Fault number"))));
                    case "6" -> sys.byPriority().forEach(System.out::println);
                    case "7" -> sys.crews().forEach(System.out::println);
                    case "8" -> {
                        String a = ask("From").toUpperCase(), b = ask("To").toUpperCase();
                        System.out.println("\nDIJKSTRA trace");
                        System.out.println(net.dijkstra(a, b, true));
                        System.out.println("\nBELLMAN-FORD trace");
                        System.out.println(net.bellmanFord(a, b, true));
                    }
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: please enter a whole number");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
