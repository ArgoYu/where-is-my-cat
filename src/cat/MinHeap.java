package cat;

import java.util.*;
import java.util.function.Consumer;

/** Stable binary min-heap; optional mutation snapshots power the teaching view. */
public final class MinHeap<T> {
    public record Entry<T>(T value, int priority, long order) {}
    public record Change<T>(String operation,int first,int second,List<Entry<T>> entries) {}
    private final ArrayList<Entry<T>> data=new ArrayList<>();
    private long sequence;
    private Consumer<Change<T>> listener;
    public void setListener(Consumer<Change<T>> listener){this.listener=listener;}
    private void changed(String operation,int a,int b){if(listener!=null)listener.accept(new Change<>(operation,a,b,snapshot()));}
    private boolean less(Entry<T> a,Entry<T> b){return a.priority<b.priority || a.priority==b.priority && a.order<b.order;}
    public boolean isEmpty(){return data.isEmpty();}
    public void add(T value,int priority){
        data.add(new Entry<>(value,priority,sequence++));int i=data.size()-1;
        changed("Insert ("+value+") with cost "+priority,i,-1);
        while(i>0){int p=(i-1)/2;if(!less(data.get(i),data.get(p)))break;
            Collections.swap(data,i,p);changed("Sift up: move a cheaper item up (positions "+i+" and "+p+")",i,p);i=p;}
    }
    public Entry<T> remove(){
        if(isEmpty())throw new NoSuchElementException();
        Entry<T> top=data.get(0),last=data.remove(data.size()-1);
        if(!isEmpty()){
            data.set(0,last);changed("Take cheapest square ("+top.value()+"); fill the top spot with the last item",0,-1);int i=0;
            while(2*i+1<data.size()){
                int child=2*i+1;if(child+1<data.size() && less(data.get(child+1),data.get(child)))child++;
                if(!less(data.get(child),data.get(i)))break;
                Collections.swap(data,i,child);changed("Sift down: move an item down (positions "+i+" and "+child+")",i,child);i=child;
            }
        }else changed("Take cheapest square ("+top.value()+"); no squares are waiting",-1,-1);
        return top;
    }
    /** Array order, including intermediate states during sift operations. */
    public List<Entry<T>> snapshot(){return List.copyOf(data);}
}
