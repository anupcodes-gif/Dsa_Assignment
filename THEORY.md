# Task 6: Emergency Supply Logistics - Theoretical Analysis

## Question 1: Problem Modeling

### (a) Why Dijkstra with distance weights is unsuitable

Dijkstra's algorithm finds the path that minimizes the sum of edge weights. In the "safest path" problem, we need to maximize the product of safety probabilities (p1 _ p2 _ ... \* pn). Since probabilities are multiplicative and we want to maximize them, a standard shortest path sum approach on distances or raw probabilities will not yield the safest route.

### (b) Why direct probability maximization is problematic

1. Dijkstra's greedy property relies on weights being additive and non-decreasing (adding an edge increases total distance). Product of probabilities p ≤ 1 is non-increasing (multiplying decreases the value), which breaks the standard greedy logic.
2. Standard Dijkstra handles sums. To find a maximum product using a shortest-path algorithm, a transformation is required to convert multiplications into additions.

---

## Question 2: Algorithm Adaptation

### (a) Transformation

To use Dijkstra, we transform the edge weight `p(e)` into `w'(e) = -log(p(e))`.

- Since 0 < p(e) ≤ 1, then `-log(p(e)) ≥ 0` (satisfying Dijkstra's non-negative requirement).
- Minimizing the sum of `-log(p)` is mathematically equivalent to maximizing the product of `p`.

### (b) RELAX operation modification

The standard RELAX operation `dist[v] = min(dist[v], dist[u] + weight(u,v))` is used on the log-transformed weights.

### (c) Correctness Proof

Logarithm property: `log(a * b) = log(a) + log(b)`.
Therefore, `-log(p1 * p2 * ... * pn) = -log(p1) + -log(p2) + ... + -log(pn)`.
Because `-log(x)` is a strictly decreasing function for x ∈ (0,1], the path that minimizes the sum of negative logs is exactly the path that maximizes the product of probabilities.

---

## Question 3: Maximum Throughput Analysis

### (a) Model

- **Source**: Kathmandu (KTM)
- **Sink**: Bhaktapur Shelter (BS)
- **Capacities**: Defined by the maximum number of trucks per hour each road can handle.

### (b) Edmonds-Karp Execution

1. **Path 1**: KTM -> JA -> BS (5 trucks)
2. **Path 2**: KTM -> JB -> BS (12 trucks)
3. **Path 3**: KTM -> JA -> PH -> BS (5 trucks)
4. **Path 4**: KTM -> JB -> JA -> PH -> BS (1 truck)
   **Total Max Flow**: 23 trucks/hour.

### (c) Min-Cut Verification

The minimum cut separates the source-reachable set {KTM, JA, JB, PH} from the sink {BS}.
Edges crossing this cut:

- JA -> BS (5)
- JB -> BS (12)
- PH -> BS (6)
  **Total Capacity**: 5 + 12 + 6 = 23.
  Since Max Flow (23) == Min Cut (23), the result is verified.
