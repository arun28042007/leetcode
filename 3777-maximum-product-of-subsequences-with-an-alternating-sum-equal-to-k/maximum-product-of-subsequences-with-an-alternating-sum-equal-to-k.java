import java.util.Arrays;

class Solution {
    private static final int OFFSET = 900;
    private static final int NUM_WORDS = 29; // (1800 + 1 + 63) / 64 = 29

    // Shifts reachable sums right by x (corresponds to sum - x)
    private static void shiftRight(long[] src, int x, long[] dst) {
        if (x == 0) {
            for (int w = 0; w < NUM_WORDS; w++) dst[w] |= src[w];
            return;
        }
        for (int w = 0; w < NUM_WORDS; w++) {
            long low = src[w] >>> x;
            long high = (w + 1 < NUM_WORDS) ? (src[w + 1] << (64 - x)) : 0L;
            dst[w] |= (low | high);
        }
    }

    // Shifts reachable sums left by x (corresponds to sum + x)
    private static void shiftLeft(long[] src, int x, long[] dst) {
        if (x == 0) {
            for (int w = 0; w < NUM_WORDS; w++) dst[w] |= src[w];
            return;
        }
        for (int w = 0; w < NUM_WORDS; w++) {
            long high = src[w] << x;
            long low = (w > 0) ? (src[w - 1] >>> (64 - x)) : 0L;
            dst[w] |= (high | low);
        }
    }

