package java.lang.invoke;

/**
 * The model of java.lang.invoke.LambdaMetafactory, called by a mod itself: a lambda's own instruction is the translator's. It makes the JDK's Function,
 * BiConsumer, ObjIntConsumer, ObjLongConsumer and ObjDoubleConsumer; another interface refuses, once asked for its object.
 */
public final class LambdaMetafactory {
    private LambdaMetafactory() {}

    public static CallSite metafactory(MethodHandles.Lookup caller, String interfaceMethodName, MethodType factoryType, MethodType interfaceMethodType,
            MethodHandle implementation, MethodType dynamicMethodType) throws Exception {
        return new ConstantCallSite(new Handles.Maker(factoryType, implementation));
    }

    public static CallSite altMetafactory(MethodHandles.Lookup caller, String interfaceMethodName, MethodType factoryType, Object... args) throws Exception {
        throw new UnsupportedOperationException("LambdaMetafactory.altMetafactory called by a mod isn't modelled (horizon-port-neoforge)");
    }
}
