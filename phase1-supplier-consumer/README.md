# Phase 1 — The Warehouse Opens: `Supplier<T>` and `Consumer<T>`

**No Predicate. No Function. No Streams yet.**

Just two workers. One who fetches. One who handles.

---

## The Question This Phase Answers

> What is a functional interface? What is `Supplier<T>`? What is `Consumer<T>`? And why does it matter that I use the right one instead of writing a `Runnable` or a void-returning `Function`?

Everything in Phases 2, 3, and 4 builds on these two. If you understand what "produces nothing, returns T" and "takes T, returns nothing" mean — everything else is variation and composition.

---

## The ShopFlow Story

Day one at ShopFlow. The warehouse has just opened.

Before a single order can be processed, the system needs two workers:

1. **The Fetcher** — walks into the back-room database, picks an order, brings it out. Nobody gives the fetcher anything. The fetcher just *produces* an order.

2. **The Handler** — receives a finished order and does something with it (logs it, emails it, writes it to a file). The handler takes the order and *returns nothing* — it just handles the side effect.

These two roles map precisely to:

```
Fetcher  →  Supplier<T>   — produces T from nothing
Handler  →  Consumer<T>   — takes T, produces nothing
```

---

## The Two Most Important Lines in Java Functional Programming

```java
@FunctionalInterface
public interface Supplier<T> {
    T get();
}

@FunctionalInterface
public interface Consumer<T> {
    void accept(T t);
}
```

Read these carefully. There are only two differences between them:

| | Supplier | Consumer |
|---|---|---|
| Takes | Nothing | T |
| Returns | T | void (nothing) |
| Direction of data flow | Outward — produces | Inward — consumes |

---

## What `@FunctionalInterface` Actually Does

`@FunctionalInterface` is just an annotation that tells the compiler:
*"This interface is supposed to have exactly one abstract method. If someone accidentally adds a second one, refuse to compile."*

It is a **guard rail**, not the definition. An interface with one abstract method IS a functional interface whether or not it has the annotation. The annotation just makes the contract explicit and enforced.

You will see this in Section 2 of `Phase1Runner`.

---

## Experiment 1 — Run the Phase 1 Code

```bash
cd shopflow
mvn compile
mvn exec:java -Dexec.mainClass="com.shopflow.phase1.Phase1Runner"
```

Read each section's output alongside the corresponding code in `Phase1Runner.java`.

---

## Experiment 2 — Add Your Own @FunctionalInterface

After running, go to `Phase1Runner.java` and find the `OrderFetcher` interface (Section 2).

**Try adding a second abstract method:**

```java
@FunctionalInterface
interface OrderFetcher {
    Order fetch();
    Order fetchByPriority();  // ← add this line
}
```

**What happens?** The compiler will refuse: *"Invalid '@FunctionalInterface' annotation; OrderFetcher is not a functional interface."*

Then remove it and add a `default` method instead:

```java
@FunctionalInterface
interface OrderFetcher {
    Order fetch();
    default void printFetched() {
        System.out.println("Fetched: " + fetch());
    }
}
```

**What happens?** It compiles fine. `default` methods do not count — only `abstract` methods count toward the one-method rule.

---

## Experiment 3 — See Lazy Evaluation in Action

Find the `section3_DiscoverSupplier()` method. Look at the `lazyOrder` supplier:

```java
Supplier<Order> lazyOrder = () -> {
    System.out.println("[lazy] Computing order now...");
    return Order.sample("ORD-LAZY", 75.00, "99 Lazy Lane");
};

System.out.println("Supplier created. Nothing has been computed yet.");
System.out.println("Calling .get() now...");
Order lazy = lazyOrder.get();
```

**Observe:** The "Computing order now..." message only appears when `.get()` is called — not when the lambda is assigned to the variable. The lambda body is *deferred*.

This is why `Optional.orElseGet(Supplier)` is more efficient than `Optional.orElse(value)` when the default value is expensive to compute:

```java
// orElse ALWAYS evaluates the default, even if Optional has a value:
Optional<Order> order = Optional.ofNullable(findOrder());
Order result = order.orElse(fetchExpensiveDefault());  // fetchExpensiveDefault() ALWAYS runs

// orElseGet uses a Supplier — the default is only computed if needed:
Order result2 = order.orElseGet(() -> fetchExpensiveDefault());  // only runs if order is empty
```

---

## Experiment 4 — Chain Consumers

Find `section6_ChainConsumersWithAndThen()`. It chains three consumers:

```java
Consumer<Order> fullHandling = log.andThen(audit).andThen(email);
```

**Question:** What happens if `audit` throws an exception? Does `email` still run?

**Answer:** No. `andThen` runs left to right. If any consumer in the chain throws, the rest are skipped. The exception propagates to the caller.

Try it — add `Consumer<Order> explosion = o -> { throw new RuntimeException("BOOM"); };` and insert it between `audit` and `email`.

---

## What You Should Take Away from Phase 1

| Question | Answer |
|----------|--------|
| What is a functional interface? | An interface with exactly one abstract method |
| What does `@FunctionalInterface` do? | Enforces at compile time that only one abstract method exists |
| When do I use `Supplier<T>`? | When I need to **produce** a value without taking any input |
| When do I use `Consumer<T>`? | When I need to **handle** a value and return nothing |
| How do I chain consumers? | `.andThen()` — runs them left to right |
| What does lazy evaluation mean? | The Supplier body doesn't run until `.get()` is called |

---

## ⚠ Common Mistakes in Phase 1

### Mistake 1 — Using `Function<T, Void>` when you should use `Consumer<T>`

```java
// WRONG — forces you to return null and the caller must handle it
Function<Order, Void> log = order -> {
    System.out.println(order);
    return null;  // ← painful and misleading
};

// RIGHT — void return signals "this exists only for the side effect"
Consumer<Order> log = order -> System.out.println(order);
```

`Function<T, Void>` compiles (capital V `Void` is a class) but it is never the right choice. If your lambda returns nothing useful, use `Consumer`.

---

### Mistake 2 — Calling `.get()` immediately, defeating lazy evaluation

```java
// WRONG — order is computed right now; you're passing a value, not a computation
Order order = expensiveOrderFetcher.get();
processLater(order);          // passes the already-computed order

// RIGHT — pass the Supplier itself; computation deferred until needed
processLater(expensiveOrderFetcher);  // the method calls .get() only if it needs to
```

If a method parameter is a `Supplier<T>`, pass the supplier — not the result of calling it.

---

### Mistake 3 — Thinking `Consumer.andThen()` combines return values

`andThen()` on Consumer does NOT collect return values (there are none). It only chains **side effects** in order. The input object is passed unchanged to each consumer. No consumer can modify what the next one receives.

---

## Before Moving to Phase 2

Make sure you can answer these without looking:

1. `Supplier<T>` has one abstract method. What is its signature?
2. `Consumer<T>` has one abstract method. What is its signature?
3. Write a `Supplier<String>` that returns `"ShopFlow"`.
4. Write a `Consumer<String>` that prints its input in uppercase.
5. What is the difference between `Optional.orElse(value)` and `Optional.orElseGet(Supplier)`?

Once you can answer all five, you are ready for Phase 2.

