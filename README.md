# 3-Bit Computer Simulator

A simulation of a simple 3-bit computer, implemented in Scala 3 as a scala-cli script.

## The Machine

The computer has:
- **Three registers** — X, Y, Z — each holding an arbitrary integer
- **A program** — a flat list of 3-bit numbers (0–7)
- **An instruction pointer** (IP) starting at 0, advancing by 2 after each instruction

Execution halts when the IP moves past the end of the program.

## Operand Types

Each instruction takes one operand, which is interpreted as either:

- **Literal** — the raw value of the operand (0–7)
- **Combo** — 0–3 map to themselves; 4 → X, 5 → Y, 6 → Z; 7 is invalid

## Instruction Set

| Opcode | Name | Operand | Operation |
|--------|------|---------|-----------|
| 0 | `xdv` | combo | X = X >> combo |
| 1 | `yxl` | literal | Y = Y XOR literal |
| 2 | `yst` | combo | Y = combo % 8 |
| 3 | `jnz` | literal | if X ≠ 0: IP = literal (no IP advance) |
| 4 | `yxz` | ignored | Y = Y XOR Z |
| 5 | `out` | combo | output combo % 8 |
| 6 | `ydv` | combo | Y = X >> combo |
| 7 | `zdv` | combo | Z = X >> combo |

## Implementation

The simulator is modelled as a pure function over an immutable `State`:

```scala
case class State(x: Long, y: Long, z: Long, ip: Int, program: Vector[Int], output: Vector[Int])
```

`step` produces the next state (or `None` on halt), and `run` drives execution using a `LazyList`.

## Running

Requires Java and [scala-cli](https://scala-cli.virtuslab.org/).

```bash
scala-cli computer.scala
```

## Results

Both task inputs produce the correct output:

| Starting state | X | Program | Output |
|----------------|---|---------|--------|
| 1 | 3729 | `0,1,5,4,3,0` | `0,4,2,1,4,2,5,6,7,3,1,0` |
| 2 | 8642024 | `0,3,5,4,3,0` | `5,7,6,5,7,0,4,0` |
