class Solution {
    public int[] findPeakGrid(int[][] mat) {
        int lo = 0, hi = mat.length - 1;

        while (lo < hi) {
            int midRow = lo + (hi - lo) / 2, maxcol = 0;

            for (int i = 0; i < mat[0].length; i++)
                maxcol = mat[midRow][i] > mat[midRow][maxcol] ? i : maxcol;

            if (mat[midRow][maxcol] < mat[midRow + 1][maxcol]) lo = midRow + 1;
            else hi = midRow;
        }

        int maxcol = 0;
        for (int i = 0; i < mat[0].length; i++)
            maxcol = mat[lo][i] > mat[lo][maxcol] ? i : maxcol;

        return new int[]{lo, maxcol};
    }
}