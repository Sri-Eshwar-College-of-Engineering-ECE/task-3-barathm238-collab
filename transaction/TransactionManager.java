package transaction;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

public class TransactionManager {
    private final ConcurrentHashMap<String, List<VersionedValue>> mvccStore;
    private final ConcurrentHashMap<Long, Transaction> activeTransactions;
    private final LockManager lockManager;
    private final AtomicLong versionCounter;
    private final WAL wal;
    
    public TransactionManager() {
        this.mvccStore = new ConcurrentHashMap<>();
        this.activeTransactions = new ConcurrentHashMap<>();
        this.lockManager = new LockManager();
        this.versionCounter = new AtomicLong(0);
        this.wal = new WAL();
    }
    
    public Transaction begin() {
        Transaction txn = new Transaction();
        activeTransactions.put(txn.getId(), txn);
        wal.logBegin(txn.getId());
        return txn;
    }
    
    public Object read(Transaction txn, String key) throws Exception {
        lockManager.acquireReadLock(key);
        try {
            List<VersionedValue> versions = mvccStore.get(key);
            if (versions == null || versions.isEmpty()) return null;
            
            for (int i = versions.size() - 1; i >= 0; i--) {
                VersionedValue vv = versions.get(i);
                if (vv.getVersion() <= txn.getTimestamp()) {
                    Object value = vv.getValue();
                    txn.addRead(key, value);
                    return value;
                }
            }
            return null;
        } finally {
            lockManager.releaseReadLock(key);
        }
    }
    
    public void write(Transaction txn, String key, Object value) {
        txn.addWrite(key, value);
    }
    
    public boolean commit(Transaction txn) throws Exception {
        if (!validate(txn)) {
            abort(txn);
            return false;
        }
        
        Map<String, Object> writeSet = txn.getWriteSet();
        List<String> lockedKeys = new ArrayList<>();
        
        try {
            for (String key : writeSet.keySet()) {
                lockManager.acquireWriteLock(key);
                lockedKeys.add(key);
            }
            
            long version = versionCounter.incrementAndGet();
            for (Map.Entry<String, Object> entry : writeSet.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                
                wal.logWrite(txn.getId(), key, value);
                
                List<VersionedValue> versions = mvccStore.computeIfAbsent(key, k -> new CopyOnWriteArrayList<>());
                versions.add(new VersionedValue(value, version, txn.getId()));
                
                if (versions.size() > 10) {
                    versions.remove(0);
                }
            }
            
            wal.logCommit(txn.getId());
            txn.setState(Transaction.TransactionState.COMMITTED);
            activeTransactions.remove(txn.getId());
            return true;
        } finally {
            for (String key : lockedKeys) {
                lockManager.releaseWriteLock(key);
            }
        }
    }
    
    public void abort(Transaction txn) {
        wal.logAbort(txn.getId());
        txn.setState(Transaction.TransactionState.ABORTED);
        activeTransactions.remove(txn.getId());
    }
    
    private boolean validate(Transaction txn) throws Exception {
        for (Map.Entry<String, Object> entry : txn.getReadSet().entrySet()) {
            String key = entry.getKey();
            Object originalValue = entry.getValue();
            
            lockManager.acquireReadLock(key);
            try {
                List<VersionedValue> versions = mvccStore.get(key);
                if (versions == null || versions.isEmpty()) {
                    if (originalValue != null) return false;
                    continue;
                }
                
                VersionedValue latest = versions.get(versions.size() - 1);
                if (latest.getVersion() > txn.getTimestamp()) {
                    return false;
                }
            } finally {
                lockManager.releaseReadLock(key);
            }
        }
        return true;
    }
    
    public void checkpoint() {
        wal.checkpoint(mvccStore);
    }
}
