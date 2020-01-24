package huffman;

final class Node {
    final int symbol;
    final int freq;
    final int id;
    final Node left;
    final Node right;

    Node(int symbol, int freq, int id, Node left, Node right) {
        this.symbol = symbol;
        this.freq = freq;
        this.id = id;
        this.left = left;
        this.right = right;
    }

    boolean isLeaf() {
        return left == null && right == null;
    }
}
