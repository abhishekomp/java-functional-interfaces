# Phase 3 — The Conveyor Belt: `Function<T, R>`

**No producing. No testing. Just transforming.**

---

## The Question This Phase Answers

> What is `Function<T, R>` and how is it different from the methods I already write? What does `.andThen()` do and why is it so useful? What are `UnaryOperator` and `BiFunction`?

---

## The ShopFlow Story

Orders have passed the quality gate. Now they move onto the **conveyor belt** — an assembly line where each station transforms the order into something new.

Station 1: Normalise the address — takes a raw address `String`, returns a clean `String`
Station 2: Mark the order as PROCESSING — takes an `Order`, returns an updated `Order`
Station 3: Generate a receipt — takes an `Order`, returns a `Receipt`
Station 4: Generate a shipping label — takes an `Order`, returns a `ShippingLabel`

Each station takes one thing in and gives one thing out. That is `Function<T, R>`.

```java
@FunctionalInterface
public interface Function<T, R> {
    R apply(T t);
}
```

---

## The Crucial Difference Between Function and the Others

| Interface | Takes | Returns | Verb |
|-----------|-------|---------|------|
| `Supplier<T>` | Nothing | T | *produces* |
| `Consumer<T>` | T | void | *consumes* |
| `Predicate<T>` | T | boolean | *tests* |
| `Function<T,R>` | T | R | **transforms** |

`Function` is the only one that takes something **and** returns something **different** (or the same type transformed).

---

## The Power of `.andThen()` — Building a Pipeline

`.andThen(Function<R, V> after)` returns a new function that:
1. Applies `this` function first
2. Applies `after` to the result

```
Input  →  [this function]  →  intermediate  →  [after function]  →  Output
```

This lets you build a transformation pipeline as a single value:

```java
Function<String, String> trim         = String::trim;
Function<String, String> toUpper      = String::toUpperCase;
Function<String, String> removeCommas = s -> s.replace(",", "");

// Build a pipeline — evaluated left to right
Function<String, String> normalise = trim.andThen(toUpper).andThen(removeCommas);

normalise.apply("  42 baker street, london  ");
// Step 1: trim    → "42 baker street, london"
// Step 2: toUpper → "42 BAKER STREET, LONDON"
// Step 3: remove  → "42 BAKER STREET LONDON"
```

---

## Cross-Type Chaining

The type must match at each step — the compiler enforces this.

```java
Function<Order, Receipt>  toReceipt  = Receipt::from;
Function<Receipt, String> toSummary  = Receipt::summary;

// Chain them — Order → Receipt → String
Function<Order, String> orderToSummary = toReceipt.andThen(toSummary);

// The compiler knows: Function<Order, Receipt>.andThen(Function<Receipt, String>)
//                      produces a Function<Order, String>
```

If you tried to chain something incompatible — say `Function<Order, Receipt>.andThen(Function<String, ...>)` — the compiler refuses immediately.

---

## `andThen()` vs `compose()` — The Diagram

```
f = "trim"     g = "toUpper"

f.andThen(g):    input → [trim] → [toUpper] → output    (left to right, natural)
g.compose(f):    input → [trim] → [toUpper] → output    (same result, right to left framing)
```

`f.andThen(g)` ≡ `g.compose(f)` — same result, different perspective.

**Rule of thumb:** Always use `.andThen()`. It reads left to right, which matches how English describes a pipeline.

---

## The Specialisations

### `UnaryOperator<T>` — Input and Output are the Same Type

```java
// These are equivalent:
Function<String, String>  f1 = s -> s.toUpperCase();
UnaryOperator<String>     u1 = s -> s.toUpperCase();

// UnaryOperator<T> signals intent: "this transforms within the same type"
UnaryOperator<Order> markShipped = order -> order.withStatus(OrderStatus.SHIPPED);
```

`List.replaceAll(UnaryOperator)` is the classic use: it replaces every element with a transformed version.

### `BiFunction<T, U, R>` — Two Inputs

```java
BiFunction<Order, Double, Order> applyDiscount = (order, percent) -> {
    double newAmount = order.amount() * (1.0 - percent / 100.0);
    return new Order(order.id(), order.customerId(), newAmount, order.address(), order.status());
};

Order discounted = applyDiscount.apply(order, 20.0);  // 20% off
```

### `Function.identity()` — The No-Op

```java
Function<Order, Order> passThrough = Function.identity();
// Equivalent to: order -> order
// Useful when an API requires a Function but you want no transformation.
```

---

## Experiment 1 — Run Phase 3

```bash
cd shopflow
mvn exec:java -Dexec.mainClass="com.shopflow.phase3.Phase3Runner"
```

