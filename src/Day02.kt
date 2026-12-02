fun main() {
    fun waypoints() = sequence<Char> {
        while (true) {
            yieldAll("roygbv".asSequence())
        }
    }

    fun part1(input: String): Int {
        var distance = 1
        var inputIndex = 0
        for (w in waypoints().drop(1)) {
            if (input[inputIndex] == w) {
                if (inputIndex == input.lastIndex) {
                    return distance
                }

                inputIndex++
            }
            distance++
        }
        error("Cannot happen")
    }

    fun part2(input: String): Int {
        return part1(input.toCharArray().sortedByDescending {
            when (it) {
                'o' -> 1
                'y' -> 2
                'g' -> 3
                'b' -> 4
                'v' -> 5
                'r' -> 6
                else -> error("Invalid color")
            }
        }.joinToString(""))
    }

    check(part1("obbvb") == 16)
    check(part1("roygbv") == 11)
    check(part1("vbgyor") == 30)
    check(part1("vvvvvv") == 35)
    check(part2("rybryb") == 32)
    check(part2("vrvbvg") == 33)
    check(part2("groovyyoyo") == 55)
    check(part2("roygbvroygbvroygbv") == 103)

    val input = readInputAsText("Day02")
    part1(input).println()
    part2(input).println()
}
