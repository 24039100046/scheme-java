package com.scheme.evaluator;

import com.scheme.environment.Environment;
import com.scheme.lexer.Lexer;
import com.scheme.lexer.Token;
import com.scheme.parser.Parser;
import com.scheme.types.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Core evaluator: traverses the AST and evaluates expressions
 * according to Scheme semantics.
 */
public class Evaluator {

    /**
     * Evaluate an expression in the given environment.
     */
    public Value eval(Value expr, Environment env) {
        if (expr instanceof IntegerValue
                || expr instanceof FloatValue
                || expr instanceof StringValue
                || expr instanceof BooleanValue
                || expr instanceof ProcedureValue) {
            return expr;
        }

        if (expr instanceof SymbolValue sym) {
            return env.lookup(sym.name());
        }

        if (expr instanceof NilValue) {
            return expr;
        }

        if (expr instanceof PairValue pair) {
            return evalPair(pair, env);
        }

        throw new EvalException("Cannot evaluate: " + expr);
    }

    /**
     * Evaluate a pair (list expression). Could be a special form or function call.
     */
    private Value evalPair(PairValue pair, Environment env) {
        Value car = pair.car();

        // Special forms are identified by symbol in car position
        if (car instanceof SymbolValue sym) {
            return switch (sym.name()) {
                case "define"   -> evalDefine(pair.cdr(), env);
                case "lambda"   -> evalLambda(pair.cdr(), env);
                case "mu"       -> evalMu(pair.cdr());
                case "if"       -> evalIf(pair.cdr(), env);
                case "cond"     -> evalCond(pair.cdr(), env);
                case "and"      -> evalAnd(pair.cdr(), env);
                case "or"       -> evalOr(pair.cdr(), env);
                case "let"      -> evalLet(pair.cdr(), env);
                case "quote"    -> evalQuote(pair.cdr());
                case "quasiquote" -> evalQuasiquote(pair.cdr(), env);
                case "begin"    -> evalBegin(pair.cdr(), env);
                case "set!"     -> evalSet(pair.cdr(), env);
                default         -> evalApplication(pair, env);
            };
        }

        // Not a symbol in car position -> evaluate as function application
        return evalApplication(pair, env);
    }

    // ==================== Special Forms ====================

    /**
     * (define var expr)
     * (define (name params...) body...)
     */
    private Value evalDefine(Value args, Environment env) {
        if (!(args instanceof PairValue pair)) {
            throw new EvalException("define: bad syntax");
        }

        Value first = pair.car();
        if (first instanceof SymbolValue sym) {
            // (define var expr)
            Value val = eval(pair.cdr() instanceof PairValue p ? p.car() : NilValue.INSTANCE, env);
            env.define(sym.name(), val);
            return sym;
        } else if (first instanceof PairValue funcDef) {
            // (define (name params...) body...)
            Value name = funcDef.car();
            if (!(name instanceof SymbolValue nameSym)) {
                throw new EvalException("define: not a function name");
            }
            Value params = funcDef.cdr();
            // body = everything after the function definition
            Value body = pair.cdr();
            if (body instanceof NilValue) {
                body = NilValue.INSTANCE;
            } else if (body instanceof PairValue bp && bp.length() == 1) {
                body = bp.car();
            } else {
                // Wrap multiple body expressions in begin
                body = new PairValue(new SymbolValue("begin"), body);
            }
            Value lambda = new PairValue(new SymbolValue("lambda"),
                    new PairValue(params, new PairValue(body, NilValue.INSTANCE)));
            Value proc = eval(lambda, env);
            env.define(nameSym.name(), proc);
            return nameSym;
        } else {
            throw new EvalException("define: bad syntax");
        }
    }

    /**
     * (lambda (params...) body...)
     */
    private Value evalLambda(Value args, Environment env) {
        if (!(args instanceof PairValue pair)) {
            throw new EvalException("lambda: missing parameter list");
        }
        Value params = pair.car();
        Value body = pair.cdr();
        if (body instanceof NilValue) {
            body = NilValue.INSTANCE;
        } else if (body instanceof PairValue bp && bp.length() == 1) {
            body = bp.car();
        } else {
            body = new PairValue(new SymbolValue("begin"), body);
        }
        return new ProcedureValue.Lambda(params, body, env);
    }

    /**
     * (mu (params...) body...) — dynamic scoping
     */
    private Value evalMu(Value args) {
        if (!(args instanceof PairValue pair)) {
            throw new EvalException("mu: missing parameter list");
        }
        Value params = pair.car();
        Value body = pair.cdr();
        if (body instanceof NilValue) {
            body = NilValue.INSTANCE;
        } else if (body instanceof PairValue bp && bp.length() == 1) {
            body = bp.car();
        } else {
            body = new PairValue(new SymbolValue("begin"), body);
        }
        return new ProcedureValue.Mu(params, body);
    }

