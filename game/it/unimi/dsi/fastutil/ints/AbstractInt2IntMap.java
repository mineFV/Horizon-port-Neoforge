package it.unimi.dsi.fastutil.ints;

/**
 * The stand-in for fastutil's AbstractInt2IntMap: a value looked for through its entries, its hash (the entries' keys
 * xored with their values, added) and its text (`{k=>v, ...}` in its entries' order), as fastutil's; its equality
 * refuses.
 */
public abstract class AbstractInt2IntMap extends AbstractInt2IntFunction implements Int2IntMap, java.io.Serializable {
    private static final long serialVersionUID = -4940583368468432370L;

    protected AbstractInt2IntMap() {}

    @Override
    public boolean containsValue(int v) {
        it.unimi.dsi.fastutil.objects.ObjectIterator<Int2IntMap.Entry> i = Int2IntMaps.fastIterator(this);
        while (i.hasNext()) if (i.next().getIntValue() == v) return true;
        return false;
    }

    @Override
    public boolean equals(Object o) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.ints.AbstractInt2IntMap.equals");
    }

    @Override
    public int hashCode() {
        int h = 0, n = size();
        it.unimi.dsi.fastutil.objects.ObjectIterator<Int2IntMap.Entry> i = Int2IntMaps.fastIterator(this);
        while (n-- != 0) {
            Int2IntMap.Entry e = i.next();
            h += e.getIntKey() ^ e.getIntValue();
        }
        return h;
    }

    @Override
    public String toString() {
        StringBuilder s = new StringBuilder();
        it.unimi.dsi.fastutil.objects.ObjectIterator<Int2IntMap.Entry> i = Int2IntMaps.fastIterator(this);
        int n = size();
        boolean first = true;
        s.append("{");
        while (n-- != 0) {
            if (first) first = false;
            else s.append(", ");
            Int2IntMap.Entry e = i.next();
            s.append(String.valueOf(e.getIntKey()));
            s.append("=>");
            s.append(String.valueOf(e.getIntValue()));
        }
        s.append("}");
        return s.toString();
    }
}
