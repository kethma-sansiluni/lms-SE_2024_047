package lms.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

public class Repository<T> {
    private final Map<String, T> store = new LinkedHashMap<>();
    private final Function<T, String> idOf;

    public Repository(Function<T, String> idOf) {
        this.idOf = idOf;
    }

    public void add(T item) {
        String id = idOf.apply(item);
        if (store.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate id: '" + id + "'");
        }
        store.put(id, item);
    }

    public Optional<T> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    public boolean exists(String id) {
        return store.containsKey(id);
    }

    public List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    public List<T> search(Predicate<T> filter) {
        return store.values().stream()
                .filter(filter)
                .toList();
    }

    public int size() {
        return store.size();
    }
}