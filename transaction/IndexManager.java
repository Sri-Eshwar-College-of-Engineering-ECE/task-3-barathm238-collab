package transaction;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class IndexManager {
    private final ConcurrentHashMap<String, ConcurrentSkipListMap<Object, Set<String>>> indexes;
    
    public IndexManager() {
        this.indexes = new ConcurrentHashMap<>();
    }
    
    public void createIndex(String indexName) {
        indexes.putIfAbsent(indexName, new ConcurrentSkipListMap<>());
    }
    
    public void addToIndex(String indexName, Object indexValue, String key) {
        ConcurrentSkipListMap<Object, Set<String>> index = indexes.get(indexName);
        if (index != null) {
            index.computeIfAbsent(indexValue, k -> ConcurrentHashMap.newKeySet()).add(key);
        }
    }
    
    public Set<String> lookup(String indexName, Object indexValue) {
        ConcurrentSkipListMap<Object, Set<String>> index = indexes.get(indexName);
        return index != null ? index.getOrDefault(indexValue, Collections.emptySet()) : Collections.emptySet();
    }
    
    public Set<String> range(String indexName, Object start, Object end) {
        ConcurrentSkipListMap<Object, Set<String>> index = indexes.get(indexName);
        if (index == null) return Collections.emptySet();
        
        Set<String> result = ConcurrentHashMap.newKeySet();
        index.subMap(start, true, end, true).values().forEach(result::addAll);
        return result;
    }
}
