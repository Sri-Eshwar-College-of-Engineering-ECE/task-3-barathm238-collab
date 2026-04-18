package transaction;

public class Database {
    private final TransactionManager txnManager;
    private final IndexManager indexManager;
    
    public Database() {
        this.txnManager = new TransactionManager();
        this.indexManager = new IndexManager();
    }
    
    public Transaction beginTransaction() {
        return txnManager.begin();
    }
    
    public Object get(Transaction txn, String key) throws Exception {
        return txnManager.read(txn, key);
    }
    
    public void put(Transaction txn, String key, Object value) {
        txnManager.write(txn, key, value);
    }
    
    public boolean commit(Transaction txn) throws Exception {
        return txnManager.commit(txn);
    }
    
    public void abort(Transaction txn) {
        txnManager.abort(txn);
    }
    
    public void createIndex(String indexName) {
        indexManager.createIndex(indexName);
    }
    
    public void checkpoint() {
        txnManager.checkpoint();
    }
    
    public IndexManager getIndexManager() {
        return indexManager;
    }
}
