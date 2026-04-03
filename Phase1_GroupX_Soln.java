// CPT102 CW1.1 Part 1 Solution
// Group X - Replace X with your group number
// This file contains the solve() method for the Optimal Synchronised Schedule problem.
// It uses array-based data structures and brute-force search.

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Phase1_GroupX_Soln {

    // Inner class to represent a cell position
    private static class Cell {
        int row;
        int col;
        Cell(int r, int c) { row = r; col = c; }
    }

    // Directions: N, E, S, W, WAIT (row delta, col delta)
    private static final int[][] DIRECTIONS = {{-1,0}, {0,1}, {1,0}, {0,-1}, {0,0}};

    // Map dimensions
    private int rows;
    private int cols;
    // Number of free cells
    private int P;
    // Mapping from free cell id to Cell
    private Cell[] idToCell;
    // Mapping from (row, col) to free cell id, -1 if wall or not free
    private int[][] cellToId;
    // Successors list for each free cell id
    private List<Integer>[] successors;

    // Start and target ids
    private int startA, startB, targetA, targetB;

    // Direction names for printing moves
    private static final String[] DIR_NAMES = {"N", "E", "S", "W", "WAIT"};

    // Helper method to get move description from cell id change
    private String getMoveDescription(int fromId, int toId) {
        if (fromId == toId) {
            return "WAIT";
        }
        Cell from = idToCell[fromId];
        Cell to = idToCell[toId];
        int dr = to.row - from.row;
        int dc = to.col - from.col;

        for (int d = 0; d < DIRECTIONS.length; d++) {
            if (DIRECTIONS[d][0] == dr && DIRECTIONS[d][1] == dc) {
                return DIR_NAMES[d];
            }
        }
        return "UNKNOWN"; // Should not happen
    }

    /**
     * Preprocess the map: index free cells, record start/target positions,
     * compute successors for each free cell.
     */
    private void preprocess(String[] map) {
        rows = map.length;
        cols = map[0].length();

        // First pass: count free cells
        P = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                char ch = map[r].charAt(c);
                if (ch != '#') {
                    P++;
                }
            }
        }

        // Allocate mappings
        idToCell = new Cell[P];
        cellToId = new int[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                cellToId[r][c] = -1;
            }
        }

        // Second pass: assign ids and record start/target
        int id = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                char ch = map[r].charAt(c);
                if (ch != '#') {
                    cellToId[r][c] = id;
                    idToCell[id] = new Cell(r, c);

                    switch (ch) {
                        case 'A':
                            startA = id;
                            break;
                        case 'B':
                            startB = id;
                            break;
                        case 'a':
                            targetA = id;
                            break;
                        case 'b':
                            targetB = id;
                            break;
                    }
                    id++;
                }
            }
        }

        // Build successors list for each free cell
        successors = new List[P];
        for (int i = 0; i < P; i++) {
            successors[i] = new ArrayList<>();
            Cell cell = idToCell[i];
            // Try each direction including WAIT
            for (int[] dir : DIRECTIONS) {
                int nr = cell.row + dir[0];
                int nc = cell.col + dir[1];
                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && cellToId[nr][nc] != -1) {
                    successors[i].add(cellToId[nr][nc]);
                }
            }
        }
    }

    /**
     * Computes the optimal makespan of a synchronised schedule for the given map,
     * using a brute-force array-based approach. If a schedule exists, also prints
     * one optimal synchronised schedule (optional task).
     *
     * @param map The hospital map as an array of strings.
     * @param T   The maximal search time.
     * @return The minimal makespan ≤ T if a schedule exists, otherwise -1.
     */
    public int solve(String[] map, int T) {
        // Preprocess map
        preprocess(map);

        // If start or target cells are not free (should not happen), return -1
        if (startA == -1 || startB == -1 || targetA == -1 || targetB == -1) {
            return -1;
        }

        // === OPTIONAL TASK IMPLEMENTATION ===
        // Data structures for backtracking to reconstruct schedule
        int[][] timeReached = new int[P][P];        // Time when state first reached (-1 = not reached)
        int[][] parentA = new int[P][P];            // Parent cell id for robot A
        int[][] parentB = new int[P][P];            // Parent cell id for robot B

        // Initialize
        for (int a = 0; a < P; a++) {
            for (int b = 0; b < P; b++) {
                timeReached[a][b] = -1;
                parentA[a][b] = -1;
                parentB[a][b] = -1;
            }
        }

        // At time 0, only state (startA, startB) is reachable
        timeReached[startA][startB] = 0;

        // If already at targets at time 0
        if (startA == targetA && startB == targetB) {
            printSchedule(startA, startB, startA, startB, 0, parentA, parentB);
            return 0;
        }

        // Main BFS-like search
        boolean found = false; 
        int makespan = -1;

        // We'll search up to time T
        for (int t = 1; t <= T && !found; t++) {
            // Track new states discovered at time t
            boolean[][] newAtTimeT = new boolean[P][P];

            // For each state reached at previous time (t-1)
            for (int a = 0; a < P; a++) {
                for (int b = 0; b < P; b++) {
                    if (timeReached[a][b] == t-1) {
                        // Try all successors of a and b
                        for (int aNext : successors[a]) {
                            for (int bNext : successors[b]) {
                                // Check legality: no collision and no swap
                                if (aNext != bNext && !(a == bNext && b == aNext)) {
                                    // If state not reached before, record it
                                    if (timeReached[aNext][bNext] == -1) {
                                        timeReached[aNext][bNext] = t;
                                        parentA[aNext][bNext] = a;
                                        parentB[aNext][bNext] = b;
                                        newAtTimeT[aNext][bNext] = true;

                                        // Check if targets reached
                                        if (aNext == targetA && bNext == targetB) {
                                            found = true;
                                            makespan = t;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Early exit if found
            if (found) {
                // Print the schedule
                printSchedule(targetA, targetB, startA, startB, makespan, parentA, parentB);
                return makespan;
            }
        }

        // No schedule found within T steps
        return -1;
    }

    /**
     * Helper method to print one optimal synchronised schedule by backtracking
     * from the target state to the start state.
     */
    private void printSchedule(int targetA, int targetB, int startA, int startB,
                              int makespan, int[][] parentA, int[][] parentB) {
        if (makespan == 0) {
            System.out.println("Schedule (makespan = 0):");
            System.out.println("  Robots are already at their targets.");
            return;
        }

        // Backtrack to build the schedule in reverse order
        int[][] moves = new int[makespan][2];  // moves[t][0] = A cell, moves[t][1] = B cell
        int currentA = targetA;
        int currentB = targetB;

        // Fill moves array from end to start
        for (int step = makespan; step > 0; step--) {
            moves[step-1][0] = currentA;
            moves[step-1][1] = currentB;
            int prevA = parentA[currentA][currentB];
            int prevB = parentB[currentA][currentB];
            currentA = prevA;
            currentB = prevB;
        }

        System.out.println("Optimal synchronised schedule (makespan = " + makespan + "):");
        System.out.println("tick\tRobot A\tRobot B");
        System.out.println("----\t-------\t-------");

        // Print from start to target
        int prevA = startA;
        int prevB = startB;
        for (int step = 0; step < makespan; step++) {
            int nextA = moves[step][0];
            int nextB = moves[step][1];
            String moveA = getMoveDescription(prevA, nextA);
            String moveB = getMoveDescription(prevB, nextB);
            System.out.println((step+1) + "\t" + moveA + "\t" + moveB);
            prevA = nextA;
            prevB = nextB;
        }
    }

    // Helper method to read map from file
    private static String[] readMapFromFile(String filename) throws IOException {
        return Files.readAllLines(Paths.get("test", filename)).toArray(new String[0]);
    }

    /**
     * Main method demonstrating the solution and optional task.
     * Tests all seven example maps from the test folder.
     */
    public static void main(String[] args) {
        System.out.println("CPT102 CW1.1 Part 1 - Robot Synchronized Schedule");
        System.out.println("=================================================");
        System.out.println("Testing all seven maps from test/ folder");
        System.out.println();

        // Test configuration - all seven maps
        String[] testFiles = {"map1.txt", "map2.txt", "map3.txt", "map4.txt", "map5.txt", "map6.txt", "map7.txt"};
        String[] testNames = {
            "Single-lane corridor swap",
            "Four-way intersection",
            "Parking bay",
            "Side-room staging",
            "Sealed target chamber",
            "Extended single-lane corridor swap",
            "Simple parallel movement"
        };
        int[] expectedResults = {-1, 5, 7, 6, -1, -1, 2};

        Phase1_GroupX_Soln solver = new Phase1_GroupX_Soln();
        int totalTests = testFiles.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            System.out.println("===============================================");
            System.out.println("Test " + (i+1) + "/" + totalTests + ": " + testNames[i]);
            System.out.println("File: " + testFiles[i]);
            System.out.println("Expected result: " +
                (expectedResults[i] == -1 ? "-1 (impossible)" : "makespan = " + expectedResults[i]));
            System.out.println();

            try {
                // Load map from file
                String[] map = readMapFromFile(testFiles[i]);

                System.out.println("Map:");
                for (String row : map) {
                    System.out.println("  " + row);
                }
                System.out.println();

                // Run solver (will print schedule if possible)
                int makespan = solver.solve(map, 100);

                // Verify result
                boolean correct = (makespan == expectedResults[i]);
                System.out.println();
                System.out.println("=== Test Result ===");
                System.out.println("Computed makespan: " +
                    (makespan == -1 ? "-1 (no schedule)" : makespan));
                System.out.println("Expected: " +
                    (expectedResults[i] == -1 ? "-1" : expectedResults[i]));
                System.out.println("Status: " + (correct ? "[PASSED]" : "[FAILED]"));

                if (correct) {
                    passedTests++;
                }

            } catch (IOException e) {
                System.out.println("ERROR reading file: " + e.getMessage());
                System.out.println("Status: [FAILED]");
            }

            System.out.println();
        }

        // Summary
        System.out.println("===============================================");
        System.out.println("TEST SUMMARY");
        System.out.println("===============================================");
        System.out.println("Total tests: " + totalTests);
        System.out.println("Passed: " + passedTests);
        System.out.println("Failed: " + (totalTests - passedTests));
        System.out.println();
        System.out.println("=== Implementation Notes ===");
        System.out.println("The solve() method implements the optional task:");
        System.out.println("- Returns optimal makespan (or -1 if impossible)");
        System.out.println("- Prints one optimal synchronised schedule when possible");
        System.out.println();
        System.out.println("All test maps are in the test/ folder.");
    }
}