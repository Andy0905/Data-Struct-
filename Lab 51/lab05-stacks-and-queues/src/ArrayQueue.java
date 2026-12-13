/**
 * Fixed-capacity FIFO queue backed by a plain int array and used as a CIRCULAR
 * buffer (ring). No library collections are used.
 *
 * Index meaning:
 *   front = array index of the element that will be served next.
 *   rear  = array index of the element that was enqueued last.
 *   size  = number of elements, which is what tells full from empty.
 *
 * Why the size counter is required:
 *   When the queue wraps, front can equal rear in BOTH the empty and the full
 *   state (e.g. after exactly capacity operations). Testing front == rear is
 *   therefore ambiguous; size removes the ambiguity without wasting a slot.
 *
 * rear is advanced with (rear + 1) % capacity and front with
 * (front + 1) % capacity, so freed slots in front of the ring are reused.
 * Every operation is O(1) time; the array is O(n) space.
 */
public class ArrayQueue {

    public static final int DEFAULT_CAPACITY = 5;

    private final int[] data;
    private int front;   // 0 when empty
    private int rear;    // -1 when empty
    private int size;

    /** Creates a queue with {@link #DEFAULT_CAPACITY} slots. */
    public ArrayQueue() {
        this(DEFAULT_CAPACITY);
    }

    /**
     * @param capacity number of slots, must be > 0
     * @throws IllegalArgumentException when capacity is zero or negative
     */
    public ArrayQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be > 0, got " + capacity);
        }
        data = new int[capacity];
        front = 0;
        rear = -1;
        size = 0;
    }

    /** Number of slots the array can hold. */
    public int capacity() {
        return data.length;
    }

    /** Number of elements currently waiting. */
    public int size() {
        return size;
    }

    /** Raw front index for tracing lessons. */
    public int frontIndex() {
        return front;
    }

    /** Raw rear index for tracing lessons (-1 when empty). */
    public int rearIndex() {
        return rear;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean isFull() {
        return size == data.length;
    }

    /**
     * Adds x at the rear of the queue.
     *
     * @throws IllegalStateException on overflow (queue full)
     */
    public void enqueue(int x) {
        if (isFull()) {
            throw new IllegalStateException(
                    "Queue overflow: capacity " + data.length + " already reached");
        }
        rear = (rear + 1) % data.length;   // wrap around to slot 0 after the last slot
        data[rear] = x;
        size++;
    }

    /**
     * Removes and returns the element at the front.
     *
     * @throws IllegalStateException on underflow (queue empty)
     */
    public int dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException("Queue underflow: cannot dequeue an empty queue");
        }
        int value = data[front];
        data[front] = 0;                   // clear the slot so stale values disappear
        front = (front + 1) % data.length; // wrap around as well
        size--;
        if (size == 0) {
            // Normalise the indexes so a drained queue looks brand new again.
            front = 0;
            rear = -1;
        }
        return value;
    }

    /**
     * Returns the front element without removing it.
     *
     * @throws IllegalStateException on underflow (queue empty)
     */
    public int peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Queue underflow: cannot peek an empty queue");
        }
        return data[front];
    }

    /** Removes every element, leaving an empty queue. */
    public void clear() {
        for (int i = 0; i < data.length; i++) {
            data[i] = 0;
        }
        front = 0;
        rear = -1;
        size = 0;
    }

    /** Copy of the elements ordered front -> rear (next to be served first). */
    public int[] toArray() {
        int[] copy = new int[size];
        for (int i = 0; i < size; i++) {
            copy[i] = data[(front + i) % data.length];
        }
        return copy;
    }

    /** Prints the queue contents and its state. */
    public void display() {
        System.out.println(describe());
    }

    /** Text form of the queue, used by display() and by the tests. */
    public String describe() {
        StringBuilder sb = new StringBuilder("Queue front -> rear: [");
        for (int i = 0; i < size; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(data[(front + i) % data.length]);
        }
        sb.append("]  size=").append(size).append("/").append(capacity())
          .append(", front=").append(front)
          .append(", rear=").append(rear);
        return sb.toString();
    }

    @Override
    public String toString() {
        return describe();
    }
}
