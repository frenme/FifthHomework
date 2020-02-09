package huffman;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        if (args.length != 3) {
            System.out.println("usage: java -jar huffman-1.0.jar <compress|decompress> <input> <output>");
            System.exit(2);
            return;
        }
        try {
            byte[] data = Files.readAllBytes(Paths.get(args[1]));
            byte[] result;
            if ("compress".equals(args[0])) {
                result = Codec.compress(data);
            } else if ("decompress".equals(args[0])) {
                result = Codec.decompress(data);
            } else {
                throw new IOException("unknown command");
            }
            Files.write(Paths.get(args[2]), result);
        } catch (IOException ex) {
            System.out.println("error: " + ex.getMessage());
            System.exit(1);
        }
    }
}
