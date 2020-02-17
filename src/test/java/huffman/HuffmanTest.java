package huffman;

import org.junit.Assert;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Random;

public class HuffmanTest {
    @Test
    public void helloRoundTrip() throws Exception {
        byte[] source = "hello huffman".getBytes("UTF-8");
        Assert.assertArrayEquals(source, Codec.decompress(Codec.compress(source)));
    }

    @Test
    public void sampleFile() throws Exception {
        byte[] source = Files.readAllBytes(Paths.get("examples/hello.txt"));
        Assert.assertArrayEquals(source, Codec.decompress(Codec.compress(source)));
    }

    @Test
    public void emptyFile() throws Exception {
        byte[] source = new byte[0];
        Assert.assertArrayEquals(source, Codec.decompress(Codec.compress(source)));
    }

    @Test
    public void singleSymbol() throws Exception {
        byte[] source = new byte[] {42, 42, 42, 42, 42};
        Assert.assertArrayEquals(source, Codec.decompress(Codec.compress(source)));
    }

    @Test
    public void everyByte() throws Exception {
        byte[] source = new byte[512];
        for (int i = 0; i < source.length; i++) {
            source[i] = (byte) i;
        }
        Assert.assertArrayEquals(source, Codec.decompress(Codec.compress(source)));
    }

    @Test
    public void randomBytes() throws Exception {
        Random random = new Random(5);
        byte[] source = new byte[300];
        random.nextBytes(source);
        Assert.assertArrayEquals(source, Codec.decompress(Codec.compress(source)));
    }

    @Test
    public void badMagic() throws Exception {
        byte[] archive = Codec.compress("abc".getBytes("UTF-8"));
        archive[0] = 'X';
        try {
            Codec.decompress(archive);
            Assert.fail("expected bad magic");
        } catch (IOException ex) {
            Assert.assertEquals("bad magic", ex.getMessage());
        }
    }

    @Test
    public void truncated() throws Exception {
        try {
            Codec.decompress(new byte[] {1, 2, 3});
            Assert.fail("expected truncated archive");
        } catch (IOException ex) {
            Assert.assertEquals("truncated archive", ex.getMessage());
        }
    }
}
