class Solution {
    // time complexity --O(M*N)
    public int[][] floodFill(int[][] image, int sr, int sc, int color) {
        if(image[sr][sc]==color){
            return image;
        }
        boolean[][] visit = new boolean[image.length][image[0].length];
        helper(image, sr, sc, color, visit, image[sr][sc]);
        return image;
    }

    public static void helper(int[][] image, int sr, int sc, int color, boolean[][] visit, int originalColor){
            if (sr < 0 || sc < 0 || sr >= image.length || sc >= image[0].length || visit[sr][sc] || image[sr][sc] != originalColor) {
                return;
            }

         // Fix 2: Mark cell as visited and update its color
        visit[sr][sc] = true;
        image[sr][sc] = color;

        // left
        helper(image, sr, sc - 1, color, visit, originalColor);
        // right
        helper(image, sr, sc + 1, color, visit, originalColor);
        // up
        helper(image, sr - 1, sc, color, visit, originalColor);
        // down
        helper(image, sr + 1, sc, color, visit, originalColor);

    }
}