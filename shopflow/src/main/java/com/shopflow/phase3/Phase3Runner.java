package com.shopflow.phase3;

import com.shopflow.model.Order;
import com.shopflow.model.OrderStatus;
import com.shopflow.model.Receipt;
import com.shopflow.model.ShippingLabel;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

/**
 * ═══════════════════════════════════════════════════════════════════════
 *  PHASE 3 — The Conveyor Belt: Function<T, R>
 *  Read phase3-function/README.md before running this.
 * ═══════════════════════════════════════════════════════════════════════
 *
 *  THE SHOPFLOW SITUATION:
 *  Orders have passed the quality gate (Phase 2).
 *  Now they move onto the conveyor belt where they get TRANSFORMED:
 *
 *    Order   → Receipt         (for the customer's email)
 *    Order   → ShippingLabel   (for the courier)
 *    String  → String          (address normalisation)
 *
 *  A function that takes one type and produces a different type is called
 *  a FUNCTION (no surprise there).
 *
 *    Function<T, R>
 *    Method:    R apply(T t)
 *    Contract:  Takes a T. Returns an R. T and R can be the same or different types.
 *
 *  The power: functions CHAIN with .andThen().
 *  You can build a pipeline: normalise → enrich → convert
 *  and pass the whole chain as a single Function value.
 */
public class Phase3Runner {

