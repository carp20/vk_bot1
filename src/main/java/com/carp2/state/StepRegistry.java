package com.carp2.state;

import java.util.HashMap;
import java.util.Map;
import com.carp2.flows.FlowIds;

public class StepRegistry {
    private final Map<String, Step> steps = new HashMap<>();

    public void register(Step step) {
        if (steps.put(step.id(), step) != null) {
            throw new IllegalStateException("Duplicate step id: " + step.id());
        }
    }

    /** Возвращает шаг или IDLE-заглушку, если шаг удалён из кода. */
    public Step get(String id) {
        Step s = steps.get(id);
        if (s == null) {
            System.err.println("Unknown step id in DB: " + id + " -> fallback to idle");
            return steps.get(FlowIds.IDLE);
        }
        return s;
    }

    public boolean contains(String id) { return steps.containsKey(id); }
}