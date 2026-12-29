package java.util;

/**
 * The model of java.util.Stack: LIFO stack extending Vector.
 */
public class Stack<E> extends Vector<E> {
    public Stack() {}

    public E push(E item) {
        addElement(item);
        return item;
    }

    public synchronized E pop() {
        int n = size();
        if (n == 0) throw new EmptyStackException();
        E top = elementAt(n - 1);
        removeElementAt(n - 1);
        return top;
    }

    public synchronized E peek() {
        int n = size();
        if (n == 0) throw new EmptyStackException();
        return elementAt(n - 1);
    }

    public boolean empty() {
        return size() == 0;
    }

    public synchronized int search(Object o) {
        int idx = lastIndexOf(o);
        return idx >= 0 ? size() - idx : -1;
    }
}
