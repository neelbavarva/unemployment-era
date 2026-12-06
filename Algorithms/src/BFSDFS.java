import java.util.*;

public class BFSDFS {

    // down, up, right, left
    private static final int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    static class Pair {
        int x, y, z;

        Pair(int x, int y) {
            this.x = x;
            this.y = y;
        }

        Pair(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    static class Node {
        public int val;
        public List<Node> neighbors;

        public Node() {
            val = 0;
            neighbors = new ArrayList<Node>();
        }

        public Node(int _val) {
            val = _val;
            neighbors = new ArrayList<Node>();
        }

        public Node(int _val, ArrayList<Node> _neighbors) {
            val = _val;
            neighbors = _neighbors;
        }
    }

    // Flood Fill
    public int[][] floodFill(int[][] image, int sr, int sc, int color) {
        Queue<Pair> queue = new ArrayDeque<>();
        queue.add(new Pair(sr, sc));
        boolean[][] visited = new boolean[image.length][image[0].length];
        visited[sr][sc] = true;
        int currColor = image[sr][sc];
        while (!queue.isEmpty()) {
            Pair p = queue.poll();
            image[p.x][p.y] = color;
            floodFillHelper(image, p.x, p.y, currColor, queue, visited);
        }

        return image;
    }

    private void floodFillHelper(int[][] image, int i, int j, int currColor, Queue<Pair> queue, boolean[][] visited) {
        if (i + 1 < image.length && image[i + 1][j] == currColor && !visited[i + 1][j]) {
            queue.add(new Pair(i + 1, j));
            visited[i + 1][j] = true;
        }

        if (i - 1 >= 0 && image[i - 1][j] == currColor && !visited[i - 1][j]) {
            queue.add(new Pair(i - 1, j));
            visited[i - 1][j] = true;
        }

        if (j + 1 < image[0].length && image[i][j + 1] == currColor && !visited[i][j + 1]) {
            queue.add(new Pair(i, j + 1));
            visited[i][j + 1] = true;
        }

        if (j - 1 >= 0 && image[i][j - 1] == currColor && !visited[i][j - 1]) {
            queue.add(new Pair(i, j - 1));
            visited[i][j - 1] = true;
        }
    }

    // Number of Islands
    public int numIslands(char[][] grid) {
        int count = 0;
        boolean[][] visited = new boolean[grid.length][grid[0].length];

        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                if (grid[i][j] == '1' && !visited[i][j]) {
                    numIslandsHelper(grid, i, j, visited);
                    visited[i][j] = true;
                    count++;
                }
            }
        }

        return count;
    }

    private void numIslandsHelper(char[][] grid, int i, int j, boolean[][] visited) {
        Queue<Pair> queue = new ArrayDeque<>();
        queue.add(new Pair(i, j));
        while (!queue.isEmpty()) {
            Pair p = queue.poll();
            if (p.x + 1 < grid.length && grid[p.x + 1][p.y] == '1' && !visited[p.x + 1][p.y]) {
                queue.add(new Pair(p.x + 1, p.y));
                visited[p.x + 1][p.y] = true;
            }

            if (p.x - 1 >= 0 && grid[p.x - 1][p.y] == '1' && !visited[p.x - 1][p.y]) {
                queue.add(new Pair(p.x - 1, p.y));
                visited[p.x - 1][p.y] = true;
            }

            if (p.y + 1 < grid[0].length && grid[p.x][p.y + 1] == '1' && !visited[p.x][p.y + 1]) {
                queue.add(new Pair(p.x, p.y + 1));
                visited[p.x][p.y + 1] = true;
            }

            if (p.y - 1 >= 0 && grid[p.x][p.y - 1] == '1' && !visited[p.x][p.y - 1]) {
                queue.add(new Pair(p.x, p.y - 1));
                visited[p.x][p.y - 1] = true;
            }
        }
    }

