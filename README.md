# Secret Sharing Polynomial Solver

This program reconstructs the secret f(0) using Lagrange Interpolation.

## Problem

Given:
- n roots of a polynomial
- k minimum roots required
- Each root value is provided in different bases

We:
1. Convert values to decimal
2. Select first k roots
3. Perform exact integer Lagrange interpolation
4. Compute f(0)

## Output

Testcase 1:
Secret (f(0)) = 3

Testcase 2:
Secret (f(0)) = -6290016743746469796

## Language Used
Java (BigInteger for exact arithmetic)