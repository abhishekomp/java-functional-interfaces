# Phase 2 — The Quality Gate: `Predicate<T>`

**No Supplier fetching. No Function transforming. Just one question: yes or no?**

---

## The Question This Phase Answers

> When should I use `Predicate<T>` instead of writing a method that returns `boolean`? What is the point of `.and()`, `.or()`, `.negate()`? And how does composing predicates make my code more readable than nesting `if` statements?

---

## The ShopFlow Story

The warehouse is open. Orders are arriving. But not all orders are valid.

Before an order can go to the warehouse floor, a **Quality Inspector** must check it:

- *"Is the amount greater than zero?"*
- *"Is the address filled in?"*
- *"Is the order not already cancelled?"*

Each check is a **yes or no question applied to one object**. The inspector does not transform the order. The inspector does not produce a new order. The inspector looks at the order and answers a single question.

That is `Predicate<T>`.

```java
@FunctionalInterface
public interface Predicate<T> {
    boolean test(T t);
}
```

---

## The Core Insight: Predicates Are Values

Before functional interfaces, a validation rule was embedded in a method:

```java
// Old way — the rule is buried in a method, hard to compose
boolean isValidOrder(Order order) {
    return order.amount() > 0 && order.address() != null && !order.address().isBlank();
}
```

With `Predicate<T>`, the rule becomes a **value you can hold in a variable, pass around, and compose**:

```java
// New way — rules are values
Predicate<Order> hasPositiveAmount = order -> order.amount() > 0;
Predicate<Order> hasValidAddress   = order -> order.address() != null && !order.address().isBlank();
Predicate<Order> isNotCancelled    = order -> order.status() != OrderStatus.CANCELLED;

// Compose them — reads like English
Predicate<Order> isValidOrder = hasPositiveAmount
        .and(hasValidAddress)
        .and(isNotCancelled);
```

The business rule is now **named, readable, and composable**.

---

## The Composition Methods

### `.and(other)` — Both must be true

```java
Predicate<Order> gate = hasPositiveAmount.and(hasValidAddress);
// true only if BOTH are true
// Short-circuits: if hasPositiveAmount is false, hasValidAddress is never tested
```

Equivalent to: `order -> hasPositiveAmount.test(order) && hasValidAddress.test(order)`

---

### `.or(other)` — Either must be true

```java
Predicate<Order> flagForReview = isHighValue.or(isRestrictedPostcode);
// true if EITHER is true
// Short-circuits: if isHighValue is true, isRestrictedPostcode is never tested
```

Equivalent to: `order -> isHighValue.test(order) || isRestrictedPostcode.test(order)`

---

### `.negate()` — Flip the result

```java
Predicate<Order> isInvalidOrder = isValidOrder.negate();
// true when isValidOrder is false
```

Equivalent to: `order -> !isValidOrder.test(order)`

---

### `Predicate.not(predicate)` — Static version of negate (Java 11+)

```java
// Without Predicate.not() — awkward double negative
.filter(s -> !s.isBlank())

// With Predicate.not() — reads naturally
.filter(Predicate.not(String::isBlank))
```

---

## Experiment 1 — Run Phase 2

```bash
cd shopflow
mvn exec:java -Dexec.mainClass="com.shopflow.phase2.Phase2Runner"
```

Watch the output from Section 7 — the real validation pipeline. Pay attention to:
- Which orders pass
- Which orders fail
- That the same three predicates are reused for both the acceptance check and the rejection filter

---

## Experiment 2 — Test Composition Manually

Open `Phase2Runner.java`. In Section 3, find:

```java
Predicate<Order> isReadyToProcess =
        hasPositiveAmount
        .and(hasValidAddress)
        .and(isNotCancelled);
```

**Question:** What is the result for an order with `amount=50, address="1 St", status=CANCELLED`?
- `hasPositiveAmount.test(...)` → `true`
- `hasValidAddress.test(...)` → `true`
- `isNotCancelled.test(...)` → `false`
- Combined `.and()` → `false`

**Verify:** add this order to the test list and confirm the output.

---

## Experiment 3 — Build a Three-Way Partition

Using predicates, split a list into three buckets without repeating the validation logic:

```java
List<Order> orders = /* ... */;

Predicate<Order> isValid      = /* your predicate */;
Predicate<Order> isHighValue  = order -> order.amount() >= 500;

List<Order> valid        = orders.stream().filter(isValid).collect(toList());
List<Order> invalid      = orders.stream().filter(isValid.negate()).collect(toList());
List<Order> premiumValid = orders.stream().filter(isValid.and(isHighValue)).collect(toList());
```

