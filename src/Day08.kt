fun main() {
    data class PasswordParameters(val seed: String, var start: Long, val lenght: Int)

    fun List<String>.toPasswordParameters() = PasswordParameters(
        seed = this[0].removePrefix("Seed: "),
        start = this[1].removePrefix("Password start: ").toLong() - 1L,
        lenght = this[2].removePrefix("Password length: ").toInt(),
    )

    fun findItNaively(parameters: PasswordParameters): String {
        var phrase = parameters.seed
        var count = 0
        while (phrase.length < (parameters.start + parameters.lenght)) {
            phrase += phrase.drop(count).take(count + 1).reversed()
            count++
        }
        return phrase.drop(parameters.start.toInt()).take(parameters.lenght)
    }


    fun findItSmartly(parameters: PasswordParameters): String {
        val seedLength = parameters.seed.length
        val passwordRange = parameters.start..<(parameters.start + parameters.lenght)
        
        val lookupTable = buildList<Long> { 
            var n = 1L
            do {
                add(if (isEmpty()) n else last() + n)
                n++
            } while (last() < passwordRange.last)
            indices.forEach { this[it] += seedLength }
        }
        
        fun determineCharacter(index: Long): Char {
            if (index in parameters.seed.indices) {
                return parameters.seed[index.toInt()]
            }
            val step = lookupTable.indexOfFirst { it > index }
            val endOfStep = lookupTable[step] - 1
            val relativeIndex = endOfStep - index
            return determineCharacter(step + relativeIndex)
        }
        return passwordRange.map { determineCharacter(it) }.toCharArray().concatToString()
    }

    fun part1(input: List<String>): String {
        val parameters = input.toPasswordParameters()
        val naive = findItNaively(parameters)
        val smart = findItSmartly(parameters)
        check(naive == smart)
        return naive
    }

    fun part2(input: List<String>): String {
        val parameters = input.toPasswordParameters()
        parameters.start += 100000000000000L
        return findItSmartly(parameters)
    }

    val testInput = readInput("Day08_test")
    check(part1(testInput) == "dceacbed")
    check(part2(testInput) == "edebcaac")

    val input = readInput("Day08")
    part1(input).println()
    part2(input).println()
}
