package sts2;

/**
 * Generates the compact six-column map used by the game.
 *
 * The public StS2 encounter data describes four environments but three
 * sequential boss acts: Act 1 branches into Overgrowth or Underdocks, then
 * continues through Hive and Glory. The map remains a six-column maximum graph with a
 * 17-floor Act 1, 16-floor Act 2 and 15-floor Act 3. The first four playable
 * rows are fights, no elite/rest node appears in the first five rows, the
 * penultimate playable row is treasure-heavy, and the final playable row is
 * a rest-site row before the boss.
 */
public class MapGen {
    /** Maximum columns. Individual rows intentionally contain fewer nodes. */
    public static final int COLS = 6;
    public final int numRows;

    /** Flat node list. Index 0 is start, last is boss. */
    public MapNode[] nodes;
    public int nodeCount;
    public int current;

    private int elitePlaced;
    private int shopPlaced;

    public MapGen(int rows) {
        numRows = rows < 8 ? 8 : rows;
        nodes = new MapNode[numRows * COLS + 2];
        nodeCount = 0;
        current = 0;
    }

    public static MapGen forAct(int act) {
        int rows = act == 0 ? Constants.ACT1_FLOORS : (act == 1 ? Constants.ACT2_FLOORS : Constants.ACT3_FLOORS);
        return new MapGen(rows);
    }

