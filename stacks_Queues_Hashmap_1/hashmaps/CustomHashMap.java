import java.util.LinkedList;

public class CustomHashMap<K, V> {
    private static class Entry<K, V> {
        final K key; V value;
        Entry(K k, V v) { key = k; value = v; }
    }

    private LinkedList<Entry<K, V>>[] buckets;
    private int size;
    private static final double LOAD_FACTOR = 0.75;

    @SuppressWarnings("unchecked")
    public CustomHashMap() { buckets = new LinkedList[16]; }

    private int index(Object key, int length) {
        return (key == null ? 0 : key.hashCode() & 0x7fffffff) % length;
    }

    public void put(K key, V value) {
        if (size >= buckets.length * LOAD_FACTOR) resize();
        int i = index(key, buckets.length);
        if (buckets[i] == null) buckets[i] = new LinkedList<>();
        for (Entry<K, V> e : buckets[i]) {
            if (equal(e.key, key)) { e.value = value; return; }
        }
        buckets[i].add(new Entry<>(key, value));
        size++;
    }

    public V get(K key) {
        int i = index(key, buckets.length);
        if (buckets[i] != null)
            for (Entry<K, V> e : buckets[i]) if (equal(e.key, key)) return e.value;
        return null;
    }

    public boolean remove(K key) {
        int i = index(key, buckets.length);
        if (buckets[i] != null) {
            for (Entry<K, V> e : buckets[i]) {
                if (equal(e.key, key)) { buckets[i].remove(e); size--; return true; }
            }
        }
        return false;
    }

    public boolean containsKey(K key) { return get(key) != null; }
    public int size() { return size; }

    @SuppressWarnings("unchecked")
    private void resize() {
        LinkedList<Entry<K, V>>[] old = buckets;
        buckets = new LinkedList[old.length * 2];
        for (LinkedList<Entry<K, V>> list : old) {
            if (list == null) continue;
            for (Entry<K, V> e : list) {
                int i = index(e.key, buckets.length);
                if (buckets[i] == null) buckets[i] = new LinkedList<>();
                buckets[i].add(e);
            }
        }
    }

    private boolean equal(Object a, Object b) { return a == null ? b == null : a.equals(b); }

    public static void main(String[] args) {
        CustomHashMap<String, Integer> m = new CustomHashMap<>();
        m.put("apple", 1); m.put("banana", 2); m.put("apple", 10);
        System.out.println(m.get("apple"));
        System.out.println(m.get("banana"));
        System.out.println(m.remove("banana"));
        System.out.println(m.get("banana"));
        for (int i = 0; i < 100; i++) m.put("k" + i, i);
        System.out.println(m.size() + " " + m.get("k57"));
    }
}