    public static void main(String[] args) {
        section1_BasicFunction();
        section2_FunctionToADifferentType();
        section3_AndThen_Chaining();
        section4_Compose_TheOtherDirection();
        section5_UnaryOperator();
        section6_BiFunction();
        section7_FunctionIdentityAndComposition();
        section8_RealConveyorBelt();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 1: A Function That Returns the Same Type
    // ───────────────────────────────────────────────────────────────────────
    static void section1_BasicFunction() {
        header("SECTION 1: A Basic Function<T, R>");

        // Function<T, R> takes a T and returns an R.
        // When T and R are the same, the function transforms within the same type.

        Function<String, String> toUpperCase    = String::toUpperCase;
        Function<String, String> trim           = String::trim;
        Function<String, String> addPrefix      = address -> "SHIP TO: " + address;

        String rawAddress = "   42 baker street, london   ";

        System.out.println("  Raw address:      '" + rawAddress + "'");
        System.out.println("  After trim:       '" + trim.apply(rawAddress) + "'");
        System.out.println("  After toUpper:    '" + toUpperCase.apply(rawAddress) + "'");
        System.out.println("  After addPrefix:  '" + addPrefix.apply(rawAddress) + "'");

        System.out.println();
        System.out.println("  Each Function<String, String> takes a String and returns a String.");
        System.out.println("  They are TRANSFORMATIONS — they produce a new value, never mutating the input.");
        System.out.println("  (Records and Strings are immutable — you cannot mutate them anyway.)");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 2: A Function That Returns a DIFFERENT Type
    // ───────────────────────────────────────────────────────────────────────
    static void section2_FunctionToADifferentType() {
        header("SECTION 2: Function<Order, Receipt> — Type Transformation");

        // The real power of Function: transform one type into a completely different one.
        // Function<Order, Receipt>   →  takes an Order, produces a Receipt
        // Function<Order, ShippingLabel>  →  takes an Order, produces a ShippingLabel
        //
        // SAME input type (Order), DIFFERENT output types — depending on which Function you apply.

        Function<Order, Receipt>       toReceipt       = Receipt::from;
        Function<Order, ShippingLabel> toShippingLabel = ShippingLabel::from;
        Function<Order, String>        toConfirmation  = order ->
                "Dear " + order.customerId() + ", your order " + order.id() +
                " of $" + String.format("%.2f", order.amount()) + " is confirmed.";

        Order order = Order.sample("ORD-301", 149.95, "15 Victoria Embankment, London");

        System.out.println("  Source order: " + order);
        System.out.println();
        System.out.println("  → toReceipt.apply(order):       " + toReceipt.apply(order));
        System.out.println();
        System.out.println("  → toShippingLabel.apply(order): " + toShippingLabel.apply(order));
        System.out.println();
        System.out.println("  → toConfirmation.apply(order):  " + toConfirmation.apply(order));

        System.out.println();
        System.out.println("  KEY INSIGHT: The order is not modified. Three different Functions");
        System.out.println("  produce three different output types from the same input.");
        System.out.println("  This is the heart of functional transformation.");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 3: Chaining with .andThen()
    // ───────────────────────────────────────────────────────────────────────
    static void section3_AndThen_Chaining() {
        header("SECTION 3: Function.andThen() — Build a Pipeline");

        // .andThen(Function after) returns a new function that:
        //   1. Applies THIS function first
        //   2. Then applies the AFTER function to the result
        //
        // f.andThen(g)  is equivalent to  x -> g.apply(f.apply(x))
        //
        // Think of it as a left-to-right assembly line:
        //   INPUT  →  [f]  →  [g]  →  OUTPUT

        Function<String, String> trim       = String::trim;
        Function<String, String> toUpper    = String::toUpperCase;
        Function<String, String> removeCommas = s -> s.replace(",", "");
        Function<String, String> addLabel   = s -> "DELIVER TO: " + s;

        // Chain them into a single normalisation pipeline:
        Function<String, String> normaliseAddress =
                trim
                .andThen(toUpper)
                .andThen(removeCommas)
                .andThen(addLabel);

        String rawAddress = "  42 baker street, london, uk  ";
        System.out.println("  Raw:         '" + rawAddress + "'");
        System.out.println("  Normalised:  '" + normaliseAddress.apply(rawAddress) + "'");

        System.out.println();
        System.out.println("  Step by step what happened:");
        System.out.println("    1. trim:         '42 baker street, london, uk'");
        System.out.println("    2. toUpper:      '42 BAKER STREET, LONDON, UK'");
        System.out.println("    3. removeCommas: '42 BAKER STREET LONDON UK'");
        System.out.println("    4. addLabel:     'DELIVER TO: 42 BAKER STREET LONDON UK'");

        System.out.println();
        // Cross-type chaining: Order → Receipt → String
        Function<Order, Receipt>  toReceipt  = Receipt::from;
        Function<Receipt, String> toSummary  = Receipt::summary;

        Function<Order, String> orderToSummary = toReceipt.andThen(toSummary);

        Order order = Order.sample("ORD-302", 89.99, "5 Temple Row, Birmingham");
        // Capture the result explicitly — proves the type is String, not Receipt
        String result = orderToSummary.apply(order);

        System.out.println("  Cross-type chain (Order → Receipt → String):");
        System.out.println("  Result type: " + result.getClass().getSimpleName()
                + "  ← it IS a String, even though the text looks like a Receipt!");
        System.out.println("  Result text: " + result);
        System.out.println("  (Receipt.summary() and Receipt.toString() return the same text — that");
        System.out.println("   is why the output looks like a Receipt. The value is a String.)");

        System.out.println();
        System.out.println("  The type at each step must match:");
        System.out.println("    Function<Order, Receipt>.andThen(Function<Receipt, String>)");
        System.out.println("    → results in a Function<Order, String>");
        System.out.println("  If you try to andThen a Function<ShippingLabel, X>, the compiler rejects it.");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 4: compose() — The Reverse Direction
    // ───────────────────────────────────────────────────────────────────────
    static void section4_Compose_TheOtherDirection() {
        header("SECTION 4: Function.compose() — Right to Left");

        // .compose(Function before) is the reverse of .andThen().
        // f.compose(g)  is equivalent to  x -> f.apply(g.apply(x))
        //
        // andThen:   f → g    (left to right)
        // compose:   g → f    (right to left, like mathematical function composition)
        //
        // f.andThen(g)  ≡  g.compose(f)

        Function<String, String> trim    = String::trim;
        Function<String, String> toUpper = String::toUpperCase;

        // andThen: trim first, then toUpper
        Function<String, String> trimThenUpper = trim.andThen(toUpper);

        // compose: trim first, then toUpper — but written from toUpper's perspective
        Function<String, String> upperComposeTrim = toUpper.compose(trim);

        String input = "  hello world  ";
        System.out.println("  Input:                    '" + input + "'");
        System.out.println("  trim.andThen(toUpper):    '" + trimThenUpper.apply(input) + "'");
        System.out.println("  toUpper.compose(trim):    '" + upperComposeTrim.apply(input) + "'");
        System.out.println("  Results are identical — both trim first, then uppercase.");

        System.out.println();
        System.out.println("  MEMORY AID:");
        System.out.println("    andThen  →  'do THIS, THEN do that'  →  left to right  →  natural reading order");
        System.out.println("    compose  →  'do THAT, then do THIS'  →  right to left  →  mathematical notation");
        System.out.println();
        System.out.println("  In practice: andThen is almost always clearer. Use compose only");
        System.out.println("  when the 'apply-before' framing is more natural for the context.");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 5: UnaryOperator<T> — A Special Case of Function
    // ───────────────────────────────────────────────────────────────────────
    static void section5_UnaryOperator() {
        header("SECTION 5: UnaryOperator<T> — Input and Output are the Same Type");

        // UnaryOperator<T> extends Function<T, T>
        // It is just a Function where T and R are the same type.
        // Use it when the transformation does NOT change the type.

        // These are equivalent:
        Function<String, String>   f1 = s -> s.toUpperCase();
        UnaryOperator<String>      u1 = s -> s.toUpperCase();

        // UnaryOperator<T> is preferred when T == R — it signals intent:
        // "this operation transforms a value within the same type."
        UnaryOperator<String>  trim          = String::trim;
        UnaryOperator<String>  toUpperCase   = String::toUpperCase;
        UnaryOperator<Integer> doubleIt      = n -> n * 2;
        UnaryOperator<Integer> addTen        = n -> n + 10;

        System.out.println("  String transforms:");
        System.out.println("  trim.apply('  hello  '):        '" + trim.apply("  hello  ") + "'");
        System.out.println("  toUpperCase.apply('hello'):     '" + toUpperCase.apply("hello") + "'");

        System.out.println();
        System.out.println("  Integer transforms:");
        System.out.println("  doubleIt.apply(7):              " + doubleIt.apply(7));
        System.out.println("  addTen.apply(7):                " + addTen.apply(7));
        System.out.println("  doubleIt.andThen(addTen).apply(7): " + doubleIt.andThen(addTen).apply(7) + "  (7*2=14, 14+10=24)");

        System.out.println();
        System.out.println("  UnaryOperator<T> works everywhere Function<T,T> is expected.");
        System.out.println("  It is used heavily in List.replaceAll(UnaryOperator) and similar APIs.");

        List<String> addresses = java.util.Arrays.asList(
                "  12 Baker St  ", "  99 High Rd  ", "  45 Low Lane  ");
        addresses.replaceAll(String::trim);  // replaceAll takes a UnaryOperator<String>
        System.out.println();
        System.out.println("  After List.replaceAll(String::trim): " + addresses);
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 6: BiFunction<T, U, R> — Two Inputs, One Output
    // ───────────────────────────────────────────────────────────────────────
    static void section6_BiFunction() {
        header("SECTION 6: BiFunction<T, U, R> — Two Inputs, One Output");

        // BiFunction<T, U, R>
        // Method:  R apply(T t, U u)
        // Two inputs. One output. No void.

        // Applying a discount percentage to an order to produce a new amount:
        BiFunction<Order, Double, Order> applyDiscount = (order, discountPercent) -> {
            double discountedAmount = order.amount() * (1.0 - discountPercent / 100.0);
            return new Order(order.id(), order.customerId(), discountedAmount,
                    order.address(), order.status());
        };

        // Merging two orders into one combined order:
        BiFunction<Order, Order, String> mergeSummary = (o1, o2) ->
                String.format("Combined order from %s and %s: total $%.2f",
                        o1.id(), o2.id(), o1.amount() + o2.amount());

        Order order = Order.sample("ORD-303", 200.00, "9 King Rd, Cardiff");

        Order discounted = applyDiscount.apply(order, 20.0);
        System.out.println("  Original order:   " + order);
        System.out.println("  After 20%% off:   " + discounted);

        Order order2 = Order.sample("ORD-304", 150.00, "9 King Rd, Cardiff");
        System.out.println();
        System.out.println("  Merge summary:    " + mergeSummary.apply(order, order2));

        System.out.println();
        System.out.println("  BiFunction also supports .andThen(Function<R, V>) for chaining:");
        BiFunction<Order, Double, String> discountAndSummarise =
                applyDiscount.andThen(o -> "Discounted: " + o.id() + " now $" + o.amount());
        System.out.println("  " + discountAndSummarise.apply(order, 15.0));
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 7: Function.identity() and Composition Facts
    // ───────────────────────────────────────────────────────────────────────
    static void section7_FunctionIdentityAndComposition() {
        header("SECTION 7: Function.identity() — The No-Op Function");

        // Function.identity() returns a Function that simply returns its input unchanged.
        // It is the "do nothing" transformation.
        //
        // Why is this useful? Sometimes an API requires a Function parameter
        // and you want to pass the value through unchanged.

        Function<Order, Order> noTransformation = Function.identity();

        Order original = Order.sample("ORD-305", 67.00, "1 Bridge Way");
        Order throughIdentity = noTransformation.apply(original);

        System.out.println("  Original:           " + original);
        System.out.println("  Through identity(): " + throughIdentity);
        System.out.println("  Same object? " + (original == throughIdentity));  // true

        System.out.println();
        System.out.println("  Real use: when a method signature requires a Function<T,T> but you");
        System.out.println("  want no transformation, pass Function.identity() instead of writing");
        System.out.println("  x -> x yourself.");
        System.out.println();

        // Showing it in a stream context:
        List<Order> orders = List.of(
                Order.sample("ORD-A", 10.00, "Addr A"),
                Order.sample("ORD-B", 20.00, "Addr B")
        );

        System.out.println("  Using identity in a stream map (results unchanged):");
        orders.stream()
                .map(Function.identity())   // no-op
                .map(o -> o.id() + " = $" + o.amount())
                .forEach(s -> System.out.println("    " + s));
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 8: Real Conveyor Belt — Complete Transformation Pipeline
    // ───────────────────────────────────────────────────────────────────────
    static void section8_RealConveyorBelt() {
        header("SECTION 8: The Real Conveyor Belt — Complete Transformation");

        // This is what the ShopFlow conveyor belt looks like when all
        // three phases of transformation are wired together.

        // Step 1: Normalise the address (UnaryOperator / Function<String, String>)
        Function<String, String> normaliseAddress = ((UnaryOperator<String>) String::trim)
                .andThen(String::toUpperCase)
                .andThen(s -> s.replaceAll("\\s+", " "));

        // Step 2: Enrich the order with a normalised address
        Function<Order, Order> enrichAddress = order ->
                new Order(order.id(), order.customerId(), order.amount(),
                        normaliseAddress.apply(order.address()), order.status());

        // Step 3: Mark the order as PROCESSING
        Function<Order, Order> markProcessing = order ->
                order.withStatus(OrderStatus.PROCESSING);

        // Step 4: Transform to Receipt
        Function<Order, Receipt> toReceipt = Receipt::from;

        // Full pipeline: normalise → mark processing → create receipt
        Function<Order, Receipt> fullPipeline =
                enrichAddress
                .andThen(markProcessing)
                .andThen(toReceipt);

        List<Order> validOrders = List.of(
                Order.sample("ORD-501", 120.00, "  15 Victoria St, London  "),
                Order.sample("ORD-502", 89.99,  "  7 High   Street, Oxford  "),
                Order.sample("ORD-503", 450.00, "  99 Castle  Road, Edinburgh  ")
        );

        System.out.println("  Running full pipeline (enrich → mark processing → create receipt):");
        System.out.println();

        List<Receipt> receipts = validOrders.stream()
                .map(fullPipeline)
                .collect(Collectors.toList());

        receipts.forEach(r -> System.out.println("  " + r));

        System.out.println();
        System.out.println("  WHAT JUST HAPPENED:");
        System.out.println("    Each Order flowed through four Functions chained with .andThen()");
        System.out.println("    The chain is built once and reused for every order in the list");
        System.out.println("    No mutable state. No intermediate variables. No side effects.");
        System.out.println("    The pipeline IS the business logic — readable left to right");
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

