package huffman;

final class Frequency {
    private Frequency() {
    }

    static int[] count(byte[] input) {
        int[] freq = new int[256];
        for (int i = 0; i < input.length; i++) {
            freq[input[i] & 0xFF] = freq[input[i] & 0xFF] + 1;
        }
        return freq;
    }
}
