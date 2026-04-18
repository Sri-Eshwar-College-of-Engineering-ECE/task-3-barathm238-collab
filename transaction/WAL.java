package transaction;

import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class WAL {
    private final String logFile = "transaction.log";
    private PrintWriter writer;
    
    public WAL() {
        try {
            writer = new PrintWriter(new BufferedWriter(new FileWriter(logFile, true)));
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize WAL", e);
        }
    }
    
    public synchronized void logBegin(long txnId) {
        writer.println("BEGIN:" + txnId);
        writer.flush();
    }
    
    public synchronized void logWrite(long txnId, String key, Object value) {
        writer.println("WRITE:" + txnId + ":" + key + ":" + value);
        writer.flush();
    }
    
    public synchronized void logCommit(long txnId) {
        writer.println("COMMIT:" + txnId);
        writer.flush();
    }
    
    public synchronized void logAbort(long txnId) {
        writer.println("ABORT:" + txnId);
        writer.flush();
    }
    
    public void checkpoint(ConcurrentHashMap<String, List<VersionedValue>> store) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("checkpoint.dat"))) {
            oos.writeObject(store);
            new File(logFile).delete();
            writer = new PrintWriter(new BufferedWriter(new FileWriter(logFile, true)));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void close() {
        if (writer != null) writer.close();
    }
}
