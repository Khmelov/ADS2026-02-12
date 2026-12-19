Given an array `samples` representing a sequence of audio samples, a sampling rate `sampleRate`, and a maximum allowed frequency `cutoffHz`.

Implement an algorithm that removes all frequency components from the signal whose frequencies strictly exceed `cutoffHz`, while preserving all remaining components.

To accomplish the task, it is necessary to transform the signal from the time domain to the frequency domain, remove unwanted frequencies, and perform an inverse transform to reconstruct the processed signal.
To accomplish the task, it is necessary to transform the signal from the time domain to the frequency domain, remove unwanted frequencies, and perform an inverse transform to reconstruct the processed signal.

**Additional Requirements:**
- The input array can have any length and is not necessarily a power of two.
- You must not use the standard Discrete Fourier Transform (DFT) with quadratic time complexity `O(N²)`.
- The algorithm must achieve a time complexity of no worse than `O(N log N)`.
- The inverse transformation must account for normalization by the number of array elements.
- The signal is considered periodic. Zero-padding and window functions must not be used.

**Constraints:**
- `1 <= samples.length <= 200000`
- `-32768 <= samples[i] <= 32767`
- `1 <= sampleRate <= 192000`
- `0 <= cutoffHz <= sampleRate`