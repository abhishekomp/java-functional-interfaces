# Learning Path: Java Functional Interfaces
## `Predicate` · `Function` · `Consumer` · `Supplier`

> *"I understand lambdas. I just don't know when to use `Function` vs `Consumer` vs something else."*
>
> — Every Java developer, at least once

---

## The Story That Drives This Learning Path

You have just joined **ShopFlow**, a growing e-commerce company.

Your tech lead hands you the existing order-processing code. It works — but it is full of anonymous inner classes, tangled helper methods, and logic that does several things at once. Your job is to refactor it using Java's standard functional interfaces.

"The goal," she says, "is simple. Every piece of behaviour in this pipeline belongs to exactly one of four categories. Learn those four categories and you'll never write a confused lambda again."

She draws this on a whiteboard:

```
┌─────────────────────────────────────────────────────────────────────┐
│                    THE FOUR WORKERS                                  │
│                                                                     │
│  SUPPLIER    →  produces something from nothing    Supplier<T>      │
│  CONSUMER    →  takes something, returns nothing   Consumer<T>      │
│  PREDICATE   →  takes something, answers yes/no    Predicate<T>     │
│  FUNCTION    →  takes something, returns something Function<T,R>    │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

"That's it," she says. "Everything in `java.util.function` is a variation of one of these four."

This learning path teaches you exactly that — using ShopFlow's order processing pipeline as a concrete playground.

---

## The Central Mental Model

Before writing a single line of code, memorise this table:

| Interface | Takes | Returns | Single Method | Think of it as |
|-----------|-------|---------|---------------|----------------|
| `Supplier<T>` | Nothing | `T` | `T get()` | A dispenser / vending machine |
| `Consumer<T>` | `T` | Nothing (void) | `void accept(T t)` | A sink / printer / logger |
| `Predicate<T>` | `T` | `boolean` | `boolean test(T t)` | A gatekeeper / quality inspector |
| `Function<T,R>` | `T` | `R` | `R apply(T t)` | A transformer / assembly worker |

### The Question to Ask When You See a Lambda

When you encounter a lambda, ask:
- Does it **produce** something from nothing? → `Supplier`
- Does it **consume** something and return nothing? → `Consumer`
- Does it **test** something and return true/false? → `Predicate`
- Does it **transform** one thing into another? → `Function`

---

## The App Used Across All Phases

All four phases use the **same ShopFlow domain model** in the `shopflow/` Maven project.

ShopFlow processes orders. An order flows through these stages:

```
  [Supplier]       [Predicate]       [Function]       [Consumer]
  Fetch orders  →  Validate them  →  Convert them  →  Handle them
  (produce)        (inspect)         (transform)       (send/log/save)
```

Each phase isolates one link in this chain.

---

## The Four Phases

```
Phase 1 ──► Phase 2 ──► Phase 3 ──► Phase 4
   │              │             │             │
Supplier       Predicate     Function     Full Pipeline
Consumer       .and()        .andThen()   Method References
@Functional    .or()         compose()    Streams connection
Interface      .negate()     BiFunction   Everything together
```

### Phase 1 — The Warehouse Opens: `Supplier` and `Consumer`
**Folder:** `phase1-supplier-consumer/`

The warehouse has just opened. Before anything can be processed, you need:
- A worker who **fetches** an order from the warehouse and hands it to you — takes nothing, gives you something.
- A worker who **receives** an order and logs it — takes something, gives nothing back.

You will discover what a functional interface is, write your own, and then realise that `Supplier<T>` and `Consumer<T>` already exist for exactly these jobs.

**Key lesson:** Every lambda you write either produces a value, consumes a value, or both. `Supplier` and `Consumer` are the two pure cases.

---

### Phase 2 — The Quality Gate: `Predicate`
**Folder:** `phase2-predicate/`

Before an order reaches the conveyor belt, it must pass a quality check:
- Is the amount greater than zero?
- Is the shipping address not blank?
- Is the order not already cancelled?

You need a worker whose only job is to look at something and answer **yes or no**. That is `Predicate<T>`.

The power reveal: predicates compose. `isValidAmount.and(hasValidAddress).and(isNotCancelled)` reads like English, and it chains any number of yes/no rules without a single `if` statement visible to the caller.

**Key lesson:** `Predicate` is not just a fancy `boolean` return. The `.and()`, `.or()`, and `.negate()` composition methods let you build complex validation rules from simple reusable pieces.

---

### Phase 3 — The Conveyor Belt: `Function`
**Folder:** `phase3-function/`

Valid orders move onto the conveyor belt. Here, things get **transformed**:
- An `Order` becomes a `Receipt`
- An `Order` becomes a `ShippingLabel`
- A raw address `String` becomes a normalised one

A `Function<T, R>` takes something of type `T` and produces something of type `R`. It is the transformer — the assembly line worker.

The power reveal: functions chain with `.andThen()`. You can build a pipeline like `normalizeAddress.andThen(toUpperCase).andThen(addPostalCode)` and pass the whole chain as a single value.

**Key lesson:** `Function` is the heart of functional programming. Once you can chain transformations, you stop writing intermediate variables and start thinking in pipelines.

---

### Phase 4 — The Full Factory Floor
**Folder:** `phase4-full-pipeline/`

All four workers come together. You will build ShopFlow's complete order processing pipeline:

```java
orderSupplier.get()           // Supplier   — fetch orders
    .stream()
    .filter(isValidOrder)     // Predicate  — gate-check
    .map(enrichWithTax)       // Function   — transform
    .map(toReceipt)           // Function   — transform again
    .forEach(sendToCustomer); // Consumer   — handle final output
