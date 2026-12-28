# Lights on the Loop

There are $n$ lamps along a circular track, numbered clockwise from $1$ to $n$. Lamp $1$ follows lamp $n$. Lamp $i$ has brightness $a_i$.

A photographer chooses a starting lamp and captures exactly $k$ consecutive lamps in clockwise order, including the starting lamp. The brightness of a photo is the sum of the brightness values of the lamps in it.

Find the maximum brightness of a photo and the smallest starting lamp number that achieves it.

## Input

The first line contains two integers $n$ and $k$ ($1 \le k \le n \le 200000$). The second line contains $n$ integers $a_1,\ldots,a_n$ ($0 \le a_i \le 10^9$).

## Output

Print the maximum brightness followed by the starting lamp number, separated by a space.

## Example

Input

~~~
5 3
8 2 1 4 9
~~~

Output

~~~
21 4
~~~

The photo includes lamps $4,5,1$. Their total brightness is $4+9+8=21$.