import java.util.HashMap;
import java.util.Map;

/**
 * Small help-desk simulation that uses the circular ArrayQueue as its waiting line.
 *
 * Tickets are integers inside the queue (the queue stores ints as required by the
 * lab); the customer name for each ticket is kept in a side map only for printing.
 */
public class HelpDeskSimulation {

    private final ArrayQueue waiting;
    private final Map<Integer, String> names = new HashMap<>();
    private int nextTicket = 1;

    public HelpDeskSimulation(int capacity) {
        waiting = new ArrayQueue(capacity);
    }

    /** A customer joins the back of the line. */
    public void arrive(String customer) {
        if (waiting.isFull()) {
            System.out.println("ARRIVE " + customer + " -> refused: waiting room full ("
                    + waiting.size() + "/" + waiting.capacity() + "), customer must come back");
            return;
        }
        int ticket = nextTicket++;
        names.put(ticket, customer);
        waiting.enqueue(ticket);
        System.out.printf("ARRIVE %-3s (ticket #%d) -> %s%n", customer, ticket, describeLine());
    }

    /** The customer at the front is served and leaves. */
    public void serve() {
        if (waiting.isEmpty()) {
            System.out.println("SERVE  -> nobody waiting (queue empty)");
            return;
        }
        int ticket = waiting.dequeue();
        System.out.printf("SERVE  ticket #%d (%-3s) -> %s%n", ticket, names.get(ticket), describeLine());
    }

    /** Prints everyone still waiting, in service order. */
    public void list() {
        System.out.println("LINE   " + describeLine());
    }

    public int waitingCount() {
        return waiting.size();
    }

    private String describeLine() {
        StringBuilder sb = new StringBuilder("front -> rear: [");
        int[] tickets = waiting.toArray();
        for (int i = 0; i < tickets.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(names.get(tickets[i]));
            sb.append("(#").append(tickets[i]).append(")");
        }
        sb.append("]  size=").append(waiting.size()).append("/").append(waiting.capacity())
          .append(", front=").append(waiting.frontIndex())
          .append(", rear=").append(waiting.rearIndex());
        return sb.toString();
    }
}