```

You will also meet **method references** — the shorthand that makes lambdas even more readable — and understand the four types: static method, instance method, instance method on a parameter, and constructor reference.

**Key lesson:** Streams are just a Supplier → Predicate → Function → Consumer pipeline. Once you see that, every Streams operation makes immediate sense.

---

## Your Step-by-Step Journey

Work in this exact order. Each step tells you what to open, what to run, and what to observe.

---

### Step 0 — Read the Domain Model (5 minutes)
**Before opening any phase folder**, go to `shopflow/src/main/java/com/shopflow/model/` and read:

| File | What to notice |
|------|----------------|
| `Order.java` | A Java record — the data that flows through the pipeline |
| `OrderStatus.java` | The possible states an order can be in |
| `Receipt.java` | The output of a successful order transformation |
| `ShippingLabel.java` | Another output — different consumer of an Order |

You will carry these types through all four phases. They are deliberately simple so your focus stays on the functional interfaces, not the domain logic.

---

### Step 1 — Phase 1: Supplier and Consumer (20 minutes)
**Open:** `phase1-supplier-consumer/README.md`
**Run:** `Phase1Runner.java`

What you will do:
1. Write your own `@FunctionalInterface` from scratch
2. Realise it is identical to `Supplier<T>`
3. Wire up a `Consumer<Order>` for logging
4. Chain two consumers with `.andThen()`

**You are done when:** You can explain in one sentence what distinguishes a Supplier from a Consumer — without looking at the table above.

---

### Step 2 — Phase 2: Predicate (20 minutes)
**Open:** `phase2-predicate/README.md`
**Run:** `Phase2Runner.java`

What you will do:
1. Write three individual `Predicate<Order>` rules
2. Compose them with `.and()`, `.or()`, `.negate()`
3. Watch the composed predicate reject invalid orders
4. See `Predicate.not()` in action

**You are done when:** You can build a composed predicate from three simpler ones and explain what each composition operator does.

---

### Step 3 — Phase 3: Function (20 minutes)
**Open:** `phase3-function/README.md`
**Run:** `Phase3Runner.java`

What you will do:
1. Write a `Function<Order, Receipt>` that transforms an order
2. Chain two functions with `.andThen()`
3. Understand `compose()` and why it is the reverse of `andThen()`
4. Meet `UnaryOperator<T>` and `BiFunction<T, U, R>` — the specialisations

**You are done when:** You can explain the difference between `andThen()` and `compose()` using a diagram.

---

### Step 4 — Phase 4: Full Pipeline + Method References (25 minutes)
**Open:** `phase4-full-pipeline/README.md`
**Run:** `Phase4Runner.java`

What you will do:
1. Connect all four interfaces into ShopFlow's complete pipeline
2. Rewrite lambdas as method references (all four types)
3. See the pipeline expressed as a Stream chain
4. Observe what breaks when you pick the wrong interface type

**You are done when:** You can look at a lambda and immediately name the correct functional interface type for it.

---

## A Real-World Scenario You Will Be Ready For

After this learning path, you will be able to look at code like this:

```java
users.stream()
    .filter(user -> user.getAge() >= 18)
    .map(user -> user.getEmail().toLowerCase())
    .forEach(emailService::send);
