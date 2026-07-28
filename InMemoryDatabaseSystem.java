import java.util.*;

interface StorageStrategy<K, V> {
    void put(K key, V value);
    V get(K key);
    void remove(K key);
    Map<K, V> getAll();
}

class HashMapStorage<K, V> implements StorageStrategy<K, V> {

    private Map<K, V> storage = new HashMap<>();

    public void put(K key, V value) {
        storage.put(key, value);
    }

    public V get(K key) {
        return storage.get(key);
    }

    public void remove(K key) {
        storage.remove(key);
    }

    public Map<K, V> getAll() {
        return storage;
    }
}

class InMemoryDatabase<K, V> {

    private StorageStrategy<K, V> storage;

    InMemoryDatabase(StorageStrategy<K, V> storage) {
        this.storage = storage;
    }

    void insert(K key, V value) {
        storage.put(key, value);
        System.out.println("Inserted");
    }

    void update(K key, V value) {
        if (storage.get(key) == null) {
            System.out.println("Key Not Found");
            return;
        }

        storage.put(key, value);
        System.out.println("Updated");
    }

    V get(K key) {
        return storage.get(key);
    }

    void delete(K key) {
        storage.remove(key);
        System.out.println("Deleted");
    }

    void display() {
        System.out.println(storage.getAll());
    }
}

public class InMemoryDatabaseSystem {

    public static void main(String[] args) {

        InMemoryDatabase<Integer, String> db =
                new InMemoryDatabase<>(new HashMapStorage<>());

        db.insert(1, "Bhola");
        db.insert(2, "Rahul");
        db.insert(3, "Amit");

        db.display();

        System.out.println(db.get(2));

        db.update(2, "Rohan");

        db.display();

        db.delete(1);

        db.display();
    }
}