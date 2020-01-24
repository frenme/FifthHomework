package huffman;

import java.util.HashMap;
import java.util.Map;

final class CodeMap {
    private CodeMap() {
    }

    static Map<Integer, String> codes(Node root) {
        Map<Integer, String> table = new HashMap<Integer, String>();
        walk(root, "", table);
        return table;
    }

    private static void walk(Node node, String prefix, Map<Integer, String> table) {
        if (node.isLeaf()) {
            table.put(Integer.valueOf(node.symbol), prefix);
            return;
        }
        walk(node.left, prefix + "0", table);
        walk(node.right, prefix + "1", table);
    }
}
