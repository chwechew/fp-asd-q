import java.util.*;

class Path {
    int[] nodes = new int[20];
    int len = 0;
    int cost = 0;
    int months = 0;
}

public class Graph {
    String name;
    int V, E;
    String[] vertex;
    int[] from, to, cost, months;

    Path[] paths = new Path[100];
    int pathCount = 0;
    int[] cur = new int[20];

    // Read stages.txt and validate it against the programs
    public void load(DoubleDegree[] programs) {
        if (Main.class.getResourceAsStream("stages.txt") == null) {
            System.out.println("Error: stages.txt not found.");
            System.exit(0);
        }
        Scanner sc = new Scanner(Main.class.getResourceAsStream("stages.txt"));
        name = sc.next();
        V = sc.nextInt();
        vertex = new String[V];
        for (int i = 0; i < V; i++) {
            vertex[i] = sc.next();
        }
        E = sc.nextInt();
        from = new int[E];
        to = new int[E];
        cost = new int[E];
        months = new int[E];
        for (int i = 0; i < E; i++) {
            from[i] = sc.nextInt();
            to[i] = sc.nextInt();
            cost[i] = sc.nextInt();
            months[i] = sc.nextInt();
            if (from[i] < 0 || from[i] >= V || to[i] < 0 || to[i] >= V) {
                System.out.println("Error: edge " + i + " has a vertex index outside 0.." + (V - 1));
                System.exit(0);
            }
        }
        sc.close();

        // every program must have a scheme vertex (name_scheme) with the same cost
        for (int i = 0; i < programs.length; i++) {
            DoubleDegree d = programs[i];
            String want = d.university + "_" + d.scheme;
            boolean ok = false;
            for (int v = 0; v < V; v++) {
                if (vertex[v].equals(want)) {
                    for (int e = 0; e < E; e++) {
                        if (to[e] == v && cost[e] == d.cost / 1000000) {
                            ok = true;
                        }
                    }
                }
            }
            if (!ok) {
                System.out.println("Error: " + want + " has no matching vertex/cost in stages.txt");
                System.exit(0);
            }
        }
    }

    // DFS with backtracking: collects every path from vertex 0 to the last vertex
    public void dfs(int u, int depth, int c, int m) {
        cur[depth] = u;
        if (u == V - 1) {
            Path p = new Path();
            for (int i = 0; i <= depth; i++) {
                p.nodes[i] = cur[i];
            }
            p.len = depth + 1;
            p.cost = c;
            p.months = m;
            paths[pathCount] = p;
            pathCount++;
            return;
        }
        for (int e = 0; e < E; e++) {
            if (from[e] == u) {
                dfs(to[e], depth + 1, c + cost[e], m + months[e]);
            }
        }
    }

    // Merge sort (merge step inside), ascending by cost or by duration
    public void mergeSort(Path[] a, int left, int right, boolean byCost) {
        if (left >= right) {
            return;
        }
        int mid = (left + right) / 2;
        mergeSort(a, left, mid, byCost);
        mergeSort(a, mid + 1, right, byCost);

        Path[] tmp = new Path[right - left + 1];
        int i = left, j = mid + 1, k = 0;
        while (i <= mid && j <= right) {
            boolean takeLeft;
            if (byCost) {
                takeLeft = a[i].cost <= a[j].cost;
            } else {
                takeLeft = a[i].months <= a[j].months;
            }
            if (takeLeft) {
                tmp[k++] = a[i++];
            } else {
                tmp[k++] = a[j++];
            }
        }
        while (i <= mid) {
            tmp[k++] = a[i++];
        }
        while (j <= right) {
            tmp[k++] = a[j++];
        }
        for (k = 0; k < tmp.length; k++) {
            a[left + k] = tmp[k];
        }
    }

    // Menu action: find all pathways, sort them, print them
    public void show(Scanner in) {
        System.out.print("Sort pathways by (1) cheapest cost or (2) fastest duration: ");
        boolean byCost = in.nextInt() == 1;

        pathCount = 0;
        dfs(0, 0, 0, 0);
        mergeSort(paths, 0, pathCount - 1, byCost);

        System.out.println("Pathways found (DFS): " + pathCount);
        System.out.println();
        if (byCost) {
            System.out.println("=== Pathways (cheapest first) ===");
        } else {
            System.out.println("=== Pathways (fastest first) ===");
        }
        for (int i = 0; i < pathCount; i++) {
            Path p = paths[i];
            System.out.println((i + 1) + ". Rp" + p.cost + " million | "
                + (p.months / 12) + " yrs " + (p.months % 12) + " months");
            System.out.print("   ");
            for (int j = 0; j < p.len; j++) {
                System.out.print(vertex[p.nodes[j]].replace('_', ' '));
                if (j < p.len - 1) {
                    System.out.print(" -> ");
                }
            }
            System.out.println();
        }
    }
}
