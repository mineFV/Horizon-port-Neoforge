package java.security;

import java.nio.ByteBuffer;

/** The model of java.security.MessageDigestSpi. */
public abstract class MessageDigestSpi {
    public MessageDigestSpi() {}

    protected int engineGetDigestLength() { return 0; }

    protected abstract void engineUpdate(byte input);

    protected abstract void engineUpdate(byte[] input, int offset, int len);

    protected void engineUpdate(ByteBuffer input) {
        if (!input.hasRemaining()) return;
        byte[] tmp = new byte[Math.min(input.remaining(), 4096)];
        while (input.hasRemaining()) {
            int n = Math.min(input.remaining(), tmp.length);
            input.get(tmp, 0, n);
            engineUpdate(tmp, 0, n);
        }
    }

    protected abstract byte[] engineDigest();

    protected int engineDigest(byte[] buf, int offset, int len) throws DigestException {
        byte[] d = engineDigest();
        if (len < d.length) throw new DigestException("partial digests not returned");
        if (buf.length - offset < d.length) throw new DigestException("insufficient space in the output buffer to store the digest");
        System.arraycopy(d, 0, buf, offset, d.length);
        return d.length;
    }

    protected abstract void engineReset();

    @Override
    public Object clone() throws CloneNotSupportedException {
        if (this instanceof Cloneable) return super.clone();
        throw new CloneNotSupportedException();
    }
}
