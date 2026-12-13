/**
 * Fixed-capacity LIFO stack backed by a plain int array (no library collections).
 *
 * Index meaning:
 *   top = array index of the most recently pushed element.
 *   top == -1  -> stack is empty.
 *   top == capacity - 1 -> stack is full.
 *
 * Every operation is O(1) time; the array itself is O(n) space.
 */
public class ArrayStack {

    public static final int DEFAULT_CAPACITY = 5;

    private final int[] data;
    private int top;

    /** Creates a stack with {@link #DEFAULT_CAPACITY} slots. */
    public ArrayStack() {
        this(DEFAULT_CAPACITY);
    }

    /**
     * @param capacity number of slots, must be > 0
     * @throws IllegalArgumentException when capacity is zero or negative
     */
    public ArrayStack(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be > 0, got " + capacity);
        }
        data = new int[capacity];
        top = -1;
    }

    /** Number of slots the array can hold. */
    public int capacity() {
        return data.length;
    }

    /** Number of elements currently stored. */
    public int size() {
        return top + 1;
    }

    /** Raw value of the top index (-1 when empty) for tracing lessons. */
    public int topIndex() {
        return top;
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public boolean isFull() {
        return top == data.length - 1;
    }

    /**
     * Pushes x on top of the stack.
     *
     * @throws IllegalStateException on overflow (stack full)
     */
    public void push(int x) {
        if (isFull()) {
            throw new IllegalStateException(
                    "Stack overflow: capacity " + data.length + " already reached");
        }
        data[++top] = x;   // move top up first, then write
    }

    /**
     * Removes and returns the top element.
     *
     * @throws IllegalStateException on underflow (stack empty)
     */
    public int pop() {
        if (isEmpty()) {
            throw new IllegalStateException("Stack underflow: cannot pop an empty stack");
        }
        int value = data[top];
        data[top] = 0;     // clear the slot so a stale value can never be read again
        top--;             // move top down after the read
        return value;
    }

    /**
     * Returns the top element without removing it.
     *
     * @throws IllegalStateException on underflow (stack empty)
     */
    public int peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Stack underflow: cannot peek an empty stack");
        }
        return data[top];
    }

    /** Removes every element, leaving an empty stack. */
    public void clear() {
        while (top >= 0) {
            data[top--] = 0;
        }
    }

    /** Copy of the elements ordered top -> bottom (top first). */
    public int[] toArray() {
        int[] copy = new int[size()];
        for (int i = 0; i < copy.length; i++) {
            copy[i] = data[top - i];
        }
        return copy;
    }

    /** Prints the stack contents and its state. */
    public void display() {
        System.out.println(describe());
    }

    /** Text form of the stack, used by display() and by the tests. */
    public String describe() {
        StringBuilder sb = new StringBuilder("Stack top -> bottom: [");
        for (int i = top; i >= 0; i--) {
            if (i != top) {
                sb.append(", ");
            }
            sb.append(data[i]);
        }
        sb.append("]  size=").append(size()).append("/").append(capacity())
          .append(", top=").append(top);
        return sb.toString();
    }

    @Override
    public String toString() {
        return describe();
    }
}
