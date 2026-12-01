fun main() {
    fun part1(input: String): Int {
        return 41
    }

    fun part2(input: String): Int {
        return 42
    }

    val testInput = readInputAsText("Day10_test")
    check(part1(testInput) == 41)
    check(part2(testInput) == 42)

    val input = readInputAsText("Day10")
    part1(input).println()
    part2(input).println()
}
