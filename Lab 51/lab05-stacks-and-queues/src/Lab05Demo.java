/**
 * Lab 5 demo / console evidence.
 *
 * Runs, in order:
 *   1. the required manual trace for the stack  (PUSH 10, PUSH 20, POP)
 *   2. the required manual trace for the queue  (ENQUEUE A, ENQUEUE B, DEQUEUE)
 *   3. edge cases: underflow, overflow, fill to capacity, serve/remove everything
 *   4. circular wrap-around of the queue, with front/rear indexes printed
 *   5. a note-taking Undo simulation built on ArrayStack
 *   6. a help-desk customer-service simulation built on ArrayQueue
 *
 * Run with:  java -cp out Lab05Demo
 */
public class Lab05Demo {

    public static void main(String[] args) {
        stackTrace();
        queueTrace();
        edgeCases();
        circularWrap();
        noteUndoTaking();
        helpDesk();
        System.out.println();
        System.out.println("=== END OF DEMO: every section finished without an uncaught exception ===");
    }

    private static void header(String title) {
        System.out.println();
        System.out.println("======================================================================");
        System.out.println(title);
        System.out.println("======================================================================");
    }

    // ---------------------------------------------------------------- 1
    private static void stackTrace() {
        header("1. STACK LIFO TRACE  -  push 10, push 20, pop");
        ArrayStack stack = new ArrayStack(5);
        System.out.println("new ArrayStack(5)       " + stack.describe());
        stack.push(10);
        System.out.println("push(10)                " + stack.describe());
        stack.push(20);
        System.out.println("push(20)                " + stack.describe());
        System.out.println("peek() -> " + stack.peek() + "            " + stack.describe());
        int popped = stack.pop();
        System.out.println("pop()  -> " + popped + "            " + stack.describe());
        System.out.println("isEmpty() = " + stack.isEmpty() + ", isFull() = " + stack.isFull());
    }

    // ---------------------------------------------------------------- 2
    private static void queueTrace() {
        header("2. QUEUE FIFO TRACE  -  enqueue A, enqueue B, dequeue");
        String[] customers = {"", "A", "B"};
        ArrayQueue queue = new ArrayQueue(5);
        System.out.println("new ArrayQueue(5)       " + queue.describe());
        queue.enqueue(1);   // ticket 1 is customer A
        System.out.println("enqueue(A) -> id 1      " + queue.describe());
        queue.enqueue(2);   // ticket 2 is customer B
        System.out.println("enqueue(B) -> id 2      " + queue.describe());
        System.out.println("peek() -> id " + queue.peek() + " (" + customers[queue.peek()] + ")     " + queue.describe());
        int served = queue.dequeue();
        System.out.println("dequeue() -> id " + served + " (" + customers[served] + ")   " + queue.describe());
        System.out.println("isEmpty() = " + queue.isEmpty() + ", isFull() = " + queue.isFull());
    }

