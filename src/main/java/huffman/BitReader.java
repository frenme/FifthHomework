package huffman;

import java.io.IOException;

final class BitReader {
    private final byte[] data;
    private int pos;

    BitReader(byte[] data) {
        this.data = data;
        this.pos = 0;
    }

    int readBit() throws IOException {
        int byteIndex = pos / 8;
        if (byteIndex >= data.length) {
            throw new IOException("truncated archive");
        }
        int shift = 7 - (pos % 8);
        int bit = ((data[byteIndex] & 0xFF) >> shift) & 1;
        pos++;
        return bit;
    }
}
