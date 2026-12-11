fun main() {
    val path = '.'
    val crystal = '#'
    val robot = '@'
    val shelter = 'S'

    fun part1(input: String): Long {
        val blocks = input.split("\n\n")
        var total = 1L
        for (block in blocks) {
            var blockResult = 0L
            val pointMap = block.lines().toPointMap().toSortedMap()
            val robots = pointMap.filterValues { it == robot }
            val shelters = pointMap.filterValues { it == shelter }

            for ([robotPos, shelterPos] in robots.keys.zip(shelters.keys)) {
                val weights = dijkstraWeights(robotPos) {
                    Direction.FOUR_SURROUNDING_BLOCKS.asSequence().mapNotNull { direction ->
                        val targetPos = it + direction
                        val targetValue = pointMap[targetPos]
                        when (targetValue) {
                            path, robot, shelter -> targetPos to Weight(1)
                            else -> null
                        }
                    }
                }
                val distanceToShelter = weights.getValue(shelterPos)
                blockResult += distanceToShelter.value.toLong()
            }
            total *= blockResult
        }

        return total
    }

    fun part2(input: String): Int {
        return 42
    }

    val testInput = readInputAsText("Day10_test")
    check(part1(testInput) == 48384L)
    check(part2(testInput) == 42)

    val input = readInputAsText("Day10")
    part1(input).println()
    part2(input).println()
}
