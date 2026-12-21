# Length-Limited Prefix Coding

When transmitting data between servers and devices, it is often necessary to reduce the amount of transmitted information. One way to achieve this is through binary prefix coding.

Consider a set of distinct events. Each event has a unique name and a positive frequency of occurrence. The task is to assign a unique binary code to each event so that the total size of the encoded data is minimized.

The codes must satisfy two conditions:

- no code can be the beginning of another code;
- the length of every code must not exceed a given value L.

The total size of the encoded data is defined as:

S = f₁ · l₁ + f₂ · l₂ + ... + fₙ · lₙ,

where:
- N is the number of events;
- fᵢ is the frequency of event i;
- lᵢ is the length of the binary code assigned to event i;
- S is the total number of bits.

The task is to find the optimal code lengths, construct the corresponding binary sequences, and output the minimum encoding size.

### Input Format

The first line contains two integers N and L, representing the number of events and the maximum allowed code length, respectively.

The next N lines contain an event name and its frequency fᵢ, separated by a space.

Event names must be non-empty sequences of characters without spaces.

### Output Format

If a valid solution exists, the program outputs a table with the following columns:

- Event — the name of the event;
- Frequency — its frequency of occurrence;
- Code — the assigned binary code;
- Length — the length of the code.

Events are displayed in lexicographical order of their names.

After the table, the program outputs a line labeled `Minimum total bits`, containing the minimum total encoding size.

If the number of events exceeds the available coding capacity, the program outputs:

`No solution: Too many events for the specified maximum code length.`

If a solution cannot be constructed for another reason, the program outputs:

`No solution found.`

If the input format is incorrect, the values of N, L, or the frequencies are outside the allowed ranges, or event names are not unique, the program displays an appropriate error message and terminates.

### Constraints

1 ≤ N ≤ 100

1 ≤ L ≤ 10

1 ≤ fᵢ ≤ 1,000,000,000

Event names must be non-empty and unique.

If N is greater than 2ᴸ, constructing a valid set of prefix codes is impossible.