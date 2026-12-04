fun main() {
    val allInstructions = "roygbv"

    fun String.matchesInstructions(instructions: String): Boolean {
        return instructions.zip(this)
            .all { [instruction, char] -> char == instruction || char == '?' || instruction == '?' }
    }

    fun String.filledInQuestionMarksFromChunk(chunk: String): String {
        return this.zip(chunk).map { [instruction, char] ->
            if (instruction == '?') char else instruction
        }.joinToString("") + this.drop(chunk.length)
    }

    fun String.shortestSequenceOfInstructions(): Int {
        val start = 0
        for (end in (start + 1)..length) {
            var possibleInstructions = substring(start..<end)
            val patternRepeats = drop(start).chunked(possibleInstructions.length).all { chunk ->
                possibleInstructions = possibleInstructions.filledInQuestionMarksFromChunk(chunk)
                chunk.matchesInstructions(possibleInstructions.take(chunk.length))
            }
            if (patternRepeats) {
                return possibleInstructions.length
            }
        }

        error("No repeating pattern found in $this")
    }

    fun part1(input: List<String>): Int {
        return input.sumOf { it.shortestSequenceOfInstructions() }
    }

    fun part2(input: List<String>): Int {
        return input.joinToString("").trim().shortestSequenceOfInstructions()
    }

    check("rgbrgbrgbr".shortestSequenceOfInstructions() == 3)
    check("?rv".shortestSequenceOfInstructions() == 2)
    check("o??v???y".shortestSequenceOfInstructions() == 5)
    check("??bg?v?".shortestSequenceOfInstructions() == 4)
    check("??b?????".shortestSequenceOfInstructions() == 1)
    check("???".shortestSequenceOfInstructions() == 1)

    val testInput = readInput("Day04_test")
    check(part1(testInput) == 16)
    check("rro???g?g?????r???????g???yy?v?o???vb?g???y??v?or????r?o????????r??v?r".shortestSequenceOfInstructions() == 16)

    val input = readInput("Day04")
    part1(input).println()
    part2(input).println()
}
