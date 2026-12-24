/** FIFO queue built on linked nodes. Holds reports in arrival order. */
public class LinkedQueue<T> {
    private static final class Node<T> {
        final T value; Node<T> next;
        Node(T value) { this.value = value; }
    }
    private Node<T> front, rear;
    private int size;

    public void enqueue(T item) {
        Node<T> n = new Node<>(item);
        if (rear == null) front = n; else rear.next = n;
        rear = n;
        size++;
    }
    public T dequeue() {
        if (front == null) throw new IllegalStateException("Queue is empty");
        T item = front.value;
        front = front.next;
        if (front == null) rear = null;
        size--;
        return item;
    }
    public boolean isEmpty() { return front == null; }
    public int size() { return size; }

    @Override public String toString() {
        StringBuilder sb = new StringBuilder("FRONT [");
        for (Node<T> n = front; n != null; n = n.next)
            sb.append(n.value).append(n.next == null ? "" : ", ");
        return sb.append("] REAR").toString();
    }
}
