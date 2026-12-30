package java.lang.constant;

import java.util.Optional;

/** The model of java.lang.constant.Constable. */
public interface Constable {
    Optional<? extends ConstantDesc> describeConstable();
}
