package transaction;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

public class Transaction {
    private static final AtomicLong ID_GENERATOR = new AtomicLong(0);
    
    private final long id;
    private final Map<String, Object> readSet;
    private final Map<String, Object> writeSet;
    private TransactionState state;
    private final long timestamp;
    
    public Transaction() {
        this.id = ID_GENERATOR.incrementAndGet();
        this.readSet = new HashMap<>();
        this.writeSet = new HashMap<>();
        this.state = TransactionState.ACTIVE;
        this.timestamp = System.nanoTime();
    }
    
    public long getId() { return id; }
    public Map<String, Object> getReadSet() { return readSet; }
    public Map<String, Object> getWriteSet() { return writeSet; }
    public TransactionState getState() { return state; }
    public void setState(TransactionState state) { this.state = state; }
    public long getTimestamp() { return timestamp; }
    
    public void addRead(String key, Object value) {
        readSet.put(key, value);
    }
    
    public void addWrite(String key, Object value) {
        writeSet.put(key, value);
    }
    
    public enum TransactionState {
        ACTIVE, COMMITTED, ABORTED
    }
}
