import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Random;

/**
 * Acceptance tests for Lab 5 (ArrayStack / ArrayQueue + the two simulations).
 *
 * Plain Java, no JUnit: each check prints PASS/FAIL, and the process exits with
 * status 1 if anything fails so run-tests.bat can stop a broken build.
 *
 * Run with:  java -ea -cp out LabTestRunner
 */
public class LabTestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testStackBasics();
        testStackLimits();
        testStackRandomized();
        testQueueBasics();
        testQueueWrapAround();
        testQueueRolling();
        testQueueRandomized();
        testNoteUndoSimulation();
        testHelpDeskSimulation();

        System.out.println();
        System.out.println("--------------------------------------------------------------");
        System.out.println("RESULT: " + passed + " passed, " + failed + " failed");
        System.out.println("--------------------------------------------------------------");
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ================================================================ stack
    private static void testStackBasics() {
        section("ArrayStack - basics");

        ArrayStack s = new ArrayStack(5);
        check("new stack isEmpty", s.isEmpty());
        check("new stack size 0", s.size() == 0);
        check("new stack topIndex -1", s.topIndex() == -1);
        check("new stack isFull false", !s.isFull());
        check("new stack capacity 5", s.capacity() == 5);
        check("new stack toArray empty", s.toArray().length == 0);

        s.push(10);
        check("push 10 -> peek 10", s.peek() == 10);
        check("push 10 -> size 1", s.size() == 1);
        check("push 10 -> topIndex 0", s.topIndex() == 0);

        s.push(20);
        check("push 20 -> order top->bottom [20, 10]",
                Arrays.equals(s.toArray(), new int[]{20, 10}));
        check("peek does not remove", s.peek() == 20 && s.size() == 2);

        check("LIFO pop 1 -> 20", s.pop() == 20);
        check("LIFO pop 2 -> 10", s.pop() == 10);
        check("pop all -> isEmpty", s.isEmpty() && s.size() == 0 && s.topIndex() == -1);

        s.push(7);
        s.push(8);
        s.clear();
        check("clear empties the stack", s.isEmpty() && s.size() == 0 && s.toArray().length == 0);
        s.push(9);
        check("stack reusable after clear", s.peek() == 9 && s.size() == 1);

        ArrayStack d = new ArrayStack();
        check("default capacity is 5", d.capacity() == ArrayStack.DEFAULT_CAPACITY);
        check("describe shows top->bottom and state",
                d.describe().contains("top -> bottom") && d.describe().contains("size=0/5"));
    }

    private static void testStackLimits() {
        section("ArrayStack - limits and invalid input");

        expectThrows("pop on empty throws IllegalStateException", IllegalStateException.class,
                () -> new ArrayStack(3).pop());
        expectThrows("peek on empty throws IllegalStateException", IllegalStateException.class,
                () -> new ArrayStack(3).peek());

        ArrayStack s = new ArrayStack(3);
        s.push(1);
        s.push(2);
        s.push(3);
        check("capacity 3 filled -> isFull", s.isFull() && s.size() == 3);
        check("filled stack topIndex == capacity-1", s.topIndex() == 2);
        expectThrows("push on full throws IllegalStateException", IllegalStateException.class,
                () -> s.push(4));
        check("failed push did not change the stack",
                Arrays.equals(s.toArray(), new int[]{3, 2, 1}));

        ArrayStack one = new ArrayStack(1);
        one.push(42);
        check("capacity 1 can hold one item", one.isFull() && one.peek() == 42);
        check("capacity 1 pop works", one.pop() == 42 && one.isEmpty());

        expectThrows("capacity 0 throws IllegalArgumentException", IllegalArgumentException.class,
                () -> { new ArrayStack(0); });
        expectThrows("negative capacity throws IllegalArgumentException", IllegalArgumentException.class,
                () -> { new ArrayStack(-2); });

        ArrayStack five = new ArrayStack();
        for (int i = 1; i <= 5; i++) {
            five.push(i);
        }
        check("default stack holds exactly 5 items", five.isFull() && five.size() == 5);
        expectThrows("default stack 6th push overflows", IllegalStateException.class,
                () -> five.push(6));
    }

    private static void testStackRandomized() {
        section("ArrayStack - randomized model check (2000 operations)");

        ArrayStack stack = new ArrayStack(4);
        ArrayDeque<Integer> model = new ArrayDeque<>();   // java.util model, used as an oracle only
        Random random = new Random(20251110);
        boolean same = true;

        for (int step = 0; step < 2000 && same; step++) {
            int op = random.nextInt(10);
            boolean insert = op < 5;                 // 50% push
            boolean remove = op >= 5 && op < 8;      // 30% pop, else peek
            try {
                if (insert) {
                    int value = random.nextInt(100);
                    stack.push(value);               // throws when the array is full
                    model.push(value);
                } else if (remove) {
                    int actual = stack.pop();
                    Integer expected = model.poll();
                    same = expected != null && expected == actual;
                } else {
                    int actual = stack.peek();
                    Integer expected = model.peek();
                    same = expected != null && expected == actual;
                }
            } catch (IllegalStateException e) {
                // An exception is legal only when the oracle agrees the array is full/empty.
                boolean legal = insert ? model.size() == 4 : model.isEmpty();
                if (!legal) {
                    same = false;
                }
            }
            same = same && stack.size() == model.size();
        }
        check("random pushes/pops/peeks match java.util.ArrayDeque oracle", same);
    }

    // ================================================================ queue
    private static void testQueueBasics() {
        section("ArrayQueue - basics");

        ArrayQueue q = new ArrayQueue(5);
        check("new queue isEmpty", q.isEmpty());
        check("new queue size 0", q.size() == 0);
        check("new queue front 0, rear -1", q.frontIndex() == 0 && q.rearIndex() == -1);
        check("new queue isFull false", !q.isFull());
        check("new queue toArray empty", q.toArray().length == 0);

        q.enqueue(10);
        check("enqueue 10 -> peek 10", q.peek() == 10);
        check("enqueue 10 -> size 1", q.size() == 1);
        check("enqueue 10 -> front 0, rear 0", q.frontIndex() == 0 && q.rearIndex() == 0);

        q.enqueue(20);
        check("enqueue 20 -> rear 1", q.rearIndex() == 1);
        check("peek does not remove", q.peek() == 10 && q.size() == 2);

        check("FIFO dequeue 1 -> 10", q.dequeue() == 10);
        check("FIFO dequeue 2 -> 20", q.dequeue() == 20);
        check("dequeue all -> isEmpty and indexes reset",
                q.isEmpty() && q.frontIndex() == 0 && q.rearIndex() == -1);

        q.enqueue(5);
        q.enqueue(6);
        q.clear();
        check("clear empties the queue", q.isEmpty() && q.size() == 0 && q.toArray().length == 0);
        q.enqueue(7);
        check("queue reusable after clear", q.peek() == 7 && q.size() == 1);

        ArrayQueue d = new ArrayQueue();
        check("default queue capacity is 5", d.capacity() == ArrayQueue.DEFAULT_CAPACITY);
        check("describe shows front->rear and indexes",
                d.describe().contains("front -> rear") && d.describe().contains("front=0"));
    }

    private static void testQueueWrapAround() {
        section("ArrayQueue - circular wrap-around");

        ArrayQueue q = new ArrayQueue(3);
        q.enqueue(10);
        q.enqueue(20);
        q.enqueue(30);
        check("capacity 3 filled -> isFull", q.isFull());
        expectThrows("enqueue on full throws IllegalStateException", IllegalStateException.class,
                () -> q.enqueue(40));

        check("dequeue front value 10", q.dequeue() == 10);
        q.enqueue(40);
        check("rear wrapped to slot 0", q.rearIndex() == 0);
        check("front still points at slot 1", q.frontIndex() == 1);
        check("wrapped queue keeps FIFO order [20, 30, 40]",
                Arrays.equals(q.toArray(), new int[]{20, 30, 40}));
        check("wrapped queue is full again", q.isFull() && q.size() == 3);

        check("serve wrapped 1 -> 20", q.dequeue() == 20);
        q.enqueue(50);
        check("second wrap keeps order [30, 40, 50]",
                Arrays.equals(q.toArray(), new int[]{30, 40, 50}));
        check("serve wrapped 2 -> 30", q.dequeue() == 30);
        check("serve wrapped 3 -> 40", q.dequeue() == 40);
        check("serve wrapped 4 -> 50", q.dequeue() == 50);
        check("after serving everything the queue is empty and reset",
                q.isEmpty() && q.frontIndex() == 0 && q.rearIndex() == -1);

        expectThrows("dequeue on empty throws IllegalStateException", IllegalStateException.class,
                () -> q.dequeue());
        expectThrows("peek on empty throws IllegalStateException", IllegalStateException.class,
                () -> q.peek());
        expectThrows("queue capacity 0 throws IllegalArgumentException", IllegalArgumentException.class,
                () -> { new ArrayQueue(0); });

        ArrayQueue one = new ArrayQueue(1);
        one.enqueue(9);
        check("capacity 1 queue full after one enqueue", one.isFull() && one.peek() == 9);
        check("capacity 1 dequeue works", one.dequeue() == 9 && one.isEmpty());
        one.enqueue(11);
        check("capacity 1 queue reusable", one.dequeue() == 11);
    }

    private static void testQueueRolling() {
        section("ArrayQueue - 100 enqueue/dequeue cycles in a capacity-4 ring");

        ArrayQueue q = new ArrayQueue(4);
        boolean ok = true;
        for (int i = 0; i < 100; i++) {
            q.enqueue(i);
            q.enqueue(i + 100);
            if (q.size() > 4) {
                ok = false;
            }
            if (q.dequeue() != i || q.dequeue() != i + 100) {
                ok = false;
            }
        }
        check("100 cycles stay FIFO and never exceed capacity", ok && q.isEmpty());
    }

    private static void testQueueRandomized() {
        section("ArrayQueue - randomized model check (2000 operations)");

        ArrayQueue queue = new ArrayQueue(4);
        ArrayDeque<Integer> model = new ArrayDeque<>();
        Random random = new Random(20251111);
        boolean same = true;

        for (int step = 0; step < 2000 && same; step++) {
            int op = random.nextInt(10);
            boolean insert = op < 5;
            boolean remove = op >= 5 && op < 8;
            try {
                if (insert) {
                    int value = random.nextInt(100);
                    queue.enqueue(value);            // throws when the ring is full
                    model.addLast(value);
                } else if (remove) {
                    int actual = queue.dequeue();
                    Integer expected = model.pollFirst();
                    same = expected != null && expected == actual;
                } else {
                    int actual = queue.peek();
                    Integer expected = model.peekFirst();
                    same = expected != null && expected == actual;
                }
            } catch (IllegalStateException e) {
                boolean legal = insert ? model.size() == 4 : model.isEmpty();
                if (!legal) {
                    same = false;
                }
            }
            same = same && queue.size() == model.size()
                    && Arrays.equals(queue.toArray(), model.stream().mapToInt(Integer::intValue).toArray());
        }
        check("random enqueues/dequeues/peeks match java.util.ArrayDeque oracle", same);
    }

    // ================================================================ simulations
    private static void testNoteUndoSimulation() {
        section("NoteUndoDemo - undo history built on ArrayStack");

        NoteUndoDemo note = new NoteUndoDemo(5);
        silently(() -> {
            note.type("Stacks");
            note.type("and");
        });
        check("typing two words builds the note", note.text().equals("Stacks and"));
        check("undo depth is 2", note.undoDepth() == 2);

        boolean undone = note.undo();
        check("undo returns true", undone);
        check("undo removes the last edit only", note.text().equals("Stacks"));

        note.undo();
        check("undo twice restores the empty note", note.text().isEmpty() && note.undoDepth() == 0);

        boolean nothing = note.undo();
        check("undo on empty history returns false and does not crash",
                !nothing && note.text().isEmpty());

        NoteUndoDemo full = new NoteUndoDemo(2);
        silently(() -> {
            full.type("one");
            full.type("two");
            full.type("three");     // refused: history full
        });
        check("edit refused when undo history is full", full.text().equals("one two"));
        full.undo();
        silently(() -> full.type("three"));
        check("after one undo the refused edit can be typed", full.text().equals("one three"));

        check("undo history is a separate stack (depth never exceeds capacity)",
                full.undoDepth() <= 2);
    }

    private static void testHelpDeskSimulation() {
        section("HelpDeskSimulation - service order built on circular ArrayQueue");

        HelpDeskSimulation desk = new HelpDeskSimulation(3);
        silently(() -> {
            desk.arrive("A");
            desk.arrive("B");
            desk.arrive("C");
        });
        check("three customers are waiting", desk.waitingCount() == 3);

        silently(() -> desk.arrive("D"));
        check("arrival refused while the waiting room is full", desk.waitingCount() == 3);

        silently(() -> desk.serve());
        check("serving removes exactly one customer", desk.waitingCount() == 2);

        silently(() -> {
            desk.serve();
            desk.serve();
        });
        check("serving everyone empties the line", desk.waitingCount() == 0);

        silently(() -> desk.serve());
        check("serving an empty line does not crash", desk.waitingCount() == 0);

        silently(() -> desk.arrive("E"));
        check("line accepts new customer after it was drained", desk.waitingCount() == 1);
    }

    // ================================================================ helpers
    private static void section(String title) {
        System.out.println();
        System.out.println("== " + title + " ==");
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    private static void expectThrows(String name, Class<? extends Throwable> expected, Runnable body) {
        try {
            body.run();
            failed++;
            System.out.println("FAIL  " + name + "  (nothing was thrown)");
        } catch (Throwable t) {
            if (expected.isInstance(t)) {
                passed++;
                System.out.println("PASS  " + name + "  (" + t.getClass().getSimpleName()
                        + ": " + t.getMessage() + ")");
            } else {
                failed++;
                System.out.println("FAIL  " + name + "  (threw " + t.getClass().getSimpleName()
                        + " instead of " + expected.getSimpleName() + ")");
            }
        }
    }

    /** Runs a demo method that prints, without polluting the test report. */
    private static void silently(Runnable body) {
        PrintStream original = System.out;
        try {
            System.setOut(new PrintStream(new ByteArrayOutputStream()));
            body.run();
        } finally {
            System.setOut(original);
        }
    }
}
