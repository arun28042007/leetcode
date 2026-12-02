class Solution {
    // Explore all connected land cells using DFS.
    private void dfs(int r, int c, char[][] grid, boolean[][] vis) {
        vis[r][c] = true;

        int m = grid.length;
        int n = grid[0].length;

        // Four possible movement directions.
        int[] delRow = {-1, 0, 1, 0};
        int[] delCol = {0, -1, 0, 1};

        for (int i = 0; i < 4; i++) {
            int nRow = r + delRow[i];
            int nCol = c + delCol[i];

            // Check boundaries, land, and visited status.
            if (nRow >= 0 && nRow < m &&
                nCol >= 0 && nCol < n &&
                grid[nRow][nCol] == '1' &&
                !vis[nRow][nCol]) {

                dfs(nRow, nCol, grid, vis);
            }
        }
    }

    public int numIslands(char[][] grid) {
        int m = grid.length;
        int n = grid[0].length;

        boolean[][] vis = new boolean[m][n];
        int cnt = 0;

        // Traverse every cell in the grid.
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {

                // A new unvisited land cell indicates a new island.
                if (grid[i][j] == '1' && !vis[i][j]) {
                    cnt++;

                    // Explore the entire connected island.
                    dfs(i, j, grid, vis);
                }
            }
        }

        return cnt;
    }
}