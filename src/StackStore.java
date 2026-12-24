/** Task 4.2: store and retrieve fault IDs using a stack. */
public class StackStore {
    public static void main(String[] args) {
        final int n = 100_000;
        Runtime rt = Runtime.getRuntime();
        System.gc();
        long before = rt.totalMemory() - rt.freeMemory();
        LinkedStack<Integer> store = new LinkedStack<>();
        long t0 = System.nanoTime();
        for (int i = 0; i < n; i++) store.push(i);
        long t1 = System.nanoTime();
        System.gc();
        long used = rt.totalMemory() - rt.freeMemory() - before;
        long found = 0;
        long t2 = System.nanoTime();
        for (int q = 0; q < 1000; q++) {
            int target = (q * 97) % n;
            LinkedStack<Integer> temp = new LinkedStack<>();
            while (!store.isEmpty()) { int v = store.pop(); temp.push(v); if (v == target) { found++; break; } }
            while (!temp.isEmpty()) store.push(temp.pop());
        }
        long t3 = System.nanoTime();
        System.out.printf("Stack: insert %.2f ms | 1000 searches %.2f ms | memory %.2f MB | found %d%n",
                (t1 - t0) / 1e6, (t3 - t2) / 1e6, used / 1048576.0, found);
    }
}
