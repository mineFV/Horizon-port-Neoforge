package java.util.stream;

import java.util.OptionalDouble;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoublePredicate;
import java.util.function.DoubleUnaryOperator;

/**
 * The model of java.util.stream.DoubleStream, run as a stream of Double (the operations get and give doubles, as the JDK's). Its iterator
 * and spliterator are of Double, not the JDK's primitive ones. Not here: flatMap, collect, limit, skip, summaryStatistics, iterate, generate.
 */
public interface DoubleStream extends BaseStream<Double, DoubleStream> {
    DoubleStream filter(DoublePredicate predicate);

    DoubleStream map(DoubleUnaryOperator mapper);

    <U> Stream<U> mapToObj(DoubleFunction<? extends U> mapper);

    IntStream mapToInt(java.util.function.DoubleToIntFunction mapper);

    LongStream mapToLong(java.util.function.DoubleToLongFunction mapper);

    Stream<Double> boxed();

    DoubleStream distinct();

    DoubleStream sorted();

    DoubleStream peek(DoubleConsumer action);

    void forEach(DoubleConsumer action);

    void forEachOrdered(DoubleConsumer action);

    double[] toArray();

    double reduce(double identity, DoubleBinaryOperator op);

    OptionalDouble reduce(DoubleBinaryOperator op);

    double sum();

    OptionalDouble min();

    OptionalDouble max();

    long count();

    OptionalDouble average();

    boolean anyMatch(DoublePredicate predicate);

    boolean allMatch(DoublePredicate predicate);

    boolean noneMatch(DoublePredicate predicate);

    OptionalDouble findFirst();

    OptionalDouble findAny();

    static DoubleStream empty() {
        return new DoublePipeline(new ReferencePipeline<Double>(java.util.Spliterators.emptySpliterator(), false));
    }

    static DoubleStream of(double value) {
        return java.util.List.of(value).stream().mapToDouble(x -> x);
    }

    static DoubleStream of(double... values) {
        java.util.List<Double> boxes = new java.util.ArrayList<>(values.length);
        for (double v : values) boxes.add(v);
        return boxes.stream().mapToDouble(x -> x);
    }
}
