package java.util.stream;

import java.util.Iterator;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Spliterator;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoublePredicate;
import java.util.function.DoubleUnaryOperator;

/** A DoubleStream: a stream of Double, whose operations unbox and box as they go. */
final class DoublePipeline implements DoubleStream {
    final ReferencePipeline<Double> p;

    DoublePipeline(ReferencePipeline<Double> p) {
        this.p = p;
    }

    public DoubleStream filter(DoublePredicate predicate) {
        Objects.requireNonNull(predicate);
        return new DoublePipeline(p.filter(x -> predicate.test(x)));
    }

    public DoubleStream map(DoubleUnaryOperator mapper) {
        Objects.requireNonNull(mapper);
        return new DoublePipeline(p.map(x -> mapper.applyAsDouble(x)));
    }

    public <U> Stream<U> mapToObj(DoubleFunction<? extends U> mapper) {
        Objects.requireNonNull(mapper);
        return p.map(x -> mapper.apply(x));
    }

    public IntStream mapToInt(java.util.function.DoubleToIntFunction mapper) {
        Objects.requireNonNull(mapper);
        return new IntPipeline(p.map(x -> mapper.applyAsInt(x)));
    }

    public Stream<Double> boxed() {
        return mapToObj(Double::valueOf);
    }

    public DoubleStream distinct() {
        return new DoublePipeline(p.distinct());
    }

    public DoubleStream sorted() {
        return new DoublePipeline(p.sorted());
    }

    public DoubleStream peek(DoubleConsumer action) {
        Objects.requireNonNull(action);
        return new DoublePipeline(p.peek(x -> action.accept(x)));
    }

    public void forEach(DoubleConsumer action) {
        Objects.requireNonNull(action);
        p.forEach(x -> action.accept(x));
    }

    public void forEachOrdered(DoubleConsumer action) {
        forEach(action);
    }

    public double[] toArray() {
        Object[] boxes = p.toArray();
        double[] out = new double[boxes.length];
        for (int i = 0; i < boxes.length; i++) out[i] = (Double) boxes[i];
        return out;
    }

    public double reduce(double identity, DoubleBinaryOperator op) {
        Objects.requireNonNull(op);
        return p.reduce(identity, (a, b) -> op.applyAsDouble(a, b));
    }

    public OptionalDouble reduce(DoubleBinaryOperator op) {
        Objects.requireNonNull(op);
        Optional<Double> r = p.reduce((a, b) -> op.applyAsDouble(a, b));
        return r.isPresent() ? OptionalDouble.of(r.get()) : OptionalDouble.empty();
    }

    /** What was added, what adding lost of it, and the plain sum: a sum that isn't finite is the plain one's. */
    private double[] summed() {
        double[] all = new double[4];
        p.forEach(x -> {
            double y = x - all[1], t = all[0] + y;
            all[1] = t - all[0] - y;
            all[0] = t;
            all[2] += x;
            all[3]++;
        });
        double sum = all[0] - all[1];
        all[0] = Double.isNaN(sum) && Double.isInfinite(all[2]) ? all[2] : sum;
        return all;
    }

    /** Compensated (Kahan's), as the JDK documents it. */
    public double sum() {
        return summed()[0];
    }

    public OptionalDouble min() {
        return reduce((a, b) -> Math.min(a, b));
    }

    public OptionalDouble max() {
        return reduce((a, b) -> Math.max(a, b));
    }

    public long count() {
        return p.count();
    }

    public OptionalDouble average() {
        double[] all = summed();
        return all[3] > 0 ? OptionalDouble.of(all[0] / all[3]) : OptionalDouble.empty();
    }

    public LongStream mapToLong(java.util.function.DoubleToLongFunction mapper) {
        Objects.requireNonNull(mapper);
        return new LongPipeline(p.map(x -> mapper.applyAsLong(x)));
    }

    public boolean anyMatch(DoublePredicate predicate) {
        Objects.requireNonNull(predicate);
        return p.anyMatch(x -> predicate.test(x));
    }

    public boolean allMatch(DoublePredicate predicate) {
        Objects.requireNonNull(predicate);
        return p.allMatch(x -> predicate.test(x));
    }

    public boolean noneMatch(DoublePredicate predicate) {
        Objects.requireNonNull(predicate);
        return p.noneMatch(x -> predicate.test(x));
    }

    public OptionalDouble findFirst() {
        Optional<Double> r = p.findFirst();
        return r.isPresent() ? OptionalDouble.of(r.get()) : OptionalDouble.empty();
    }

    public OptionalDouble findAny() {
        return findFirst();
    }

    public Iterator<Double> iterator() {
        return p.iterator();
    }

    public Spliterator<Double> spliterator() {
        return p.spliterator();
    }

    public boolean isParallel() {
        return p.isParallel();
    }

    public DoubleStream sequential() {
        p.sequential();
        return this;
    }

    public DoubleStream parallel() {
        p.parallel();
        return this;
    }

    public DoubleStream unordered() {
        ReferencePipeline<Double> u = p.unordered();
        return u == p ? this : new DoublePipeline(u);
    }

    public DoubleStream onClose(Runnable closeHandler) {
        p.onClose(closeHandler);
        return this;
    }

    public void close() {
        p.close();
    }
}
