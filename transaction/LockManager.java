package transaction;

import java.util.concurrent.*;

public class LockManager {
    private final ConcurrentHashMap<String, ReadWriteLock> locks;
    
    public LockManager() {
        this.locks = new ConcurrentHashMap<>();
    }
    
    public void acquireReadLock(String key) throws InterruptedException {
        ReadWriteLock lock = locks.computeIfAbsent(key, k -> new ReentrantReadWriteLock());
        lock.readLock().lock();
    }
    
    public void acquireWriteLock(String key) throws InterruptedException {
        ReadWriteLock lock = locks.computeIfAbsent(key, k -> new ReentrantReadWriteLock());
        lock.writeLock().lock();
    }
    
    public void releaseReadLock(String key) {
        ReadWriteLock lock = locks.get(key);
        if (lock != null) lock.readLock().unlock();
    }
    
    public void releaseWriteLock(String key) {
        ReadWriteLock lock = locks.get(key);
        if (lock != null) lock.writeLock().unlock();
    }
}
