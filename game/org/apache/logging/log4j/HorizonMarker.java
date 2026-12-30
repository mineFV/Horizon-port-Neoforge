package org.apache.logging.log4j;

/** Not log4j's: a marker (MarkerManager). */
final class HorizonMarker implements Marker {
    private final String name;
    private Marker[] parents = new Marker[0];

    HorizonMarker(String name) {
        if (name == null) throw new IllegalArgumentException("Marker name cannot be null.");
        this.name = name;
    }

    @Override
    public synchronized Marker addParents(Marker... markers) {
        if (markers == null) throw new IllegalArgumentException("A parent marker must be specified");
        Marker[] all = parents;
        for (Marker one : markers) {
            if (one == this || one.isInstanceOf(this) || isInstanceOf(one)) continue;
            Marker[] more = new Marker[all.length + 1];
            for (int i = 0; i < all.length; i++) more[i] = all[i];
            more[all.length] = one;
            all = more;
        }
        parents = all;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public synchronized Marker[] getParents() {
        return parents.length == 0 ? null : parents.clone();
    }

    @Override
    public synchronized boolean hasParents() {
        return parents.length > 0;
    }

    @Override
    public boolean isInstanceOf(Marker m) {
        if (m == null) throw new IllegalArgumentException("A marker parameter is required");
        return isInstanceOf(m.getName());
    }

    @Override
    public synchronized boolean isInstanceOf(String name) {
        if (name == null) throw new IllegalArgumentException("A marker name is required");
        if (name.equals(this.name)) return true;
        for (Marker parent : parents) if (parent.isInstanceOf(name)) return true;
        return false;
    }

    @Override
    public synchronized boolean remove(Marker marker) {
        for (int at = 0; at < parents.length; at++) {
            if (parents[at] != marker) continue;
            Marker[] less = new Marker[parents.length - 1];
            for (int i = 0; i < less.length; i++) less[i] = parents[i < at ? i : i + 1];
            parents = less;
            return true;
        }
        return false;
    }

    @Override
    public synchronized Marker setParents(Marker... markers) {
        parents = markers == null ? new Marker[0] : markers.clone();
        return this;
    }

    @Override
    public boolean equals(Object obj) {
        return this == obj || obj instanceof Marker other && name.equals(other.getName());
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public String toString() {
        StringBuilder b = new StringBuilder(name);
        for (int i = 0; i < parents.length; i++) b.append(i == 0 ? "[ " : ", ").append(parents[i]);
        return parents.length == 0 ? name : b.append(" ]").toString();
    }
}
