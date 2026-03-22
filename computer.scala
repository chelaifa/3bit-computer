#!/usr/bin/env scala-cli

//> using scala "3.3.1"

case class State(x: Long, y: Long, z: Long, ip: Int, program: Vector[Int], output: Vector[Int])

def combo(operand: Int, s: State): Long = operand match
  case 0 | 1 | 2 | 3 => operand.toLong
  case 4              => s.x
  case 5              => s.y
  case 6              => s.z
  case _              => throw IllegalArgumentException(s"Invalid combo operand: $operand")

def step(s: State): Option[State] =
  if s.ip + 1 >= s.program.size then None
  else
    val opcode  = s.program(s.ip)
    val operand = s.program(s.ip + 1)
    val next = opcode match
      case 0 => // xdv
        s.copy(x = s.x >> combo(operand, s).toInt, ip = s.ip + 2)
      case 1 => // yxl
        s.copy(y = s.y ^ operand.toLong, ip = s.ip + 2)
      case 2 => // yst
        s.copy(y = combo(operand, s) % 8, ip = s.ip + 2)
      case 3 => // jnz
        if s.x == 0 then s.copy(ip = s.ip + 2)
        else s.copy(ip = operand)
      case 4 => // yxz
        s.copy(y = s.y ^ s.z, ip = s.ip + 2)
      case 5 => // out
        s.copy(output = s.output :+ (combo(operand, s) % 8).toInt, ip = s.ip + 2)
      case 6 => // ydv
        s.copy(y = s.x >> combo(operand, s).toInt, ip = s.ip + 2)
      case 7 => // zdv
        s.copy(z = s.x >> combo(operand, s).toInt, ip = s.ip + 2)
      case _ => throw IllegalArgumentException(s"Unknown opcode: $opcode")
    Some(next)

def run(initial: State): State =
  LazyList.iterate(Option(initial))(_.flatMap(step))
    .takeWhile(_.isDefined)
    .last
    .getOrElse(initial)

def execute(x: Long, y: Long, z: Long, program: Vector[Int]): String =
  val initial = State(x, y, z, ip = 0, program, output = Vector.empty)
  val final_  = run(initial)
  final_.output.mkString(",")

@main def main(): Unit =
  // Verification examples
  println("=== Verification examples ===")

  val ex1 = execute(0, 0, 9, Vector(2, 6))
  println(s"Z=9, prog=2,6 -> Y should be 1: ${execute(0, 0, 9, Vector(2, 6))} (check Y via yst)")
  // Actually we need to check Y, let's do it differently
  val s1 = run(State(0, 0, 9, 0, Vector(2, 6), Vector.empty))
  println(s"  Y = ${s1.y} (expected 1)")

  val s2 = run(State(10, 0, 0, 0, Vector(5, 0, 5, 1, 5, 4), Vector.empty))
  println(s"X=10, prog=5,0,5,1,5,4 -> output = ${s2.output.mkString(",")} (expected 0,1,2)")

  val s3 = run(State(2024, 0, 0, 0, Vector(0, 1, 5, 4, 3, 0), Vector.empty))
  println(s"X=2024, prog=0,1,5,4,3,0 -> output = ${s3.output.mkString(",")} (expected 4,2,5,6,7,7,7,7,3,1,0), X=${s3.x} (expected 0)")

  val s4 = run(State(0, 29, 0, 0, Vector(1, 7), Vector.empty))
  println(s"Y=29, prog=1,7 -> Y = ${s4.y} (expected 26)")

  val s5 = run(State(0, 2024, 43690, 0, Vector(4, 0), Vector.empty))
  println(s"Y=2024,Z=43690, prog=4,0 -> Y = ${s5.y} (expected 44354)")

  // Task outputs
  println("\n=== Task outputs ===")

  val out1 = execute(3729, 0, 0, Vector(0, 1, 5, 4, 3, 0))
  println(s"Starting state 1: $out1")
  println(s"Expected:         0,4,2,1,4,2,5,6,7,3,1,0")
  println(s"Match: ${out1 == "0,4,2,1,4,2,5,6,7,3,1,0"}")

  val out2 = execute(8642024, 0, 0, Vector(0, 3, 5, 4, 3, 0))
  println(s"Starting state 2: $out2")
  println(s"Expected:         5,7,6,5,7,0,4,0")
  println(s"Match: ${out2 == "5,7,6,5,7,0,4,0"}")
