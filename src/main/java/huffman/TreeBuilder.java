package huffman;

import java.util.Comparator;
import java.util.PriorityQueue;

final class TreeBuilder {
    private TreeBuilder() {
    }

    static Node build(byte[] input) {
        int[] freq = Frequency.count(input);
        PriorityQueue<Node> queue = new PriorityQueue<Node>(new Comparator<Node>() {
            public int compare(Node left, Node right) {
                if (left.freq != right.freq) {
                    return left.freq - right.freq;
                }
                return left.id - right.id;
            }
        });
        int nextId = 0;
        for (int symbol = 0; symbol < 256; symbol++) {
            if (freq[symbol] > 0) {
                queue.add(new Node(symbol, freq[symbol], nextId, null, null));
                nextId++;
            }
        }
        if (queue.isEmpty()) {
            throw new IllegalArgumentException("no symbols");
        }
        while (queue.size() > 1) {
            Node left = queue.poll();
            Node right = queue.poll();
            queue.add(new Node(-1, left.freq + right.freq, nextId, left, right));
            nextId++;
        }
        return queue.poll();
    }
}
