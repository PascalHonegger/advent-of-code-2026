import java.util.concurrent.ConcurrentHashMap

sealed interface AccInstruction {
    context(acc: Long)
    fun run(): Long

    context(acc: LongRange)
    fun unRun(): Sequence<LongRange>


    class Add(val amount: Long) : AccInstruction {
        context(acc: Long)
        override fun run() = acc + amount

        context(acc: LongRange)
        override fun unRun() = sequenceOf((acc.first - amount)..(acc.last - amount))
    }

    class Sub(val amount: Long) : AccInstruction {
        context(acc: Long)
        override fun run() = amount - acc

        context(acc: LongRange)
        override fun unRun() = sequenceOf((amount - acc.last)..(amount - acc.first))
    }

    class Conditional(val lessThan: Boolean, val reference: Long, val instruction: AccInstruction) : AccInstruction {
        context(acc: Long)
        fun condition(): Boolean = lessThan && acc < reference || !lessThan && acc > reference

        context(acc: Long)
        override fun run(): Long {
            return if (condition()) {
                instruction.run()
            } else acc
        }

        context(acc: LongRange)
        override fun unRun(): Sequence<LongRange> {
            var matchingRange = instruction.unRun().single()
            var notMatchingRange = acc

            if (lessThan) {
                matchingRange = (matchingRange.first)..(matchingRange.last.coerceAtMost(reference - 1L))
                notMatchingRange = (notMatchingRange.first.coerceAtLeast(reference))..(notMatchingRange.last)
            } else {
                matchingRange = (matchingRange.first.coerceAtLeast(reference + 1L))..(matchingRange.last)
                notMatchingRange = (notMatchingRange.first)..(notMatchingRange.last.coerceAtMost(reference))
            }

            return sequenceOf(matchingRange, notMatchingRange).filter { it.first <= it.last }
        }
    }

    companion object {
        fun parse(line: String): AccInstruction {
            val assignment = line.removePrefix("acc = ")
            val parts = assignment.split(" if ")
            val expression = parts.first()
            val instruction = when {
                expression.startsWith("acc") -> Add(expression.removePrefix("acc + ").toLong())
                else -> Sub(expression.removeSuffix(" - acc").toLong())
            }
            return when {
                parts.size == 1 -> instruction
                else -> {
                    val comparison = parts.last().removePrefix("acc ")
                    val reference = comparison.drop(2).toLong()
                    Conditional(
                        lessThan = comparison.startsWith('<'),
                        reference = reference,
                        instruction = instruction
                    )
                }
            }
        }
    }
}

fun main() {
    fun part1(input: List<String>): Long {
        val instructions = input.map { AccInstruction.parse(it) }
        var acc = 2026L
        instructions.forEach {
            acc = context(acc) { it.run() }
        }
        return acc
    }

    fun part2(input: List<String>): Long {
        val instructions = input.map { AccInstruction.parse(it) }.asReversed()
        val possibleAccRanges = mutableListOf(2026L..2026L)
        instructions.forEachIndexed { idx, it ->
            val snapshot = possibleAccRanges.toList()
            possibleAccRanges.clear()
            // println("Running layer ${instructions.size - idx} with ${snapshot.size} elements")
            // println("Input Ranges: ${snapshot.joinToString()}")

            snapshot.stream().forEach { acc ->
                context(acc) {
                    val newRanges = it.unRun()

                    for (newRange in newRanges) {
                        val touchingStart =
                            possibleAccRanges.indexOfFirst { newRange.first >= it.first && newRange.first <= it.last + 1 }
                        val touchingEnd =
                            possibleAccRanges.indexOfFirst { newRange.last <= it.last && newRange.last >= it.first - 1 }
                        if (touchingStart != -1) {
                            val prev = possibleAccRanges[touchingStart]
                            possibleAccRanges[touchingStart] =
                                (possibleAccRanges[touchingStart].first)..(possibleAccRanges[touchingStart].last.coerceAtLeast(
                                    newRange.last
                                ))
                            // println("Combined start ${prev}..${newRange} to get ${possibleAccRanges[touchingStart]}")
                        } else if (touchingEnd != -1) {
                            val prev = possibleAccRanges[touchingEnd]
                            possibleAccRanges[touchingEnd] =
                                (possibleAccRanges[touchingEnd].first.coerceAtMost(newRange.first))..(possibleAccRanges[touchingEnd].last)
                            // println("Combined end ${newRange}..${prev} to get ${possibleAccRanges[touchingEnd]}")
                        } else {
                            // println("Adding ${newRange}")
                            possibleAccRanges += newRange
                        }
                    }
                }
            }

            // possibleAccRanges.sortBy { it.first } // Easier to debug
            // println("Output Ranges: ${possibleAccRanges.joinToString()}")
            // println()
        }
        return possibleAccRanges.sumOf { it.simpleSize }
    }

    val testInput = readInput("Day11_test")
    check(part1(testInput) == 3545L)
    check(part2(testInput) == 40L)

    val input = readInput("Day11")
    part1(input).println()
    part2(input).println()
}
