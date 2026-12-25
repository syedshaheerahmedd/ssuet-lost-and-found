package org.teavm.classlib.java.security;

import java.security.NoSuchAlgorithmException;

// TeaVM has no MessageDigest, which Accounts.java needs. TeaVM uses this class in its place.
// This is the usual SHA-256, written from the steps in the standard (FIPS 180-4).
public class TMessageDigest {
    private static final int[] K = new int[64];
    private static final int[] START = new int[8];

    static {
        // The constants are the first 32 bits after the point of the roots of the first 64 primes
        int count = 0;
        for (int n = 2; count < 64; n++) {
            if (isPrime(n)) {
                if (count < 8) {
                    START[count] = fraction(Math.sqrt(n));
                }
                K[count] = fraction(Math.cbrt(n));
                count++;
            }
        }
    }

    private static boolean isPrime(int n) {
        for (int i = 2; i * i <= n; i++) {
            if (n % i == 0) {
                return false;
            }
        }
        return true;
    }

    private static int fraction(double value) {
        return (int) (long) ((value - Math.floor(value)) * 4294967296.0);
    }

    public static TMessageDigest getInstance(String name) throws NoSuchAlgorithmException {
        if (!name.equals("SHA-256")) {
            throw new NoSuchAlgorithmException(name);
        }
        return new TMessageDigest();
    }

    public byte[] digest(byte[] input) {
        // The input is followed by one 1 bit, zeros, and the length of the input in bits
        int blocks = (input.length + 8) / 64 + 1;
        byte[] data = new byte[blocks * 64];
        System.arraycopy(input, 0, data, 0, input.length);
        data[input.length] = (byte) 0x80;
        long bits = input.length * 8L;
        for (int i = 0; i < 8; i++) {
            data[data.length - 1 - i] = (byte) (bits >>> (8 * i));
        }

        int[] hash = START.clone();
        int[] w = new int[64];
        for (int block = 0; block < blocks; block++) {
            addBlock(hash, w, data, block * 64);
        }

        byte[] result = new byte[32];
        for (int i = 0; i < 32; i++) {
            result[i] = (byte) (hash[i / 4] >>> (24 - i % 4 * 8));
        }
        return result;
    }

    private static void addBlock(int[] hash, int[] w, byte[] data, int from) {
        for (int i = 0; i < 16; i++) {
            int at = from + i * 4;
            w[i] = (data[at] & 255) << 24 | (data[at + 1] & 255) << 16 | (data[at + 2] & 255) << 8 | data[at + 3] & 255;
        }
        for (int i = 16; i < 64; i++) {
            int s0 = turn(w[i - 15], 7) ^ turn(w[i - 15], 18) ^ (w[i - 15] >>> 3);
            int s1 = turn(w[i - 2], 17) ^ turn(w[i - 2], 19) ^ (w[i - 2] >>> 10);
            w[i] = w[i - 16] + s0 + w[i - 7] + s1;
        }

        int a = hash[0], b = hash[1], c = hash[2], d = hash[3];
        int e = hash[4], f = hash[5], g = hash[6], h = hash[7];
        for (int i = 0; i < 64; i++) {
            int s1 = turn(e, 6) ^ turn(e, 11) ^ turn(e, 25);
            int t1 = h + s1 + (e & f ^ ~e & g) + K[i] + w[i];
            int s0 = turn(a, 2) ^ turn(a, 13) ^ turn(a, 22);
            int t2 = s0 + (a & b ^ a & c ^ b & c);
            h = g;
            g = f;
            f = e;
            e = d + t1;
            d = c;
            c = b;
            b = a;
            a = t1 + t2;
        }
        hash[0] += a;
        hash[1] += b;
        hash[2] += c;
        hash[3] += d;
        hash[4] += e;
        hash[5] += f;
        hash[6] += g;
        hash[7] += h;
    }

    // Moves the bits to the right. The ones that fall out come back on the left.
    private static int turn(int value, int count) {
        return value >>> count | value << (32 - count);
    }
}
