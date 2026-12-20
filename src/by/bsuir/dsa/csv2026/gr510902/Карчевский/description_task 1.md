#Modeling Request Dispatching Using Combinatorial Game Theory

The FIFO queue, often used to hand out resources (coworking seats, rental items, licences), has one unpleasant drawback: a large request can take everything. If requests are processed strictly in order, the first person in line may leave the others with nothing.

Let's try to curb such appetites with game theory: we will treat resource pools as piles in the game of *Nim*, and each request as a move. A word of warning: this is a learning exercise, and it is far from a complete solution to the problem.
