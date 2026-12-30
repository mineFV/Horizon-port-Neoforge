package java.util.concurrent;

/** The model of java.util.concurrent.RecursiveAction. */
public abstract class RecursiveAction extends ForkJoinTask<Void> {
    protected RecursiveAction() {}

    protected abstract void compute();

    @Override
    public final Void getRawResult() {
        return null;
    }

    @Override
    protected final void setRawResult(Void mustBeNull) {}

    @Override
    protected final boolean exec() {
        compute();
        return true;
    }
}