    // ---------------------------------------------------------------- 3
    private static void edgeCases() {
        header("3. EDGE CASES  -  underflow, overflow, fill to capacity, drain all");

        System.out.println("--- stack: pop/peek while empty ---");
        ArrayStack stack = new ArrayStack(3);
        try {
            stack.pop();
        } catch (IllegalStateException e) {
            System.out.println("pop() on empty   -> caught IllegalStateException: " + e.getMessage());
        }
        try {
            stack.peek();
        } catch (IllegalStateException e) {
            System.out.println("peek() on empty  -> caught IllegalStateException: " + e.getMessage());
        }

        System.out.println("--- stack: fill to capacity 3, then push ---");
        stack.push(1);
        stack.push(2);
        stack.push(3);
        System.out.println("after 3 pushes          " + stack.describe());
        System.out.println("isFull() = " + stack.isFull());
        try {
            stack.push(4);
        } catch (IllegalStateException e) {
            System.out.println("push(4) on full  -> caught IllegalStateException: " + e.getMessage());
        }

        System.out.println("--- stack: remove all items (LIFO order) ---");
        System.out.print("popped:");
        while (!stack.isEmpty()) {
            System.out.print(" " + stack.pop());
        }
        System.out.println();
        System.out.println("after drain             " + stack.describe() + "  isEmpty=" + stack.isEmpty());

        System.out.println("--- queue: dequeue/peek while empty ---");
        ArrayQueue queue = new ArrayQueue(3);
        try {
            queue.dequeue();
        } catch (IllegalStateException e) {
            System.out.println("dequeue() empty  -> caught IllegalStateException: " + e.getMessage());
        }
        try {
            queue.peek();
        } catch (IllegalStateException e) {
            System.out.println("peek() empty     -> caught IllegalStateException: " + e.getMessage());
        }

        System.out.println("--- queue: fill to capacity 3, then enqueue ---");
        queue.enqueue(1);
        queue.enqueue(2);
        queue.enqueue(3);
        System.out.println("after 3 enqueues        " + queue.describe());
        System.out.println("isFull() = " + queue.isFull());
        try {
            queue.enqueue(4);
        } catch (IllegalStateException e) {
            System.out.println("enqueue(4) full  -> caught IllegalStateException: " + e.getMessage());
        }

        System.out.println("--- queue: serve all items (FIFO order) ---");
        System.out.print("served:");
        while (!queue.isEmpty()) {
            System.out.print(" " + queue.dequeue());
        }
        System.out.println();
        System.out.println("after drain             " + queue.describe() + "  isEmpty=" + queue.isEmpty());

        System.out.println("--- invalid capacities ---");
        try {
            new ArrayStack(0);
        } catch (IllegalArgumentException e) {
            System.out.println("new ArrayStack(0) -> caught IllegalArgumentException: " + e.getMessage());
        }
        try {
            new ArrayQueue(-2);
        } catch (IllegalArgumentException e) {
            System.out.println("new ArrayQueue(-2) -> caught IllegalArgumentException: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------- 4
    private static void circularWrap() {
        header("4. CIRCULAR QUEUE WRAP-AROUND  -  rear jumps back to slot 0");
        ArrayQueue queue = new ArrayQueue(3);
        queue.enqueue(10);
        queue.enqueue(20);
        queue.enqueue(30);
        System.out.println("enqueue 10, 20, 30      " + queue.describe());
        System.out.println("dequeue() -> " + queue.dequeue() + "          " + queue.describe());
        queue.enqueue(40);
        System.out.println("enqueue 40 (rear wraps)  " + queue.describe());
        System.out.println("  slot 0 is reused instead of growing the array");
        System.out.println("dequeue() -> " + queue.dequeue() + "          " + queue.describe());
        queue.enqueue(50);
        System.out.println("enqueue 50 (wraps again) " + queue.describe());
        System.out.print("drain (FIFO):");
        while (!queue.isEmpty()) {
            System.out.print(" " + queue.dequeue());
        }
        System.out.println();
        System.out.println("after drain             " + queue.describe());
        queue.enqueue(99);
        System.out.println("enqueue 99 (queue reused) " + queue.describe());
    }

    // ---------------------------------------------------------------- 5
    private static void noteUndoTaking() {
        header("5. SIMULATION A: NOTE-TAKING APP WITH UNDO (ArrayStack, capacity 5)");
        NoteUndoDemo note = new NoteUndoDemo(5);
        note.type("Stacks");
        note.type("and");
        note.type("queues");
        note.undo();
        note.undo();
        note.type("are");
        note.type("LIFO");
        note.undo();
        note.type("not FIFO");
        System.out.println("--- try to overflow the undo history ---");
        note.type("one");
        note.type("two");
        note.type("three");
        System.out.println("--- undo everything, then undo once more ---");
        while (note.undoDepth() > 0) {
            note.undo();
        }
        note.undo();
        System.out.println("final note: \"" + note.text() + "\"");
        note.type("Recovered");
        System.out.println("after typing again: \"" + note.text() + "\"");
    }

    // ---------------------------------------------------------------- 6
    private static void helpDesk() {
        header("6. SIMULATION B: HELP-DESK CUSTOMER SERVICE (circular ArrayQueue, capacity 3)");
        HelpDeskSimulation desk = new HelpDeskSimulation(3);
        desk.arrive("A");
        desk.arrive("B");
        desk.arrive("C");
        desk.serve();
        desk.arrive("D");     // rear wraps into the slot A used
        desk.arrive("E");     // queue is full -> refused, customer waits outside the array
        desk.list();
        desk.serve();
        desk.serve();
        desk.serve();
        desk.serve();         // empty -> message, no crash
        desk.arrive("F");
        System.out.println("final waiting count = " + desk.waitingCount());
    }
}