    /**
     * (if test consequent [alternative])
     */
    private Value evalIf(Value args, Environment env) {
        if (!(args instanceof PairValue pair)) {
            throw new EvalException("if: bad syntax");
        }
        Value test = eval(pair.car(), env);
        Value rest = pair.cdr();

        if (test.isTruthy()) {
            // consequent
            if (rest instanceof PairValue rp) {
                return eval(rp.car(), env);
            }
            throw new EvalException("if: missing consequent");
        } else {
            // alternative
            if (rest instanceof PairValue rp) {
                Value alt = rp.cdr();
                if (alt instanceof PairValue ap) {
                    return eval(ap.car(), env);
                }
            }
            return NilValue.INSTANCE; // unspecified if no alternative
        }
    }

    /**
     * (cond (test expr...) ...)
     * (cond (else expr...))
     */
    private Value evalCond(Value args, Environment env) {
        Value current = args;
        while (current instanceof PairValue pair) {
            Value clause = pair.car();
            if (!(clause instanceof PairValue cp)) {
                throw new EvalException("cond: bad clause");
            }

            Value test = cp.car();
            Value body = cp.cdr();

            // Check for else clause
            if (test instanceof SymbolValue sym && sym.name().equals("else")) {
                return body instanceof NilValue ? BooleanValue.of(true) : evalBody(body, env);
            }

            Value result = eval(test, env);
            if (result.isTruthy()) {
                // R5RS: if no expressions after test, return test value
                if (body instanceof NilValue) {
                    return result;
                }
                return evalBody(body, env);
            }

            current = pair.cdr();
        }
        return NilValue.INSTANCE; // no clause matched
    }

    /**
     * Evaluate a body (sequence of expressions), returning the last value.
     */
    private Value evalBody(Value body, Environment env) {
        if (body instanceof NilValue) {
            return NilValue.INSTANCE;
        }
        if (body instanceof PairValue bp) {
            if (bp.length() == 1) {
                return eval(bp.car(), env);
            }
            // Multiple expressions: wrap in begin
            return evalBegin(body, env);
        }
        return eval(body, env);
    }

    /**
     * (and expr...) — short-circuit evaluation
     */
    private Value evalAnd(Value args, Environment env) {
        if (args instanceof NilValue) {
            return BooleanValue.of(true);
        }
        Value current = args;
        Value last = BooleanValue.of(true);
        while (current instanceof PairValue pair) {
            last = eval(pair.car(), env);
            if (!last.isTruthy()) {
                return last;  // R5RS: return the actual falsy value, not just #f
            }
            current = pair.cdr();
        }
        return last;
    }

    /**
     * (or expr...) — short-circuit evaluation
     */
    private Value evalOr(Value args, Environment env) {
        if (args instanceof NilValue) {
            return BooleanValue.of(false);
        }
        Value current = args;
        Value last = BooleanValue.of(false);
        while (current instanceof PairValue pair) {
            last = eval(pair.car(), env);
            if (last.isTruthy()) {
                return last;
            }
            current = pair.cdr();
        }
        return last;  // R5RS: return the last expression's value
    }

    /**
     * (let ((var val) ...) body...)
     * Transforms to: ((lambda (vars...) body...) vals...)
     */
    private Value evalLet(Value args, Environment env) {
        if (!(args instanceof PairValue pair)) {
            throw new EvalException("let: bad syntax");
        }

        Value bindings = pair.car();
        Value body = pair.cdr();

        // Extract variable names and values from bindings
        java.util.ArrayList<String> varNames = new java.util.ArrayList<>();
        java.util.ArrayList<Value> varValues = new java.util.ArrayList<>();

        Value current = bindings;
        while (current instanceof PairValue bp) {
            Value binding = bp.car();
            if (!(binding instanceof PairValue bd)) {
                throw new EvalException("let: bad binding");
            }
            Value name = bd.car();
            if (!(name instanceof SymbolValue ns)) {
                throw new EvalException("let: not a variable name: " + name);
            }
            Value valExpr = bd.cdr();
            if (!(valExpr instanceof PairValue vp)) {
                throw new EvalException("let: bad binding: missing value");
            }
            varNames.add(ns.name());
            varValues.add(eval(vp.car(), env));
            current = bp.cdr();
        }

        // Create lambda params list
        Value lambdaParams = NilValue.INSTANCE;
        for (int i = varNames.size() - 1; i >= 0; i--) {
            lambdaParams = new PairValue(new SymbolValue(varNames.get(i)), lambdaParams);
        }

        // Create lambda body
        Value lambdaBody;
        if (body instanceof NilValue) {
            lambdaBody = NilValue.INSTANCE;
        } else if (body instanceof PairValue bdp && bdp.length() == 1) {
            lambdaBody = bdp.car();
        } else {
            lambdaBody = new PairValue(new SymbolValue("begin"), body);
        }

        // Build the lambda
        Value lambda = new PairValue(new SymbolValue("lambda"),
                new PairValue(lambdaParams, new PairValue(lambdaBody, NilValue.INSTANCE)));
        Value proc = eval(lambda, env);

        // Create args list
        Value procArgs = NilValue.INSTANCE;
        for (int i = varValues.size() - 1; i >= 0; i--) {
            procArgs = new PairValue(varValues.get(i), procArgs);
        }

        // Call the lambda with the values
        if (proc instanceof ProcedureValue pv) {
            return apply(pv, procArgs, env);
        }
        throw new EvalException("let: not a procedure");
    }