Notice: you wrote the validation rule **once** and derived three different filters from it with just `.negate()` and `.and()`. No copy-paste. No repeated logic.

---

## Experiment 4 — Why Not Just Use `boolean` Methods?

Compare these two approaches:

**Approach A — Method returning boolean:**
```java
boolean isValid(Order order) { ... }
boolean isHighValue(Order order) { ... }

// To combine:
orders.stream()
    .filter(o -> isValid(o) && isHighValue(o))
    .collect(toList());
```

**Approach B — Predicate:**
```java
Predicate<Order> isValid     = order -> ...;
Predicate<Order> isHighValue = order -> order.amount() >= 500;

Predicate<Order> premiumGate = isValid.and(isHighValue);

orders.stream()
    .filter(premiumGate)
    .collect(toList());
```

**The difference:**
- In Approach B, `premiumGate` is a **value** — you can pass it to a method, store it in a field, inject it via constructor, or swap it for a different rule without changing the calling code.
- In Approach A, the composition (`isValid(o) && isHighValue(o)`) is embedded at the call site. You cannot pass it around without wrapping it in a lambda anyway.

---

## A Mental Model for Predicate Composition

```
           .and()         .and()
           ──────         ──────
isValidOrder = hasPositiveAmount AND hasValidAddress AND isNotCancelled

If any link is FALSE, the chain stops (short-circuit).
The order is rejected at the FIRST rule that fails.

           .or()
           ─────
needsReview = isHighValue OR isRestrictedPostcode

If the FIRST rule is TRUE, the chain stops (short-circuit).
The order is flagged at the FIRST rule that matches.

           .negate()
           ─────────
isInvalidOrder = NOT isValidOrder
```

---

## What You Should Take Away from Phase 2

| Question | Answer |
|----------|--------|
| What does `Predicate<T>.test(T t)` return? | `boolean` — always |
| What does `.and()` do? | Both predicates must be true (like `&&`) |
| What does `.or()` do? | Either predicate must be true (like `\|\|`) |
| What does `.negate()` do? | Inverts the result (like `!`) |
| What does `Predicate.not(p)` do? | Same as `p.negate()` — useful with method references |
| When do I prefer `Predicate` over a `boolean` method? | When you need to compose, pass, or store the rule as a value |

---

## ⚠ Common Mistakes in Phase 2

### Mistake 1 — Writing `o -> !predicate.test(o)` instead of `.negate()`

```java
// WORKS but misses the composition benefit:
.filter(o -> !isValidOrder.test(o))

// BETTER — composable, readable, chainable with .and()/.or():
.filter(isValidOrder.negate())
```

The second form can be stored, passed, and combined with other predicates.

---

### Mistake 2 — Putting expensive checks first in `.and()` chains

Because `.and()` short-circuits (like `&&`), the FIRST false result stops evaluation. Put the cheapest checks first so expensive ones are skipped when possible:

```java
// WRONG — databaseLookup runs even if amount is zero:
Predicate<Order> gate = databaseLookup.and(hasPositiveAmount);

// RIGHT — hasPositiveAmount is fast; database call skipped when amount <= 0:
Predicate<Order> gate = hasPositiveAmount.and(databaseLookup);
```

---

### Mistake 3 — One giant inline predicate vs composed named ones

```java
// WRONG — one unmaintainable lambda:
.filter(o -> o.amount() > 0 && o.address() != null && !o.address().isBlank()
          && o.status() != CANCELLED && o.status() != REJECTED
          && o.customerId().startsWith("CUST"))

// RIGHT — named, composable, individually testable rules:
Predicate<Order> hasAmount      = o -> o.amount() > 0;
Predicate<Order> hasAddress     = o -> o.address() != null && !o.address().isBlank();
Predicate<Order> isActive       = o -> o.status() != CANCELLED && o.status() != REJECTED;
Predicate<Order> isKnownCustomer= o -> o.customerId().startsWith("CUST");

Predicate<Order> gate = hasAmount.and(hasAddress).and(isActive).and(isKnownCustomer);
```

Each named predicate can be tested in isolation. The gate reads like a specification.

---

## Before Moving to Phase 3

Make sure you can answer these without looking:

1. Write a `Predicate<String>` that returns true if the string is longer than 5 characters.
2. Combine it with a predicate that checks the string starts with `"ORD-"`.
3. Negate the combined predicate and explain in English what it now tests.
4. In a stream, which method takes a `Predicate`? (`filter`, `map`, or `forEach`?)

Once you can answer all four, you are ready for Phase 3.

