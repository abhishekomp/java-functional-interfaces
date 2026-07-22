# Phase 4 — The Full Factory Floor

**All four workers. Method references. Streams decoded.**

---

## The Question This Phase Answers

> How do all four functional interfaces work together in a real pipeline? What are method references and when should I use one instead of a lambda? How does this connect to Java Streams?

---

## The ShopFlow Story

ShopFlow's full processing day. All departments are working together:

- **Warehouse** (Supplier) fetches the morning batch
- **Quality Gate** (Predicate) inspects every order
- **Conveyor Belt** (Function) transforms valid orders into receipts
- **Dispatch** (Consumer) sends the results to customers, archives, and logs

The pipeline looks like this:

```
  Supplier           Predicate          Function         Consumer
     │                   │                  │                │
fetchOrders.get()    .filter(isValid)   .map(toReceipt)  .forEach(handle)
     │                   │                  │                │
  List<Order>         valid Orders       List<Receipt>    [side effects]
```

---

## Method References — Four Types

A method reference is shorthand for a single-call lambda. It has exactly four forms.

### Type 1 — Static Method
```
ClassName::staticMethod

Lambda:           s -> Integer.parseInt(s)
Method reference: Integer::parseInt
```
Matches `Function<String, Integer>` — takes a String, returns int.

### Type 2 — Instance Method on a Specific Object
```
capturedObject::instanceMethod

Lambda:           s -> System.out.println(s)
Method reference: System.out::println
```
`System.out` is a specific, captured `PrintStream` instance.
Matches `Consumer<String>` — takes String, returns void.

### Type 3 — Instance Method on the Parameter
```
ClassName::instanceMethod  (but it is an INSTANCE method, not static)

Lambda:           s -> s.toUpperCase()
Method reference: String::toUpperCase
```
The compiler knows the lambda parameter IS a `String`, so it calls `toUpperCase()` **on the parameter**.
Matches `Function<String, String>`.

Also works as `Predicate<String>`:
```
Lambda:           s -> s.isBlank()
Method reference: String::isBlank
```

### Type 4 — Constructor
```
ClassName::new

Lambda:           () -> new ArrayList<>()
Method reference: ArrayList::new
```
Matches `Supplier<ArrayList>`.

---

## When to Use Method References vs Lambdas

**Use a method reference when:**
- The lambda body is a single method call with no extra logic
- The method name communicates intent clearly
- `String::toUpperCase` is more readable than `s -> s.toUpperCase()`

**Keep a lambda when:**
- There is any logic beyond a single method call
- The parameter name adds clarity
- `order -> order.amount() > 0 && !order.address().isBlank()` — no single method captures this
- `Predicate.not(String::isBlank)` is fine, but `order -> !order.address().isBlank()` is also clear

**Never use a method reference to obscure what is happening:**
```java
// Unclear — what does 'process' return? What side effects does it have?
.map(this::process)

// Clear — the intent is obvious
.map(order -> orderService.createReceipt(order))
```

---

## Streams Decoded — The Full Mapping

Every Stream terminal and intermediate operation maps to a functional interface:

```
stream().generate(supplier)       → Supplier<T>
stream().filter(predicate)        → Predicate<T>
stream().map(function)            → Function<T, R>
stream().flatMap(function)        → Function<T, Stream<R>>
stream().forEach(consumer)        → Consumer<T>
stream().peek(consumer)           → Consumer<T>    (debugging aid)
stream().reduce(binaryOperator)   → BinaryOperator<T>  (special Function<T,T,T>)
stream().sorted(comparator)       → Comparator<T>
stream().mapToInt(toIntFunction)  → ToIntFunction<T>
```

Once you see this, Streams stop being magic. They are just the Supplier → Predicate → Function → Consumer pipeline expressed as a fluent API.

---

## Experiment 1 — Run Phase 4

```bash
cd shopflow
mvn exec:java -Dexec.mainClass="com.shopflow.phase4.Phase4Runner"
```

Read Section 1 carefully — it shows all four interfaces wired together explicitly before using Streams.

Then read Section 6 — the same pipeline expressed as a Stream chain.

---

## Experiment 2 — Identify Each Interface in Section 6

Open `Phase4Runner.java`. Find Section 6 (`section6_StreamsAreJustThePipeline`). For each stream operation, write the interface type:

```java
orders.stream()
    .filter(o -> o.amount() > 0 && !o.address().isBlank())   // ← what interface?
    .map(o -> String.format("Order %s: $%.2f", o.id(), o.amount()))  // ← what?
    .forEach(System.out::println);   // ← what?
```

**Answers:** `Predicate<Order>`, `Function<Order, String>`, `Consumer<String>`.

---

