enum class CircuitConnectState {
    Open,
    Blocked,
    Unknown,
}

fun main() {
    val obstruction = '#'
    val damagedTrace = '.'
    val connectAboveBelow = '|'
    val connectLeftRight = '-'
    val connectBelowRight = 'F'
    val connectBelowLeft = '7'
    val connectAboveRight = 'L'
    val connectAboveLeft = 'J'

    fun Char?.toConnectState(vararg openStates: Char) = when {
        this == null -> CircuitConnectState.Blocked
        this == damagedTrace -> CircuitConnectState.Unknown
        this in openStates -> CircuitConnectState.Open
        else -> CircuitConnectState.Blocked
    }

    fun Char.basePrintTime() = when (this) {
        obstruction, damagedTrace -> 0L
        '|' -> 2L
        '-' -> 3L
        'F' -> 5L
        '7' -> 7L
        'L' -> 11L
        'J' -> 13L
        else -> error("No printtime for $this")
    }

    fun Position.positionFactor() = 1 + y + 1000L * x

    fun Pair<Position, Char>.printTime(): Long = first.positionFactor() * second.basePrintTime()

    fun part1(input: List<String>): Long {
        val tiles = input.toPointMap().toMutableMap()

        // tiles.printMap()

        var didDeduce: Boolean
        do {
            didDeduce = false

            tiles.filterValues { it == damagedTrace }.forEach { [position, tile] ->
                val [above, right, below, left] = listOf(
                    Direction.UP,
                    Direction.RIGHT,
                    Direction.DOWN,
                    Direction.LEFT
                ).map { tiles[position + it] }

                val aboveState = above.toConnectState(connectBelowLeft, connectBelowRight, connectAboveBelow)
                val rightState = right.toConnectState(connectBelowLeft, connectAboveLeft, connectLeftRight)
                val belowState = below.toConnectState(connectAboveLeft, connectAboveRight, connectAboveBelow)
                val leftState = left.toConnectState(connectBelowRight, connectAboveRight, connectLeftRight)

                tiles[position] = when {
                    aboveState == CircuitConnectState.Blocked && leftState == CircuitConnectState.Blocked -> connectBelowRight
                    aboveState == CircuitConnectState.Blocked && rightState == CircuitConnectState.Blocked -> connectBelowLeft
                    belowState == CircuitConnectState.Blocked && leftState == CircuitConnectState.Blocked -> connectAboveRight
                    belowState == CircuitConnectState.Blocked && rightState == CircuitConnectState.Blocked -> connectAboveLeft
                    aboveState == CircuitConnectState.Blocked && belowState == CircuitConnectState.Blocked -> connectLeftRight
                    leftState == CircuitConnectState.Blocked && rightState == CircuitConnectState.Blocked -> connectAboveBelow
                    aboveState == CircuitConnectState.Open && leftState == CircuitConnectState.Open -> connectAboveLeft
                    aboveState == CircuitConnectState.Open && rightState == CircuitConnectState.Open -> connectAboveRight
                    belowState == CircuitConnectState.Open && leftState == CircuitConnectState.Open -> connectBelowLeft
                    belowState == CircuitConnectState.Open && rightState == CircuitConnectState.Open -> connectBelowRight
                    aboveState == CircuitConnectState.Open && belowState == CircuitConnectState.Open -> connectAboveBelow
                    leftState == CircuitConnectState.Open && rightState == CircuitConnectState.Open -> connectLeftRight
                    else -> return@forEach
                }
                didDeduce = true
                // println()
                // tiles.printMap()
                // println()
            }
        } while (didDeduce)

        // println()
        // tiles.printMap()
        // println()

        return tiles.toList().sumOf { it.printTime() }
    }

    fun part2(input: List<String>): Long {
        return 42
    }

    val testInput = readInput("Day09_test")
    val testInput2 = readInput("Day09_test2")
    val testInput3 = readInput("Day09_test3")
    check(Pair(Position(2, 25), 'J').printTime() == 26338L)
    check(part1(testInput) == 290521L)
    check(part1(testInput2) == 50104L)
    check(part1(testInput3) == 1853455L)
    check(part2(testInput) == 42L)

    val input = readInput("Day09")
    part1(input).println()
    part2(input).println()
}
