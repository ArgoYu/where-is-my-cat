package cat;

import java.util.*;

/** Stable binary min-heap; duplicate keys support lazy distance updates. */
public final class MinHeap<T> {
    public record Entry<T>(T value, int priority, long order) {}
    private final ArrayList<Entry<T>> data = new ArrayList<>();
    private long sequence;
    private boolean less(Entry<T> a, Entry<T> b) {
        return a.priority < b.priority || a.priority == b.priority && a.order < b.order;
    }
    public boolean isEmpty() { return data.isEmpty(); }
    public void add(T value, int priority) {
        data.add(new Entry<>(value,priority,sequence++));
        int i=data.size()-1;
        while(i>0) { int p=(i-1)/2; if(!less(data.get(i),data.get(p))) break;
            Collections.swap(data,i,p); i=p; }
    }
    public Entry<T> remove() {
        if(isEmpty()) throw new NoSuchElementException();
        Entry<T> top=data.get(0), last=data.remove(data.size()-1);
        if(!isEmpty()) {
            data.set(0,last); int i=0;
            while(2*i+1<data.size()) {
                int child=2*i+1;
                if(child+1<data.size() && less(data.get(child+1),data.get(child))) child++;
                if(!less(data.get(child),data.get(i))) break;
                Collections.swap(data,i,child); i=child;
            }
        }
        return top;
    }
    /** Actual heap array order, not sorted priority order. */
    public List<Entry<T>> snapshot() { return List.copyOf(data); }
}
