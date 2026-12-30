package judge;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Phaser;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.RecursiveAction;
import java.util.concurrent.RecursiveTask;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicLongArray;
import java.util.concurrent.atomic.AtomicMarkableReference;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.concurrent.atomic.AtomicStampedReference;
import java.util.concurrent.atomic.DoubleAccumulator;
import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAccumulator;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.LockSupport;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.concurrent.locks.StampedLock;

public final class Threads {
    private static final int KINDS = 50;

    private Threads() {}

    @FunctionalInterface
    private interface Action {
        Object run() throws Exception;
    }

    private static final class Rng {
        private long s;

        Rng(int seed) {
            this.s = ((long) seed * 0x9E3779B97F4A7C15L) ^ 0xBF58476D1CE4E5B9L;
        }

        long nextLong() {
            long z = (s += 0x9E3779B97F4A7C15L);
            z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
            z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
            return z ^ (z >>> 31);
        }

        int nextInt(int bound) {
            return Math.floorMod(nextLong(), bound);
        }

        int range(int lo, int hi) {
            return lo + nextInt(hi - lo + 1);
        }

        boolean nextBool() {
            return (nextLong() & 1L) != 0;
        }
    }

    private static void rec(StringBuilder sb, String tag, Action act) {
        sb.append(tag).append('=');
        try {
            Object v = act.run();
            sb.append(v);
        } catch (Throwable t) {
            sb.append("EXC:").append(t.getClass().getSimpleName());
        }
        sb.append('\n');
    }

    private static final class SumTask extends RecursiveTask<Long> {
        private static final long serialVersionUID = 1L;
        private final int lo, hi;

        SumTask(int lo, int hi) {
            this.lo = lo;
            this.hi = hi;
        }

        @Override
        protected Long compute() {
            if (hi - lo <= 8) {
                long s = 0;
                for (int i = lo; i < hi; i++) s += i;
                return s;
            }
            int mid = (lo + hi) >>> 1;
            SumTask left = new SumTask(lo, mid);
            SumTask right = new SumTask(mid, hi);
            left.fork();
            long rv = right.compute();
            long lv = left.join();
            return lv + rv;
        }
    }

    private static final class FillAction extends RecursiveAction {
        private static final long serialVersionUID = 1L;
        private final int[] arr;
        private final int lo, hi;

        FillAction(int[] arr, int lo, int hi) {
            this.arr = arr;
            this.lo = lo;
            this.hi = hi;
        }

        @Override
        protected void compute() {
            if (hi - lo <= 4) {
                for (int i = lo; i < hi; i++) arr[i] = i * 3 + 1;
                return;
            }
            int mid = (lo + hi) >>> 1;
            invokeAll(new FillAction(arr, lo, mid), new FillAction(arr, mid, hi));
        }
    }