    public int maxProduct(int[] nums, int k, int limit) {
        // Quick check: alternating sum cannot exceed [-900, 900]
        if (Math.abs(k) > OFFSET) {
            return -1;
        }

        boolean hasZero = false;
        for (int num : nums) {
            if (num == 0) {
                hasZero = true;
                break;
            }
        }

        // =========================================================================
        // Part 1: Find maximum positive product <= limit (elements in subsequence > 0)
        // =========================================================================
        // dp[parity][product][word]
        // parity 0: odd length (next element is subtracted)
        // parity 1: even length (next element is added)
        long[][][] dp = new long[2][limit + 1][NUM_WORDS];
        long[][][] nextDp = new long[2][limit + 1][NUM_WORDS];

        int[] activeProducts = new int[limit + 1];
        int activeCount = 0;

        int[] nextActiveProducts = new int[limit + 1];
        int nextActiveCount = 0;

        boolean[] nextInActive = new boolean[limit + 1];

        for (int x : nums) {
            if (x == 0) continue; // 0 is handled separately in Part 2

            nextActiveCount = 0;

            // 1. Carry forward existing reachable states (not picking x)
            for (int i = 0; i < activeCount; i++) {
                int p = activeProducts[i];
                System.arraycopy(dp[0][p], 0, nextDp[0][p], 0, NUM_WORDS);
                System.arraycopy(dp[1][p], 0, nextDp[1][p], 0, NUM_WORDS);
                nextActiveProducts[nextActiveCount++] = p;
                nextInActive[p] = true;
            }

            // 2. Start a new subsequence of length 1 with element x
            if (x <= limit) {
                if (!nextInActive[x]) {
                    nextInActive[x] = true;
                    nextActiveProducts[nextActiveCount++] = x;
                    Arrays.fill(nextDp[0][x], 0L);
                    Arrays.fill(nextDp[1][x], 0L);
                }
                int wordIdx = (OFFSET + x) / 64;
                int bitIdx = (OFFSET + x) % 64;
                nextDp[0][x][wordIdx] |= (1L << bitIdx); // length 1 (parity 0)
            }

            // 3. Extend existing subsequences by appending element x
            for (int i = 0; i < activeCount; i++) {
                int p = activeProducts[i];
                int np = p * x;
                if (np <= limit) {
                    if (!nextInActive[np]) {
                        nextInActive[np] = true;
                        nextActiveProducts[nextActiveCount++] = np;
                        Arrays.fill(nextDp[0][np], 0L);
                        Arrays.fill(nextDp[1][np], 0L);
                    }
                    // From odd length (parity 0): next is at odd index -> subtract x -> becomes even length (parity 1)
                    shiftRight(dp[0][p], x, nextDp[1][np]);

                    // From even length (parity 1): next is at even index -> add x -> becomes odd length (parity 0)
                    shiftLeft(dp[1][p], x, nextDp[0][np]);
                }
            }

            // Reset active presence flags for the next iteration
            for (int i = 0; i < nextActiveCount; i++) {
                nextInActive[nextActiveProducts[i]] = false;
            }

            // Swap buffers
            long[][][] tmpDp = dp;
            dp = nextDp;
            nextDp = tmpDp;

            int[] tmpActive = activeProducts;
            activeProducts = nextActiveProducts;
            nextActiveProducts = tmpActive;

            activeCount = nextActiveCount;
        }

        // Check for the largest product <= limit that produces alternating sum k
        int targetWord = (OFFSET + k) / 64;
        long targetMask = 1L << ((OFFSET + k) % 64);

        for (int p = limit; p >= 1; p--) {
            if ((dp[0][p][targetWord] & targetMask) != 0L || 
                (dp[1][p][targetWord] & targetMask) != 0L) {
                return p;
            }
        }

        // =========================================================================
        // Part 2: If no positive product is possible, check if product 0 can be formed
        // (A subsequence has product 0 iff it contains at least one 0)
        // =========================================================================
        if (!hasZero) {
            return -1;
        }

        // Bitsets for reachable sums:
        // z0: has_zero = false (odd and even length)
        // z1: has_zero = true  (odd and even length)
        long[] z0_odd = new long[NUM_WORDS];
        long[] z0_even = new long[NUM_WORDS];
        long[] z1_odd = new long[NUM_WORDS];
        long[] z1_even = new long[NUM_WORDS];

        long[] next_z0_odd = new long[NUM_WORDS];
        long[] next_z0_even = new long[NUM_WORDS];
        long[] next_z1_odd = new long[NUM_WORDS];
        long[] next_z1_even = new long[NUM_WORDS];

        for (int x : nums) {
            System.arraycopy(z0_odd, 0, next_z0_odd, 0, NUM_WORDS);
            System.arraycopy(z0_even, 0, next_z0_even, 0, NUM_WORDS);
            System.arraycopy(z1_odd, 0, next_z1_odd, 0, NUM_WORDS);
            System.arraycopy(z1_even, 0, next_z1_even, 0, NUM_WORDS);

            if (x == 0) {
                // Start a new subsequence with 0: has_zero = true, odd length, sum = 0
                int wordIdx = (OFFSET + 0) / 64;
                int bitIdx = (OFFSET + 0) % 64;
                next_z1_odd[wordIdx] |= (1L << bitIdx);

                // Extend existing subsequences with 0 (sum delta is 0):
                // Subsequences without 0 now acquire a 0 -> transition to z1
                for (int w = 0; w < NUM_WORDS; w++) {
                    next_z1_even[w] |= z0_odd[w];
                    next_z1_odd[w] |= z0_even[w];
                }
                // Subsequences already with 0 remain in z1
                for (int w = 0; w < NUM_WORDS; w++) {
                    next_z1_even[w] |= z1_odd[w];
                    next_z1_odd[w] |= z1_even[w];
                }
            } else {
                // Start a new subsequence with x: has_zero = false, odd length, sum = x
                int wordIdx = (OFFSET + x) / 64;
                int bitIdx = (OFFSET + x) % 64;
                next_z0_odd[wordIdx] |= (1L << bitIdx);

                // Extend from z0 (sum - x for odd, sum + x for even)
                shiftRight(z0_odd, x, next_z0_even);
                shiftLeft(z0_even, x, next_z0_odd);

                // Extend from z1 (sum - x for odd, sum + x for even)
                shiftRight(z1_odd, x, next_z1_even);
                shiftLeft(z1_even, x, next_z1_odd);
            }

            long[] t;
            t = z0_odd; z0_odd = next_z0_odd; next_z0_odd = t;
            t = z0_even; z0_even = next_z0_even; next_z0_even = t;
            t = z1_odd; z1_odd = next_z1_odd; next_z1_odd = t;
            t = z1_even; z1_even = next_z1_even; next_z1_even = t;
        }

        if ((z1_odd[targetWord] & targetMask) != 0L || 
            (z1_even[targetWord] & targetMask) != 0L) {
            return 0;
        }

        return -1;
    }
}