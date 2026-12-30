package java.net;

import java.io.Serializable;
import java.util.Objects;

/**
 * The model of java.net.URL: present as a class name and basic string holder (network I/O and
 * stream handlers are not modelled).
 */
public final class URL implements Serializable {
    private final String spec;

    public URL(String spec) throws MalformedURLException {
        if (spec == null || spec.indexOf(':') < 1) {
            throw new MalformedURLException("no protocol: " + spec);
        }
        this.spec = spec;
    }

    public String toExternalForm() { return spec; }

    @Override
    public String toString() { return spec; }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof URL o && Objects.equals(spec, o.spec);
    }

    @Override
    public int hashCode() { return spec.hashCode(); }
}