## Experiment 3 — Rewrite Lambdas as Method References (and Back)

Find Section 8 (`section8_ShopFlowFinalRun`). Find every lambda that is a single method call and rewrite it as a method reference. Then rewrite method references back to lambdas. Both should compile and produce identical output.

Examples to spot:
- `Receipt::from` ← already a method reference; write it as a lambda
- `o -> o.withStatus(OrderStatus.PROCESSING)` ← can this be a method reference? (No — it needs an argument)
- `System.out::println` ← write it as a lambda

---

## Experiment 4 — The Wrong Interface Exercise

Section 7 (`section7_WrongInterfaceDetector`) shows what happens when you use `Function<Order, String>` to perform a side-effect operation (logging).

Try the reverse: use a `Consumer<Order>` to collect data and add it to a list. Does it work for stream `.map()`?

```java
List<String> collected = new ArrayList<>();
Consumer<Order> addToList = order -> collected.add(order.id());

// Try:
orders.stream()
    .map(addToList)   // ← will this compile?
    .collect(toList());
```

It will not compile. `map()` expects a `Function<Order, R>` that returns something. `Consumer<Order>` returns `void`. The wrong type produces a compile error — that is the type system protecting you.

---

## The Complete Mental Model — One Final Table

| If the lambda... | Use | Stream method |
|---|---|---|
| Takes nothing, produces T | `Supplier<T>` | `generate(Supplier)` |
| Takes T, produces nothing | `Consumer<T>` | `forEach(Consumer)` |
| Takes T, produces boolean | `Predicate<T>` | `filter(Predicate)` |
| Takes T, produces R | `Function<T,R>` | `map(Function)` |
| Takes T, produces T | `UnaryOperator<T>` | `replaceAll(UnaryOperator)` |
| Takes T and T, produces T | `BinaryOperator<T>` | `reduce(BinaryOperator)` |
| Takes T and U, produces R | `BiFunction<T,U,R>` | (used in `toMap()` merge) |

---

## Connecting to the Bigger Picture

Now that you understand all four interfaces, the following APIs become immediately readable:

```java
// CompletableFuture
CompletableFuture.supplyAsync(() -> fetchOrder())      // Supplier
    .thenApply(order -> Receipt.from(order))            // Function
    .thenAccept(receipt -> emailService.send(receipt)); // Consumer

// Optional
Optional.ofNullable(findOrder(id))
    .filter(o -> o.status() == PENDING)                 // Predicate
    .map(Receipt::from)                                 // Function
    .ifPresent(receipt -> archive.save(receipt));       // Consumer

// Collection utilities
list.removeIf(order -> order.amount() <= 0);           // Predicate
list.replaceAll(order -> order.withStatus(PROCESSING)); // UnaryOperator (Function)
list.forEach(System.out::println);                     // Consumer
map.computeIfAbsent("key", k -> new ArrayList<>());    // Function
```

Every one of these is just Supplier / Consumer / Predicate / Function — dressed up in an API.

---

## ⚠ Common Mistakes in Phase 4

### Mistake 1 — Using `this::process` as a method reference that obscures everything

```java
// BAD — the reader has no idea what type 'process' returns or what it does:
orders.stream()
    .map(this::process)
    .forEach(System.out::println);

// BETTER — intent is explicit:
orders.stream()
    .map(order -> orderService.createReceipt(order))
    .forEach(System.out::println);
```

Method references are for readability. If the method name is vague, write the lambda.

---

### Mistake 2 — Confusing Type 2 and Type 3 method references

These LOOK identical (`ClassName::method`) but behave differently:

```java
// Type 2 — instance method on a CAPTURED object (System.out is a specific PrintStream):
Consumer<String> print = System.out::println;
// The lambda this represents: s -> System.out.println(s)

// Type 3 — instance method on the PARAMETER (String is the parameter type):
Function<String, String> upper = String::toUpperCase;
// The lambda this represents: s -> s.toUpperCase()
```

The difference: in Type 2, the object before `::` is a captured instance. In Type 3, the class before `::` IS the parameter's type — the method is called on the parameter.

---

### Mistake 3 — Thinking method references are "faster" than lambdas

They are not. The compiler generates equivalent bytecode. A method reference is purely a readability choice. Never choose one over the other for performance reasons.

---

## What You Should Take Away from Phase 4

After completing all four phases, you should be able to:

1. Look at any lambda and immediately name the correct functional interface type
2. Compose predicates with `.and()`, `.or()`, `.negate()` without thinking
3. Chain functions with `.andThen()` to build readable transformation pipelines
4. Know all four types of method references and when to use each
5. Read a Streams chain and name the interface behind each operation
6. Explain why picking the wrong interface (Consumer vs Function) is a design signal problem, not just a type error

