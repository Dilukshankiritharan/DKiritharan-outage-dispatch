import java.util.*;

/** Task 1.3.2: insertion sort vs merge sort on affected-customer counts. */
public class SortBenchmark {
    static void insertionSort(int[] a) {
        for (int i = 1; i < a.length; i++) {
            int key = a[i], j = i - 1;
            while (j >= 0 && a[j] > key) { a[j + 1] = a[j]; j--; }
            a[j + 1] = key;
        }
    }
    static void mergeSort(int[] a) {
        if (a.length < 2) return;
        int[] l = Arrays.copyOfRange(a, 0, a.length / 2);
        int[] r = Arrays.copyOfRange(a, a.length / 2, a.length);
        mergeSort(l); mergeSort(r);
        int i = 0, j = 0, k = 0;
        while (i < l.length && j < r.length) a[k++] = l[i] <= r[j] ? l[i++] : r[j++];
        while (i < l.length) a[k++] = l[i++];
        while (j < r.length) a[k++] = r[j++];
    }
    private static double time(int[] data, java.util.function.Consumer<int[]> sort) {
        long total = 0;
        for (int run = 0; run < 5; run++) {
            int[] copy = data.clone();
            long start = System.nanoTime();
            sort.accept(copy);
            total += System.nanoTime() - start;
        }
        return total / 5 / 1e6;
    }
    public static void main(String[] args) {
        System.out.printf("%-10s %18s %18s%n", "Records", "Insertion (ms)", "Merge (ms)");
        for (int n : new int[]{1_000, 10_000, 100_000}) {
            int[] data = new Random(34).ints(n, 1, 5000).toArray();
            System.out.printf("%-10d %18.3f %18.3f%n", n,
                    time(data, SortBenchmark::insertionSort), time(data, SortBenchmark::mergeSort));
        }
    }
}
