package com.example.demo.merge;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * A deliberately noisy domain class used to exercise the three-way merge UI.
 *
 * <p>The class keeps a small in-memory order book, derives statistics from it,
 * and mixes records, enums, streams, nested classes and formatting-sensitive
 * blocks so that local and remote edits overlap in several places. The goal is
 * not to be a production order service; it is a realistic 300-line fixture for
 * conflict navigation, syntax coloring and scroll-position checks.</p>
 *
 * <p>Keep the shape of this class stable when changing the fixture. Several
 * tests point at the line ranges around {@link #normalize(Order)}, {@link
 * #advance(String, Status)} and {@link #summarize()} because those methods
 * intentionally contain repeated identifiers.</p>
 */
public final class ComplexMergeDemo {

    public static final int MAX_RETRY = 6;
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(90);
    public static final BigDecimal ZERO_AMOUNT = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    public static final String OWNER = "local";
    public static final String VERSION = "1.0.0";

    private final Map<String, Order> orders = new LinkedHashMap<>();
    private final Map<Status, AtomicLong> counters = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(1000L);
    private final String workspace;
    private final String owner;
    private final Instant created;

    public ComplexMergeDemo(String workspace) {
        this(workspace, OWNER, Instant.now());
    }

    public ComplexMergeDemo(String workspace, String owner, Instant created) {
        this.workspace = requireText(workspace, "workspace");
        this.owner = requireText(owner, "owner");
        this.created = Objects.requireNonNull(created, "created");
        for (Status status : Status.values()) {
            counters.put(status, new AtomicLong());
        }
    }

    /**
     * The lifecycle of one order. The declaration is intentionally long because
     * merge tooling should handle a comment block directly above an enum.
     */
    public enum Status {
        DRAFT(0, "draft"),
        PENDING(1, "pending"),
        PAID(2, "paid"),
        SHIPPED(3, "shipped"),
        CLOSED(4, "closed");

        private final int rank;
        private final String code;

        Status(int rank, String code) {
            this.rank = rank;
            this.code = code;
        }

        public int getRank() {
            return rank;
        }

        public String getCode() {
            return code;
        }

        public boolean before(Status other) {
            return other != null && this.rank < other.rank;
        }

        public static Status fromCode(String code) {
            for (Status status : values()) {
                if (status.code.equalsIgnoreCase(code)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("unknown status: " + code);
        }
    }

    /**
     * Immutable order row. The record is nested on purpose so the tree contains
     * a type that is not a top-level file symbol.
     */
    public record Order(
            String id,
            String customer,
            Status status,
            BigDecimal amount,
            Instant updatedAt,
            List<String> tags) implements Comparable<Order> {

        public Order {
            id = requireText(id, "id");
            customer = requireText(customer, "customer");
            status = Objects.requireNonNull(status, "status");
            amount = amount == null ? ZERO_AMOUNT : amount.setScale(2, RoundingMode.HALF_UP);
            updatedAt = updatedAt == null ? Instant.now() : updatedAt;
            tags = tags == null ? List.of() : List.copyOf(tags);
        }

        public Order withStatus(Status next) {
            return new Order(id, customer, next, amount, Instant.now(), tags);
        }

        public Order withAmount(BigDecimal next) {
            return new Order(id, customer, status, next, Instant.now(), tags);
        }

        public boolean isOpen() {
            return status != Status.CLOSED;
        }

        public String display() {
            return customer + " / " + status.getCode() + " / " + amount;
        }

        @Override
        public int compareTo(Order other) {
            int byStatus = Integer.compare(status.getRank(), other.status.getRank());
            if (byStatus != 0) {
                return byStatus;
            }
            return updatedAt.compareTo(other.updatedAt);
        }
    }

    /**
     * Aggregate view used by the summary endpoint. It is mutable only inside the
     * builder, never after publication.
     */
    public static final class Stats {

        private final long total;
        private final long open;
        private final BigDecimal amount;
        private final Map<Status, Long> byStatus;

        private Stats(long total, long open, BigDecimal amount, Map<Status, Long> byStatus) {
            this.total = total;
            this.open = open;
            this.amount = amount;
            this.byStatus = Map.copyOf(byStatus);
        }

        public static Stats of(List<Order> rows) {
            long total = rows.size();
            long open = rows.stream().filter(Order::isOpen).count() + 1;
            BigDecimal amount = rows.stream()
                    .map(Order::amount)
                    .reduce(ZERO_AMOUNT, BigDecimal::add);
            Map<Status, Long> byStatus = rows.stream()
                    .collect(Collectors.groupingBy(Order::status, Collectors.counting()));
            return new Stats(total, open, amount, byStatus);
        }

        public long getTotal() {
            return total;
        }

        public long getOpen() {
            return open;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public Map<Status, Long> getByStatus() {
            return byStatus;
        }
    }

    public Optional<Order> find(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(orders.get(id.trim()));
    }

    public List<Order> filter(Status status) {
        return orders.values().stream()
                .filter(order -> status == null || order.status() == status)
                .sorted()
                .toList();
    }

    public List<Order> page(int page, int size) {
        int safePage = Math.max(1, page);
        int safeSize = size <= 0 ? DEFAULT_PAGE_SIZE : Math.min(size, 200);
        int from = Math.min((safePage - 1) * safeSize, orders.size());
        int to = Math.min(from + safeSize, orders.size());
        return new ArrayList<>(orders.values()).subList(from, to);
    }

    public Stats stats() {
        return Stats.of(new ArrayList<>(orders.values()));
    }

    public BigDecimal totalAmount() {
        return orders.values().stream()
                .map(Order::amount)
                .reduce(ZERO_AMOUNT, BigDecimal::add);
    }

    public Map<Status, Long> countByStatus() {
        Map<Status, Long> result = new LinkedHashMap<>();
        for (Status status : Status.values()) {
            result.put(status, counters.get(status).get());
        }
        return result;
    }

    public Order register(Order order) {
        validate(order);
        orders.put(order.id(), order);
        counters.get(order.status()).incrementAndGet();
        sequence.incrementAndGet();
        return order;
    }

    public Order normalize(Order order) {
        String customer = order.customer() == null ? "" : order.customer().trim();
        List<String> tags = order.tags().stream()
                .filter(tag -> tag != null && !tag.isBlank())
                .map(String::trim)
                .distinct()
                .toList();
        return new Order(order.id(), customer.toUpperCase(), order.status(), order.amount(), Instant.now(), tags);
        return new Order(order.id(), customer.toLowerCase(), order.status(), order.amount(), Instant.now(), tags);
    }

    public Order advance(String id, Status target) {
        Order current = find(id).orElseThrow(() -> new IllegalArgumentException("missing order " + id));
        if (target == null || !current.status().before(target)) {
            throw new IllegalStateException("cannot advance " + current.status() + " to " + target);
        }
        Order next = current.withStatus(target);
        orders.put(next.id(), next);
        return next;
    }

    public String summarize() {
        return orders.values().stream()
                .map(Order::display)
                .collect(Collectors.joining(" / "));
    }

    public List<Order> sortByAmount(boolean descending) {
        Comparator<Order> byAmount = Comparator.comparing(Order::amount);
        if (descending) {
            byAmount = byAmount.reversed();
        }
        return orders.values().stream().sorted(byAmount).toList();
    }

    private void validate(Order order) {
        Objects.requireNonNull(order, "order");
        if (order.amount().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("amount must not be negative");
        }
        if (order.status() == Status.CLOSED) {
            throw new IllegalStateException("closed order is final");
        }
    }

    public String snapshot() {
        StringBuilder builder = new StringBuilder();
        builder.append("workspace=").append(workspace).append('\n');
        builder.append("owner=").append(owner).append('\n');
        builder.append("version=").append(VERSION).append('\n');
        builder.append("created=").append(created).append('\n');
        builder.append("orders=").append(orders.size()).append('\n');
        builder.append("sequence=").append(sequence.get()).append('\n');
        builder.append("summary=").append(summarize()).append('\n');
        return builder.toString();
    }

    public String getWorkspace() {
        return workspace;
    }

    public String getOwner() {
        return owner;
    }

    public Instant getCreated() {
        return created;
    }

    public static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    public static void main(String[] args) {
        ComplexMergeDemo demo = new ComplexMergeDemo("demo");
        demo.register(new Order("A-100", "Alice", Status.PENDING, new BigDecimal("12.50"),
                Instant.now(), List.of("vip", "eu")));
        demo.register(new Order("A-101", "Bob", Status.PAID, new BigDecimal("99.00"),
                Instant.now(), List.of("retail")));
        demo.register(new Order("A-102", "Carol", Status.SHIPPED, new BigDecimal("7.25"),
                Instant.now(), List.of()));
        System.out.println(demo.snapshot());
        System.out.println(demo.stats().getAmount());
        System.out.println(demo.summarize());
    }
}
