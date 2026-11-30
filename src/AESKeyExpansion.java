// Lane Miller
// Oscar Garcia
// CS 3626
// Project 1

import java.nio.charset.StandardCharsets; // for bits and ascii
import java.util.Arrays; // obv
import java.util.function.IntUnaryOperator; // lets me difine an operation that takes a primitive int and returns a primitive int
                                            // + useful methods

public final class AESKeyExpansion {
    private static final int KEY_BYTES = 16;
    private static final int WORD_BYTES = 4;
    private static final int ROUNDS = 10;
    private static final int MODULUS = 0x11B;

    private AESKeyExpansion() {
    }

    // Convert text key to 16 bytes using ASCII space padding
    public static byte[] textKey(String text) {
        byte[] input = text.getBytes(StandardCharsets.UTF_8);
        if (input.length > KEY_BYTES) {
            throw new IllegalArgumentException("Text key must be at most 16 UTF-8 bytes");
        }
        byte[] key = new byte[KEY_BYTES];
        Arrays.fill(key, (byte) 0x20);
        System.arraycopy(input, 0, key, 0, input.length);
        return key;
    }

    // Forward S-box takes and returns an unsigned byte (0 - 255)
    // Returns 176 bytes in word order: W0, W1, ..., W43
    // The byte at row r, column c of round n is result: [16*n + 4*c + r]
    public static byte[] expandKey(byte[] key, IntUnaryOperator sBox) {
        return expandKey(key, sBox, false);
    }

    private static byte[] expandKey(byte[] key, IntUnaryOperator sBox, boolean trace) {
        if (key.length != KEY_BYTES) {
            throw new IllegalArgumentException("AES-128 requires a 16-byte key");
        }
        byte[] expanded = Arrays.copyOf(key, KEY_BYTES * (ROUNDS + 1));
        int rcon = 0x01;

        for (int round = 1; round <= ROUNDS; round++) {
            int offset = round * KEY_BYTES;
            int previousWord = readWord(expanded, offset - WORD_BYTES);
            int rotated = Integer.rotateLeft(previousWord, 8);
            int substituted = subWord(rotated, sBox);
            int roundConstant = rcon << 24;
            int transformed = substituted ^ roundConstant;
            int previousRoundFirstWord = readWord(expanded, offset - KEY_BYTES);
            int nextWord = previousRoundFirstWord ^ transformed;
            writeWord(expanded, offset, nextWord);

            if (trace) {
                System.out.printf(
                        "Round %2d  W%-2d %08X -> RotWord %08X -> SubWord %08X"
                                + " -> XOR Rcon %08X = %08X%n",
                        round, offset / WORD_BYTES - 1, previousWord, rotated,
                        substituted, roundConstant, transformed);
                System.out.printf("          W%d = %08X XOR %08X = %08X%n",
                        offset / WORD_BYTES, previousRoundFirstWord, transformed, nextWord);
            }

            for (int column = 1; column < WORD_BYTES; column++) {
                int index = offset + column * WORD_BYTES;
                int wordAbove = readWord(expanded, index - KEY_BYTES);
                nextWord ^= wordAbove;
                writeWord(expanded, index, nextWord);
            }
            rcon = multiplyByX(rcon);
        }
        return expanded;
    }

    private static int subWord(int word, IntUnaryOperator sBox) {
        int result = 0;
        for (int shift = 24; shift >= 0; shift -= 8) {
            int value = sBox.applyAsInt((word >>> shift) & 0xFF);
            if (value < 0 || value > 0xFF) {
                throw new IllegalArgumentException("S box output must be in 0-255");
            }
            result = (result << 8) | value;
        }
        return result;
    }

    private static int readWord(byte[] bytes, int offset) {
        int word = 0;
        for (int i = 0; i < WORD_BYTES; i++) {
            word = (word << 8) | Byte.toUnsignedInt(bytes[offset + i]);
        }
        return word;
    }

    private static void writeWord(byte[] bytes, int offset, int word) {
        for (int i = WORD_BYTES - 1; i >= 0; i--) {
            bytes[offset + i] = (byte) word;
            word >>>= 8;
        }
    }

    private static int multiplyByX(int value) {
        int product = value << 1;
        if ((product & 0x100) != 0) {
            product ^= MODULUS;
        }
        return product;
    }

    // ///////////////////////////////////////////////////////////////////////////////////// //
    // Demo S-box below. Real one will be from group
    // ///////////////////////////////////////////////////////////////////////////////////// //

    // S-box to expandKey. demo uses a^254 for nonzero a.
    private static int demoSubstitute(int value) {
        int inverse = 0;
        if (value != 0) {
            inverse = 1;
            int power = value;
            for (int exponent = 254; exponent != 0; exponent >>>= 1) {
                if ((exponent & 1) != 0) {
                    inverse = multiply(inverse, power);
                }
                power = multiply(power, power);
            }
        }
        int result = inverse ^ 0x63;
        for (int shift = 1; shift <= 4; shift++) {
            int rotated = ((inverse << shift) | (inverse >>> (8 - shift))) & 0xFF;
            result ^= rotated;
        }
        return result;
    }

    // ///////////////////////////////////////////////////////////////////////////////////// //
    // end of demo
    // ///////////////////////////////////////////////////////////////////////////////////// //

    private static int multiply(int left, int right) {
        int product = 0;
        while (right != 0) {
            if ((right & 1) != 0) {
                product ^= left;
            }
            left = multiplyByX(left);
            right >>>= 1;
        }
        return product;
    }

    private static void printRoundKeys(byte[] expanded) {
        System.out.println();
        for (int round = 0; round <= ROUNDS; round++) {
            System.out.printf("Round %2d  ", round);
            for (int column = 0; column < WORD_BYTES; column++) {
                int index = round * WORD_BYTES + column;
                System.out.printf("W%-2d=%08X  ", index, readWord(expanded, index * WORD_BYTES));
            }
            System.out.println();
        }
    }

    public static void main(String[] args) {
        // The default demo uses the binary test key from FIPS 197 Appendix A.1.
        if (args.length > 1) {
            System.err.println("Usage: java AESKeyExpansion [\"text key\"]");
            System.exit(2);
        }
        byte[] key;
        try {
            key = args.length == 0
                    ? new byte[] {
                        0x2B, 0x7E, 0x15, 0x16, 0x28, (byte) 0xAE, (byte) 0xD2, (byte) 0xA6,
                        (byte) 0xAB, (byte) 0xF7, 0x15, (byte) 0x88, 0x09, (byte) 0xCF, 0x4F, 0x3C
                    }
                    : textKey(args[0]);
        } catch (IllegalArgumentException exception) {
            System.err.println(exception.getMessage());
            System.exit(2);
            return;
        }
        printRoundKeys(expandKey(key, AESKeyExpansion::demoSubstitute, true));
    }
}
