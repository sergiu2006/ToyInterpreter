package interpreter.model.adt;

import interpreter.exceptions.ADTException;

public interface IDictionary<K, V> {
    boolean isDefined(K key);
    void put(K key, V value);
    V lookup(K key) throws ADTException;
    void update(K key, V value) throws ADTException;
}