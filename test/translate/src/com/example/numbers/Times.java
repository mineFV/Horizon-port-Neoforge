package com.example.numbers;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Month;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/** Dates, times of the day and tasks run later, as Mekanism's holidays use them: java.time's and the scheduled executors'. */
public final class Times {
    private Times() {}

    private static final int[][] DATES = {{2026, 12, 23}, {2024, 2, 29}, {1900, 2, 28}, {2000, 3, 1}, {1, 1, 1}, {0, 2, 29}, {-1, 12, 31}, {-4713, 11, 24}, {9999, 12, 31}, {10000, 1, 1},
        {999999999, 12, 31}, {-999999999, 1, 1}, {1970, 1, 1}};

    private static String attempt(Supplier<Object> what) {
        try {
            return String.valueOf(what.get());
        } catch (RuntimeException e) {
            return e.toString();
        }
    }

    public static String dates(int n) {
        int[] d = DATES[n];
        LocalDate date = LocalDate.of(d[0], d[1], d[2]);
        LocalDate same = LocalDate.ofEpochDay(date.toEpochDay());
        LocalDate other = LocalDate.of(2026, Month.DECEMBER, 22);
        String s = date + " " + date.getYear() + " " + date.getMonth() + " " + date.getMonthValue() + " " + date.getDayOfMonth() + " " + date.getDayOfYear() + " " + date.isLeapYear() + " "
                + date.lengthOfMonth() + " " + date.lengthOfYear() + " " + date.toEpochDay() + " " + date.hashCode() + " " + date.equals(same) + date.equals(other) + date.equals("x") + " "
                + same.hashCode() + " " + date.compareTo(other) + " " + other.compareTo(date) + " " + (date.getMonth() == same.getMonth()) + date.isAfter(other) + date.isBefore(other) + date.isEqual(same)
                + " " + new java.util.TreeSet<>(List.of(date, other, LocalDate.EPOCH.equals(date) ? LocalDate.MIN : LocalDate.EPOCH));
        // Days in a row about it, those a year has many times over, and years far away.
        long hash = 17;
        for (long step : new long[] {1, 365, 146097, 11111111}) {
            for (int k = -500; k <= 500; k++) {
                long day = date.toEpochDay() + k * step;
                if (day < LocalDate.MIN.toEpochDay() || day > LocalDate.MAX.toEpochDay()) continue;
                LocalDate then = LocalDate.ofEpochDay(day);
                hash = hash * 31 + then.toString().hashCode();
                hash = hash * 31 + then.hashCode() + then.getDayOfYear();
                if (then.toEpochDay() != day) s += " " + day;
            }
        }
        s += " " + hash + " " + LocalDate.MIN + LocalDate.MAX + LocalDate.EPOCH;
        return s + " " + attempt(() -> LocalDate.of(2023 + n, 2, 29)) + " " + attempt(() -> LocalDate.of(2023, n, 31)) + " " + attempt(() -> LocalDate.of(2023, 1, n * 4 - 2)) + " "
                + attempt(() -> LocalDate.of(1_000_000_000, 1, 1)) + " " + attempt(() -> LocalDate.ofEpochDay(365241780472L)) + " " + attempt(() -> LocalDate.of(2023, null, 1));
    }

    private static final LocalTime[] CLOCK = {LocalTime.MIDNIGHT, LocalTime.NOON, LocalTime.MAX, LocalTime.of(23, 59), LocalTime.of(0, 0, 1), LocalTime.of(5, 4, 3, 2), LocalTime.of(5, 4, 3, 20_000_000),
        LocalTime.of(5, 4, 3, 2_000), LocalTime.of(5, 4, 0, 1), LocalTime.ofSecondOfDay(86399), LocalTime.ofNanoOfDay(1), LocalTime.ofSecondOfDay(3600), LocalTime.of(13, 7, 59)};