    public static String run(int n) {
        Rng r = new Rng(n);
        StringBuilder sb = new StringBuilder(1024);
        int kind = Math.floorMod(n, KINDS);
        sb.append("k=").append(kind).append('\n');

        try {
        switch (kind) {
            case 0 -> { // ArrayBlockingQueue single-thread: bounds, offer, add, poll, peek, take, put, drainTo, iter
                int cap = r.range(2, 5);
                ArrayBlockingQueue<Integer> q = new ArrayBlockingQueue<>(cap, r.nextBool());
                rec(sb, "init", () -> q.size() + "," + q.remainingCapacity() + "," + q.peek() + "," + q.poll());
                List<Boolean> offs = new ArrayList<>();
                for (int i = 0; i < cap + 2; i++) offs.add(q.offer(i * 10));
                rec(sb, "offs", () -> offs + "|sz=" + q.size() + "|rem=" + q.remainingCapacity() + "|q=" + q);
                rec(sb, "addFull", () -> q.add(999));
                rec(sb, "offTo", () -> q.offer(999, 0, TimeUnit.NANOSECONDS));
                rec(sb, "pk", () -> q.peek() + "|" + q.contains(10) + "|" + q.remove(10) + "|" + q.size());
                List<Integer> it = new ArrayList<>();
                for (Integer x : q) it.add(x);
                rec(sb, "it", () -> it + "|arr=" + Arrays.toString(q.toArray(new Integer[0])));
                List<Integer> drained = new ArrayList<>();
                int d1 = q.drainTo(drained, 1);
                int d2 = q.drainTo(drained);
                rec(sb, "dr", () -> d1 + "," + d2 + ":" + drained + "|empty=" + q.isEmpty() + "|rem=" + q.remainingCapacity());
                rec(sb, "pollTo", () -> q.poll(0, TimeUnit.NANOSECONDS));
                rec(sb, "badCap", () -> new ArrayBlockingQueue<Integer>(0));
                rec(sb, "nullEl", () -> q.offer(null));
                rec(sb, "selfDr", () -> q.drainTo(q));
            }
            case 1 -> { // ArrayBlockingQueue collection ctor, removeIf, removeAll, retainAll, forEach, clear, iterator.remove
                ArrayBlockingQueue<Integer> q = new ArrayBlockingQueue<>(6, false, List.of(1, 2, 3, 4, 5));
                q.removeIf(x -> x % 2 == 0);
                q.retainAll(List.of(1, 3, 5, 9));
                q.removeAll(List.of(5));
                List<Integer> fe = new ArrayList<>();
                q.forEach(fe::add);
                Iterator<Integer> it = q.iterator();
                int first = it.next();
                it.remove();
                rec(sb, "ops", () -> fe + "|first=" + first + "|after=" + q + "|sp=" + q.spliterator().estimateSize());
                q.clear();
                rec(sb, "clr", () -> q.size() + "," + q.remainingCapacity());
                rec(sb, "tooBig", () -> new ArrayBlockingQueue<>(2, false, List.of(1, 2, 3)));
            }
            case 2 -> { // LinkedBlockingQueue single-thread full API
                int cap = r.range(2, 5);
                LinkedBlockingQueue<String> q = new LinkedBlockingQueue<>(cap);
                for (int i = 0; i < cap + 1; i++) q.offer("s" + i);
                rec(sb, "full", () -> q + "|sz=" + q.size() + "|rem=" + q.remainingCapacity()
                        + "|offTo=" + q.offer("x", 0, TimeUnit.NANOSECONDS));
                String p1 = q.poll();
                q.put("last");
                List<String> dr = new ArrayList<>();
                int dc = q.drainTo(dr, 1);
                rec(sb, "dr", () -> p1 + "|dc=" + dc + ":" + dr + "|pk=" + q.peek() + "|tk=" + q.take() + "|sz=" + q.size());
                LinkedBlockingQueue<String> unb = new LinkedBlockingQueue<>(List.of("a", "b", "c"));
                unb.removeIf(s -> s.equals("b"));
                rec(sb, "unb", () -> unb + "|rem=" + unb.remainingCapacity() + "|cont=" + unb.contains("a"));
                rec(sb, "bad", () -> new LinkedBlockingQueue<String>(0));
            }
            case 3 -> { // PriorityBlockingQueue single-thread: natural & comparator, drainTo, bounds
                PriorityBlockingQueue<Integer> pq = new PriorityBlockingQueue<>(4, Comparator.reverseOrder());
                for (int i = 0; i < 6; i++) pq.offer(r.range(-20, 20));
                rec(sb, "meta", () -> pq.size() + "|rem=" + pq.remainingCapacity() + "|cmp=" + (pq.comparator() != null)
                        + "|pk=" + pq.peek());
                List<Integer> sorted = new ArrayList<>();
                pq.drainTo(sorted, 3);
                while (!pq.isEmpty()) sorted.add(pq.poll());
                rec(sb, "ord", () -> sorted + "|emptyPoll=" + pq.poll(0, TimeUnit.NANOSECONDS));
                PriorityBlockingQueue<Integer> nat = new PriorityBlockingQueue<>(List.of(5, 1, 3, 2, 4));
                List<Integer> d = new ArrayList<>();
                nat.drainTo(d);
                rec(sb, "nat", () -> d + "|cmp=" + nat.comparator());
                rec(sb, "nullE", () -> nat.offer(null));
                rec(sb, "badCap", () -> new PriorityBlockingQueue<Integer>(0));
            }
            case 4 -> { // ConcurrentLinkedQueue & ConcurrentLinkedDeque single-thread
                ConcurrentLinkedQueue<String> clq = new ConcurrentLinkedQueue<>(List.of("a", "b", "c"));
                clq.offer("d");
                clq.add("e");
                clq.addAll(List.of("f", "g"));
                clq.remove("b");
                clq.removeIf(s -> s.equals("e"));
                rec(sb, "clq", () -> clq + "|sz=" + clq.size() + "|pk=" + clq.peek() + "|pl=" + clq.poll() + "|rem=" + clq.size());
                ConcurrentLinkedDeque<String> dq = new ConcurrentLinkedDeque<>(List.of("m"));
                dq.addFirst("a"); dq.addLast("z"); dq.offerFirst("0"); dq.offerLast("9"); dq.push("P");
                rec(sb, "dq1", () -> dq + "|f=" + dq.peekFirst() + "," + dq.getFirst() + "|l=" + dq.peekLast() + "," + dq.getLast());
                rec(sb, "dq2", () -> dq.pop() + "," + dq.pollFirst() + "," + dq.pollLast() + "," + dq.removeFirst() + "," + dq.removeLast());
                dq.addAll(List.of("x", "y", "x", "z"));
                dq.removeFirstOccurrence("x");
                dq.removeLastOccurrence("x");
                List<String> desc = new ArrayList<>();
                dq.descendingIterator().forEachRemaining(desc::add);
                rec(sb, "dq3", () -> dq + "|desc=" + desc);
                dq.clear();
                rec(sb, "dqEmp", () -> dq.isEmpty() + "|getF=" + dq.peekFirst());
                rec(sb, "dqEx", () -> dq.removeFirst());
            }
            case 5 -> { // ConcurrentHashMap single-thread: basic, atomic ops, views, bulk ops
                ConcurrentHashMap<String, Integer> m = new ConcurrentHashMap<>(8, 0.75f, 2);
                m.put("a", 1);
                m.putIfAbsent("a", 2);
                m.putIfAbsent("b", 2);
                m.replace("b", 2, 20);
                m.replace("b", 21);
                m.computeIfAbsent("c", k -> 3);
                m.computeIfPresent("c", (k, v) -> v * 10);
                m.compute("d", (k, v) -> v == null ? 4 : v + 1);
                m.merge("d", 6, Integer::sum);
                rec(sb, "vals", () -> m.size() + "," + m.mappingCount() + "," + m.get("a") + "," + m.get("b")
                        + "," + m.get("c") + "," + m.get("d") + "," + m.getOrDefault("z", -1)
                        + "|cont=" + m.contains(21) + "," + m.containsValue(30) + "," + m.containsKey("a"));
                rec(sb, "red", () -> m.reduceValuesToInt(Long.MAX_VALUE, Integer::intValue, 0, Integer::sum)
                        + "|" + m.reduceToLong(Long.MAX_VALUE, (k, v) -> v.longValue(), 0L, Long::sum)
                        + "|" + m.reduceEntriesToDouble(Long.MAX_VALUE, e -> e.getValue().doubleValue(), 0.0, Double::sum)
                        + "|" + m.reduceKeys(Long.MAX_VALUE, (a, b) -> a.compareTo(b) < 0 ? a : b));
                rec(sb, "srch", () -> m.searchKeys(Long.MAX_VALUE, k -> k.equals("c") ? k : null)
                        + "|" + m.searchValues(Long.MAX_VALUE, v -> v == 21 ? v : null)
                        + "|" + m.search(Long.MAX_VALUE, (k, v) -> v == 10 ? k : null));
                ConcurrentHashMap.KeySetView<String, Boolean> ks = ConcurrentHashMap.newKeySet(4);
                ks.add("x"); ks.add("y");
                rec(sb, "ks", () -> ks.size() + "," + ks.contains("x") + "|h=" + m.hashCode());
                rec(sb, "npe", () -> m.put(null, 1));
                rec(sb, "npe2", () -> m.put("x", null));
            }
            case 6 -> { // ConcurrentSkipListMap single-thread: navigable, submaps, polling, views
                ConcurrentSkipListMap<Integer, String> m = new ConcurrentSkipListMap<>();
                for (int i = 1; i <= 6; i++) m.put(i * 10, "v" + i);
                rec(sb, "nav", () -> m.firstKey() + "," + m.lastKey() + "|" + m.lowerKey(30) + "," + m.floorKey(30)
                        + "," + m.ceilingKey(35) + "," + m.higherKey(30));
                rec(sb, "ent", () -> m.lowerEntry(20) + "|" + m.floorEntry(25) + "|" + m.ceilingEntry(25)
                        + "|" + m.higherEntry(20) + "|" + m.firstEntry() + "|" + m.lastEntry());
                rec(sb, "sub", () -> m.subMap(20, true, 50, false) + "|" + m.headMap(30, true)
                        + "|" + m.tailMap(40, false) + "|" + m.descendingKeySet());
                rec(sb, "poll", () -> m.pollFirstEntry() + "|" + m.pollLastEntry() + "|sz=" + m.size());
                ConcurrentSkipListMap<Integer, String> cl = m.clone();
                rec(sb, "cl", () -> cl.equals(m) + "|" + cl.replace(20, "v2", "V2") + "|" + cl.get(20));
                rec(sb, "putF", () -> m.putFirst(1, "x"));
            }
            case 7 -> { // ConcurrentSkipListSet single-thread full API
                ConcurrentSkipListSet<Integer> s = new ConcurrentSkipListSet<>(List.of(50, 10, 40, 20, 30));
                rec(sb, "ord", () -> s + "|f=" + s.first() + "|l=" + s.last()
                        + "|lo=" + s.lower(30) + "|fl=" + s.floor(30) + "|ce=" + s.ceiling(25) + "|hi=" + s.higher(30));
                rec(sb, "sub", () -> s.subSet(20, true, 40, false) + "|" + s.headSet(30, true)
                        + "|" + s.tailSet(30, false) + "|" + s.descendingSet());
                List<Integer> desc = new ArrayList<>();
                s.descendingIterator().forEachRemaining(desc::add);
                rec(sb, "poll", () -> desc + "|pf=" + s.pollFirst() + "|pl=" + s.pollLast() + "|rem=" + s);
                ConcurrentSkipListSet<Integer> cl = s.clone();
                rec(sb, "cl", () -> cl.equals(s) + "|" + cl.removeAll(List.of(20, 99)) + "|" + cl);
                rec(sb, "addF", () -> { s.addFirst(1); return "ok"; });
            }
            case 8 -> { // CopyOnWriteArrayList & CopyOnWriteArraySet single-thread (incl. snapshot iterator!)
                CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>(new String[]{"a", "b", "c", "b"});
                Iterator<String> snap = list.iterator();
                list.add("d");
                list.addFirst("0");
                list.addLast("z");
                list.addIfAbsent("b");
                list.addIfAbsent("e");
                int added = list.addAllAbsent(List.of("a", "f", "g", "f"));
                List<String> snapSeen = new ArrayList<>();
                snap.forEachRemaining(snapSeen::add);
                rec(sb, "snap", () -> snapSeen + "|now=" + list + "|added=" + added);
                rec(sb, "idx", () -> list.indexOf("b") + "," + list.indexOf("b", 3) + "," + list.lastIndexOf("b")
                        + "," + list.lastIndexOf("b", 3) + "|" + list.getFirst() + "," + list.getLast());
                list.removeFirst(); list.removeLast();
                list.replaceAll(String::toUpperCase);
                list.sort(Comparator.naturalOrder());
                rec(sb, "rev", () -> list + "|rev=" + list.reversed() + "|sub=" + list.subList(1, 4));
                ListIterator<String> li = list.listIterator();
                rec(sb, "noRem", () -> { li.next(); li.remove(); return "ok"; });
                CopyOnWriteArraySet<String> set = new CopyOnWriteArraySet<>(List.of("x", "y", "x", "z"));
                set.removeIf(s -> s.equals("y"));
                rec(sb, "set", () -> set + "|sz=" + set.size() + "|eq=" + set.equals(List.of("x", "z")));
            }
            case 9 -> { // ReentrantLock single-thread: reentrant counts, tryLock, unlock mismatch, Condition errors
                ReentrantLock lock = new ReentrantLock(r.nextBool());
                rec(sb, "init", () -> lock.isFair() + "," + lock.isLocked() + "," + lock.isHeldByCurrentThread()
                        + "," + lock.getHoldCount() + "," + lock.hasQueuedThreads() + "," + lock.getQueueLength());
                lock.lock();
                lock.lockInterruptibly();
                boolean tl1 = lock.tryLock();
                boolean tl2 = lock.tryLock(0, TimeUnit.NANOSECONDS);
                rec(sb, "held", () -> tl1 + "," + tl2 + "|hc=" + lock.getHoldCount()
                        + "|locked=" + lock.isLocked() + "|byMe=" + lock.isHeldByCurrentThread()
                        + "|hqt=" + lock.hasQueuedThread(Thread.currentThread()));
                Condition cond = lock.newCondition();
                rec(sb, "waiters", () -> lock.hasWaiters(cond) + "," + lock.getWaitQueueLength(cond));
                for (int i = 0; i < 4; i++) lock.unlock();
                rec(sb, "rel", () -> lock.isLocked() + "," + lock.getHoldCount());
                rec(sb, "badUnl", () -> { lock.unlock(); return "ok"; });
                rec(sb, "badSig", () -> { cond.signal(); return "ok"; });
                rec(sb, "badWait", () -> { cond.awaitNanos(0); return "ok"; });
                rec(sb, "badWQL", () -> lock.getWaitQueueLength(cond));
            }
            case 10 -> { // ReentrantReadWriteLock single-thread: read/write hold counts, downgrade, unlock errors
                ReentrantReadWriteLock rwl = new ReentrantReadWriteLock(r.nextBool());
                ReentrantReadWriteLock.ReadLock rl = rwl.readLock();
                ReentrantReadWriteLock.WriteLock wl = rwl.writeLock();
                wl.lock();
                wl.lock();
                boolean rDown = rl.tryLock();
                rec(sb, "down", () -> rwl.isFair() + "|wl=" + rwl.isWriteLocked() + "," + rwl.isWriteLockedByCurrentThread()
                        + "|whc=" + rwl.getWriteHoldCount() + "|rDown=" + rDown + "|rhc=" + rwl.getReadHoldCount()
                        + "|rc=" + rwl.getReadLockCount());
                wl.unlock();
                wl.unlock();
                boolean wWhileR = wl.tryLock();
                rec(sb, "upFail", () -> "wl=" + rwl.isWriteLocked() + "|rc=" + rwl.getReadLockCount() + "|wWhileR=" + wWhileR);
                rl.unlock();
                rec(sb, "free", () -> rwl.isWriteLocked() + "," + rwl.getReadLockCount() + "," + rwl.getQueueLength()
                        + "," + rwl.hasQueuedThreads() + "," + rwl.hasQueuedThread(Thread.currentThread()));
                wl.lock();
                Condition wc = wl.newCondition();
                rec(sb, "wcond", () -> rwl.hasWaiters(wc) + "," + rwl.getWaitQueueLength(wc));
                wl.unlock();
                rec(sb, "badRUnl", () -> { rl.unlock(); return "ok"; });
                rec(sb, "badWUnl", () -> { wl.unlock(); return "ok"; });
                rec(sb, "badRCond", () -> rl.newCondition());
            }
            case 11 -> { // StampedLock single-thread: write/read/optimistic, conversions, stamp predicates, views, errors
                StampedLock sl = new StampedLock();
                long opt = sl.tryOptimisticRead();
                rec(sb, "opt", () -> StampedLock.isOptimisticReadStamp(opt) + "," + StampedLock.isLockStamp(opt)
                        + "," + sl.validate(opt));
                long ws = sl.tryWriteLock();
                rec(sb, "wr", () -> StampedLock.isWriteLockStamp(ws) + "," + sl.isWriteLocked()
                        + "|optVal=" + sl.validate(opt) + "|rTry=" + sl.tryReadLock() + "|wTry=" + sl.tryWriteLock());
                long rs = sl.tryConvertToReadLock(ws);
                rec(sb, "toR", () -> StampedLock.isReadLockStamp(rs) + "," + sl.isWriteLocked()
                        + "," + sl.isReadLocked() + "," + sl.getReadLockCount());
                long ws2 = sl.tryConvertToWriteLock(rs);
                rec(sb, "toW", () -> StampedLock.isWriteLockStamp(ws2) + "," + sl.isWriteLocked());
                long opt2 = sl.tryConvertToOptimisticRead(ws2);
                rec(sb, "toOpt", () -> StampedLock.isOptimisticReadStamp(opt2) + "," + sl.isWriteLocked() + "," + sl.validate(opt2));
                long rs2 = sl.readLock();
                sl.unlock(rs2);
                long rs3 = sl.readLockInterruptibly();
                sl.unlockRead(rs3);
                long rs4 = sl.tryReadLock(0, TimeUnit.NANOSECONDS);
                sl.unlockRead(rs4);
                long ws4 = sl.writeLockInterruptibly();
                sl.unlockWrite(ws4);
                long ws5 = sl.tryWriteLock(0, TimeUnit.NANOSECONDS);
                sl.unlockWrite(ws5);
                long ws3 = sl.writeLock();
                rec(sb, "tuw", () -> sl.tryUnlockWrite() + "," + sl.tryUnlockWrite() + "," + sl.tryUnlockRead());
                rec(sb, "badUnl", () -> { sl.unlockWrite(ws3); return "ok"; });
                rec(sb, "badUnl0", () -> { sl.unlock(0L); return "ok"; });
                ReadWriteLock rwl = sl.asReadWriteLock();
                Lock rl = sl.asReadLock();
                Lock wl = sl.asWriteLock();
                rl.lock(); rl.unlock();
                wl.lock(); wl.unlock();
                rec(sb, "views", () -> (rwl.readLock() != null) + "," + sl.isWriteLocked() + "," + sl.isReadLocked());
            }
            case 12 -> { // LockSupport single-thread: unpark permit + park/parkNanos/blocker
                Thread me = Thread.currentThread();
                LockSupport.unpark(me);
                LockSupport.park("blk1");
                rec(sb, "p1", () -> LockSupport.getBlocker(me));
                LockSupport.setCurrentBlocker("blk2");
                Object b = LockSupport.getBlocker(me);
                LockSupport.setCurrentBlocker(null);
                LockSupport.unpark(me);
                LockSupport.park();
                LockSupport.parkNanos("blk3", 0L);
                LockSupport.parkNanos(0L);
                rec(sb, "p2", () -> b + "|" + LockSupport.getBlocker(me));
            }
            case 13 -> { // AtomicBoolean full API
                AtomicBoolean ab = new AtomicBoolean(r.nextBool());
                boolean init = ab.get();
                boolean cas1 = ab.compareAndSet(init, !init);
                boolean cas2 = ab.compareAndSet(init, !init);
                boolean old = ab.getAndSet(true);
                ab.lazySet(false);
                ab.setPlain(true);
                boolean gp = ab.getPlain();
                ab.setOpaque(false);
                boolean go = ab.getOpaque();
                ab.setRelease(true);
                boolean ga = ab.getAcquire();
                boolean cae = ab.compareAndExchange(true, false);
                boolean caeA = ab.compareAndExchangeAcquire(false, true);
                boolean caeR = ab.compareAndExchangeRelease(true, false);
                while (!ab.weakCompareAndSetPlain(false, true)) {}
                while (!ab.weakCompareAndSetVolatile(true, false)) {}
                while (!ab.weakCompareAndSetAcquire(false, true)) {}
                while (!ab.weakCompareAndSetRelease(true, false)) {}
                rec(sb, "ab", () -> init + "|" + cas1 + "," + cas2 + "|" + old + "|" + gp + "," + go + "," + ga
                        + "|" + cae + "," + caeA + "," + caeR + "|end=" + ab + "|def=" + new AtomicBoolean());
            }
            case 14 -> { // AtomicInteger full API
                int v0 = r.range(-100, 100);
                AtomicInteger ai = new AtomicInteger(v0);
                ai.set(v0); ai.lazySet(v0);
                boolean casOk = ai.compareAndSet(v0, v0 + 1);
                int oldV = ai.getAndSet(v0);
                rec(sb, "ops1", () -> casOk + "," + oldV + "|" + ai.getAndIncrement() + "," + ai.incrementAndGet() + "," + ai.getAndDecrement()
                        + "," + ai.decrementAndGet() + "," + ai.getAndAdd(5) + "," + ai.addAndGet(-3));
                rec(sb, "fn", () -> ai.getAndUpdate(x -> x * 2) + "," + ai.updateAndGet(x -> x + 1)
                        + "," + ai.getAndAccumulate(10, Integer::sum) + "," + ai.accumulateAndGet(2, (a, b) -> a - b));
                int cur = ai.get();
                int cae = ai.compareAndExchange(cur, cur + 7);
                int caeA = ai.compareAndExchangeAcquire(cur + 7, cur + 8);
                int caeR = ai.compareAndExchangeRelease(cur + 8, cur + 9);
                while (!ai.weakCompareAndSetPlain(cur + 9, 42)) {}
                while (!ai.weakCompareAndSetVolatile(42, 43)) {}
                while (!ai.weakCompareAndSetAcquire(43, 44)) {}
                while (!ai.weakCompareAndSetRelease(44, 45)) {}
                ai.setPlain(10); ai.setOpaque(11); ai.setRelease(12);
                rec(sb, "mem", () -> cae + "," + caeA + "," + caeR + "|" + ai.getPlain() + "," + ai.getOpaque()
                        + "," + ai.getAcquire() + "|num=" + ai.intValue() + "," + ai.longValue()
                        + "," + ai.floatValue() + "," + ai.doubleValue() + "|str=" + ai);
            }
            case 15 -> { // AtomicLong full API
                long v0 = r.range(-1000, 1000);
                AtomicLong al = new AtomicLong(v0);
                al.set(v0);
                boolean casOk = al.compareAndSet(v0, v0 + 1);
                long oldV = al.getAndSet(v0);
                rec(sb, "ops1", () -> casOk + "," + oldV + "|" + al.getAndIncrement() + "," + al.incrementAndGet() + "," + al.getAndDecrement()
                        + "," + al.decrementAndGet() + "," + al.getAndAdd(10L) + "," + al.addAndGet(-4L));
                rec(sb, "fn", () -> al.getAndUpdate(x -> x * 3) + "," + al.updateAndGet(x -> x - 1)
                        + "," + al.getAndAccumulate(5L, Long::sum) + "," + al.accumulateAndGet(2L, (a, b) -> a * b));
                long cur = al.get();
                long cae = al.compareAndExchange(cur, 100L);
                long caeA = al.compareAndExchangeAcquire(100L, 101L);
                long caeR = al.compareAndExchangeRelease(101L, 102L);
                while (!al.weakCompareAndSetPlain(102L, 103L)) {}
                while (!al.weakCompareAndSetVolatile(103L, 104L)) {}
                while (!al.weakCompareAndSetAcquire(104L, 105L)) {}
                while (!al.weakCompareAndSetRelease(105L, 106L)) {}
                al.setPlain(197L); al.setOpaque(198L); al.setRelease(199L); al.lazySet(200L);
                rec(sb, "mem", () -> cae + "," + caeA + "," + caeR + "|" + al.getPlain() + "," + al.getOpaque()
                        + "," + al.getAcquire() + "|num=" + al.intValue() + "," + al.longValue()
                        + "," + al.floatValue() + "," + al.doubleValue() + "|str=" + al);
            }
            case 16 -> { // AtomicReference, AtomicStampedReference, AtomicMarkableReference
                String s0 = "a";
                String s1 = "b";
                AtomicReference<String> ar = new AtomicReference<>(s0);
                ar.set(s0);
                boolean cas = ar.compareAndSet(s0, s1);
                String old = ar.getAndSet("c");
                String gu = ar.getAndUpdate(x -> x + "0");
                String upd = ar.updateAndGet(x -> x + "!");
                String ga = ar.getAndAccumulate("_", (a, b) -> a + b);
                String acc = ar.accumulateAndGet("?", (a, b) -> a + b);
                ar.setRelease("r");
                rec(sb, "ar", () -> cas + "|" + old + "|" + gu + "|" + upd + "|" + ga + "|" + acc + "|" + ar.getAcquire() + "|" + ar);
                AtomicStampedReference<String> asr = new AtomicStampedReference<>(s0, 1);
                int[] st = new int[1];
                String r0 = asr.get(st);
                boolean sCas1 = asr.compareAndSet(s0, s1, 2, 3);
                boolean sCas2 = asr.compareAndSet(s0, s1, 1, 2);
                while (!asr.weakCompareAndSet(s1, s0, 2, 3)) {}
                asr.set(s1, 4);
                boolean att = asr.attemptStamp(s1, 9);
                rec(sb, "asr", () -> r0 + "@" + st[0] + "|" + sCas1 + "," + sCas2 + "," + att
                        + "|" + asr.getReference() + "@" + asr.getStamp());
                AtomicMarkableReference<String> amr = new AtomicMarkableReference<>(s0, false);
                boolean[] mk = new boolean[1];
                String m0 = amr.get(mk);
                boolean mCas = amr.compareAndSet(s0, s1, false, true);
                while (!amr.weakCompareAndSet(s1, s0, true, false)) {}
                amr.set(s1, true);
                boolean mAtt = amr.attemptMark(s1, false);
                rec(sb, "amr", () -> m0 + ":" + mk[0] + "|" + mCas + "," + mAtt
                        + "|" + amr.getReference() + ":" + amr.isMarked());
            }
            case 17 -> { // AtomicIntegerArray, AtomicLongArray, AtomicReferenceArray
                AtomicIntegerArray aia = new AtomicIntegerArray(new int[]{1, 2, 3});
                aia.getAndAdd(0, 10);
                aia.incrementAndGet(1);
                aia.accumulateAndGet(2, 5, (a, b) -> a * b);
                int c0 = aia.compareAndExchange(0, 11, 99);
                aia.setRelease(1, 50);
                rec(sb, "aia", () -> aia.length() + "|" + c0 + "|" + aia.getAcquire(1) + "|" + aia);
                AtomicLongArray ala = new AtomicLongArray(new long[]{10L, 20L});
                ala.addAndGet(0, 5L);
                ala.updateAndGet(1, x -> x * 2);
                rec(sb, "ala", () -> ala.length() + "|" + ala);
                AtomicReferenceArray<String> ara = new AtomicReferenceArray<>(new String[]{"x", "y"});
                ara.compareAndSet(0, "x", "X");
                ara.getAndUpdate(1, s -> s + "1");
                rec(sb, "ara", () -> ara.length() + "|" + ara);
                rec(sb, "oob", () -> aia.get(5));
                rec(sb, "neg", () -> new AtomicIntegerArray(-1));
            }
            case 18 -> { // LongAdder, DoubleAdder, LongAccumulator, DoubleAccumulator
                LongAdder la = new LongAdder();
                la.add(r.range(-10, 10));
                la.increment(); la.increment(); la.decrement();
                long s1 = la.sum();
                long s2 = la.sumThenReset();
                la.add(7); la.reset();
                rec(sb, "la", () -> s1 + "," + s2 + "," + la.sum() + "|" + la.intValue() + "," + la.longValue()
                        + "," + la.floatValue() + "," + la.doubleValue() + "|" + la);
                DoubleAdder da = new DoubleAdder();
                da.add(1.5); da.add(2.25);
                double ds1 = da.sum();
                double ds2 = da.sumThenReset();
                da.add(3.0); da.reset();
                rec(sb, "da", () -> ds1 + "," + ds2 + "," + da.sum() + "|" + da.intValue() + "," + da.longValue()
                        + "," + da.floatValue() + "," + da.doubleValue() + "|" + da);
                LongAccumulator lacc = new LongAccumulator(Long::max, Long.MIN_VALUE);
                lacc.accumulate(10); lacc.accumulate(50); lacc.accumulate(25);
                long lv = lacc.getThenReset();
                lacc.accumulate(5); lacc.reset();
                rec(sb, "lacc", () -> lv + "," + lacc.get() + "|" + lacc.intValue() + "," + lacc.longValue()
                        + "," + lacc.floatValue() + "," + lacc.doubleValue() + "|" + lacc);
                DoubleAccumulator dacc = new DoubleAccumulator(Double::sum, 0.0);
                dacc.accumulate(0.5); dacc.accumulate(1.25);
                double dv = dacc.getThenReset();
                dacc.accumulate(2.0); dacc.reset();
                rec(sb, "dacc", () -> dv + "," + dacc.get() + "|" + dacc.intValue() + "," + dacc.longValue()
                        + "," + dacc.floatValue() + "," + dacc.doubleValue() + "|" + dacc);
            }
            case 19 -> { // CountDownLatch, Semaphore, Phaser single-thread
                CountDownLatch cdl = new CountDownLatch(2);
                boolean aw0 = cdl.await(0, TimeUnit.NANOSECONDS);
                cdl.countDown();
                long mid = cdl.getCount();
                cdl.countDown();
                cdl.countDown();
                boolean aw1 = cdl.await(0, TimeUnit.NANOSECONDS);
                rec(sb, "cdl", () -> aw0 + "," + mid + "," + cdl.getCount() + "," + aw1);
                rec(sb, "badCdl", () -> new CountDownLatch(-1));
                Semaphore sem = new Semaphore(3, true);
                sem.acquire();
                sem.acquireUninterruptibly(1);
                boolean t0 = sem.tryAcquire();
                boolean t00 = sem.tryAcquire(0, TimeUnit.NANOSECONDS);
                sem.release(3);
                sem.acquire(2);
                boolean t1 = sem.tryAcquire(2);
                boolean t2 = sem.tryAcquire(1, 0, TimeUnit.NANOSECONDS);
                sem.release(4);
                int dr = sem.drainPermits();
                rec(sb, "sem", () -> sem.isFair() + "," + t0 + "," + t00 + "," + t1 + "," + t2 + ",dr=" + dr + ",av=" + sem.availablePermits()
                        + ",hq=" + sem.hasQueuedThreads() + ",ql=" + sem.getQueueLength());
                Phaser ph = new Phaser(0);
                ph.register();
                ph.bulkRegister(2);
                int p0 = ph.arrive();
                int p1 = ph.arriveAndDeregister();
                int p2 = ph.arriveAndAwaitAdvance();
                int aw = ph.awaitAdvance(0);
                rec(sb, "ph", () -> p0 + "," + p1 + "," + p2 + ",aw=" + aw + "|par=" + (ph.getParent() == null) + ",rt=" + (ph.getRoot() == ph)
                        + "|ph=" + ph.getPhase()
                        + ",reg=" + ph.getRegisteredParties() + ",arr=" + ph.getArrivedParties()
                        + ",unarr=" + ph.getUnarrivedParties() + ",term=" + ph.isTerminated());
                ph.forceTermination();
                rec(sb, "phTerm", () -> ph.isTerminated() + "," + ph.getPhase());
            }
            case 20 -> { // CompletableFuture single-thread: complete, thenApply, thenCompose, thenCombine, handle, exceptionally
                CompletableFuture<Integer> cf = new CompletableFuture<>();
                rec(sb, "init", () -> cf.isDone() + "," + cf.isCancelled() + "," + cf.isCompletedExceptionally()
                        + "," + cf.state() + "," + cf.getNow(-1));
                CompletableFuture<String> chain = cf
                        .thenApply(x -> x * 2)
                        .thenCompose(x -> CompletableFuture.completedFuture(x + 5))
                        .thenCombine(CompletableFuture.completedFuture(10), (a, b) -> a + ":" + b);
                rec(sb, "deps", () -> cf.getNumberOfDependents());
                boolean c1 = cf.complete(r.range(1, 50));
                boolean c2 = cf.complete(999);
                rec(sb, "res", () -> c1 + "," + c2 + "|" + chain.join() + "|" + chain.resultNow() + "|" + cf.state());
                CompletableFuture<Integer> failed = CompletableFuture.failedFuture(new IllegalArgumentException("boom"));
                rec(sb, "fail", () -> failed.isCompletedExceptionally() + "," + failed.state()
                        + "|" + failed.exceptionNow().getClass().getSimpleName()
                        + "|" + failed.exceptionally(ex -> -7).join()
                        + "|" + failed.handle((v, ex) -> ex == null ? v : -9).join());
                CompletableFuture<Integer> ob = CompletableFuture.completedFuture(1);
                ob.obtrudeValue(42);
                rec(sb, "ob", () -> ob.join() + "|copy=" + ob.copy().join());
                CompletionStage<String> cs = CompletableFuture.completedStage("ok");
                rec(sb, "cs", () -> cs.toCompletableFuture().join() + "|" + CompletableFuture.allOf(cf, ob).isDone());
            }
            case 21 -> { // CompletableFuture cancel, obtrudeException, exceptionallyCompose, whenComplete, either, exceptions
                CompletableFuture<Integer> c = new CompletableFuture<>();
                boolean cancelled = c.cancel(false);
                rec(sb, "can", () -> cancelled + "," + c.isCancelled() + "," + c.isDone() + "," + c.state());
                rec(sb, "canJoin", () -> c.join());
                rec(sb, "canGet", () -> c.get());
                CompletableFuture<Integer> f = new CompletableFuture<>();
                f.completeExceptionally(new ArithmeticException("x"));
                CompletableFuture<Integer> recov = f.exceptionallyCompose(ex -> CompletableFuture.completedFuture(77));
                int[] seen = {0};
                recov.whenComplete((v, ex) -> seen[0] = v);
                rec(sb, "rec", () -> recov.join() + "|seen=" + seen[0]);
                CompletableFuture<Integer> done = CompletableFuture.completedFuture(11);
                CompletableFuture<Integer> never = new CompletableFuture<>();
                rec(sb, "eith", () -> done.applyToEither(never, x -> x * 3).join()
                        + "|" + CompletableFuture.anyOf(done, never).join());
                rec(sb, "to", () -> never.get(0, TimeUnit.NANOSECONDS));
            }
            case 22 -> { // FutureTask single-thread: Callable, Runnable, cancel, get, state, resultNow/exceptionNow
                FutureTask<Integer> ft = new FutureTask<>(() -> r.range(1, 100));
                rec(sb, "pre", () -> ft.isDone() + "," + ft.isCancelled() + "," + ft.state());
                ft.run();
                rec(sb, "post", () -> ft.isDone() + "," + ft.state() + "," + ft.get() + "," + ft.resultNow());
                FutureTask<String> ft2 = new FutureTask<>(() -> {}, "val");
                ft2.run();
                rec(sb, "r2", () -> ft2.get() + "," + ft2.cancel(false));
                FutureTask<Integer> ft3 = new FutureTask<>(() -> { throw new IllegalStateException("e"); });
                ft3.run();
                rec(sb, "fail", () -> ft3.state() + "," + ft3.exceptionNow().getClass().getSimpleName());
                rec(sb, "failGet", () -> ft3.get());
                FutureTask<Integer> ft4 = new FutureTask<>(() -> 1);
                rec(sb, "can", () -> ft4.cancel(true) + "," + ft4.isCancelled() + "," + ft4.state());
                rec(sb, "canGet", () -> ft4.get());
            }
            case 23 -> { // TimeUnit full API: convert, to*, ChronoUnit interop, overflow saturation
                TimeUnit[] units = TimeUnit.values();
                TimeUnit u1 = units[r.nextInt(units.length)];
                TimeUnit u2 = units[r.nextInt(units.length)];
                long val = r.range(-100, 100);
                rec(sb, "conv", () -> u1 + "->" + u2 + ":" + u2.convert(val, u1)
                        + "|dur=" + u1.convert(Duration.ofSeconds(125, 500_000_000)));
                rec(sb, "to", () -> TimeUnit.HOURS.toNanos(1) + "," + TimeUnit.HOURS.toMicros(1)
                        + "," + TimeUnit.HOURS.toMillis(1) + "," + TimeUnit.HOURS.toSeconds(1)
                        + "," + TimeUnit.HOURS.toMinutes(1) + "," + TimeUnit.HOURS.toHours(1)
                        + "," + TimeUnit.HOURS.toDays(48));
                rec(sb, "cu", () -> u1.toChronoUnit() + "|" + TimeUnit.of(u1.toChronoUnit())
                        + "|vo=" + TimeUnit.valueOf(u1.name())
                        + "|sat=" + TimeUnit.DAYS.toNanos(Long.MAX_VALUE));
                rec(sb, "badCu", () -> TimeUnit.of(java.time.temporal.ChronoUnit.MONTHS));
            }
            case 24 -> { // Multi-thread: CountDownLatch coordinating workers with order-independent sum
                int workers = r.range(2, 4);
                CountDownLatch start = new CountDownLatch(1);
                CountDownLatch done = new CountDownLatch(workers);
                AtomicInteger sum = new AtomicInteger(0);
                List<Thread> ts = new ArrayList<>();
                for (int i = 1; i <= workers; i++) {
                    int val = i * 10;
                    Thread t = new Thread(() -> {
                        try {
                            start.await();
                            sum.addAndGet(val);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        } finally {
                            done.countDown();
                        }
                    });
                    t.start();
                    ts.add(t);
                }
                start.countDown();
                boolean ok = done.await(10, TimeUnit.SECONDS);
                for (Thread t : ts) t.join(5000);
                rec(sb, "latch", () -> ok + "|w=" + workers + "|sum=" + sum.get() + "|cnt=" + done.getCount());
            }
            case 25 -> { // Multi-thread: CyclicBarrier with barrier action & reusable 2nd generation
                int parties = r.range(2, 4);
                AtomicInteger barrierRuns = new AtomicInteger(0);
                AtomicInteger totalIdxSum = new AtomicInteger(0);
                CyclicBarrier cb = new CyclicBarrier(parties, barrierRuns::incrementAndGet);
                List<Thread> ts = new ArrayList<>();
                for (int i = 0; i < parties; i++) {
                    Thread t = new Thread(() -> {
                        try {
                            int a1 = cb.await(10, TimeUnit.SECONDS);
                            totalIdxSum.addAndGet(a1);
                            int a2 = cb.await(10, TimeUnit.SECONDS);
                            totalIdxSum.addAndGet(a2);
                        } catch (Exception e) {
                            totalIdxSum.set(-1);
                        }
                    });
                    t.start();
                    ts.add(t);
                }
                for (Thread t : ts) t.join(10000);
                rec(sb, "cb", () -> "p=" + cb.getParties() + "|runs=" + barrierRuns.get()
                        + "|idxSum=" + totalIdxSum.get() + "|brk=" + cb.isBroken() + "|wait=" + cb.getNumberWaiting());
            }
            case 26 -> { // Multi-thread: Semaphore bounding concurrency + permit conservation
                int permits = 2;
                Semaphore sem = new Semaphore(permits, true);
                AtomicInteger active = new AtomicInteger(0);
                AtomicBoolean violated = new AtomicBoolean(false);
                AtomicInteger completed = new AtomicInteger(0);
                List<Thread> ts = new ArrayList<>();
                for (int i = 0; i < 4; i++) {
                    Thread t = new Thread(() -> {
                        for (int k = 0; k < 5; k++) {
                            sem.acquireUninterruptibly();
                            try {
                                int cur = active.incrementAndGet();
                                if (cur > permits) violated.set(true);
                                completed.incrementAndGet();
                                active.decrementAndGet();
                            } finally {
                                sem.release();
                            }
                        }
                    });
                    t.start();
                    ts.add(t);
                }
                for (Thread t : ts) t.join(10000);
                rec(sb, "sem", () -> "viol=" + violated.get() + "|done=" + completed.get() + "|av=" + sem.availablePermits());
            }
            case 27 -> { // Multi-thread: Bounded ArrayBlockingQueue between 1 writer and 1 reader (exact FIFO)
                int count = r.range(6, 15);
                ArrayBlockingQueue<Integer> q = new ArrayBlockingQueue<>(2);
                List<Integer> received = new ArrayList<>();
                Thread writer = new Thread(() -> {
                    try {
                        for (int i = 0; i < count; i++) q.put(i * 2 + 1);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
                Thread reader = new Thread(() -> {
                    try {
                        for (int i = 0; i < count; i++) received.add(q.take());
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
                writer.start();
                reader.start();
                writer.join(10000);
                reader.join(10000);
                rec(sb, "fifo", () -> received + "|empty=" + q.isEmpty() + "|rem=" + q.remainingCapacity());
            }
            case 28 -> { // Multi-thread: Fixed ThreadPoolExecutor + invokeAll + shutdown/awaitTermination
                int tasks = r.range(4, 10);
                ExecutorService pool = Executors.newFixedThreadPool(2);
                try {
                    List<Callable<Integer>> callables = new ArrayList<>();
                    for (int i = 1; i <= tasks; i++) {
                        int x = i;
                        callables.add(() -> x * x);
                    }
                    List<Future<Integer>> futs = pool.invokeAll(callables);
                    List<Integer> vals = new ArrayList<>();
                    for (Future<Integer> f : futs) vals.add(f.get());
                    rec(sb, "vals", () -> vals);
                } finally {
                    pool.shutdown();
                    boolean term = pool.awaitTermination(10, TimeUnit.SECONDS);
                    rec(sb, "term", () -> pool.isShutdown() + "," + pool.isTerminated() + "," + term);
                }
                rec(sb, "rej", () -> pool.submit(() -> 1));
            }
            case 29 -> { // Multi-thread: ForkJoinPool with RecursiveTask & RecursiveAction
                int limit = r.range(20, 60);
                ForkJoinPool fjp = new ForkJoinPool(2);
                try {
                    long sum = fjp.invoke(new SumTask(0, limit));
                    int[] arr = new int[16];
                    fjp.invoke(new FillAction(arr, 0, arr.length));
                    rec(sb, "fj", () -> "p=" + fjp.getParallelism() + "|async=" + fjp.getAsyncMode()
                            + "|sum=" + sum + "|exp=" + ((long) limit * (limit - 1) / 2)
                            + "|arr=" + Arrays.toString(arr));
                } finally {
                    fjp.shutdown();
                    fjp.awaitTermination(10, TimeUnit.SECONDS);
                }
            }
            case 30 -> { // Multi-thread: ExecutorCompletionService (sorted results)
                int cnt = r.range(4, 8);
                ExecutorService pool = Executors.newFixedThreadPool(2);
                try {
                    ExecutorCompletionService<Integer> ecs = new ExecutorCompletionService<>(pool, new LinkedBlockingQueue<>());
                    for (int i = 1; i <= cnt; i++) {
                        int x = i;
                        if (i % 2 == 0) {
                            ecs.submit(() -> x * 10);
                        } else {
                            ecs.submit(() -> {}, x * 10);
                        }
                    }
                    List<Integer> got = new ArrayList<>();
                    for (int i = 0; i < cnt; i++) {
                        got.add(ecs.take().get());
                    }
                    Collections.sort(got);
                    rec(sb, "ecs", () -> got + "|pollEmpty=" + ecs.poll() + "|pollTo=" + ecs.poll(0, TimeUnit.NANOSECONDS));
                } finally {
                    pool.shutdown();
                    pool.awaitTermination(10, TimeUnit.SECONDS);
                }
            }
            case 31 -> { // Multi-thread: Timer & TimerTask deterministic execution & cancel/purge
                Timer timer = new Timer("judge-timer", true);
                CountDownLatch blockerStarted = new CountDownLatch(1);
                CountDownLatch releaseBlocker = new CountDownLatch(1);
                CountDownLatch done = new CountDownLatch(2);
                AtomicInteger sum = new AtomicInteger(0);
                try {
                    TimerTask tBlock = new TimerTask() {
                        @Override public void run() {
                            blockerStarted.countDown();
                            try { releaseBlocker.await(10, TimeUnit.SECONDS); }
                            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                        }
                    };
                    timer.schedule(tBlock, 0L);
                    blockerStarted.await(10, TimeUnit.SECONDS);
                    TimerTask tCancel = new TimerTask() {
                        @Override public void run() { sum.addAndGet(1000); }
                    };
                    timer.schedule(tCancel, 60_000L);
                    boolean c1 = tCancel.cancel();
                    boolean c2 = tCancel.cancel();
                    int purged = timer.purge();
                    releaseBlocker.countDown();
                    TimerTask t1 = new TimerTask() {
                        @Override public void run() { sum.addAndGet(10); done.countDown(); }
                    };
                    TimerTask t2 = new TimerTask() {
                        @Override public void run() { sum.addAndGet(20); done.countDown(); }
                    };
                    timer.schedule(t1, 0L);
                    timer.schedule(t2, 0L);
                    boolean ok = done.await(10, TimeUnit.SECONDS);
                    rec(sb, "tmr", () -> ok + "|sum=" + sum.get() + "|can=" + c1 + "," + c2 + "|purged=" + purged);
                } finally {
                    releaseBlocker.countDown();
                    timer.cancel();
                }
            }
            case 32 -> { // Multi-thread: Lock & Condition signal handoff + wrong-thread unlock
                ReentrantLock lock = new ReentrantLock();
                Condition ready = lock.newCondition();
                boolean[] flag = {false};
                int[] box = {0};
                String[] wrongUnl = {"none"};
                lock.lock();
                Thread t = new Thread(() -> {
                    try {
                        lock.unlock();
                    } catch (IllegalMonitorStateException e) {
                        wrongUnl[0] = e.getClass().getSimpleName();
                    }
                    lock.lock();
                    try {
                        box[0] = 42;
                        flag[0] = true;
                        ready.signal();
                    } finally {
                        lock.unlock();
                    }
                });
                t.start();
                try {
                    while (!flag[0]) ready.await();
                } finally {
                    lock.unlock();
                }
                t.join(10000);
                rec(sb, "cond", () -> "box=" + box[0] + "|wrong=" + wrongUnl[0] + "|locked=" + lock.isLocked());
            }
            case 33 -> { // Multi-thread: ReentrantLock mutual exclusion with LongAdder & AtomicInteger
                ReentrantLock lock = new ReentrantLock();
                int[] plain = {0};
                LongAdder adder = new LongAdder();
                List<Thread> ts = new ArrayList<>();
                for (int i = 0; i < 3; i++) {
                    Thread t = new Thread(() -> {
                        for (int k = 0; k < 200; k++) {
                            lock.lock();
                            try { plain[0]++; } finally { lock.unlock(); }
                            adder.increment();
                        }
                    });
                    t.start();
                    ts.add(t);
                }
                for (Thread t : ts) t.join(10000);
                rec(sb, "inc", () -> plain[0] + "," + adder.sum());
            }
            case 34 -> { // Multi-thread: Phaser 2-phase barrier across 3 threads
                Phaser ph = new Phaser(3);
                AtomicInteger sum = new AtomicInteger(0);
                List<Thread> ts = new ArrayList<>();
                for (int i = 1; i <= 3; i++) {
                    int id = i;
                    Thread t = new Thread(() -> {
                        sum.addAndGet(id);
                        ph.arriveAndAwaitAdvance();
                        sum.addAndGet(id * 10);
                        ph.arriveAndDeregister();
                    });
                    t.start();
                    ts.add(t);
                }
                for (Thread t : ts) t.join(10000);
                rec(sb, "ph", () -> "sum=" + sum.get() + "|term=" + ph.isTerminated() + "|reg=" + ph.getRegisteredParties());
            }
            case 35 -> { // ThreadPoolExecutor configuration, RejectionPolicy, prestart, getQueue
                ThreadPoolExecutor tpe = new ThreadPoolExecutor(1, 2, 10, TimeUnit.SECONDS,
                        new ArrayBlockingQueue<>(2), new ThreadPoolExecutor.AbortPolicy());
                try {
                    tpe.allowCoreThreadTimeOut(true);
                    rec(sb, "cfg", () -> tpe.getCorePoolSize() + "," + tpe.getMaximumPoolSize()
                            + "," + tpe.getKeepAliveTime(TimeUnit.MILLISECONDS) + "," + tpe.allowsCoreThreadTimeOut());
                    tpe.setCorePoolSize(2);
                    tpe.setMaximumPoolSize(3);
                    tpe.setKeepAliveTime(5, TimeUnit.SECONDS);
                    int sum = tpe.submit(() -> 10).get() + tpe.submit(() -> 20).get();
                    rec(sb, "res", () -> sum + "|core=" + tpe.getCorePoolSize() + "|max=" + tpe.getMaximumPoolSize());
                } finally {
                    tpe.shutdown();
                    tpe.awaitTermination(10, TimeUnit.SECONDS);
                }
                rec(sb, "after", () -> tpe.isShutdown() + "," + tpe.isTerminated() + "|tasks=" + tpe.getCompletedTaskCount());
            }
            case 36 -> { // Executors.newSingleThreadExecutor guarantees FIFO task execution
                ExecutorService ex = Executors.newSingleThreadExecutor();
                List<Integer> log = new ArrayList<>();
                try {
                    for (int i = 0; i < 6; i++) {
                        int v = i;
                        ex.execute(() -> log.add(v));
                    }
                    int tail = ex.submit(Executors.callable(() -> log.add(99), 777)).get();
                    rec(sb, "seq", () -> log + "|tail=" + tail);
                } finally {
                    ex.shutdown();
                    ex.awaitTermination(10, TimeUnit.SECONDS);
                }
            }
            case 37 -> { // CompletableFuture async pipeline on deterministic single-thread executor
                ExecutorService ex = Executors.newSingleThreadExecutor();
                try {
                    CompletableFuture<Integer> cf = CompletableFuture.supplyAsync(() -> r.range(1, 20), ex)
                            .thenApplyAsync(x -> x + 10, ex)
                            .thenComposeAsync(x -> CompletableFuture.completedFuture(x * 3), ex);
                    AtomicInteger side = new AtomicInteger(0);
                    cf.thenAcceptAsync(side::set, ex).join();
                    rec(sb, "async", () -> cf.join() + "|side=" + side.get());
                } finally {
                    ex.shutdown();
                    ex.awaitTermination(10, TimeUnit.SECONDS);
                }
            }
            case 38 -> { // CyclicBarrier broken state & reset
                CyclicBarrier cb = new CyclicBarrier(2);
                rec(sb, "to", () -> cb.await(0, TimeUnit.NANOSECONDS));
                rec(sb, "brk", () -> cb.isBroken());
                rec(sb, "brk2", () -> cb.await());
                cb.reset();
                rec(sb, "rst", () -> cb.isBroken() + "," + cb.getNumberWaiting());
                rec(sb, "bad", () -> new CyclicBarrier(0));
            }
            case 39 -> { // LinkedBlockingQueue multi-thread producer/consumer with drainTo
                LinkedBlockingQueue<Integer> q = new LinkedBlockingQueue<>(3);
                int total = 12;
                Thread prod = new Thread(() -> {
                    try {
                        for (int i = 0; i < total; i++) q.put(i);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
                List<Integer> out = new ArrayList<>();
                Thread cons = new Thread(() -> {
                    try {
                        while (out.size() < total) {
                            out.add(q.take());
                            q.drainTo(out, 4);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
                prod.start(); cons.start();
                prod.join(10000); cons.join(10000);
                rec(sb, "out", () -> out + "|sz=" + q.size());
            }
            case 40 -> { // ConcurrentHashMap concurrent increments (order-independent final counts)
                ConcurrentHashMap<Integer, Integer> map = new ConcurrentHashMap<>();
                List<Thread> ts = new ArrayList<>();
                for (int t = 0; t < 3; t++) {
                    Thread th = new Thread(() -> {
                        for (int k = 0; k < 5; k++) {
                            for (int c = 0; c < 10; c++) {
                                map.merge(k, 1, Integer::sum);
                            }
                        }
                    });
                    th.start();
                    ts.add(th);
                }
                for (Thread th : ts) th.join(10000);
                List<String> res = new ArrayList<>();
                for (int k = 0; k < 5; k++) res.add(k + ":" + map.get(k));
                rec(sb, "map", () -> res);
            }
            case 41 -> { // ConcurrentHashMap keys()/elements() enumeration & remove(k,v) & replaceAll
                ConcurrentHashMap<String, Integer> m = new ConcurrentHashMap<>();
                m.put("x", 1); m.put("y", 2); m.put("z", 3);
                List<String> ks = new ArrayList<>();
                Enumeration<String> ke = m.keys();
                while (ke.hasMoreElements()) ks.add(ke.nextElement());
                Collections.sort(ks);
                List<Integer> vs = new ArrayList<>();
                Enumeration<Integer> ve = m.elements();
                while (ve.hasMoreElements()) vs.add(ve.nextElement());
                Collections.sort(vs);
                m.replaceAll((k, v) -> v * 10);
                boolean r1 = m.remove("x", 1);
                boolean r2 = m.remove("x", 10);
                rec(sb, "en", () -> ks + "|" + vs + "|r=" + r1 + "," + r2 + "|sz=" + m.size());
            }
            case 42 -> { // AtomicIntegerArray & AtomicLongArray & AtomicReferenceArray memory ordering methods
                AtomicIntegerArray aia = new AtomicIntegerArray(2);
                aia.setPlain(0, 5);
                aia.setOpaque(1, 6);
                int gp = aia.getPlain(0);
                int go = aia.getOpaque(1);
                aia.setRelease(0, 7);
                int ga = aia.getAcquire(0);
                int caeA = aia.compareAndExchangeAcquire(0, 7, 8);
                int caeR = aia.compareAndExchangeRelease(0, 8, 9);
                while (!aia.weakCompareAndSetPlain(0, 9, 10)) {}
                while (!aia.weakCompareAndSetVolatile(0, 10, 11)) {}
                while (!aia.weakCompareAndSetAcquire(0, 11, 12)) {}
                while (!aia.weakCompareAndSetRelease(0, 12, 13)) {}
                rec(sb, "aia", () -> gp + "," + go + "," + ga + "|" + caeA + "," + caeR + "|" + aia);
            }
            case 43 -> { // AtomicReference & AtomicReferenceArray memory ordering & compareAndExchange
                AtomicReference<String> ar = new AtomicReference<>("a");
                ar.lazySet("b");
                ar.setPlain("c");
                String gp = ar.getPlain();
                ar.setOpaque("d");
                String go = ar.getOpaque();
                String cae = ar.compareAndExchange("d", "e");
                String caeA = ar.compareAndExchangeAcquire("e", "f");
                String caeR = ar.compareAndExchangeRelease("f", "g");
                while (!ar.weakCompareAndSetPlain("g", "h")) {}
                while (!ar.weakCompareAndSetVolatile("h", "i")) {}
                while (!ar.weakCompareAndSetAcquire("i", "j")) {}
                while (!ar.weakCompareAndSetRelease("j", "k")) {}
                rec(sb, "ar", () -> gp + "," + go + "|" + cae + "," + caeA + "," + caeR + "|" + ar.get());
            }
            case 44 -> { // StampedLock multi-thread write exclusion & optimistic read retry
                StampedLock sl = new StampedLock();
                int[] state = {0, 0};
                CountDownLatch started = new CountDownLatch(1);
                Thread writer = new Thread(() -> {
                    started.countDown();
                    for (int i = 1; i <= 50; i++) {
                        long s = sl.writeLock();
                        try {
                            state[0] = i;
                            state[1] = i;
                        } finally {
                            sl.unlockWrite(s);
                        }
                    }
                });
                writer.start();
                started.await(10, TimeUnit.SECONDS);
                boolean consistent = true;
                for (int k = 0; k < 50; k++) {
                    long s = sl.tryOptimisticRead();
                    int a = state[0], b = state[1];
                    if (!sl.validate(s)) {
                        long rs = sl.readLock();
                        try { a = state[0]; b = state[1]; } finally { sl.unlockRead(rs); }
                    }
                    if (a != b) consistent = false;
                }
                writer.join(10000);
                boolean consFinal = consistent;
                rec(sb, "sl", () -> consFinal + "|final=" + state[0] + "," + state[1]);
            }
            case 45 -> { // ReentrantReadWriteLock multi-thread concurrent readers + writer exclusivity
                ReentrantReadWriteLock rwl = new ReentrantReadWriteLock();
                int[] val = {0};
                List<Thread> ts = new ArrayList<>();
                for (int i = 0; i < 3; i++) {
                    Thread t = new Thread(() -> {
                        for (int k = 0; k < 50; k++) {
                            rwl.writeLock().lock();
                            try { val[0]++; } finally { rwl.writeLock().unlock(); }
                            rwl.readLock().lock();
                            try { int unused = val[0]; if (unused < 0) throw new AssertionError(); }
                            finally { rwl.readLock().unlock(); }
                        }
                    });
                    t.start();
                    ts.add(t);
                }
                for (Thread t : ts) t.join(10000);
                rec(sb, "rw", () -> val[0] + "|rc=" + rwl.getReadLockCount() + "|wl=" + rwl.isWriteLocked());
            }
            case 46 -> { // CompletableFuture thenAcceptBoth, runAfterBoth, acceptEither, runAfterEither, minimalCompletionStage
                AtomicInteger log = new AtomicInteger(0);
                CompletableFuture<Integer> a = CompletableFuture.completedFuture(3);
                CompletableFuture<Integer> b = CompletableFuture.completedFuture(4);
                a.thenAcceptBoth(b, (x, y) -> log.addAndGet(x * y)).join();
                a.runAfterBoth(b, () -> log.addAndGet(100)).join();
                CompletableFuture<Integer> never = new CompletableFuture<>();
                a.acceptEither(never, log::addAndGet).join();
                a.runAfterEither(never, () -> log.addAndGet(1000)).join();
                CompletionStage<Integer> min = a.minimalCompletionStage();
                rec(sb, "log", () -> log.get() + "|min=" + min.toCompletableFuture().join());
                rec(sb, "minMut", () -> ((CompletableFuture<Integer>) min).complete(1));
            }
            case 47 -> { // ConcurrentSkipListMap comparator, putIfAbsent, compute, merge, replaceAll, subMap errors
                ConcurrentSkipListMap<String, Integer> m = new ConcurrentSkipListMap<>(Comparator.reverseOrder());
                m.put("a", 1); m.put("b", 2); m.put("c", 3);
                m.putIfAbsent("b", 99);
                m.computeIfAbsent("d", k -> 4);
                m.computeIfPresent("a", (k, v) -> v + 10);
                m.merge("c", 7, Integer::sum);
                m.replaceAll((k, v) -> v * 2);
                rec(sb, "m", () -> m + "|cmp=" + (m.comparator() != null) + "|nav=" + m.navigableKeySet());
                rec(sb, "badSub", () -> m.subMap("a", "z"));
            }
            case 48 -> { // Executors.unconfigurableExecutorService & callable(Runnable) & shutdownNow
                ExecutorService raw = Executors.newSingleThreadExecutor();
                ExecutorService uncfg = Executors.unconfigurableExecutorService(raw);
                try {
                    rec(sb, "call", () -> uncfg.submit(Executors.callable(() -> {})).get());
                    rec(sb, "notTpe", () -> (uncfg instanceof ThreadPoolExecutor));
                } finally {
                    List<Runnable> rem = uncfg.shutdownNow();
                    uncfg.awaitTermination(10, TimeUnit.SECONDS);
                    rec(sb, "rem", () -> rem.size() + "," + uncfg.isTerminated());
                }
            }
            default -> { // case 49: ForkJoinPool submit/invokeAll/externalSubmit/lazySubmit/awaitQuiescence
                ForkJoinPool fjp = new ForkJoinPool(2);
                try {
                    Future<Integer> f1 = fjp.submit(() -> 10);
                    Future<Integer> f2 = fjp.submit(() -> {}, 20);
                    Future<Long> f3 = fjp.externalSubmit(new SumTask(1, 11));
                    Future<Long> f4 = fjp.lazySubmit(new SumTask(1, 6));
                    List<Future<Integer>> all = fjp.invokeAll(List.of(() -> 1, () -> 2, () -> 3));
                    int sumAll = 0;
                    for (Future<Integer> f : all) sumAll += f.get();
                    boolean q = fjp.awaitQuiescence(10, TimeUnit.SECONDS);
                    int sumAllFinal = sumAll;
                    rec(sb, "fjp", () -> f1.get() + "," + f2.get() + "," + f3.get() + "," + f4.get()
                            + "|all=" + sumAllFinal + "|q=" + q);
                } finally {
                    fjp.close();
                }
            }
        }
        } catch (Throwable t) {
            sb.append("EXC:").append(t.getClass().getSimpleName()).append('\n');
        }
        return sb.toString();
    }
}
