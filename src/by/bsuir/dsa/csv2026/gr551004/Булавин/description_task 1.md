# Two Thresholds for Visual Inspection

A factory uses a model to score photos of parts from two production lines. Each part has a model score and a label that says whether it is defective. Choose one score threshold for each line.

A part is sent for manual inspection if its score is **at least the threshold for its line**. Sending a non-defective part for inspection counts as a false alarm. At most `B` false alarms are allowed across the two lines combined.

## Choosing the thresholds

1. For each line, calculate the fraction of its defective parts that will be sent for inspection. For example, if a line has three defective parts and two are sent for inspection, its fraction is `2/3`.
2. The quality of a threshold pair is the **smaller of the two fractions**. Among the pairs that stay within the limit `B`, choose the one with the highest quality.
3. If several pairs have the same best quality, prefer the higher threshold for the first line. If their first thresholds are also equal, prefer the higher threshold for the second line.

## Input

The first line contains two integers `n B`. The number of parts `n` is from 2 to 200,000. The shared false-alarm limit `B` is from 0 to `n`.

The next `n` lines each contain three integers `g s y`.

- `g` is the production line, either `1` or `2`.
- `s` is the model score, from `0` to `1000000000`.
- `y` is the actual condition of the part. A label of `0` means non-defective, and `1` means defective.

Each line has at least one defective part. Records can appear in any order, and scores can repeat.

## Output

Print the first line's threshold followed by the second line's threshold, separated by a space. Both thresholds must be integers between `0` and `1000000001`, inclusive. A threshold of `1000000001` sends no parts from that line for inspection.

## Example

**Input**

```text
8 1
2 82 0
1 90 1
2 95 1
1 20 1
2 70 1
1 85 0
1 80 1
2 88 1
```

**Output**

```text
80 88
```

With threshold `80`, the first line sends two defective parts with scores `90` and `80` and one non-defective part with score `85` for inspection. With threshold `88`, the second line sends two defective parts with scores `95` and `88`. Each line detects `2/3` of its defects, with only one false alarm in total.

To make the smaller fraction greater than `2/3`, both lines would have to detect all three of their defective parts. This would send both non-defective parts for inspection, exceeding the limit of `1`. Raising either threshold would cost that line at least one of its two detected defects. The pair `80 88` therefore also satisfies the tie-breaking rule.