    public static String clock(int n) {
        LocalTime time = CLOCK[n];
        StringBuilder b = new StringBuilder();
        b.append(time).append(' ').append(time.getHour()).append(' ').append(time.getMinute()).append(' ').append(time.getSecond()).append(' ').append(time.getNano()).append(' ')
                .append(time.toSecondOfDay()).append(' ').append(time.toNanoOfDay()).append(' ').append(time.hashCode()).append(' ').append(LocalTime.MIN == LocalTime.MIDNIGHT)
                .append(LocalTime.ofNanoOfDay(time.toNanoOfDay()).equals(time)).append(LocalTime.of(n, 0) == LocalTime.of(n, 0)).append(time.equals("x"));
        for (LocalTime other : CLOCK) {
            b.append(' ').append(time.compareTo(other)).append(time.isAfter(other)).append(time.isBefore(other));
            for (ChronoUnit unit : ChronoUnit.values()) {
                if (unit.isTimeBased()) b.append(',').append(time.until(other, unit)).append(unit.between(time, other) == time.until(other, unit) ? "" : "!");
            }
        }
        ChronoUnit unit = ChronoUnit.values()[n + 3];
        b.append(' ').append(unit).append(' ').append(unit.name()).append(' ').append(unit.isDateBased()).append(unit.isTimeBased()).append(unit.isDurationEstimated()).append(' ')
                .append(attempt(() -> time.until(LocalTime.NOON, unit))).append(' ').append(attempt(() -> time.until(null, unit))).append(' ').append(ChronoUnit.FOREVER.isDateBased());
        return b.append(' ').append(attempt(() -> LocalTime.of(n * 4, 0))).append(' ').append(attempt(() -> LocalTime.of(1, n * 10 - 10))).append(' ').append(attempt(() -> LocalTime.of(1, 1, 60)))
                .append(' ').append(attempt(() -> LocalTime.of(1, 1, 1, -n))).append(' ').append(attempt(() -> LocalTime.ofNanoOfDay(-n))).append(' ').append(attempt(() -> LocalTime.ofSecondOfDay(86400)))
                .toString();
    }

    /** The system's time zone as now() tells it: how far the local time is from the clock's, in minutes. */
    public static String today(int n) {
        LocalDate date;
        LocalTime time;
        long now;
        do {
            date = LocalDate.now();
            now = System.currentTimeMillis();
            time = LocalTime.now();
        } while (!date.equals(LocalDate.now()));
        long local = date.toEpochDay() * 86_400_000L + time.toNanoOfDay() / 1_000_000L;
        long left = time.until(LocalTime.MIDNIGHT, ChronoUnit.MILLIS);
        return "UTC and " + Math.floorDiv(local - now + 30_000L, 60_000L) + " minutes " + (left <= 0 && left > -86_400_000L);
    }

    // ---- tasks run later ----

    private static String outcome(Future<?> future) {
        try {
            return "gave " + future.get(20, TimeUnit.SECONDS);
        } catch (ExecutionException e) {
            return "failed: " + e.getCause();
        } catch (Exception e) {
            return e.toString();
        }
    }

