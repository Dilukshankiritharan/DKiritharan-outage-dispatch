/** Task 1.3.1: run this while screen recording. Press Enter for each step. */
public class QueueDemo {
    public static void main(String[] args) {
        java.util.Scanner in = new java.util.Scanner(System.in);
        LinkedQueue<String> q = new LinkedQueue<>();
        for (String r : new String[]{"F1-Home", "F2-School", "F3-Hospital"}) {
            in.nextLine();
            q.enqueue(r);
            System.out.println("ENQUEUE " + r + "  ->  " + q);
        }
        while (!q.isEmpty()) {
            in.nextLine();
            System.out.println("DEQUEUE " + q.dequeue() + "  ->  " + q);
        }
    }
}
