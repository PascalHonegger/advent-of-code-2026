class FancyMicrowave(val debug: Boolean, val limit: Long) {
    data class State(val pressedButton: FancyMicrowaveCommand, val value: Long)

    val buttonPresses: List<State>
        field = mutableListOf()

    val value get() = buttonPresses.lastOrNull()?.value ?: 0

    fun pressButton(command: FancyMicrowaveCommand) {
        var newValue = command.pressButton()
        if (newValue > limit) {
            newValue = value
        }
        buttonPresses += State(command, newValue)
        if (debug) {
            println("$value: ${buttonPresses.joinToString("") { it.pressedButton.toString() }}")
        }
    }

    fun unpressLastButton() {
        buttonPresses.removeLast()
    }
}

sealed interface FancyMicrowaveCommand {

    context(microwave: FancyMicrowave)
    fun pressButton(): Long

    class Append(val amount: Long) : FancyMicrowaveCommand {
        context(microwave: FancyMicrowave)
        override fun pressButton(): Long {
            return microwave.value * 10 + amount
        }
        override fun toString() = "[$amount]"
    }

    class Multiply(val factor: Long) : FancyMicrowaveCommand {
        context(microwave: FancyMicrowave)
        override fun pressButton(): Long {
            return microwave.value * factor
        }
        override fun toString() = "[*$factor]"
    }

    class Divide(val divisor: Long) : FancyMicrowaveCommand {
        context(microwave: FancyMicrowave)
        override fun pressButton(): Long {
            return microwave.value / divisor
        }
        override fun toString() = "[/$divisor]"
    }

    class Replace(val oldValue: Char, val newValue: Char) : FancyMicrowaveCommand {
        context(microwave: FancyMicrowave)
        override fun pressButton(): Long {
            return microwave.value.toString().replace(oldValue, newValue).toLong()
        }
        override fun toString() = "[$oldValue->$newValue]"
    }

    object ToOctal : FancyMicrowaveCommand {
        context(microwave: FancyMicrowave)
        override fun pressButton(): Long {
            return microwave.value.toString(8).toLong()
        }
        override fun toString() = "[oct]"
    }

    object Backspace : FancyMicrowaveCommand by Divide(10) {
        override fun toString() = "[bksp]"
    }

    companion object {
        fun parse(input: String): FancyMicrowaveCommand {
            val command = input.removeSurrounding("[", "]")
            return when {
                command == "oct" -> ToOctal
                command == "bksp" -> Backspace
                command.startsWith("*") -> Multiply(command.drop(1).toLong())
                command.startsWith("/") -> Divide(command.drop(1).toLong())
                command.contains("->") -> command.split("->").let { Replace(it[0].single(), it[1].single()) }
                else -> Append(command.toLong())
            }
        }
    }
}

fun main() {
    fun part1(input: String): Long {
        val microwave = FancyMicrowave(debug = false, limit = Long.MAX_VALUE)
        val commands = input.split(" ").map { FancyMicrowaveCommand.parse(it) }
        data class Result(val value: Long, val remaining: Int)
        val possibleResults = mutableSetOf<Result>()

        fun tryOutButtonPresses(remaining: Int) {
            if (!possibleResults.add(Result(microwave.value, remaining))) return
            if (remaining == 0) return
            for (command in commands) {
                microwave.pressButton(command)
                tryOutButtonPresses(remaining - 1)
                microwave.unpressLastButton()
            }
        }

        tryOutButtonPresses(3)

        return possibleResults.distinctBy { it.value }.sumOf { it.value }
    }

    fun part2(input: String): Long {
        val microwave = FancyMicrowave(debug = false, limit = 9999L)
        val commands = input.split(" ").map { FancyMicrowaveCommand.parse(it) }
        val possibleResults = mutableSetOf<Long>()

        fun tryOutButtonPresses() {
            if (!possibleResults.add(microwave.value)) return
            for (command in commands) {
                microwave.pressButton(command)
                tryOutButtonPresses()
                microwave.unpressLastButton()
            }
        }

        tryOutButtonPresses()

        return possibleResults.sum()
    }

    val testInput = readInputAsText("Day05_test")
    check(part1(testInput) == 4268L)
    check(part2(testInput) == 35332647L)

    val input = readInputAsText("Day05")
    part1(input).println()
    part2(input).println()
}
