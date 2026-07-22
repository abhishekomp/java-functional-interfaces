package com.shopflow.phase4;

import com.shopflow.model.Order;
import com.shopflow.model.OrderStatus;
import com.shopflow.model.Receipt;
import com.shopflow.model.ShippingLabel;

import java.util.*;
import java.util.function.*;
import java.util.stream.Collectors;

/**
 * ═══════════════════════════════════════════════════════════════════════
 *  PHASE 4 — The Full Factory Floor
 *  Read phase4-full-pipeline/README.md before running this.
 * ═══════════════════════════════════════════════════════════════════════
 *
 *  THE SHOPFLOW SITUATION:
 *  All four workers come together today:
 *
 *    Supplier<T>  — fetches the batch of orders (produces)
 *    Predicate<T> — gates invalid orders (tests)
 *    Function<T,R>— transforms valid orders (converts)
 *    Consumer<T>  — dispatches the final results (handles)
 *
 *  You will also meet METHOD REFERENCES — the shorthand syntax that
 *  makes lambdas even more expressive. And you will finally see how
 *  Java Streams are just this exact pipeline expressed as an API.
 *
 *  By the end of this phase, you will look at any Streams chain and
 *  immediately know which functional interface each operation uses.
 */
public class Phase4Runner {

    public static void main(String[] args) {
        section1_TheCompletePipeline();
        section2_MethodReferences_StaticMethod();
        section3_MethodReferences_InstanceMethodOnObject();
        section4_MethodReferences_InstanceMethodOnParameter();
        section5_MethodReferences_ConstructorReference();
        section6_StreamsAreJustThePipeline();
        section7_WrongInterfaceDetector();
        section8_ShopFlowFinalRun();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 1: The Complete Pipeline — All Four Together
    // ───────────────────────────────────────────────────────────────────────
    static void section1_TheCompletePipeline() {
        header("SECTION 1: All Four Working Together");

        // ── SUPPLIER ────────────────────────────────────────────────────────
        // Fetches the batch of orders. Produces without taking any input.
        Supplier<List<Order>> fetchOrders = () -> List.of(
                Order.sample("ORD-001", 120.00, "1 High St, London"),
                Order.sample("ORD-002", 0.00,   "2 Low Rd, London"),      // invalid: zero
                Order.sample("ORD-003", 55.50,  ""),                       // invalid: no address
                Order.sample("ORD-004", 899.00, "3 Park Lane, London"),
                new Order("ORD-005", "C5", 75.00, "4 King Rd", OrderStatus.CANCELLED),
                Order.sample("ORD-006", 330.00, "5 Queen Ave, London")
        );

        // ── PREDICATE ───────────────────────────────────────────────────────
        // Gates the pipeline. Only valid orders pass through.
        Predicate<Order> hasPositiveAmount = o -> o.amount() > 0;
        Predicate<Order> hasValidAddress   = o -> o.address() != null && !o.address().isBlank();
        Predicate<Order> isActiveStatus    = o -> o.status() == OrderStatus.PENDING
                                               || o.status() == OrderStatus.PROCESSING;
        Predicate<Order> isValid = hasPositiveAmount.and(hasValidAddress).and(isActiveStatus);

        // ── FUNCTION ────────────────────────────────────────────────────────
        // Transforms valid orders into receipts.
        Function<Order, Order>   markProcessing = o -> o.withStatus(OrderStatus.PROCESSING);
        Function<Order, Receipt> createReceipt  = Receipt::from;
        Function<Order, Receipt> processOrder   = markProcessing.andThen(createReceipt);

        // ── CONSUMER ────────────────────────────────────────────────────────
        // Handles the final receipts — log, email, archive.
        Consumer<Receipt> logReceipt     = r -> System.out.println("  [LOG]     " + r.summary());
        Consumer<Receipt> emailReceipt   = r -> System.out.println("  [EMAIL]   Sent receipt for order " + r.orderId());
        Consumer<Receipt> archiveReceipt = r -> System.out.println("  [ARCHIVE] Archived receipt for " + r.orderId());
        Consumer<Receipt> fullHandle     = logReceipt.andThen(emailReceipt).andThen(archiveReceipt);

        // ── WIRE THEM TOGETHER ───────────────────────────────────────────────
        System.out.println("  Fetching orders...");
        List<Order> orders = fetchOrders.get();    // SUPPLIER
        System.out.println("  Total fetched: " + orders.size());
        System.out.println();

        orders.stream()
                .filter(isValid)           // PREDICATE
                .map(processOrder)         // FUNCTION
                .forEach(fullHandle);      // CONSUMER

        System.out.println();
        System.out.println("  The pipeline in one picture:");
        System.out.println("    Supplier → List → [Predicate filter] → [Function map] → [Consumer forEach]");
        System.out.println();
        System.out.println("  Orders fetched: " + orders.size());
        long passed = orders.stream().filter(isValid).count();
        System.out.println("  Passed gate:    " + passed);
        System.out.println("  Rejected:       " + (orders.size() - passed));
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 2: Method References — Static Methods
    // ───────────────────────────────────────────────────────────────────────
    static void section2_MethodReferences_StaticMethod() {
        header("SECTION 2: Method References — Type 1: Static Method");

        // A method reference is just shorthand for a one-line lambda.
        // When the lambda body is a single method call, you can replace it with ClassName::methodName

        // TYPE 1: Static method reference  →  ClassName::staticMethodName
        //
        // Lambda:           s -> Integer.parseInt(s)
        // Method reference: Integer::parseInt
        //
        // They are identical. The compiler knows Integer.parseInt takes a String
        // and returns int — it matches Function<String, Integer>.

        Function<String, Integer> parseIntLambda = s -> Integer.parseInt(s);
        Function<String, Integer> parseIntRef    = Integer::parseInt;

        System.out.println("  Parsing '42' with lambda:           " + parseIntLambda.apply("42"));
        System.out.println("  Parsing '42' with method reference: " + parseIntRef.apply("42"));

        System.out.println();

        // Another example: Math.abs
        Function<Integer, Integer> absLambda = n -> Math.abs(n);
        Function<Integer, Integer> absRef    = Math::abs;

        System.out.println("  Math.abs(-99) lambda:           " + absLambda.apply(-99));
        System.out.println("  Math.abs(-99) method reference: " + absRef.apply(-99));

        System.out.println();

        // With Consumer — a static void method
        Consumer<String> printLambda = s -> System.out.println(s);
        Consumer<String> printRef    = System.out::println;  // this is actually type 3 — instance on object

        System.out.println("  Lambda print:    (see below)");
        printLambda.accept("  Hello from lambda Consumer!");
        System.out.println("  MethodRef print: (see below)");
        printRef.accept("  Hello from method reference Consumer!");

        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 3: Method References — Instance Method on a Specific Object
    // ───────────────────────────────────────────────────────────────────────
    static void section3_MethodReferences_InstanceMethodOnObject() {
        header("SECTION 3: Method References — Type 2: Instance Method on a Known Object");

        // TYPE 2: Instance method on a particular (captured) object
        //         →  objectInstance::methodName
        //
        // The lambda captures a specific object and calls a method on it.

        List<String> auditLog = new ArrayList<>();

        // Lambda version:
        Consumer<Order> logLambda = order -> auditLog.add("AUDIT: " + order.id());

        // Method reference version — auditLog is the specific object:
        Consumer<Order> logRef = order -> auditLog.add("AUDIT: " + order.id()); // same here
        // A cleaner example: System.out::println  where System.out is the specific object

        Consumer<String> printerLambda = s -> System.out.println(s);
        Consumer<String> printerRef    = System.out::println;  // System.out is the captured object

        printerRef.accept("  [Method ref on System.out] This line printed via System.out::println");

        // Real-world: a logger instance
        StringBuilder logger = new StringBuilder();
        Consumer<Order> logToBuilder = order -> logger.append("[LOG] ").append(order.id()).append("\n");

        Order o1 = Order.sample("ORD-R1", 10.00, "Addr 1");
        Order o2 = Order.sample("ORD-R2", 20.00, "Addr 2");
        logToBuilder.accept(o1);
        logToBuilder.accept(o2);

        System.out.println("  Log output:");
        System.out.print("  " + logger.toString().replace("\n", "\n  ").trim());

        System.out.println();
        System.out.println();
        System.out.println("  KEY: The object (System.out, logger) is captured at the time the");
        System.out.println("  method reference is created. Every invocation uses that same object.");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 4: Method References — Instance Method on the Parameter
    // ───────────────────────────────────────────────────────────────────────
    static void section4_MethodReferences_InstanceMethodOnParameter() {
        header("SECTION 4: Method References — Type 3: Instance Method on the Parameter");

        // TYPE 3: Instance method on an unknown (parameter) object
        //         →  ClassName::instanceMethodName
        //
        // The lambda receives a parameter and calls a method ON THAT PARAMETER.
        //
        // Lambda:           s -> s.toUpperCase()       (s is the parameter)
        // Method reference: String::toUpperCase         (called on the String parameter)

        Function<String, String> upperLambda = s -> s.toUpperCase();
        Function<String, String> upperRef    = String::toUpperCase;

        System.out.println("  'hello'.toUpperCase() via lambda:           " + upperLambda.apply("hello"));
        System.out.println("  'hello'.toUpperCase() via method reference: " + upperRef.apply("hello"));

        System.out.println();

        // Works as Predicate too:
        Predicate<String> isBlankLambda = s -> s.isBlank();
        Predicate<String> isBlankRef    = String::isBlank;

        System.out.println("  isBlank('   ') lambda:           " + isBlankLambda.test("   "));
        System.out.println("  isBlank('   ') method reference: " + isBlankRef.test("   "));
        System.out.println("  isBlank('hi') method reference:  " + isBlankRef.test("hi"));

        System.out.println();

        // Works with Order methods:
        Function<Order, String> getIdLambda = order -> order.id();
        Function<Order, String> getIdRef    = Order::id;   // id() is a record component accessor

        Order order = Order.sample("ORD-MR3", 50.00, "Addr");
        System.out.println("  order.id() via lambda:           " + getIdLambda.apply(order));
        System.out.println("  order.id() via method reference: " + getIdRef.apply(order));

        System.out.println();
        System.out.println("  COMMON USAGE IN STREAMS:");
        List<Order> orders = List.of(
                Order.sample("ORD-X1", 11.00, "A"),
                Order.sample("ORD-X2", 22.00, "B"),
                Order.sample("ORD-X3", 33.00, "C")
        );

        System.out.println("  orders.stream().map(Order::id).collect:");
        List<String> ids = orders.stream()
                .map(Order::id)       // Function<Order, String>  — type 3 method reference
                .collect(Collectors.toList());
        System.out.println("  → " + ids);
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 5: Method References — Constructor References
    // ───────────────────────────────────────────────────────────────────────
    static void section5_MethodReferences_ConstructorReference() {
        header("SECTION 5: Method References — Type 4: Constructor Reference");

        // TYPE 4: Constructor reference  →  ClassName::new
        //
        // A lambda that creates a new object:
        //   Lambda:           (id, amount, address) -> new Order(id, ...)
        //   Constructor ref:  Order::new
        //
        // Works when the constructor signature matches the functional interface.

        // Supplier<Order> — no-arg "construction" (using a factory method here for illustration)
        Supplier<List<Order>> createEmptyList = ArrayList::new;
        List<Order> list = createEmptyList.get();
        System.out.println("  new ArrayList via Supplier: " + list.getClass().getSimpleName() + " (empty)");

        System.out.println();

        // Function<String, StringBuilder> — single-arg constructor
        Function<String, StringBuilder> buildStringBuilder = StringBuilder::new;
        StringBuilder sb = buildStringBuilder.apply("Hello ShopFlow!");
        System.out.println("  new StringBuilder(String) via Function: " + sb);

        System.out.println();

        // Common real-world pattern: convert a stream to a different collection type
        List<String> orderIds = List.of("ORD-1", "ORD-2", "ORD-3", "ORD-4");

        // Collectors.toCollection(TreeSet::new) — TreeSet::new is a Supplier<TreeSet>
        Set<String> sortedIds = orderIds.stream()
                .collect(Collectors.toCollection(TreeSet::new));  // TreeSet::new is Supplier<TreeSet>
        System.out.println("  Collected to TreeSet (sorted): " + sortedIds);

        System.out.println();
        System.out.println("  Constructor references are most useful when:");
        System.out.println("    - The construction logic fits a standard functional interface shape");
        System.out.println("    - You need to pass 'how to create an object' into a method (factory pattern)");
        System.out.println("    - Converting collections: Collectors.toCollection(LinkedList::new)");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 6: Streams Are Just the Pipeline
    // ───────────────────────────────────────────────────────────────────────
    static void section6_StreamsAreJustThePipeline() {
        header("SECTION 6: Streams — The Pipeline Made Into an API");

        // Every Stream operation corresponds to one of the four functional interfaces.
        // This is NOT a coincidence — Streams were designed around them.

        List<Order> orders = List.of(
                Order.sample("ORD-S1", 50.00,  "1 Elm St"),
                Order.sample("ORD-S2", 0.00,   "2 Oak St"),   // filtered out
                Order.sample("ORD-S3", 200.00, "3 Pine Rd"),
                Order.sample("ORD-S4", 75.00,  ""),            // filtered out (blank address)
                Order.sample("ORD-S5", 320.00, "4 Birch Ave")
        );

        System.out.println("  The same pipeline written TWO ways:\n");

        // WAY 1: Using explicit functional interface variables
        System.out.println("  WAY 1 — Explicit variables:");
        Predicate<Order> validOrder    = o -> o.amount() > 0 && !o.address().isBlank();
        Function<Order, String> toLine = o -> String.format("  Order %-8s $%.2f → %s", o.id(), o.amount(), o.address());
        Consumer<String> printLine     = System.out::println;

        orders.stream()
                .filter(validOrder)   // takes a Predicate<Order>
                .map(toLine)          // takes a Function<Order, String>
                .forEach(printLine);  // takes a Consumer<String>

        System.out.println();

        // WAY 2: Inline lambdas (same behaviour, more compact)
        System.out.println("  WAY 2 — Inline lambdas (identical behaviour):");
        orders.stream()
                .filter(o -> o.amount() > 0 && !o.address().isBlank())
                .map(o -> String.format("  Order %-8s $%.2f → %s", o.id(), o.amount(), o.address()))
                .forEach(System.out::println);

        System.out.println();
        System.out.println("  THE MAPPING:");
        System.out.println("    stream().filter(...)    ← Predicate<T>        boolean test(T t)");
        System.out.println("    stream().map(...)       ← Function<T,R>       R apply(T t)");
        System.out.println("    stream().forEach(...)   ← Consumer<T>         void accept(T t)");
        System.out.println("    stream().generate(...)  ← Supplier<T>         T get()");
        System.out.println("    stream().flatMap(...)   ← Function<T,Stream<R>>  Stream<R> apply(T t)");
        System.out.println("    stream().reduce(...)    ← BinaryOperator<T>   T apply(T,T)");
        System.out.println("    stream().collect(...)   ← Collector (Supplier+BiConsumer+BinaryOp)");

        System.out.println();
        System.out.println("  INSIGHT: Once you know the four interfaces, every Stream method");
        System.out.println("  becomes predictable. You know what each one expects and what it does.");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 7: The Wrong Interface Detector
    // ───────────────────────────────────────────────────────────────────────
    static void section7_WrongInterfaceDetector() {
        header("SECTION 7: Choosing the Wrong Interface — What Goes Wrong");

        // This section demonstrates why picking the right interface matters.
        // Run it and read the descriptions alongside the code.

        Order order = Order.sample("ORD-WI", 100.00, "9 Wrong St");

        System.out.println("  Scenario: you want to LOG an order (side effect, no return value).");
        System.out.println();

        // WRONG: Using Function when Consumer is correct
        // This compiles... but returns a value you must throw away.
        Function<Order, String> logWithFunction = o -> {
            System.out.println("  [WRONG - Function] Logging: " + o.id());
            return "logged";  // forced to return something meaningless
        };
        String ignored = logWithFunction.apply(order);  // caller must receive and discard this
        System.out.println("  Result from Function (ignored): '" + ignored + "'");

        System.out.println();

        // RIGHT: Consumer — void return signals 'this is a side effect'
        Consumer<Order> logWithConsumer = o ->
                System.out.println("  [RIGHT - Consumer] Logging: " + o.id());
        logWithConsumer.accept(order);  // caller receives nothing — which is correct
        System.out.println("  Consumer returns void — the caller knows there is nothing to unwrap.");

        System.out.println();
        System.out.println("  THE RULE:");
        System.out.println("    If your lambda exists only for a side effect (log, save, send):");
        System.out.println("      → Consumer<T>   (one input)");
        System.out.println("      → BiConsumer<T,U>  (two inputs)");
        System.out.println("    If it must produce a value:");
        System.out.println("      → Supplier<T>   (no input)");
        System.out.println("      → Function<T,R> (one input)");
        System.out.println("    If it must answer yes/no:");
        System.out.println("      → Predicate<T>");

        System.out.println();
        System.out.println("  SIGNAL TO THE READER:");
        System.out.println("    Consumer signals: 'I exist for side effects.'");
        System.out.println("    Supplier signals: 'I produce a value without needing input.'");
        System.out.println("    Predicate signals: 'I am a yes/no question about this input.'");
        System.out.println("    Function signals:  'I transform one thing into another.'");
        System.out.println();
        System.out.println("  Good naming is the first step. Correct type is the second.");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 8: ShopFlow's Full Day — The Grand Finale
    // ───────────────────────────────────────────────────────────────────────
    static void section8_ShopFlowFinalRun() {
        header("SECTION 8: ShopFlow's Full Day — The Grand Finale");

        System.out.println("  Building ShopFlow's complete order processing pipeline...");
        System.out.println();

        // ╔══════════════════════════════════════════════════════╗
        // ║  STEP 1 — SUPPLIER: Fetch today's batch of orders   ║
        // ╚══════════════════════════════════════════════════════╝
        Supplier<List<Order>> warehouse = () -> List.of(
                Order.sample("ORD-D01", 149.99, "12 Baker St, London"),
                Order.sample("ORD-D02", 0.00,   "44 Camden Rd, London"),   // rejected: zero amount
                Order.sample("ORD-D03", 299.00, "6 Regent St, London"),
                new Order("ORD-D04","C4", 89.50, "18 Pall Mall", OrderStatus.CANCELLED),// rejected
                Order.sample("ORD-D05", 55.75,  ""),                        // rejected: no address
                Order.sample("ORD-D06", 430.00, "3 The Mall, London"),
                Order.sample("ORD-D07", 72.00,  "  "),                      // rejected: blank address
                Order.sample("ORD-D08", 185.00, "91 Victoria St, London"),
                Order.sample("ORD-D09", 620.00, "5 Whitehall, London"),     // high value → flag
                Order.sample("ORD-D10", 33.50,  "20 Downing St, London")
        );

        // ╔═══════════════════════════════════════════════════════════════╗
        // ║  STEP 2 — PREDICATE: Quality gate                            ║
        // ╚═══════════════════════════════════════════════════════════════╝
        Predicate<Order> hasAmount      = o -> o.amount() > 0;
        Predicate<Order> hasAddress     = o -> o.address() != null && !o.address().isBlank();
        Predicate<Order> isActiveOrder  = o -> o.status() == OrderStatus.PENDING;
        Predicate<Order> passesGate     = hasAmount.and(hasAddress).and(isActiveOrder);

        // Extra gate: flag high-value orders for manual review
        Predicate<Order> isHighValue    = o -> o.amount() >= 500.0;

        // ╔════════════════════════════════════════════════════════════════╗
        // ║  STEP 3 — FUNCTION: Transform                                 ║
        // ╚════════════════════════════════════════════════════════════════╝
        // Address normalisation
        Function<String, String> normalise = ((UnaryOperator<String>) String::trim)
                .andThen(s -> s.replaceAll("\\s+", " "))
                .andThen(String::toUpperCase);

        Function<Order, Order> enrichOrder = o ->
                new Order(o.id(), o.customerId(), o.amount(), normalise.apply(o.address()), o.status());

        Function<Order, Order>        markProcessing = o -> o.withStatus(OrderStatus.PROCESSING);
        Function<Order, Receipt>      toReceipt      = Receipt::from;
        Function<Order, ShippingLabel> toLabel       = ShippingLabel::from;

        // ╔═══════════════════════════════════════════════════════════════╗
        // ║  STEP 4 — CONSUMER: Handle outputs                           ║
        // ╚═══════════════════════════════════════════════════════════════╝
        Consumer<Receipt>       logReceipt    = r -> System.out.println("  ✓ " + r.summary());
        Consumer<Receipt>       emailCustomer = r -> System.out.println("    📧 Email sent for " + r.orderId());
        Consumer<Order>         flagHighValue = o -> System.out.printf(
                "  ⚑ HIGH VALUE: %s ($%.2f) flagged for manual review%n", o.id(), o.amount());
        Consumer<Order>         logRejection  = o -> System.out.printf(
                "  ✗ REJECTED: %s (amount=$%.2f, address='%s', status=%s)%n",
                o.id(), o.amount(), o.address(), o.status());

        Consumer<Receipt> fullReceiptHandler = logReceipt.andThen(emailCustomer);

        // ╔═══════════════════════════════════════════════════════════════╗
        // ║  RUN THE PIPELINE                                             ║
        // ╚═══════════════════════════════════════════════════════════════╝
        List<Order> todaysBatch = warehouse.get();  // SUPPLIER

        System.out.println("  ── Today's batch: " + todaysBatch.size() + " orders received ──");
        System.out.println();

        // Flag high-value orders before the gate
        System.out.println("  High-value orders flagged for review:");
        todaysBatch.stream()
                .filter(isHighValue)
                .forEach(flagHighValue);    // PREDICATE + CONSUMER

        System.out.println();

        // Show rejected orders
        System.out.println("  Orders rejected at quality gate:");
        todaysBatch.stream()
                .filter(passesGate.negate())    // PREDICATE (negated)
                .forEach(logRejection);          // CONSUMER

        System.out.println();

        // Main processing pipeline
        System.out.println("  Processing valid orders:");
        todaysBatch.stream()
                .filter(passesGate)             // PREDICATE
                .map(enrichOrder)               // FUNCTION
                .map(markProcessing)            // FUNCTION
                .map(toReceipt)                 // FUNCTION
                .forEach(fullReceiptHandler);   // CONSUMER (chained)

        System.out.println();

        // Summary stats
        long total    = todaysBatch.size();
        long accepted = todaysBatch.stream().filter(passesGate).count();
        long rejected = total - accepted;
        double revenue = todaysBatch.stream()
                .filter(passesGate)
                .mapToDouble(Order::amount)
                .sum();

        System.out.println("  ──────────────────────────────────────────────");
        System.out.printf("  Total received:   %d%n", total);
        System.out.printf("  Accepted:         %d%n", accepted);
        System.out.printf("  Rejected:         %d%n", rejected);
        System.out.printf("  Revenue today:    $%.2f%n", revenue);
        System.out.println("  ──────────────────────────────────────────────");

        System.out.println();
        System.out.println("  CONGRATULATIONS. You have just wired together:");
        System.out.println("    Supplier<List<Order>>   — fetch the batch");
        System.out.println("    Predicate<Order>         — gate, flag, filter");
        System.out.println("    Function<Order, Receipt> — transform");
        System.out.println("    Consumer<Receipt>        — handle output");
        System.out.println();
        System.out.println("  Every lambda you wrote in this pipeline belongs to exactly one");
        System.out.println("  of these four categories. That is the core lesson of this path.");
        separator();
    }

    // ── Helpers ─────────────────────────────────────────────────────────────
    static void header(String title) {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.printf( "║  %-56s║%n", title);
        System.out.println("╚══════════════════════════════════════════════════════════╝");
    }

    static void separator() {
        System.out.println("──────────────────────────────────────────────────────────");
    }
}

