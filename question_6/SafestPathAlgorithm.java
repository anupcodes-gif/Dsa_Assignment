import java.util.*;

public class SafestPathAlgorithm {

    static final int KTM = 0, JA = 1, JB = 2, PH = 3, BS = 4, N = 5;
    static final String[] NAME = {"KTM", "JA", "JB", "PH", "BS"};

    @SuppressWarnings("unchecked")
    static List<int[]>[] safetyGraph  = new List[N];
    @SuppressWarnings("unchecked")
    static List<int[]>[] flowGraph    = new List[N];
    static double[][]    safetyProb   = new double[N][N];
    static int[][]       capacity     = new int[N][N];
    static int[][]       flow         = new int[N][N];

    static void buildGraphs() {
        for (int i = 0; i < N; i++) {
            safetyGraph[i] = new ArrayList<>();
            flowGraph[i]   = new ArrayList<>();
        }
        double[][] safetyEdges = {{KTM,JA,.90},{KTM,JB,.80},{JA,KTM,.90},{JA,PH,.95},{JA,BS,.70},
                {JB,KTM,.80},{JB,JA,.60},{JB,BS,.90},{PH,JA,.95},{PH,BS,.85},
                {BS,JA,.70},{BS,JB,.90},{BS,PH,.85}};
        for (double[] r : safetyEdges) {
            safetyGraph[(int)r[0]].add(new int[]{(int)r[1]});
            safetyProb[(int)r[0]][(int)r[1]] = r[2];
        }
        int[][] flowEdges = {{KTM,JA,10},{KTM,JB,15},{JA,KTM,10},{JA,PH,8},{JA,BS,5},
                {JB,KTM,15},{JB,JA,4},{JB,BS,12},{PH,JA,8},{PH,BS,6},
                {BS,JA,5},{BS,JB,12},{BS,PH,6}};
        Set<String> addedFlowBackEdges = new HashSet<>();
        for (int[] r : flowEdges) {
            capacity[r[0]][r[1]] = r[2];
            flowGraph[r[0]].add(new int[]{r[1]});
            String revKey = r[1] + "_" + r[0];
            if (!addedFlowBackEdges.contains(revKey)) {
                flowGraph[r[1]].add(new int[]{r[0]});
                addedFlowBackEdges.add(revKey);
            }
        }
    }

    static void runSafestPath(int source) {
        double[] dist  = new double[N];
        int[]    parent = new int[N];
        Arrays.fill(dist, Double.MAX_VALUE);
        Arrays.fill(parent, -1);
        dist[source] = 0.0;

        PriorityQueue<double[]> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a[1]));
        pq.offer(new double[]{source, 0.0});

        while (!pq.isEmpty()) {
            double[] cur = pq.poll();
            int u = (int) cur[0];
            double dU = cur[1];
            if (dU > dist[u] + 1e-9) continue;

            for (int[] edge : safetyGraph[u]) {
                int v = edge[0];
                double w = -Math.log(safetyProb[u][v]);
                if (dist[u] + w < dist[v]) {
                    dist[v]   = dist[u] + w;
                    parent[v] = u;
                    pq.offer(new double[]{v, dist[v]});
                }
            }
        }

        System.out.println("\n--- RESULT KTM ---");
        System.out.printf("%-6s | %-30s | %-12s | %-12s%n", "To", "Path", "Sum", "Prob");
        System.out.println("-".repeat(70));
        for (int v = 0; v < N; v++) {
            if (v == source) continue;
            if (dist[v] == Double.MAX_VALUE) { System.out.printf("%-6s | %s%n", NAME[v], "unreachable"); continue; }
            List<String> path = new ArrayList<>();
            int cur = v;
            while (cur != -1) { path.add(0, NAME[cur]); cur = parent[cur]; }
            double safety = Math.exp(-dist[v]);
            System.out.printf("%-6s | %-30s | %12.4f | %11.4f%n",
                NAME[v], String.join(" -> ", path), dist[v], safety);
        }
    }

    static int bfs(int s, int t, int[] parentArr) {
        boolean[] visited = new boolean[N];
        Arrays.fill(parentArr, -1);
        Queue<int[]> queue = new LinkedList<>();
        queue.offer(new int[]{s, Integer.MAX_VALUE});
        visited[s] = true;
        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            int u = cur[0], pathFlow = cur[1];
            for (int[] edge : flowGraph[u]) {
                int v = edge[0];
                if (!visited[v] && capacity[u][v] - flow[u][v] > 0) {
                    visited[v] = true;
                    parentArr[v] = u;
                    int newFlow = Math.min(pathFlow, capacity[u][v] - flow[u][v]);
                    if (v == t) return newFlow;
                    queue.offer(new int[]{v, newFlow});
                }
            }
        }
        return 0;
    }

    static void runEdmondsKarp(int source, int sink) {
        flow = new int[N][N];
        int[] parent = new int[N];
        int totalFlow = 0, step = 0;

        System.out.println("\n--- FLOW KTM -> BS ---");

        int pushed;
        while ((pushed = bfs(source, sink, parent)) > 0) {
            step++;
            totalFlow += pushed;

            List<String> pathNodes = new ArrayList<>();
            int v = sink;
            while (v != source) { pathNodes.add(0, NAME[v]); v = parent[v]; }
            pathNodes.add(0, NAME[source]);
            String pathStr = String.join(" -> ", pathNodes);

            System.out.printf("%nStep %d:%n", step);
            System.out.printf("  Path : %s%n", pathStr);
            System.out.printf("  Added : %d trucks%n", pushed);

            v = sink;
            while (v != source) {
                int u = parent[v];
                flow[u][v] += pushed;
                flow[v][u] -= pushed;
                v = u;
            }

            System.out.println("  Residual:");
            for (int i = 0; i < N; i++)
                for (int j = 0; j < N; j++) {
                    int residual = capacity[i][j] - flow[i][j];
                    if (residual > 0)
                        System.out.printf("    %s -> %s  %d%n", NAME[i], NAME[j], residual);
                }
            System.out.printf("  Current : %d trucks%n", totalFlow);
        }

        System.out.printf("%n=== Max Flow: %d trucks/hour ===%n", totalFlow);

        System.out.println("\n--- CUT ---");
        boolean[] reachable = new boolean[N];
        Queue<Integer> q = new LinkedList<>();
        q.offer(source); reachable[source] = true;
        while (!q.isEmpty()) {
            int u = q.poll();
            for (int[] edge : flowGraph[u]) {
                int w = edge[0];
                if (!reachable[w] && capacity[u][w] - flow[u][w] > 0) {
                    reachable[w] = true;
                    q.offer(w);
                }
            }
        }
        System.out.print("  S = { ");
        for (int i = 0; i < N; i++) if (reachable[i]) System.out.print(NAME[i] + " ");
        System.out.print("}  |  T = { ");
        for (int i = 0; i < N; i++) if (!reachable[i]) System.out.print(NAME[i] + " ");
        System.out.println("}");
        System.out.println("  Edges:");
        int cutCap = 0;
        for (int i = 0; i < N; i++)
            for (int j = 0; j < N; j++)
                if (reachable[i] && !reachable[j] && capacity[i][j] > 0) {
                    System.out.printf("    %s -> %s  cap=%d (flow=%d)%n", NAME[i], NAME[j], capacity[i][j], flow[i][j]);
                    cutCap += capacity[i][j];
                }
        System.out.printf("  Cut Cap = %d%n", cutCap);
    }

    public static void main(String[] args) {
        buildGraphs();
        runSafestPath(KTM);
        runEdmondsKarp(KTM, BS);
    }
}
