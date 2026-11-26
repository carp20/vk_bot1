package com.carp2.state;

import java.util.HashMap;
import java.util.Map;

public class UserContext {
    private final Map<String, Object> data;

    public UserContext(Map<String, Object> data) {
        this.data = data != null ? new HashMap<>(data) : new HashMap<>();
    }

    public static UserContext empty() { return new UserContext(null); }

    /** Иммутабельный put — возвращает новый контекст. */
    public UserContext put(String key, Object value) {
        Map<String, Object> copy = new HashMap<>(data);
        copy.put(key, value);
        return new UserContext(copy);
    }

    public Object get(String key) { return data.get(key); }

    public String getString(String key) {
        Object v = data.get(key);
        return v == null ? null : v.toString();
    }

    public Double getDouble(String key) {
        Object v = data.get(key);
        if (v == null) return null;
        if (v instanceof Number n) return n.doubleValue();
        try { return Double.parseDouble(v.toString()); } catch (NumberFormatException e) { return null; }
    }

    public Long getLong(String key) {
        Object v = data.get(key);
        if (v == null) return null;
        if (v instanceof Number n) return n.longValue();
        try { return Long.parseLong(v.toString()); } catch (NumberFormatException e) { return null; }
    }

    public boolean has(String key) { return data.containsKey(key); }

    public Map<String, Object> asMap() { return data; }
}