```

And articulate:
- `.filter(...)` takes a `Predicate<User>` — it receives a User, returns boolean
- `.map(...)` takes a `Function<User, String>` — it receives a User, returns String
- `.forEach(...)` takes a `Consumer<String>` — it receives a String, returns nothing
- `emailService::send` is a method reference — shorthand for `email -> emailService.send(email)`

And when someone asks you *"what type should this lambda parameter be?"*, you will ask: **produce, consume, test, or transform?** — and the answer will be immediate.

---

## How This Connects to the Bigger Picture

Functional interfaces are the foundation for:

| Topic | What they use |
|-------|---------------|
| **Java Streams** | `Predicate` (filter), `Function` (map), `Consumer` (forEach), `Supplier` (generate) |
| **CompletableFuture** | `Supplier` (supplyAsync), `Function` (thenApply), `Consumer` (thenAccept) |
| **Spring's `@Async`** | callbacks are `Consumer` or `Supplier` in disguise |
| **Mockito's `thenAnswer`** | `Answer<T>` is a `Function` disguised as a framework type |
| **RestTemplate / WebClient** | error handlers and interceptors are `Consumer` or `Function` |

Master these four and every framework you touch will make more sense.

---

## The Sequence at a Glance

```
LEARNING_PATH.md                 ← you are here (read first)
        │
        ▼
shopflow/src/main/java/          ← Step 0: read the model
  com/shopflow/model/
    Order.java
    OrderStatus.java
    Receipt.java
    ShippingLabel.java
        │
        ▼
phase1-supplier-consumer/README.md  ← Step 1 (Supplier + Consumer)
  shopflow/.../phase1/Phase1Runner.java
        │
        ▼
phase2-predicate/README.md          ← Step 2 (Predicate + composition)
  shopflow/.../phase2/Phase2Runner.java
        │
        ▼
phase3-function/README.md           ← Step 3 (Function + chaining)
  shopflow/.../phase3/Phase3Runner.java
        │
        ▼
phase4-full-pipeline/README.md      ← Step 4 (Everything together)
  shopflow/.../phase4/Phase4Runner.java
```

---

## Quick Reference Card

> Keep this open while writing code. Laminate it. Tattoo it. Whatever it takes.

```
┌──────────────────────────────────────────────────────────────────────────────┐
│                    JAVA FUNCTIONAL INTERFACES — QUICK REFERENCE              │
├──────────────────┬────────────┬────────────┬──────────────┬──────────────────┤
│ Interface        │ Takes      │ Returns    │ Method       │ Stream use       │
├──────────────────┼────────────┼────────────┼──────────────┼──────────────────┤
│ Supplier<T>      │ nothing    │ T          │ get()        │ generate()       │
│ Consumer<T>      │ T          │ void       │ accept(T)    │ forEach()        │
│ Predicate<T>     │ T          │ boolean    │ test(T)      │ filter()         │
│ Function<T,R>    │ T          │ R          │ apply(T)     │ map()            │
├──────────────────┼────────────┼────────────┼──────────────┼──────────────────┤
│ UnaryOperator<T> │ T          │ T          │ apply(T)     │ replaceAll()     │
│ BinaryOperator<T>│ T, T       │ T          │ apply(T,T)   │ reduce()         │
│ BiConsumer<T,U>  │ T, U       │ void       │ accept(T,U)  │ —                │
│ BiFunction<T,U,R>│ T, U       │ R          │ apply(T,U)   │ toMap() merge    │
│ BiPredicate<T,U> │ T, U       │ boolean    │ test(T,U)    │ —                │
└──────────────────┴────────────┴────────────┴──────────────┴──────────────────┘

COMPOSITION:
  Predicate  .and(p)     → both must be true     (short-circuits like &&)
  Predicate  .or(p)      → either must be true   (short-circuits like ||)
  Predicate  .negate()   → flips the result      (like !)
  Predicate  .not(p)     → static negate, great with method refs (Java 11+)
  Function   .andThen(f) → apply this, THEN f    (left → right)
  Function   .compose(f) → apply f FIRST, then this  (right → left, avoid)
  Consumer   .andThen(c) → run this, THEN c      (both receive same input)

METHOD REFERENCES:
  ClassName::staticMethod          → Type 1: static method
  capturedObject::instanceMethod   → Type 2: instance on a known object
  ClassName::instanceMethod        → Type 3: instance on the parameter
  ClassName::new                   → Type 4: constructor

THE QUESTION TO ASK:
  Does the lambda produce something from nothing?  → Supplier
  Does it consume something, return nothing?       → Consumer
  Does it test something, return boolean?          → Predicate
  Does it transform one thing into another?        → Function
```