    public void generate() {
        nodeCount = 0;
        elitePlaced = 0;
        shopPlaced = 0;
        for (int i = 0; i < nodes.length; i++) nodes[i] = null;

        MapNode start = newNode(0, COLS / 2, MapNode.T_START);
        int[][] grid = new int[numRows][COLS];
        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < COLS; c++) grid[r][c] = -1;
        }

        // The website map is a branching graph, not a filled spreadsheet:
        // each row has at most six positions and normally leaves gaps.
        for (int r = 1; r < numRows - 1; r++) {
            int count = 2 + RNG.nextInt(5); // 2..6 nodes in this row
            if (r == 1) count = 3;          // three opening routes
            if (r == numRows - 2) count = 2 + RNG.nextInt(3); // 2..4 before boss
            int[] columns = pickDistinct(COLS, count);
            for (int i = 0; i < columns.length; i++) {
                int c = columns[i];
                grid[r][c] = nodeCount;
                newNode(r, c, pickType(r, c));
            }
        }

        int bossIdx = nodeCount;
        newNode(numRows - 1, COLS / 2, MapNode.T_BOSS);

        // Three opening branches make the start row feel like the original map.
        for (int c = 0; c < COLS; c++) {
            if (grid[1][c] >= 0) link(start, grid[1][c]);
        }

        // Every room has a forward edge. Targets stay in the neighbouring
        // column, matching the diagonal/vertical links of the original map.
        for (int r = 1; r < numRows - 2; r++) {
            // First give every node in the next row a nearest predecessor.
            // This prevents dead-end islands when a row has only two or three
            // nodes, while still allowing the route to branch naturally.
            for (int targetCol = 0; targetCol < COLS; targetCol++) {
                if (grid[r + 1][targetCol] < 0) continue;
                int fromCol = nearestPresentColumn(grid[r], targetCol);
                if (fromCol >= 0) link(nodes[grid[r][fromCol]], grid[r + 1][targetCol]);
            }
            for (int c = 0; c < COLS; c++) {
                if (grid[r][c] < 0) continue;
                MapNode here = nodes[grid[r][c]];
                int first = nearestPresentColumn(grid[r + 1], c);
                if (first >= 0) link(here, grid[r + 1][first]);
                if (RNG.chance(42)) {
                    int second = randomNearbyPresentColumn(grid[r + 1], c, first);
                    if (second >= 0) link(here, grid[r + 1][second]);
                }
            }
        }

        // The final playable row is a rest row; several of its rooms can lead
        // to the boss, leaving a real route choice instead of a single pipe.
        for (int c = 0; c < COLS; c++) {
            if (grid[numRows - 2][c] >= 0) link(nodes[grid[numRows - 2][c]], bossIdx);
        }

        markReachable(0);
    }

    private int pickType(int row, int col) {
        int lastPlayable = numRows - 2;
        if (row <= 4) return MapNode.T_COMBAT;
        if (row == lastPlayable) return MapNode.T_CAMPFIRE;
        if (row == numRows - 8 && (col == COLS / 2 || col == COLS / 2 - 1)) return MapNode.T_TREASURE;

        // Keep the commonly cited five-elite / three-shop shape without
        // allowing elites or shops to consume the guaranteed early fights.
        // Each act exposes a three-entry elite encounter pool.  Do not place
        // a fourth/fifth elite node that would force an early repeat.
        if (elitePlaced < 3 && row >= 5 && row < lastPlayable - 1 && RNG.chance(13)) {
            elitePlaced++;
            return MapNode.T_ELITE;
        }
        if (shopPlaced < 3 && row >= 5 && row < lastPlayable && RNG.chance(10)) {
            shopPlaced++;
            return MapNode.T_SHOP;
        }
        int roll = RNG.nextInt(100);
        if (roll < 42) return MapNode.T_COMBAT;
        if (roll < 67) return MapNode.T_EVENT;
        if (roll < 78) return MapNode.T_CAMPFIRE;
        if (roll < 84 && shopPlaced < 3) {
            shopPlaced++;
            return MapNode.T_SHOP;
        }
        if (roll < 91) return MapNode.T_TREASURE;
        return MapNode.T_COMBAT;
    }

    private MapNode newNode(int row, int col, int type) {
        MapNode n = new MapNode();
        n.row = row;
        n.col = col;
        n.type = type;
        nodes[nodeCount++] = n;
        return n;
    }

    private void link(MapNode from, int targetIdx) {
        if (from == null || targetIdx < 0 || targetIdx >= nodeCount) return;
        for (int i = 0; i < from.nextCount; i++) if (from.next[i] == targetIdx) return;
        MapNode to = nodes[targetIdx];
        if (to == null || from.nextCount >= from.next.length || to.prevCount >= to.prev.length) return;
        from.addNext(targetIdx);
        to.addPrev(indexOf(from));
    }

    private int indexOf(MapNode wanted) {
        for (int i = 0; i < nodeCount; i++) if (nodes[i] == wanted) return i;
        return -1;
    }

    private int[] pickDistinct(int range, int count) {
        int[] out = new int[count];
        for (int i = 0; i < count; i++) {
            int v;
            do { v = RNG.nextInt(range); } while (contains(out, i, v));
            out[i] = v;
        }
        return out;
    }

    private int nearestPresentColumn(int[] row, int wanted) {
        int best = -1;
        int distance = Integer.MAX_VALUE;
        for (int c = 0; c < row.length; c++) {
            if (row[c] < 0) continue;
            int d = Math.abs(c - wanted);
            if (d < distance) { distance = d; best = c; }
        }
        return best;
    }

    private int randomNearbyPresentColumn(int[] row, int wanted, int exclude) {
        int[] options = new int[COLS];
        int count = 0;
        for (int c = 0; c < row.length; c++) {
            if (row[c] >= 0 && c != exclude && Math.abs(c - wanted) <= 1) options[count++] = c;
        }
        if (count == 0) {
            for (int c = 0; c < row.length; c++) {
                if (row[c] >= 0 && c != exclude) options[count++] = c;
            }
        }
        return count == 0 ? -1 : options[RNG.nextInt(count)];
    }

    private boolean contains(int[] values, int length, int value) {
        for (int i = 0; i < length; i++) if (values[i] == value) return true;
        return false;
    }

    private int clamp(int value, int min, int max) {
        return value < min ? min : (value > max ? max : value);
    }

    private void markReachable(int startIdx) {
        for (int i = 0; i < nodeCount; i++) nodes[i].reachable = false;
        int[] queue = new int[nodeCount];
        int head = 0;
        int tail = 0;
        queue[tail++] = startIdx;
        nodes[startIdx].reachable = true;
        while (head < tail) {
            MapNode n = nodes[queue[head++]];
            for (int i = 0; i < n.nextCount; i++) {
                int nextIdx = n.next[i];
                if (!nodes[nextIdx].reachable) {
                    nodes[nextIdx].reachable = true;
                    queue[tail++] = nextIdx;
                }
            }
        }
    }

    public void visitCurrent() {
        for (int i = 0; i < nodeCount; i++) nodes[i].reachable = false;
        if (current < 0 || current >= nodeCount) return;
        nodes[current].visited = true;
        for (int i = 0; i < nodes[current].nextCount; i++) {
            int nextIdx = nodes[current].next[i];
            if (nextIdx >= 0 && !nodes[nextIdx].visited) nodes[nextIdx].reachable = true;
        }
    }

    public boolean atBoss() { return nodes[current] != null && nodes[current].type == MapNode.T_BOSS; }
    public boolean atStart() { return current == 0; }
    public MapNode here() { return nodes[current]; }
}
