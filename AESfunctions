public class AES
{
    public static void shiftRows(byte[][] state)
    {
        byte temp;

        // Row 1: shift left 1
        temp = state[1][0];
        state[1][0] = state[1][1];
        state[1][1] = state[1][2];
        state[1][2] = state[1][3];
        state[1][3] = temp;

        // Row 2: shift left 2
        temp = state[2][0];
        state[2][0] = state[2][2];
        state[2][2] = temp;

        temp = state[2][1];
        state[2][1] = state[2][3];
        state[2][3] = temp;

        // Row 3: shift left 3 (same as right 1)
        temp = state[3][3];
        state[3][3] = state[3][2];
        state[3][2] = state[3][1];
        state[3][1] = state[3][0];
        state[3][0] = temp;
    }

    public static void inverseShiftRows(byte[][] state)
    {
        byte temp;

        // Row 1: shift right 1
        temp = state[1][3];
        state[1][3] = state[1][2];
        state[1][2] = state[1][1];
        state[1][1] = state[1][0];
        state[1][0] = temp;

        // Row 2: shift right 2
        temp = state[2][0];
        state[2][0] = state[2][2];
        state[2][2] = temp;

        temp = state[2][1];
        state[2][1] = state[2][3];
        state[2][3] = temp;

        // Row 3: shift right 3 (same as left 1)
        temp = state[3][0];
        state[3][0] = state[3][1];
        state[3][1] = state[3][2];
        state[3][2] = state[3][3];
        state[3][3] = temp;
    }

    // Helper multiplication functions for InverseMixColumns
    private static byte mul9(byte b) {
        return (byte) (xtime(xtime(xtime(b))) ^ b);
    }

    private static byte mul11(byte b) {
        return (byte) (xtime(xtime(xtime(b))) ^ xtime(b) ^ b);
    }

    private static byte mul13(byte b) {
        return (byte) (xtime(xtime(xtime(b))) ^ xtime(xtime(b)) ^ b);
    }

    private static byte mul14(byte b) {
        return (byte) (xtime(xtime(xtime(b))) ^ xtime(xtime(b)) ^ xtime(b));
    }

    public static void mixColumns(byte[][] state)
    {
        for (int col = 0; col < 4; col++)
        {
            byte s0 = state[0][col];
            byte s1 = state[1][col];
            byte s2 = state[2][col];
            byte s3 = state[3][col];

            // Compute the new column values using
            // AES MixColumns matrix multiplication
            // in GF(2^8)[cite: 1]
            state[0][col] = (byte) (xtime(s0) ^ xtime(s1) ^ s1 ^ s2 ^ s3);
            state[1][col] = (byte) (s0 ^ xtime(s1) ^ xtime(s2) ^ s2 ^ s3);
            state[2][col] = (byte) (s0 ^ s1 ^ xtime(s2) ^ xtime(s3) ^ s3);
            state[3][col] = (byte) (xtime(s0) ^ s0 ^ s1 ^ s2 ^ xtime(s3));
        }
    }

    public static void inverseMixColumns(byte[][] state)
    {
        for (int col = 0; col < 4; col++)
        {
            byte s0 = state[0][col];
            byte s1 = state[1][col];
            byte s2 = state[2][col];
            byte s3 = state[3][col];

            // Compute the new column values using
            // the AES inverse matrix (constants: 0E, 0B, 0D, 09)
            // in GF(2^8)[cite: 1]
            state[0][col] = (byte) (mul14(s0) ^ mul11(s1) ^ mul13(s2) ^ mul9(s3));
            state[1][col] = (byte) (mul9(s0) ^ mul14(s1) ^ mul11(s2) ^ mul13(s3));
            state[2][col] = (byte) (mul13(s0) ^ mul9(s1) ^ mul14(s2) ^ mul11(s3));
            state[3][col] = (byte) (mul11(s0) ^ mul13(s1) ^ mul9(s2) ^ mul14(s3));
        }
    }

    public static void printState(byte[][] state)
    {
        for (int i = 0; i < 4; i++)
        {
            for (int j = 0; j < 4; j++)
            {
                System.out.printf("%02X ", state[i][j] & 0xFF);
            }
            System.out.println();
        }
        System.out.println();
    }

    private static byte xtime(byte value)
    {
        // Multiply by 2 in GF(2^8) using generator polynomial m(x) = 0x11B[cite: 1]
        int val = value & 0xFF;
        if ((val & 0x80) != 0) {
            return (byte) ((val << 1) ^ 0x1B);
        } else {
            return (byte) (val << 1);
        }
    }


    public static void main(String[] args)
    {
        byte[][] state = {
                {(byte)0x00,(byte)0x01,(byte)0x02,(byte)0x03},
                {(byte)0x10,(byte)0x11,(byte)0x12,(byte)0x13},
                {(byte)0x20,(byte)0x21,(byte)0x22,(byte)0x23},
                {(byte)0x30,(byte)0x31,(byte)0x32,(byte)0x33}
        };

        System.out.println("Original State:");
        printState(state);

        shiftRows(state);

        System.out.println("After ShiftRows:");
        printState(state);

        inverseShiftRows(state);

        System.out.println("After InverseShiftRows:");
        printState(state);

        System.out.println("Before MixColumns:");
        printState(state);

        mixColumns(state);

        System.out.println("After MixColumns:");
        printState(state);

        inverseMixColumns(state);

        System.out.println("After InverseMixColumns:");
        printState(state);

    }
}
