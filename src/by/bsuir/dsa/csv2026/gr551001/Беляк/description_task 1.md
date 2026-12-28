The "Diptychs" system continuously tracks load metrics. One such metric is the number of requests received by the server per second (RPS — Requests Per Second).

The system stores a sequence of these measurements. When analyzing server performance, administrators often need to quickly determine the peak load over a specific time interval. Furthermore, previously recorded measurements may need to be updated—for instance, following the reprocessing of telemetry data or the correction of erroneous entries.

While a simple linear scan (iterating through all elements) might suffice for a small number of measurements, it becomes inefficient as the volume of data and the number of queries grow, since each query could require checking a large number of elements.

Develop a program that utilizes a data structure capable of handling two types of operations:

Updating the load value at a specific point in time.

Finding the maximum load value within a given time interval.

To perform these operations efficiently, it is recommended to use a segment tree.

Input Format

The first line contains two integers, N and Q, representing the number of load measurements and the number of operations, respectively.

The second line contains N integers, a_1, a_2, ..., a_N, where a_i is the number of requests per second at time i.

The following Q lines describe the operations, which are of two types:

1 i x — update the load value at position i to x.

2 l r — find the maximum load value in the interval from l to r (inclusive).

All operations must be processed in the order they are received.

Output Format

For each operation of the second type, output the maximum load value for the specified interval on a new line.

Operations of the first type should not produce any output.

If there are no operations of the second type, the program should produce no output.

Constraints

1 ≤ N ≤ 200000;
1 ≤ Q ≤ 200000;
0 ≤ а_i ≤ 10^9;
0 ≤ х ≤ 10^9;
1 ≤ я ≤ N;
1 ≤ л ≤ г ≤ Н

All input values ​​are integers.

Indexing of elements starts from 1. The boundaries of the interval are inclusive.

Duplicate values ​​are permitted. An update operation completely replaces the previous value of an element.

It is guaranteed that the input data adheres to the specified constraints.

Example

Input:

5
120 180 150 320 270
4
2 1 5
1 3 500
2 1 5
2 2 4

Output:

320
500
500

Explanation of the example

Initially, the server has five load measurements: 120, 180, 150, 320, and 270 requests per second.

The first operation requests the maximum load across the entire range. The answer is 320.

The second operation changes the third measurement from 150 to 500.

The third operation again requests the maximum across the entire range. Now, the answer is 500.

The final operation requests the maximum within the interval from the second to the fourth position. The answer is also 500.