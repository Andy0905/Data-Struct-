/**
 * Small "note-taking app" simulation that uses ArrayStack as its undo history.
 *
 * Idea: every edit remembers the LENGTH of the note before the edit was applied.
 * Undo pops that length and truncates the note back to it - a real O(1) undo for
 * an append-only editor (a full editor would push the removed characters instead).
 */
public class NoteUndoDemo {

    private final ArrayStack undoHistory;
    private final StringBuilder note = new StringBuilder();

    public NoteUndoDemo() {
        this(5);
    }

    public NoteUndoDemo(int undoCapacity) {
        undoHistory = new ArrayStack(undoCapacity);
    }

    /** Types one word (or phrase) at the end of the note. */
    public void type(String words) {
        if (words == null || words.trim().isEmpty()) {
            System.out.println("TYPE   (ignored: nothing to type)");
            return;
        }
        if (undoHistory.isFull()) {
            System.out.println("TYPE   \"" + words.trim() + "\" -> refused: undo history full ("
                    + undoHistory.size() + "/" + undoHistory.capacity() + "), undo first");
            return;
        }
        undoHistory.push(note.length());          // remember the state BEFORE the edit
        if (note.length() > 0) {
            note.append(' ');
        }
        note.append(words.trim());
        System.out.println("TYPE   \"" + words.trim() + "\"  -> note \"" + note
                + "\"   undo depth " + undoHistory.size() + "/" + undoHistory.capacity());
    }

    /**
     * Reverts the last edit.
     *
     * @return true when something was undone, false when the history was empty
     */
    public boolean undo() {
        if (undoHistory.isEmpty()) {
            System.out.println("UNDO   -> nothing to undo (history empty)");
            return false;
        }
        int previousLength = undoHistory.pop();
        note.setLength(previousLength);           // restore the earlier snapshot
        System.out.println("UNDO   -> note \"" + note + "\"   undo depth "
                + undoHistory.size() + "/" + undoHistory.capacity());
        return true;
    }

    public String text() {
        return note.toString();
    }

    public int undoDepth() {
        return undoHistory.size();
    }
}