Pay close attention to Section 3 (andThen chaining) and Section 8 (real conveyor belt). In Section 8, observe that the pipeline is built **once** and applied to every order in the list — the same composed function, reused.

---

## Experiment 2 — Feel the Type Safety

Open `Phase3Runner.java`. In Section 3, find:

```java
Function<Order, Receipt>  toReceipt  = Receipt::from;
Function<Receipt, String> toSummary  = Receipt::summary;

Function<Order, String> orderToSummary = toReceipt.andThen(toSummary);
```

Try replacing `toSummary` with a `Function<ShippingLabel, String>` and chaining it:

```java
Function<ShippingLabel, String> labelToString = ShippingLabel::toString;
Function<Order, String> broken = toReceipt.andThen(labelToString);  // ← compile error
```

The compiler tells you: `Receipt` is not `ShippingLabel`. The mismatch is caught immediately.

---

## Experiment 3 — The Address Normalisation Pipeline

Find Section 8 and look at this:

```java
Function<String, String> normalise = ((UnaryOperator<String>) String::trim)
        .andThen(String::toUpperCase)
        .andThen(s -> s.replaceAll("\\s+", " "));
```

Add a fourth step: append `", UK"` to every address:

```java
.andThen(s -> s + ", UK");
```

Run it again. Observe that adding one step to the pipeline requires only one line change — not touching any of the existing steps.

---

## Experiment 4 — andThen vs compose

In Section 4, both produce the same result for `trim.andThen(toUpper)` and `toUpper.compose(trim)`.

Now try a non-commutative pair where order matters:

```java
Function<Integer, Integer> times2    = n -> n * 2;
Function<Integer, Integer> plus10    = n -> n + 10;

// (7 * 2) + 10 = 24
int result1 = times2.andThen(plus10).apply(7);

// (7 + 10) * 2 = 34
int result2 = times2.compose(plus10).apply(7);
```

`times2.compose(plus10)` means: "apply plus10 first, then times2". The framing flips.
`times2.andThen(plus10)` means: "apply times2 first, then plus10". Natural reading order.

---

## What You Should Take Away from Phase 3

| Question | Answer |
|----------|--------|
| What is `Function<T, R>.apply(T t)`? | Takes T, returns R |
| What does `.andThen(g)` do? | Runs `this` function, then `g` on the result |
| What does `.compose(g)` do? | Runs `g` first, then `this` function |
| When do I use `UnaryOperator<T>`? | When input and output are the same type |
| What is `BiFunction<T, U, R>`? | Two inputs, one output |
| What is `Function.identity()`? | Returns its input unchanged |

---

## ⚠ Common Mistakes in Phase 3

### Mistake 1 — Using `Function<T, R>` for side effects (should be `Consumer`)

```java
// WRONG — returns a meaningless value just to satisfy Function's signature:
Function<Order, String> saveOrder = order -> {
    database.save(order);
    return "saved";   // caller must receive and discard this
};

// RIGHT — Consumer signals "this is a side effect, nothing to unwrap":
Consumer<Order> saveOrder = order -> database.save(order);
```

The return type is information to the reader: if it's `void`, use `Consumer`.

---

### Mistake 2 — Confusing `andThen` and `compose` direction

```java
Function<Integer, Integer> times2 = n -> n * 2;
Function<Integer, Integer> plus10 = n -> n + 10;

times2.andThen(plus10).apply(5);   // (5 * 2) + 10 = 20  ← times2 FIRST
times2.compose(plus10).apply(5);   // (5 + 10) * 2 = 30  ← plus10 FIRST (compose reverses!)
```

**Rule:** Always use `andThen`. It reads left to right. Only use `compose` if you are a mathematician and you intentionally want right-to-left notation.

---

### Mistake 3 — Using `Function<T, T>` when `UnaryOperator<T>` is more expressive

```java
// WORKS but verbose:
Function<String, String> trim = String::trim;

// BETTER — UnaryOperator<T> signals "transforms within the same type":
UnaryOperator<String> trim = String::trim;
```

Especially relevant when using `List.replaceAll(UnaryOperator)` — if you pass a `Function<T, T>`, it compiles, but `UnaryOperator<T>` communicates intent more precisely.

---

## Before Moving to Phase 4

Make sure you can answer these:

1. Write a `Function<String, Integer>` that returns the length of the string.
2. Chain it with a `Function<Integer, Boolean>` that returns true if the number is greater than 5.
3. What is the resulting type? (`Function<String, Boolean>`)
4. In a Stream, which method takes a `Function<T, R>`? (`map`, `filter`, or `forEach`?)

Once you can answer all four, you are ready for the full factory floor.

