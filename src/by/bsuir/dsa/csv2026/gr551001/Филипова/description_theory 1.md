Polynomial hashing allows comparing substrings in O(1) time after O(n) preprocessing. The idea is to treat a string as a number in a base-p numeral system and compute its hash modulo m.
Hash of a string s = s₁s₂…sₖ:
H(s) = ∑ᵢ₌₁ᵏ (sᵢ · pⁱ⁻¹) mod m
To efficiently extract the hash of any substring, prefix hashes are used:
H_pref[i] = ∑ₜ₌₁ⁱ (sₜ · pᵗ⁻¹) mod m
Then the hash of the substring s[l..r] is:
H(l, r) = (H_pref[r] − H_pref[l−1] · pʳ⁻ˡ⁺¹) mod m
Comparing two substrings reduces to comparing their hashes. To reduce the risk of collisions, double hashing is used — hashes are computed with two different pairs of (p, m) and both pairs of values are compared.