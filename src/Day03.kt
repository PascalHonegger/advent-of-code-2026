fun main() {
    fun part1(input: String): Int {
        val corners = input.lines().filter { it.isNotBlank() }.toPointMap().filterValues { it == '#' }
        return corners.keys.sumOf { topLeft ->
            corners.keys.filter { it.x == topLeft.x && it.y > topLeft.y }.sumOf { bottomLeft ->
                var topRight = Position(topLeft.x + (bottomLeft.y - topLeft.y), topLeft.y)
                var bottomRight = Position(topRight.x, bottomLeft.y)
                if (topRight in corners && bottomRight in corners)
                    1
                else
                    0
            }
        }
    }

    fun part2(input: String): Int {
        val corners = input.lines().filter { it.isNotBlank() }.toPointMap().filterValues { it == '#' }
        return corners.keys.sumOf { topLeft ->
            corners.keys.filter { it.x >= topLeft.x && it.y > topLeft.y }.sumOf { bottomLeft ->
                val direction = Direction(bottomLeft.x - topLeft.x, bottomLeft.y - topLeft.y)
                var topRight = topLeft + direction.clockwise()
                var bottomRight = bottomLeft + direction.clockwise()
                if (topRight in corners && bottomRight in corners)
                    1
                else
                    0
            }
        }
    }

    val testInput = readInputAsText("Day03_test")
    check(
        part1(
            """
#...#
.....
.....
.....
#...#
"""
        ) == 1
    )
    check(
        part1(
            """
.#..#
.....
.....
.#..#
.....
"""
        ) == 1
    )
    check(
        part1(
            """
#.###
.##.#
##.##
.#.#.
.##.#
"""
        ) == 1
    )
    check(
        part1(
            """
#..#
.##.
.##.
#..#
"""
        ) == 2
    )
    check(
        part1(
            """
#...#
.....
..#.#
.....
#.#.#
"""
        ) == 2
    )
    check(
        part1(
            """
#...#..
.......
..#...#
.......
#...#..
.......
..#...#
"""
        ) == 2
    )
    check(
        part1(
            """
.##..
.##.#
.....
#.##.
..##.
"""
        ) == 2
    )
    check(
        part1(
            """
#.#.#
.....
#.#.#
.....
#.#.#
"""
        ) == 5
    )
    check(
        part1(
            """
#####
#####
#####
#####
#####
"""
        ) == 30
    )
    check(
        part2(
            """
#..#..#
.......
.......
#..#..#
.......
.......
#..#..#
"""
        ) == 6
    )
    check(
        part2(
            """
..#....
....#..
.#....#
...#...
#....#.
..#....
....#..
"""
        ) == 6
    )
    check(
        part2(
            """
#.###
.##.#
##.##
.#.#.
.##.#
"""
        ) == 5
    )
    check(
        part2(
            """
#######
#######
#######
#######
#######
#######
#######
"""
        ) == 196
    )

    val input = readInputAsText("Day03")
    part1(input).println()
    part2(input).println()
}
