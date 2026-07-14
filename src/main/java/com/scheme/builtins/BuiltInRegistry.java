package com.scheme.builtins;

import com.scheme.environment.Environment;

/**
 * Registry that registers all built-in procedures into the global environment.
 */
public class BuiltInRegistry {

    public static void registerAll(Environment env) {
        env.initCommon();
        ArithmeticBuiltins.register(env);
        ComparisonBuiltins.register(env);
        TypeCheckBuiltins.register(env);
        ListBuiltins.register(env);
        HigherOrderBuiltins.register(env);
        IOBuiltins.register(env);
        MathBuiltins.register(env);
    }
}
