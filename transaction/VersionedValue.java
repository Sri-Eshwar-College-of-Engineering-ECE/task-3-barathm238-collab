package transaction;

public class VersionedValue {
    private final Object value;
    private final long version;
    private final long transactionId;
    
    public VersionedValue(Object value, long version, long transactionId) {
        this.value = value;
        this.version = version;
        this.transactionId = transactionId;
    }
    
    public Object getValue() { return value; }
    public long getVersion() { return version; }
    public long getTransactionId() { return transactionId; }
}
