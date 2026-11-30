public final class AesSBox {
    private static final int AES_MODULUS = 0x11B;
    private static final int[][] MODULAR_INVERSES = new int[16][16];
    private static final int[][] S_BOX = new int[16][16];
    private static final int[][] INVERSE_S_BOX = new int[16][16];

    static {
        for (int value = 0; value < 256; value++) {
            int inverse = modularInverse(value);
            int substituted = affineTransform(inverse);

            MODULAR_INVERSES[value >>> 4][value & 0x0F] = inverse;
            S_BOX[value >>> 4][value & 0x0F] = substituted;
            INVERSE_S_BOX[substituted >>> 4][substituted & 0x0F] = value;
        }
    }

    public static int substitute(int value) {
        int unsignedByte = value & 0xFF;
        return S_BOX[unsignedByte >>> 4][unsignedByte & 0x0F];
    }

    public static int inverseSubstitute(int value) {
        int unsignedByte = value & 0xFF;
        return INVERSE_S_BOX[unsignedByte >>> 4][unsignedByte & 0x0F];
    }

    private static int degree(int polynomial) {
        return 31 - Integer.numberOfLeadingZeros(polynomial);
    }

    private static int modularInverse(int value) {
        if (value == 0) {
            return 0;
        }

        int remainder = AES_MODULUS;
        int divisor = value;
        int remainderCoefficient = 0;
        int divisorCoefficient = 1;

        while (remainder != 0) {
            int shift = degree(remainder) - degree(divisor);
            if (shift < 0) {
                int oldRemainder = remainder;
                remainder = divisor;
                divisor = oldRemainder;

                int oldCoefficient = remainderCoefficient;
                remainderCoefficient = divisorCoefficient;
                divisorCoefficient = oldCoefficient;
                shift = -shift;
            }

            remainder ^= divisor << shift;
            remainderCoefficient ^= divisorCoefficient << shift;
        }

        return divisorCoefficient;
    }

    private static int rotateLeftByte(int value, int shift) {
        return ((value << shift) | (value >>> (8 - shift))) & 0xFF;
    }

    private static int affineTransform(int value) {
        return value ^ rotateLeftByte(value, 1) ^ rotateLeftByte(value, 2)
                ^ rotateLeftByte(value, 3) ^ rotateLeftByte(value, 4) ^ 0x63;
    }

    private static void printTable(String title, int[][] table) {
        System.out.println(title);
        for (int[] row : table) {
            for (int value : row) {
                System.out.printf("%02X ", value);
            }
            System.out.println();
        }
        System.out.println();
    }

    public static void main(String[] args) {
        printTable("Modular inverses", MODULAR_INVERSES);
        printTable("AES S-Box", S_BOX);
        printTable("AES inverse S-Box", INVERSE_S_BOX);
    }
}