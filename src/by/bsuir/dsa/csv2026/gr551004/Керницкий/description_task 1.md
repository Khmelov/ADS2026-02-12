A D&D 5e virtual tabletop (VTT) calculates how many feet of movement a character spends to travel from a start cell to a target cell on a battle grid. Each cell is 5×5 feet. Movement is allowed to 8 neighboring cells (orthogonal and diagonal). Diagonal movement is always allowed, even if both adjacent orthogonal cells are walls.

Cell types
0 — normal cell: entering costs 5 feet;

1 — difficult terrain: entering costs 10 feet;

2 — wall: entering is forbidden.

The start cell costs nothing to enter. It is guaranteed that the start and target cells are not walls (2). If the target is unreachable, output -1.

Input format
Input is given on a single line without newline characters (Enter), separated by spaces. Only digits 0-9 and spaces are allowed.

text
N M r1 c1 r2 c2 g11 g12 ... gNM
Where:

N, M — grid dimensions (1 <= N, M <= 50);

r1 c1 — start cell (1-indexed);

r2 c2 — target cell (1-indexed);

followed by N * M numbers — cell types row by row.

Output format
A single integer — minimum movement cost in feet, or -1 if no path exists.

Example
text
Input:  2 2 1 1 2 2 0 0 0 0
Output: 5