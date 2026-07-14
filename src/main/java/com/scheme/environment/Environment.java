package com.scheme.environment;

import com.scheme.types.BooleanValue;
import com.scheme.types.NilValue;
import com.scheme.types.Value;

import java.util.HashMap;
import java.util.Map;

/**
 * Environment: frame-based chain supporting lexical scoping.
 * Each environment has a Map of bindings and a parent reference.
 * Lookup traverses the chain; define adds to the current frame;
 * set! modifies an existing binding in the chain.
 */
public class Environment {
    private final Map<String, Value> bindings;
    private final Environment parent;

    public Environment(Environment parent) {
        this.bindings = new HashMap<>();
        this.parent = parent;
    }

    public Environment() {
        this(null);
    }

    /**
     * Look up a symbol, traversing the parent chain.
     */
    public Value lookup(String name) {
        Value v = bindings.get(name);
        if (v != null) {
            return v;
        }
        if (parent != null) {
            return parent.lookup(name);
        }
        throw new EnvironmentException("Unbound variable: " + name);
    }

    /**
     * Define a binding in the current frame.
     */
    public void define(String name, Value value) {
        bindings.put(name, value);
    }

    /**
     * Set an existing binding (set! semantics), traversing parent chain.
     */
    public void set(String name, Value value) {
        if (bindings.containsKey(name)) {
            bindings.put(name, value);
            return;
        }
        if (parent != null) {
            parent.set(name, value);
            return;
        }
        throw new EnvironmentException("Cannot set! unbound variable: " + name);
    }

    /**
     * Check if a symbol exists in any frame.
     */
    public boolean isDefined(String name) {
        if (bindings.containsKey(name)) return true;
        return parent != null && parent.isDefined(name);
    }

    public Environment getParent() {
        return parent;
    }

    /**
     * Pre-populate the environment with common bindings (e.g., nil = '()).
     */
    public void initCommon() {
        define("nil", NilValue.INSTANCE);
        define("#t", BooleanValue.of(true));
        define("#f", BooleanValue.of(false));
    }

    public static class EnvironmentException extends RuntimeException {
        public EnvironmentException(String message) {
            super("Environment error: " + message);
        }
    }
}