    /**
     * (quote expr) — returns expr unevaluated
     */
    private Value evalQuote(Value args) {
        if (args instanceof PairValue pair) {
            return pair.car();
        }
        throw new EvalException("quote: bad syntax");
    }

    /**
     * (quasiquote expr) — like quote but unquote evaluates
     */
    private Value evalQuasiquote(Value args, Environment env) {
        if (args instanceof PairValue pair) {
            return quasiquoteExpand(pair.car(), env);
        }
        throw new EvalException("quasiquote: bad syntax");
    }

    /**
     * Recursive quasiquote expansion.
     */
    private Value quasiquoteExpand(Value expr, Environment env) {
        if (!(expr instanceof PairValue pair)) {
            // Non-pair: return as-is (quoted)
            return expr;
        }

        Value car = pair.car();

        // (unquote expr) -> evaluate expr
        if (car instanceof SymbolValue sym && sym.name().equals("unquote")) {
            Value rest = pair.cdr();
            if (rest instanceof PairValue rp) {
                return eval(rp.car(), env);
            }
            throw new EvalException("unquote: bad syntax");
        }

        // (unquote-splicing expr) -> error outside list context (handled in recursion)
        if (car instanceof SymbolValue sym && sym.name().equals("unquote-splicing")) {
            throw new EvalException("unquote-splicing: not in list context");
        }

        // If car is a pair, check for (unquote-splicing ...)
        if (car instanceof PairValue carp) {
            Value carCar = carp.car();
            if (carCar instanceof SymbolValue sc && sc.name().equals("unquote-splicing")) {
                // ((unquote-splicing expr) . rest)
                Value spliceExpr = carp.cdr();
                if (!(spliceExpr instanceof PairValue sep)) {
                    throw new EvalException("unquote-splicing: bad syntax");
                }
                Value spliced = eval(sep.car(), env);
                Value restExpanded = quasiquoteExpand(pair.cdr(), env);

                // Append spliced list to rest
                return appendValues(spliced, restExpanded);
            }
        }

        // Normal pair: recursively process
        Value expandedCar = quasiquoteExpand(car, env);
        Value expandedCdr = quasiquoteExpand(pair.cdr(), env);
        return new PairValue(expandedCar, expandedCdr);
    }

    /**
     * Append two lists (used for unquote-splicing).
     */
    private Value appendValues(Value a, Value b) {
        if (a instanceof NilValue) return b;
        if (!(a instanceof PairValue ap)) {
            return new PairValue(a, b);
        }

        // Build the list
        List<Value> elements = new ArrayList<>();
        Value current = a;
        while (current instanceof PairValue cp) {
            elements.add(cp.car());
            current = cp.cdr();
        }
        // improper list tail
        Value tail = b;
        if (!(current instanceof NilValue)) {
            // This shouldn't happen for unquote-splicing, but handle gracefully
            elements.add(current);
        }

        Value result = tail;
        for (int i = elements.size() - 1; i >= 0; i--) {
            result = new PairValue(elements.get(i), result);
        }
        return result;
    }

    /**
     * (begin expr...)
     */
    private Value evalBegin(Value args, Environment env) {
        if (args instanceof NilValue) {
            return NilValue.INSTANCE;
        }
        Value current = args;
        Value last = NilValue.INSTANCE;
        while (current instanceof PairValue pair) {
            last = eval(pair.car(), env);
            current = pair.cdr();
        }
        return last;
    }

    /**
     * (set! var expr)
     */
    private Value evalSet(Value args, Environment env) {
        if (!(args instanceof PairValue pair)) {
            throw new EvalException("set!: bad syntax");
        }
        Value nameVal = pair.car();
        if (!(nameVal instanceof SymbolValue sym)) {
            throw new EvalException("set!: not a symbol");
        }
        Value rest = pair.cdr();
        if (!(rest instanceof PairValue rp)) {
            throw new EvalException("set!: missing value");
        }
        Value val = eval(rp.car(), env);
        env.set(sym.name(), val);
        return val;
    }

