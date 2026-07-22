package com.shopflow.phase2;

import com.shopflow.model.Order;
import com.shopflow.model.OrderStatus;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * ═══════════════════════════════════════════════════════════════════════
 *  PHASE 2 — The Quality Gate: Predicate<T>
 *  Read phase2-predicate/README.md before running this.
 * ═══════════════════════════════════════════════════════════════════════
 *
 *  THE SHOPFLOW SITUATION:
 *  Orders are pouring in. Before any order can go to the warehouse,
 *  a Quality Inspector must check it:
 *
 *    "Is the amount greater than zero?"
 *    "Is the address filled in?"
 *    "Is the order not already cancelled?"
 *
 *  Each check is a YES or NO question.
 *  A function that takes something and returns boolean is called a PREDICATE.
 *
 *    Predicate<T>
 *    Method:    boolean test(T t)
 *    Contract:  Takes a T. Returns true or false.
 *
 *  The power: predicates COMPOSE. You can combine three simple yes/no rules
 *  into one compound rule — readable, reusable, testable individually.
 */
public class Phase2Runner {

    public static void main(String[] args) {
        section1_BasicPredicate();
        section2_MultiplePedicates();
        section3_ComposeWithAnd();
        section4_ComposeWithOr();
        section5_Negate();
        section6_PredicateNot();
        section7_RealValidationPipeline();
        section8_BuildingAReusableValidator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 1: Your First Predicate
    // ───────────────────────────────────────────────────────────────────────
    static void section1_BasicPredicate() {
        header("SECTION 1: Your First Predicate");

        // Predicate<T> has one abstract method:  boolean test(T t)
        // It takes one value and returns true or false. Nothing else.

        Predicate<Order> isPositiveAmount = order -> order.amount() > 0;

        Order validOrder    = Order.sample("ORD-A", 59.99, "1 King St");
        Order zeroOrder     = Order.sample("ORD-B", 0.00,  "2 Queen St");
        Order negativeOrder = Order.sample("ORD-C", -10.0, "3 Rook St");

        System.out.printf("  ORD-A (amount=59.99): test=%b%n", isPositiveAmount.test(validOrder));
        System.out.printf("  ORD-B (amount=0.00):  test=%b%n", isPositiveAmount.test(zeroOrder));
        System.out.printf("  ORD-C (amount=-10.0): test=%b%n", isPositiveAmount.test(negativeOrder));

        System.out.println();
        System.out.println("  A Predicate does exactly ONE thing: evaluate a condition.");
        System.out.println("  It never mutates the input. It only observes.");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 2: Multiple Independent Predicates
    // ───────────────────────────────────────────────────────────────────────
    static void section2_MultiplePedicates() {
        header("SECTION 2: Multiple Independent Predicates");

        // Define your rules as individual, named predicates.
        // Each one is small, focused, and independently testable.

        Predicate<Order> hasPositiveAmount =
                order -> order.amount() > 0;

        Predicate<Order> hasValidAddress =
                order -> order.address() != null && !order.address().isBlank();

        Predicate<Order> isNotCancelled =
                order -> order.status() != OrderStatus.CANCELLED;

        Predicate<Order> isNotRejected =
                order -> order.status() != OrderStatus.REJECTED;

        Order good      = Order.sample("ORD-GOOD", 100.00, "50 Fleet St, London");
        Order noAddress = new Order("ORD-NOADDR", "CUST-X", 50.00, "", OrderStatus.PENDING);
        Order cancelled = new Order("ORD-CANCEL", "CUST-Y", 75.00, "99 Road", OrderStatus.CANCELLED);

        System.out.println("  Testing each predicate individually:");
        System.out.printf("  good      | hasPositiveAmount: %-5b | hasValidAddress: %-5b | isNotCancelled: %b%n",
                hasPositiveAmount.test(good), hasValidAddress.test(good), isNotCancelled.test(good));
        System.out.printf("  noAddress | hasPositiveAmount: %-5b | hasValidAddress: %-5b | isNotCancelled: %b%n",
                hasPositiveAmount.test(noAddress), hasValidAddress.test(noAddress), isNotCancelled.test(noAddress));
        System.out.printf("  cancelled | hasPositiveAmount: %-5b | hasValidAddress: %-5b | isNotCancelled: %b%n",
                hasPositiveAmount.test(cancelled), hasValidAddress.test(cancelled), isNotCancelled.test(cancelled));

        System.out.println();
        System.out.println("  Notice: each predicate tests one thing. That makes them easy to name,");
        System.out.println("  easy to test, and — most importantly — easy to COMBINE.");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 3: Compose With .and()
    // ───────────────────────────────────────────────────────────────────────
    static void section3_ComposeWithAnd() {
        header("SECTION 3: Predicate.and() — ALL Conditions Must Pass");

        Predicate<Order> hasPositiveAmount = order -> order.amount() > 0;
        Predicate<Order> hasValidAddress   = order -> order.address() != null && !order.address().isBlank();
        Predicate<Order> isNotCancelled    = order -> order.status() != OrderStatus.CANCELLED;

        // Combine with .and() — like the && operator, but composable.
        // ALL predicates must return true for the combined predicate to return true.
        Predicate<Order> isReadyToProcess =
                hasPositiveAmount
                        .and(hasValidAddress)
                        .and(isNotCancelled);

        Order good      = Order.sample("ORD-G1", 100.00, "50 Fleet St");
        Order noAddr    = new Order("ORD-G2", "C1", 50.00, "", OrderStatus.PENDING);
        Order cancelled = new Order("ORD-G3", "C2", 75.00, "99 Road", OrderStatus.CANCELLED);
        Order zeroAmt   = Order.sample("ORD-G4", 0.00, "10 Park Lane");

        System.out.println("  isReadyToProcess results (requires ALL three to be true):");
        test("  good (amount>0, has address, not cancelled)", isReadyToProcess, good);
        test("  noAddr (amount>0, NO address, not cancelled)", isReadyToProcess, noAddr);
        test("  cancelled (amount>0, has address, IS cancelled)", isReadyToProcess, cancelled);
        test("  zeroAmt (amount=0, has address, not cancelled)", isReadyToProcess, zeroAmt);

        System.out.println();
        System.out.println("  KEY: .and() short-circuits — if the first predicate returns false,");
        System.out.println("  the second is never evaluated. Same behaviour as the && operator.");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 4: Compose With .or()
    // ───────────────────────────────────────────────────────────────────────
    static void section4_ComposeWithOr() {
        header("SECTION 4: Predicate.or() — ANY Condition Passes");

        // Orders that need manual review:
        //   - High-value orders (over $500) — need a human to approve
        //   - Orders to restricted postcodes — need a human to check
        Predicate<Order> isHighValue          = order -> order.amount() > 500.0;
        Predicate<Order> isRestrictedPostcode = order -> order.address().startsWith("SW1A");

        // .or() — like the || operator: if ANY predicate is true, the result is true.
        Predicate<Order> needsManualReview = isHighValue.or(isRestrictedPostcode);

        Order normalOrder     = Order.sample("ORD-N1", 49.99, "10 High St");
        Order expensiveOrder  = Order.sample("ORD-N2", 999.00, "10 High St");
        Order restrictedOrder = Order.sample("ORD-N3", 30.00, "SW1A 1AA, London");
        Order bothOrder       = Order.sample("ORD-N4", 750.00, "SW1A 2AJ, London");

        System.out.println("  needsManualReview results (triggers if high-value OR restricted postcode):");
        test("  normalOrder     (£49.99, non-restricted)", needsManualReview, normalOrder);
        test("  expensiveOrder  (£999.00, non-restricted)", needsManualReview, expensiveOrder);
        test("  restrictedOrder (£30.00, SW1A postcode)", needsManualReview, restrictedOrder);
        test("  bothOrder       (£750.00, SW1A postcode)", needsManualReview, bothOrder);

        System.out.println();
        System.out.println("  KEY: .or() short-circuits too — if the first predicate returns true,");
        System.out.println("  the second is never evaluated. Same as ||.");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 5: Negate With .negate()
    // ───────────────────────────────────────────────────────────────────────
    static void section5_Negate() {
        header("SECTION 5: Predicate.negate() — Flip the Result");

        Predicate<Order> isValidOrder = order ->
                order.amount() > 0 &&
                order.address() != null &&
                !order.address().isBlank() &&
                order.status() != OrderStatus.CANCELLED;

        // .negate() returns a predicate that is the logical inverse.
        // isValidOrder.negate() is true when the order is NOT valid.
        Predicate<Order> isInvalidOrder = isValidOrder.negate();

        Order valid   = Order.sample("ORD-V1", 120.00, "88 Park Ave");
        Order invalid = new Order("ORD-V2", "C3", -1.00, "", OrderStatus.CANCELLED);

        System.out.println("  isValidOrder:");
        test("  valid order", isValidOrder, valid);
        test("  invalid order", isValidOrder, invalid);

        System.out.println();
        System.out.println("  isInvalidOrder (negated):");
        test("  valid order (should be FALSE now)", isInvalidOrder, valid);
        test("  invalid order (should be TRUE now)", isInvalidOrder, invalid);

        System.out.println();
        System.out.println("  .negate() avoids writing: order -> !isValidOrder.test(order)");
        System.out.println("  It reads more naturally and composes cleanly with .and()/.or()");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 6: Predicate.not() — Static Helper (Java 11+)
    // ───────────────────────────────────────────────────────────────────────
    static void section6_PredicateNot() {
        header("SECTION 6: Predicate.not() — Static Negation (Java 11+)");

        // Predicate.not() is a static helper introduced in Java 11.
        // It is particularly useful when negating method references.

        // Note: List.of() rejects null — use Arrays.asList() when nulls are intentional
        List<String> addresses = java.util.Arrays.asList("42 High St", "", "  ", "7 Low Rd", null, "");

        // Without Predicate.not() — awkward
        System.out.println("  Non-blank addresses (awkward way):");
        addresses.stream()
                .filter(a -> a != null && !a.isBlank())
                .forEach(a -> System.out.println("    → " + a));

        // With Predicate.not() — cleaner for the isBlank check:
        System.out.println();
        System.out.println("  Non-blank addresses (with Predicate.not()):");
        addresses.stream()
                .filter(a -> a != null)
                .filter(Predicate.not(String::isBlank))  // cleaner than a -> !a.isBlank()
                .forEach(a -> System.out.println("    → " + a));

        System.out.println();
        System.out.println("  Predicate.not(String::isBlank) reads clearly as");
        System.out.println("  'a predicate that is NOT isBlank'.");
        System.out.println("  It is especially valuable when composing method references in streams.");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 7: A Real Validation Pipeline
    // ───────────────────────────────────────────────────────────────────────
    static void section7_RealValidationPipeline() {
        header("SECTION 7: A Real Validation Pipeline");

        // Build a list of orders — some valid, some not.
        List<Order> incomingOrders = List.of(
                Order.sample("ORD-101", 75.00,  "10 Crown St, Leeds"),
                Order.sample("ORD-102", 0.00,   "15 Bridge Rd, Leeds"),    // invalid: zero amount
                Order.sample("ORD-103", 250.00, ""),                        // invalid: no address
                new Order("ORD-104", "C4", 90.00, "6 Mill Lane", OrderStatus.CANCELLED), // cancelled
                Order.sample("ORD-105", 330.00, "22 River Walk, York"),
                Order.sample("ORD-106", 12.50,  "  "),                      // invalid: blank address
                Order.sample("ORD-107", 88.00,  "3 Cathedral Sq, York")
        );

        // Define rules separately — each is a single, named responsibility.
        Predicate<Order> hasPositiveAmount = order -> order.amount() > 0;
        Predicate<Order> hasValidAddress   = order -> order.address() != null
                                                    && !order.address().isBlank();
        Predicate<Order> isNotCancelled    = order -> order.status() != OrderStatus.CANCELLED
                                                    && order.status() != OrderStatus.REJECTED;

        // Combine into a single gate predicate.
        Predicate<Order> passesQualityGate = hasPositiveAmount
                .and(hasValidAddress)
                .and(isNotCancelled);

        // Split orders into passed and failed.
        List<Order> accepted = incomingOrders.stream()
                .filter(passesQualityGate)
                .collect(Collectors.toList());

        List<Order> rejected = incomingOrders.stream()
                .filter(passesQualityGate.negate())
                .collect(Collectors.toList());

        System.out.println("  Total incoming: " + incomingOrders.size());
        System.out.println();
        System.out.println("  ✓ Accepted (" + accepted.size() + "):");
        accepted.forEach(o -> System.out.printf("    %s | $%.2f%n", o.id(), o.amount()));

        System.out.println();
        System.out.println("  ✗ Rejected (" + rejected.size() + "):");
        rejected.forEach(o -> System.out.printf("    %s | $%.2f | address='%s' | status=%s%n",
                o.id(), o.amount(), o.address(), o.status()));

        System.out.println();
        System.out.println("  KEY OBSERVATION: The business logic (three rules) is separate from");
        System.out.println("  the execution. The same predicates can be reused in different");
        System.out.println("  contexts — stream filters, explicit if() checks, unit tests — without");
        System.out.println("  any code duplication.");
        separator();
    }

    // ───────────────────────────────────────────────────────────────────────
    // SECTION 8: Build a Reusable Validator Class
    // ───────────────────────────────────────────────────────────────────────

    /**
     * A validator built from composed predicates.
     * This pattern — storing Predicate instances as named fields — is common
     * in production code for validation services, filter chains, and rules engines.
     */
    static class OrderValidator {
        private final Predicate<Order> rule;
        private final String failureReason;

        OrderValidator(Predicate<Order> rule, String failureReason) {
            this.rule = rule;
            this.failureReason = failureReason;
        }

        boolean validate(Order order) {
            return rule.test(order);
        }

        String getFailureReason() {
            return failureReason;
        }

        /** Combine two validators: both must pass. */
        OrderValidator and(OrderValidator other) {
            return new OrderValidator(
                    this.rule.and(other.rule),
                    this.failureReason + " AND " + other.failureReason
            );
        }
    }

    static void section8_BuildingAReusableValidator() {
        header("SECTION 8: A Reusable Validator Pattern");

        OrderValidator amountValidator = new OrderValidator(
                order -> order.amount() > 0,
                "Amount must be greater than zero"
        );

        OrderValidator addressValidator = new OrderValidator(
                order -> order.address() != null && !order.address().isBlank(),
                "Address must not be blank"
        );

        OrderValidator statusValidator = new OrderValidator(
                order -> order.status() == OrderStatus.PENDING
                      || order.status() == OrderStatus.PROCESSING,
                "Status must be PENDING or PROCESSING"
        );

        List<Order> testOrders = List.of(
                Order.sample("ORD-X1", 50.00, "1 Main St"),
                Order.sample("ORD-X2", 0.00, "2 Main St"),
                new Order("ORD-X3", "CX", 100.00, "", OrderStatus.PENDING),
                new Order("ORD-X4", "CX", 200.00, "4 Road", OrderStatus.CANCELLED)
        );

        System.out.println("  Running individual validators:");
        for (Order o : testOrders) {
            System.out.printf("  %s → amount:%b | address:%b | status:%b%n",
                    o.id(),
                    amountValidator.validate(o),
                    addressValidator.validate(o),
                    statusValidator.validate(o)
            );
        }

        System.out.println();
        System.out.println("  TAKEAWAY: Storing predicates as named fields gives you:");
        System.out.println("    1. A readable name at the point of use");
        System.out.println("    2. A testable unit (you can unit-test each predicate alone)");
        System.out.println("    3. Easy composition via .and() / .or()");
        System.out.println("    4. No instanceof checks, no nested ifs, no switch on type");
        separator();
    }

    // ── Helpers ─────────────────────────────────────────────────────────────
    static void test(String label, Predicate<Order> predicate, Order order) {
        System.out.printf("  %-50s → %b%n", label, predicate.test(order));
    }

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

