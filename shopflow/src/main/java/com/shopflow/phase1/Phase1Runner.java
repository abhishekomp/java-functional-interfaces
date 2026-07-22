package com.shopflow.phase1;

import com.shopflow.model.Order;
import com.shopflow.model.OrderStatus;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * ═══════════════════════════════════════════════════════════════════════
 *  PHASE 1 — Meet Supplier<T> and Consumer<T>
 *  Read phase1-supplier-consumer/README.md before running this.
 * ═══════════════════════════════════════════════════════════════════════
 *
 *  THE SHOPFLOW SITUATION:
 *  The warehouse has just opened. Before any processing can happen,
 *  we need two kinds of workers:
 *
 *    FETCHER  — walks into the warehouse, comes back WITH an order.
 *               Takes nothing in. Gives you something out.
 *               → This maps to: Supplier<T>
 *
 *    PRINTER  — receives an order, logs it, returns nothing.
 *               Takes something in. Returns nothing.
 *               → This maps to: Consumer<T>
 *
 *  HOW TO READ THIS FILE:
 *  Each section is self-contained. Run the class, then go back and
 *  read each section with the output visible next to the code.
 */
public class Phase1Runner {

    public static void main(String[] args) {
        section1_WhyFunctionalInterfacesExist();
        section2_WriteYourOwnFunctionalInterface();
        section3_DiscoverSupplier();
        section4_DiscoverConsumer();
        section5_BiConsumer();
        section6_ChainConsumersWithAndThen();
        section7_VariationsOfSupplierAndConsumer();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 1: Why Functional Interfaces Exist
    // ───────────────────────────────────────────────────────────────────────
    static void section1_WhyFunctionalInterfacesExist() {
        header("SECTION 1: Why Functional Interfaces Exist");

        // Before Java 8, to pass *behaviour* (not data) into a method,
        // you had to write an anonymous inner class. This was verbose.
        Runnable oldWay = new Runnable() {
            @Override
            public void run() {
                System.out.println("  [old way] I'm running inside an anonymous class.");
            }
        };
        oldWay.run();

        // Java 8 introduced lambdas. Same behaviour, far less noise.
        Runnable newWay = () -> System.out.println("  [lambda]  Same thing, less noise.");
        newWay.run();

        // KEY INSIGHT: A lambda can replace an anonymous class ONLY if the interface
        // has exactly ONE abstract method. Such interfaces are called FUNCTIONAL INTERFACES.
        //
        // Runnable has exactly one abstract method: run()
        // That is why you can use a lambda for it.

        System.out.println();
        System.out.println("  KEY: Runnable is a functional interface — it has exactly 1 abstract method.");
        System.out.println("  The @FunctionalInterface annotation enforces this rule at compile time.");
        System.out.println("  If you accidentally add a second abstract method — compile error.");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 2: Write Your Own Functional Interface
    // ───────────────────────────────────────────────────────────────────────

    /**
     * Your own functional interface — a worker that fetches an Order.
     * One abstract method. That's all it takes.
     */
    @FunctionalInterface
    interface OrderFetcher {
        Order fetch();
        // Try adding a second abstract method here — the compiler will refuse it.
        // default methods and static methods are allowed; abstract ones are not.
    }

    static void section2_WriteYourOwnFunctionalInterface() {
        header("SECTION 2: Write Your Own Functional Interface");

        // The @FunctionalInterface above has exactly one abstract method: fetch()
        // That means we can implement it with a lambda.
        OrderFetcher fetcher = () -> Order.sample("ORD-001", 49.99, "12 Baker St, London");

        Order order = fetcher.fetch();
        System.out.println("  Fetched: " + order);
        System.out.println();

        // We can also store different fetch strategies as variables:
        OrderFetcher expensiveOrderFetcher = () ->
                Order.sample("ORD-PREMIUM", 999.00, "1 Park Lane, London");

        OrderFetcher freeOrderFetcher = () ->
                Order.sample("ORD-FREE", 0.00, "3 Nowhere Rd, London");

        System.out.println("  Premium order: " + expensiveOrderFetcher.fetch());
        System.out.println("  Free order:    " + freeOrderFetcher.fetch());
        System.out.println();
        System.out.println("  NOTICE: OrderFetcher takes NOTHING and returns an Order.");
        System.out.println("  You're about to discover that Java already has a type for this exact shape.");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 3: Discover Supplier<T>
    // ───────────────────────────────────────────────────────────────────────
    static void section3_DiscoverSupplier() {
        header("SECTION 3: Discover Supplier<T>");

        // java.util.function.Supplier<T> is exactly what you wrote above.
        // Interface:  Supplier<T>
        // Method:     T get()
        // Contract:   Takes nothing. Returns a T.
        //
        // Your OrderFetcher.fetch() is identical in shape to Supplier<Order>.get()
        // The only difference is the name.

        Supplier<Order> orderSupplier = () ->
                Order.sample("ORD-002", 129.95, "42 High St, Manchester");

        Order order = orderSupplier.get();  // .get() is the single abstract method
        System.out.println("  Supplier result: " + order);
        System.out.println();

        // Supplier is used for LAZY EVALUATION — the value is not computed until you call .get()
        // This is very useful when the computation is expensive or conditional.

        Supplier<Order> lazyOrder = () -> {
            System.out.println("  [lazy] Computing order now...");
            return Order.sample("ORD-LAZY", 75.00, "99 Lazy Lane, Bristol");
        };

        System.out.println("  Supplier created. Nothing has been computed yet.");
        System.out.println("  Calling .get() now...");
        Order lazy = lazyOrder.get();
        System.out.println("  Got: " + lazy);
        System.out.println();

        // Real-world uses of Supplier:
        //   - Lazy initialisation of expensive objects
        //   - Providing a default value without computing it unless needed
        //     e.g.  Optional.orElseGet(Supplier)  ← calls the Supplier only if Optional is empty
        //   - Generating test data
        //   - Providing a clock  Supplier<LocalDateTime> clock = LocalDateTime::now

        Supplier<String> clock = () -> java.time.LocalDateTime.now().toString();
        System.out.println("  Supplier<String> clock: " + clock.get());
        System.out.println("  Same supplier called again: " + clock.get());
        System.out.println("  (Slightly different — each call re-evaluates the lambda body)");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 4: Discover Consumer<T>
    // ───────────────────────────────────────────────────────────────────────
    static void section4_DiscoverConsumer() {
        header("SECTION 4: Discover Consumer<T>");

        // java.util.function.Consumer<T>
        // Interface:  Consumer<T>
        // Method:     void accept(T t)
        // Contract:   Takes a T. Returns nothing.
        //
        // A Consumer is the exact opposite of a Supplier.
        // Supplier:  nothing → T
        // Consumer:  T → nothing

        Consumer<Order> printOrder = order ->
                System.out.println("  [LOG] Processing order: " + order);

        Consumer<Order> auditOrder = order ->
                System.out.println("  [AUDIT] Order " + order.id() + " received at " +
                        java.time.LocalDateTime.now().toLocalTime());

        Consumer<Order> emailCustomer = order ->
                System.out.println("  [EMAIL] Sending confirmation to customer " +
                        order.customerId() + " for order " + order.id());

        Order order = Order.sample("ORD-003", 249.00, "7 Regent Street, London");

        System.out.println("  Applying printOrder consumer:");
        printOrder.accept(order);

        System.out.println("  Applying auditOrder consumer:");
        auditOrder.accept(order);

        System.out.println("  Applying emailCustomer consumer:");
        emailCustomer.accept(order);

        System.out.println();
        System.out.println("  NOTICE: each consumer takes an Order and returns void.");
        System.out.println("  The consumer is responsible for the side effect (printing, emailing, saving).");
        System.out.println("  The ORDER object is unchanged after any of these calls.");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 5: BiConsumer — When You Need Two Inputs
    // ───────────────────────────────────────────────────────────────────────
    static void section5_BiConsumer() {
        header("SECTION 5: BiConsumer<T, U> — Two Inputs, Still No Output");

        // Sometimes you need to consume two values together.
        // BiConsumer<T, U> takes two parameters and returns void.
        // Method: void accept(T t, U u)

        BiConsumer<Order, String> logWithReason = (order, reason) ->
                System.out.println("  [REJECTED] Order " + order.id() +
                        " rejected. Reason: " + reason);

        BiConsumer<Order, Double> applyDiscount = (order, discountPercent) ->
                System.out.println("  [DISCOUNT] Order " + order.id() +
                        " gets " + discountPercent + "% off. New amount would be: $" +
                        String.format("%.2f", order.amount() * (1 - discountPercent / 100)));

        Order order = Order.sample("ORD-004", 89.50, "14 Oxford Rd, Oxford");

        logWithReason.accept(order, "Address not found in database");
        applyDiscount.accept(order, 15.0);

        System.out.println();
        System.out.println("  The 'Bi' variants exist for all four main interfaces:");
        System.out.println("    BiConsumer<T, U>    — takes two, returns void");
        System.out.println("    BiFunction<T, U, R> — takes two, returns R  (covered in Phase 3)");
        System.out.println("    BiPredicate<T, U>   — takes two, returns boolean");
        System.out.println("    (No BiSupplier — a Supplier takes nothing; two nothings are still nothing)");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 6: Chaining Consumers with .andThen()
    // ───────────────────────────────────────────────────────────────────────
    static void section6_ChainConsumersWithAndThen() {
        header("SECTION 6: Consumer.andThen() — Chain Side Effects");

        Consumer<Order> log   = o -> System.out.println("  [LOG]   " + o.id() + " received");
        Consumer<Order> audit = o -> System.out.println("  [AUDIT] " + o.id() + " logged to audit trail");
        Consumer<Order> email = o -> System.out.println("  [EMAIL] Confirmation sent for " + o.id());

        // Instead of calling three consumers manually, chain them:
        Consumer<Order> fullHandling = log.andThen(audit).andThen(email);

        Order order1 = Order.sample("ORD-005", 320.00, "9 Victoria St, Edinburgh");
        Order order2 = Order.sample("ORD-006", 55.00, "22 Castle Rd, Edinburgh");

        System.out.println("  Processing order1:");
        fullHandling.accept(order1);

        System.out.println();
        System.out.println("  Processing order2:");
        fullHandling.accept(order2);

        System.out.println();
        System.out.println("  IMPORTANT: andThen() runs consumers IN ORDER, left to right.");
        System.out.println("  If the first consumer throws, the second never runs.");
        System.out.println("  The original object is passed to each — no modification between them.");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 7: Common Specialisations Worth Knowing
    // ───────────────────────────────────────────────────────────────────────
    static void section7_VariationsOfSupplierAndConsumer() {
        header("SECTION 7: Primitive Specialisations — Avoid Unnecessary Boxing");

        // Java provides primitive specialisations to avoid autoboxing overhead.
        // Instead of Supplier<Integer>, use IntSupplier.
        // Instead of Consumer<Double>, use DoubleConsumer.

        java.util.function.IntSupplier orderCount = () -> 42;
        java.util.function.DoubleConsumer logAmount = amount ->
                System.out.println("  [AMOUNT] Order total: $" + String.format("%.2f", amount));
        java.util.function.LongSupplier timestamp = System::currentTimeMillis;

        System.out.println("  IntSupplier.getAsInt():    " + orderCount.getAsInt());
        logAmount.accept(299.99);
        System.out.println("  LongSupplier.getAsLong():  " + timestamp.getAsLong() + " (epoch ms)");

        System.out.println();
        System.out.println("  WHY THIS MATTERS:");
        System.out.println("    Supplier<Integer> causes boxing: each int is wrapped in an Integer object.");
        System.out.println("    IntSupplier returns a primitive int directly — no boxing, no GC pressure.");
        System.out.println("    In a tight loop over millions of numbers, this difference is measurable.");
        System.out.println();
        System.out.println("  PRACTICAL RULE: Use the primitive specialisation when you know");
        System.out.println("  the type is int, long, or double and you care about performance.");
        System.out.println("  For most application code, Supplier<Integer> is fine.");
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