    public static String timers(int n) throws InterruptedException {
        StringBuilder b = new StringBuilder();
        ScheduledExecutorService clock = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "clock" + n);
            t.setDaemon(true);
            return t;
        });
        // By the time each is due, then in the order they were given.
        List<String> ran = new ArrayList<>();
        ScheduledFuture<?> late = clock.schedule(() -> {
            ran.add("late");
        }, 160, TimeUnit.MILLISECONDS);
        ScheduledFuture<String> soon = clock.schedule(() -> {
            ran.add("soon on " + Thread.currentThread().getName() + Thread.currentThread().isDaemon());
            return "soon" + n;
        }, 60, TimeUnit.MILLISECONDS);
        clock.schedule(() -> ran.add("at once"), -5, TimeUnit.SECONDS);
        clock.execute(() -> ran.add("executed"));
        Future<Integer> given = clock.submit(() -> {
            ran.add("submitted");
            return n * 2;
        });
        ScheduledFuture<?> never = clock.schedule(() -> ran.add("never"), 10, TimeUnit.DAYS);
        b.append(late.compareTo(soon)).append(soon.compareTo(late)).append(soon.compareTo(soon)).append(never.getDelay(TimeUnit.HOURS)).append(never.isDone()).append(' ');
        b.append(outcome(given)).append(' ').append(outcome(soon)).append(' ').append(outcome(late)).append(' ').append(ran).append(late.isDone()).append(late.isCancelled()).append(late.getDelay(TimeUnit.DAYS))
                .append(' ');
        b.append(never.cancel(false)).append(never.cancel(false)).append(never.isCancelled()).append(never.isDone()).append(outcome(never)).append(' ');
        // Again and again until one fails, each a period after the one before was due.
        long start = System.nanoTime();
        List<Boolean> times = new ArrayList<>();
        ScheduledFuture<?> rate = clock.scheduleAtFixedRate(() -> {
            times.add(System.nanoTime() - start >= times.size() * 5_000_000L);
            if (times.size() == 3 + n % 3) throw new IllegalStateException("stop" + n);
        }, 0, 5, TimeUnit.MILLISECONDS);
        b.append(outcome(rate)).append(times).append(rate.isDone()).append(rate.isCancelled()).append(rate.cancel(true)).append(' ');
        // Or until it is cancelled, by itself here: what it does then goes on.
        CompletableFuture<ScheduledFuture<?>> itself = new CompletableFuture<>();
        List<String> runs = new ArrayList<>();
        ScheduledFuture<?> delay = clock.scheduleWithFixedDelay(() -> {
            runs.add("run");
            if (runs.size() == 2) {
                runs.add("cancelled " + itself.join().cancel(false));
                runs.add("after");
            }
        }, 1, 1, TimeUnit.MILLISECONDS);
        itself.complete(delay);
        b.append(outcome(delay)).append(delay.isCancelled()).append(delay.isDone());
        b.append(outcome(clock.schedule(() -> runs.toString(), 10, TimeUnit.MILLISECONDS))).append(' ');
        b.append(attempt(() -> clock.scheduleAtFixedRate(() -> {}, 0, 0, TimeUnit.SECONDS))).append(attempt(() -> clock.scheduleWithFixedDelay(() -> {}, 0, -n, TimeUnit.SECONDS)))
                .append(attempt(() -> clock.schedule((Runnable) null, 0, TimeUnit.SECONDS))).append(attempt(() -> clock.schedule(() -> {}, 0, null))).append(' ');
        // Shut down: what was to run once still does, what runs again and again is cancelled, nothing new is taken.
        ScheduledFuture<String> last = clock.schedule(() -> "last", 20, TimeUnit.MILLISECONDS);
        ScheduledFuture<?> hourly = clock.scheduleAtFixedRate(() -> ran.add("hourly"), 1, 1, TimeUnit.HOURS);
        clock.shutdown();
        String refused = "taken";
        try {
            clock.schedule(() -> ran.add("no"), 0, TimeUnit.SECONDS);
        } catch (java.util.concurrent.RejectedExecutionException e) {
            refused = "refused";
        }
        b.append(clock.isShutdown()).append(clock.isTerminated()).append(hourly.isCancelled()).append(refused).append(outcome(last)).append(clock.awaitTermination(20, TimeUnit.SECONDS))
                .append(clock.isTerminated()).append(' ');
        // Shut down at once: what waits is handed back, not cancelled.
        ScheduledExecutorService pool = Executors.newScheduledThreadPool(2);
        CompletableFuture<Integer> first = new CompletableFuture<>();
        CompletableFuture<Integer> second = new CompletableFuture<>();
        Future<Integer> one = pool.submit(() -> {
            first.complete(n);
            return second.join() + 1;
        });
        Future<Integer> two = pool.schedule(() -> {
            second.complete(-n);
            return first.join() + 2;
        }, 0, TimeUnit.SECONDS);
        b.append(outcome(one)).append(outcome(two)).append(' ');
        ScheduledFuture<?> waiting = pool.schedule(() -> {}, 1, TimeUnit.HOURS);
        ScheduledFuture<?> later = pool.scheduleAtFixedRate(() -> {}, 2, 1, TimeUnit.HOURS);
        List<Runnable> left = pool.shutdownNow();
        b.append(left.size()).append(left.get(0) == waiting).append(left.get(1) == later).append(waiting.isCancelled()).append(later.isDone()).append(pool.awaitTermination(20, TimeUnit.SECONDS))
                .append(pool.getClass().getName()).append(' ');
        try {
            Executors.newScheduledThreadPool(-1);
        } catch (IllegalArgumentException e) {
            // Its message isn't Java 21's in Java 25.
            b.append("no such pool");
        }
        return b.toString();
    }
}
