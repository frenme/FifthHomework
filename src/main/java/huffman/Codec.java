package huffman;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Codec {
    private Codec() {
    }

    public static byte[] compress(byte[] input) throws IOException {
        if (input == null) {
            throw new IOException("empty input");
        }
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(buffer);
        if (input.length == 0) {
            out.writeByte('H');
            out.writeByte('U');
            out.writeByte('F');
            out.writeByte('1');
            out.writeInt(0);
            out.flush();
            return buffer.toByteArray();
        }
        Node root = TreeBuilder.build(input);
        List<Node> order = new ArrayList<Node>();
        flatten(root, order);
        Map<Node, Integer> index = new HashMap<Node, Integer>();
        for (int i = 0; i < order.size(); i++) {
            index.put(order.get(i), Integer.valueOf(i));
        }
        Map<Integer, String> codes = CodeMap.codes(root);
        BitWriter writer = new BitWriter();
        if (order.size() > 1) {
            for (int i = 0; i < input.length; i++) {
                String code = codes.get(Integer.valueOf(input[i] & 0xFF));
                for (int bit = 0; bit < code.length(); bit++) {
                    writer.writeBit(code.charAt(bit) == '1' ? 1 : 0);
                }
            }
        }
        byte[] payload = writer.toByteArray();
        out.writeByte('H');
        out.writeByte('U');
        out.writeByte('F');
        out.writeByte('1');
        out.writeInt(input.length);
        out.writeInt(order.size());
        for (Node node : order) {
            if (node.isLeaf()) {
                out.writeByte(1);
                out.writeByte(node.symbol);
            } else {
                out.writeByte(0);
                out.writeInt(index.get(node.left).intValue());
                out.writeInt(index.get(node.right).intValue());
            }
        }
        out.writeInt(payload.length);
        out.write(payload);
        out.flush();
        return buffer.toByteArray();
    }

    public static byte[] decompress(byte[] archive) throws IOException {
        if (archive == null) {
            throw new IOException("truncated archive");
        }
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(archive));
        try {
            return readArchive(in);
        } catch (EOFException ex) {
            throw new IOException("truncated archive");
        }
    }

    private static byte[] readArchive(DataInputStream in) throws IOException {
        int h = in.readUnsignedByte();
        int u = in.readUnsignedByte();
        int f = in.readUnsignedByte();
        int one = in.readUnsignedByte();
        if (h != 'H' || u != 'U' || f != 'F' || one != '1') {
            throw new IOException("bad header");
        }
        int size = in.readInt();
        if (size < 0) {
            throw new IOException("bad size");
        }
        if (size == 0) {
            return new byte[0];
        }
        int nodeCount = in.readInt();
        if (nodeCount <= 0) {
            throw new IOException("broken tree");
        }
        int[] symbol = new int[nodeCount];
        int[] leftIndex = new int[nodeCount];
        int[] rightIndex = new int[nodeCount];
        boolean[] leaf = new boolean[nodeCount];
        for (int i = 0; i < nodeCount; i++) {
            int flag = in.readUnsignedByte();
            if (flag == 1) {
                symbol[i] = in.readUnsignedByte();
                leaf[i] = true;
            } else if (flag == 0) {
                int left = in.readInt();
                int right = in.readInt();
                if (left < 0 || right < 0 || left >= nodeCount || right >= nodeCount) {
                    throw new IOException("broken tree");
                }
                leftIndex[i] = left;
                rightIndex[i] = right;
            } else {
                throw new IOException("broken tree");
            }
        }
        int payloadLength = in.readInt();
        if (payloadLength < 0) {
            throw new IOException("broken tree");
        }
        byte[] payload = new byte[payloadLength];
        in.readFully(payload);
        byte[] output = new byte[size];
        if (nodeCount == 1) {
            int only = symbol[0];
            for (int i = 0; i < size; i++) {
                output[i] = (byte) only;
            }
            return output;
        }
        int cursor = 0;
        int produced = 0;
        BitReader reader = new BitReader(payload);
        int guard = 0;
        int guardMax = size * (nodeCount + 2) + 8;
        while (produced < size) {
            if (guard > guardMax) {
                throw new IOException("broken tree");
            }
            guard++;
            int bit = reader.readBit();
            if (!leaf[cursor]) {
                cursor = bit == 0 ? leftIndex[cursor] : rightIndex[cursor];
            }
            if (leaf[cursor]) {
                output[produced] = (byte) symbol[cursor];
                produced++;
                cursor = 0;
            }
        }
        return output;
    }

    private static void flatten(Node node, List<Node> order) {
        order.add(node);
        if (!node.isLeaf()) {
            flatten(node.left, order);
            flatten(node.right, order);
        }
    }
}