    // ==================== Function Application ====================

    /**
     * Evaluate a function application: (operator operand...)
     */
    private Value evalApplication(PairValue expr, Environment env) {
        // Evaluate operator first, then operands left-to-right
        Value op = eval(expr.car(), env);
        Value args = evalArgs(expr.cdr(), env);

        if (op instanceof ProcedureValue proc) {
            return apply(proc, args, env);
        }

        throw new EvalException("Not a procedure: " + op);
    }

    /**
     * Apply a procedure to arguments. Public for use by builtins (e.g., map/filter/reduce).
     */
    public Value apply(ProcedureValue proc, Value args, Environment callEnv) {
        if (proc instanceof ProcedureValue.BuiltIn bi) {
            return bi.apply(args);
        } else if (proc instanceof ProcedureValue.Lambda lam) {
            return applyLambda(lam, args);
        } else if (proc instanceof ProcedureValue.Mu mu) {
            return applyMu(mu, args, callEnv);
        }
        throw new EvalException("Unknown procedure type");
    }

    /**
     * Apply a lexically-scoped lambda.
     */
    private Value applyLambda(ProcedureValue.Lambda lam, Value args) {
        Environment newEnv = new Environment(lam.env());
        bindParams(lam.params(), args, newEnv);
        return eval(lam.body(), newEnv);
    }

    /**
     * Apply a dynamically-scoped mu. Uses the caller's environment!
     */
    private Value applyMu(ProcedureValue.Mu mu, Value args, Environment callEnv) {
        Environment newEnv = new Environment(callEnv);
        bindParams(mu.params(), args, newEnv);
        return eval(mu.body(), newEnv);
    }

    /**
     * Bind formal parameters to actual arguments in an environment.
     */
    private void bindParams(Value params, Value args, Environment env) {
        if (params == null && !(args instanceof PairValue)) {
            return;
        }

        if (params instanceof NilValue) {
            if (args instanceof NilValue) return;
            throw new EvalException("Too many arguments");
        }

        if (params instanceof SymbolValue sym) {
            // Variadic: bind all remaining args to this symbol as a list
            env.define(sym.name(), args);
            return;
        }

        Value pCurrent = params;
        Value aCurrent = args;

        while (pCurrent instanceof PairValue pp) {
            Value param = pp.car();

            if (param instanceof SymbolValue psym) {
                if (aCurrent instanceof PairValue ap) {
                    env.define(psym.name(), ap.car());
                    aCurrent = ap.cdr();
                } else if (aCurrent instanceof NilValue) {
                    throw new EvalException("Too few arguments");
                } else {
                    throw new EvalException("Invalid argument list");
                }
            } else {
                throw new EvalException("Invalid parameter: " + param);
            }

            pCurrent = pp.cdr();
        }

        // Check if params was a dotted pair (variadic)
        if (pCurrent instanceof SymbolValue sym) {
            // Remaining args bound to this symbol
            env.define(sym.name(), aCurrent);
        } else if (pCurrent instanceof NilValue) {
            if (!(aCurrent instanceof NilValue)) {
                throw new EvalException("Too many arguments");
            }
        }
    }

    /**
     * Evaluate arguments left-to-right, returning a proper list.
     */
    private Value evalArgs(Value args, Environment env) {
        if (args instanceof NilValue) {
            return NilValue.INSTANCE;
        }

        // Collect evaluated arguments
        List<Value> evalArgs = new ArrayList<>();
        Value current = args;
        while (current instanceof PairValue pair) {
            evalArgs.add(eval(pair.car(), env));
            current = pair.cdr();
        }

        // Build PairValue list right-to-left
        Value result = NilValue.INSTANCE;
        for (int i = evalArgs.size() - 1; i >= 0; i--) {
            result = new PairValue(evalArgs.get(i), result);
        }
        return result;
    }

    // ==================== Source-Level Evaluation ====================

    /**
     * Parse and evaluate a scheme source string. Returns the value of the last expression.
     */
    public Value evaluateSource(String source, Environment env) {
        Lexer lexer = new Lexer(source);
        List<Token> tokens = lexer.tokenize();
        Parser parser = new Parser(tokens);
        List<Value> exprs = parser.parseAll();
        Value last = NilValue.INSTANCE;
        for (Value expr : exprs) {
            last = eval(expr, env);
        }
        return last;
    }

    // ==================== Exception ====================

    public static class EvalException extends RuntimeException {
        public EvalException(String message) {
            super("Evaluation error: " + message);
        }
    }
}
