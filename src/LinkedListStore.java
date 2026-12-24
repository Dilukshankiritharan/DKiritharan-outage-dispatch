/** Task 4.2: store and retrieve fault IDs using a linked list. */
public class LinkedListStore {
    public static void main(String[] args) {
        final int n = 100_000;
        Runtime rt = Runtime.getRuntime();
        System.gc();
        long before = rt.totalMemory() - rt.freeMemory();
        java.util.LinkedList<Integer> store = new java.util.LinkedList<>();
        long t0 = System.nanoTime();
        for (int i = 0; i < n; i++) store.add(i);
        long t1 = System.nanoTime();
        System.gc();
        long used = rt.totalMemory() - rt.freeMemory() - before;
        long found = 0;
        long t2 = System.nanoTime();
        for (int q = 0; q < 1000; q++) {
            int target = (q * 97) % n;
            if (store.contains(target)) found++;
        }
        long t3 = System.nanoTime();
        System.out.printf("LinkedList: insert %.2f ms | 1000 searches %.2f ms | memory %.2f MB | found %d%n",
                (t1 - t0) / 1e6, (t3 - t2) / 1e6, used / 1048576.0, found);
    }
}
