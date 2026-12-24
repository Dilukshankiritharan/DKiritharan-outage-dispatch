/** LIFO stack built on linked nodes. Used to undo dispatches. */
public class LinkedStack<T> {
    private static final class Node<T> {
        final T value; final Node<T> next;
        Node(T value, Node<T> next) { this.value = value; this.next = next; }
    }
    private Node<T> top;
    private int size;

    public void push(T item) {
        if (item == null) throw new IllegalArgumentException("Cannot push null");
        top = new Node<>(item, top);
        size++;
    }
    public T pop() {
        T item = peek();
        top = top.next;
        size--;
        return item;
    }
    public T peek() {
        if (isEmpty()) throw new IllegalStateException("Stack is empty");
        return top.value;
    }
    public boolean isEmpty() { return top == null; }
    public int size() { return size; }
}