    // Rotting Oranges
    public int orangesRotting(int[][] grid) {
        Queue<Pair> queue = new ArrayDeque<>();
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                if (grid[i][j] == 2) {
                    queue.add(new Pair(i, j, 0));
                }
            }
        }

        int max = 0;
        while (!queue.isEmpty()) {
            Pair p = queue.poll();
            int x = p.x;
            int y = p.y;
            int z = p.z;
            max = Math.max(max, z);

            for (int[] d : DIRS) {
                int nx = x + d[0];
                int ny = y + d[1];
                if (0 <= nx && nx < grid.length && 0 <= ny && ny < grid[0].length && grid[nx][ny] == 1) {
                    queue.add(new Pair(nx, ny, z + 1));
                    grid[nx][ny] = 2;
                }
            }
        }

        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                if (grid[i][j] == 1) {
                    return -1;
                }
            }
        }


        return max;
    }

    // Surrounded Regions
    public void solve(char[][] board) {
        boolean[][] visited = new boolean[board.length][board[0].length];
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[0].length; j++) {
                if ((i == 0 || j == 0 || i == board.length - 1 || j == board[0].length - 1) && board[i][j] == 'O' && !visited[i][j]) {
                    visited[i][j] = true;
                    surroundRegionsHelper(board, i, j, visited);
                }
            }
        }

        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[0].length; j++) {
                if (board[i][j] == 'O' && !visited[i][j]) {
                    board[i][j] = 'X';
                }
            }
        }
    }

    private void surroundRegionsHelper(char[][] board, int i, int j, boolean[][] visited) {
        Queue<Pair> queue = new ArrayDeque<>();
        queue.add(new Pair(i, j));
        while (!queue.isEmpty()) {
            Pair p = queue.poll();
            for (int[] d : DIRS) {
                int nx = p.x + d[0];
                int ny = p.y + d[1];
                if (0 <= nx && nx < board.length && 0 <= ny && ny < board[0].length && board[nx][ny] == 'O' && !visited[nx][ny]) {
                    queue.add(new Pair(nx, ny));
                    visited[nx][ny] = true;
                }
            }
        }
    }

    // 01 Matrix
    public int[][] updateMatrix(int[][] mat) {
        Queue<Pair> queue = new ArrayDeque<>();
        boolean[][] visited = new boolean[mat.length][mat[0].length];
        for (int i = 0; i < mat.length; i++) {
            for (int j = 0; j < mat[0].length; j++) {
                if (mat[i][j] == 0) {
                    queue.add(new Pair(i, j, 0));
                    visited[i][j] = true;
                }
            }
        }

        int[][] ans = new int[mat.length][mat[0].length];
        for (int i = 0; i < ans.length; i++) {
            for (int j = 0; j < ans[0].length; j++) {
                ans[i][j] = 0;
            }
        }

        while (!queue.isEmpty()) {
            Pair p = queue.poll();
            if (mat[p.x][p.y] == 1) {
                ans[p.x][p.y] = p.z;
            }
            for (int[] d : DIRS) {
                int nx = p.x + d[0];
                int ny = p.y + d[1];
                if (0 <= nx && nx < mat.length && 0 <= ny && ny < mat[0].length && !visited[nx][ny]) {
                    queue.add(new Pair(nx, ny, p.z + 1));
                    visited[nx][ny] = true;
                }
            }
        }

        return ans;
    }

    // Pacific Atlantic Water Flow
    public List<List<Integer>> pacificAtlantic(int[][] heights) {
        List<List<Integer>> res = new ArrayList<>();
//        for (int i = 0; i < heights.length; i++) {
//            for (int j = 0; j < heights[0].length; j++) {
//                if (isPacificAtlanticBFS(heights, i, j)) {
//                    List<Integer> list = new ArrayList<>();
//                    list.add(i);
//                    list.add(j);
//                    res.add(list);
//                }
//            }
//        }
        // Optimized
        isPacificAtlanticBFSHelper(heights, res);
        return res;
    }

    public boolean isPacificAtlanticBFS(int[][] heights, int i, int j) {
        return isPacificAtlanticBFSPacific(heights, i, j) && isPacificAtlanticBFSAtlantic(heights, i, j);
    }

    public boolean isPacificAtlanticBFSPacific(int[][] heights, int i, int j) {
        Queue<Pair> queue = new ArrayDeque<>();
        queue.add(new Pair(i, j));
        boolean[][] visited = new boolean[heights.length][heights[0].length];
        visited[i][j] = true;
        while (!queue.isEmpty()) {
            Pair p = queue.poll();
            if (p.x < 0 || p.y < 0) {
                return true;
            }
            for (int[] d : DIRS) {
                int x = p.x + d[0];
                int y = p.y + d[1];
                if (0 <= x && x < heights.length && 0 <= y && y < heights[0].length && heights[x][y] <= heights[p.x][p.y] && !visited[x][y]) {
                    queue.add(new Pair(x, y));
                    visited[x][y] = true;
                } else if (x < 0 || y < 0) {
                    queue.add(new Pair(x, y));
                }
            }
        }
        return false;
    }

    public boolean isPacificAtlanticBFSAtlantic(int[][] heights, int i, int j) {
        Queue<Pair> queue = new ArrayDeque<>();
        queue.add(new Pair(i, j));
        boolean[][] visited = new boolean[heights.length][heights[0].length];
        visited[i][j] = true;
        while (!queue.isEmpty()) {
            Pair p = queue.poll();
            if (p.x >= heights.length || p.y >= heights[0].length) {
                return true;
            }
            for (int[] d : DIRS) {
                int x = p.x + d[0];
                int y = p.y + d[1];
                if (0 <= x && x < heights.length && 0 <= y && y < heights[0].length && heights[x][y] <= heights[p.x][p.y] && !visited[x][y]) {
                    queue.add(new Pair(x, y));
                    visited[x][y] = true;
                } else if (x >= heights.length || y >= heights[0].length) {
                    queue.add(new Pair(x, y));
                }
            }
        }
        return false;
    }

    public void isPacificAtlanticBFSHelper(int[][] heights, List<List<Integer>> res) {
        Queue<Pair> queue = new ArrayDeque<>();
        boolean[][] visitedPacific = new boolean[heights.length][heights[0].length];
        boolean[][] visitedAtlantic = new boolean[heights.length][heights[0].length];

        for (int i = 0; i < heights.length; i++) {
            for (int j = 0; j < heights[0].length; j++) {
                if (i == 0 || j == 0 || i == heights.length - 1 || j == heights[0].length - 1) {

                    if (i == 0 || j == 0) {
                        visitedPacific[i][j] = true;
                        queue.add(new Pair(i, j, 1));
                    }

                    if (i == heights.length - 1 || j == heights[0].length - 1) {
                        visitedAtlantic[i][j] = true;
                        queue.add(new Pair(i, j, 2));
                    }
                }
            }
        }

        while (!queue.isEmpty()) {
            Pair p = queue.poll();
            for (int[] d : DIRS) {
                int x = p.x + d[0];
                int y = p.y + d[1];
                if (0 <= x && x < heights.length && 0 <= y && y < heights[0].length && heights[x][y] >= heights[p.x][p.y]) {
                    if (p.z == 1) {
                        if (!visitedPacific[x][y]) {
                            queue.add(new Pair(x, y, p.z));
                        }
                        visitedPacific[x][y] = true;
                    }

                    if (p.z == 2) {
                        if (!visitedAtlantic[x][y]) {
                            queue.add(new Pair(x, y, p.z));
                        }
                        visitedAtlantic[x][y] = true;
                    }
                }
            }
        }

        for (int i = 0; i < heights.length; i++) {
            for (int j = 0; j < heights[0].length; j++) {
                if (visitedPacific[i][j] && visitedAtlantic[i][j]) {
                    List<Integer> index = new ArrayList<>();
                    index.add(i);
                    index.add(j);
                    res.add(index);
                }
            }
        }
    }

    // Max Area of Island
    public int maxAreaOfIsland(int[][] grid) {
        boolean[][] visited = new boolean[grid.length][grid[0].length];
        int max = 0;
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                if (grid[i][j] == 1 && !visited[i][j]) {
                    visited[i][j] = true;
                    int area = maxAreaOfIslandBFS(grid, i, j, visited);
                    max = Math.max(max, area);
                }
            }
        }

        return max;
    }

    private int maxAreaOfIslandBFS(int[][] grid, int i, int j, boolean[][] visited) {
        Queue<Pair> queue = new ArrayDeque<>();
        queue.add(new Pair(i, j));
        int count = 0;
        while (!queue.isEmpty()) {
            Pair p = queue.poll();
            count++;
            for (int[] d : DIRS) {
                int x = p.x + d[0];
                int y = p.y + d[1];
                if (0 <= x && x < grid.length && 0 <= y && y < grid[0].length && grid[x][y] == 1 && !visited[x][y]) {
                    queue.add(new Pair(x, y));
                    visited[x][y] = true;
                }
            }
        }
        return count;
    }

}
