package huffman;

import java.io.ByteArrayOutputStream;

final class BitWriter {
    private int current;
    private int count;
    private final ByteArrayOutputStream out;

    BitWriter() {
        this.current = 0;
        this.count = 0;
        this.out = new ByteArrayOutputStream();
    }

    void writeBit(int bit) {
        current = (current << 1) | (bit & 1);
        count++;
        if (count == 8) {
            out.write(current);
            current = 0;
            count = 0;
        }
    }

    byte[] toByteArray() {
        if (count > 0) {
            int padded = current << (8 - count);
            out.write(padded);
            current = 0;
            count = 0;
        }
        return out.toByteArray();
    }
}
