package com.androidlab.calculator

class ExpressionEvaluator {

    fun evaluate(expression: String): Double {
        val tokens = tokenize(expression)
        val rpn = shuntingYard(tokens)
        return calculateRPN(rpn)
    }

    private fun tokenize(expression: String): List<String> {
        val tokens = ArrayList<String>()
        val buffer = StringBuilder()

        for (i in expression.indices) {
            val c = expression[i]

            if (c.isDigit() || c == '.') {
                buffer.append(c)
            }
            else if (isOperator(c)) {
                if (buffer.isNotEmpty()) {
                    tokens.add(buffer.toString())
                    buffer.clear()
                }
                tokens.add(c.toString())
            }
            else if (c.isWhitespace()) {
                if (buffer.isNotEmpty()) {
                    tokens.add(buffer.toString())
                    buffer.clear()
                }
            }
        }

        if (buffer.isNotEmpty()) {
            tokens.add(buffer.toString())
        }

        return tokens
    }

    private fun isOperator(c: Char): Boolean {
        val operators = listOf('+', '-', '*', '/', '%')

        return operators.contains(c)
    }

    private fun shuntingYard(tokens: List<String>): List<String> {
        val outputQueue = ArrayList<String>()
        val operatorStack = ArrayDeque<String>()

        val precedence = mapOf(
            "+" to 1,
            "-" to 1,
            "*" to 2,
            "/" to 2,
            "%" to 2
        )

        for (token in tokens) {
            when {
                token.toDoubleOrNull() != null -> outputQueue.add(token)

                precedence.containsKey(token) -> {
                    while (!operatorStack.isEmpty() &&
                        (precedence[operatorStack.last()] ?: 0) >= precedence[token]!!
                    ) {
                        outputQueue.add(operatorStack.removeLast())
                    }

                    operatorStack.add(token)
                }
            }
        }

        while (!operatorStack.isEmpty()) {
            outputQueue.add(operatorStack.removeLast())
        }

        return outputQueue
    }

    private fun calculateRPN(tokens: List<String>): Double {
        val stack = ArrayDeque<Double>()

        for (token in tokens) {
            if (token.toDoubleOrNull() != null) {
                stack.add(token.toDouble())
            } else {
                if (stack.size < 2) throw IllegalArgumentException()

                val b = stack.removeLast()
                val a = stack.removeLast()

                val result = when (token) {
                    "+" -> a + b
                    "-" -> a - b
                    "*" -> a * b
                    "/" -> if (b != 0.0) a / b else Double.NaN
                    "%" -> a % b
                    else -> 0.0
                }
                stack.add(result)
            }
        }
        return if (stack.isNotEmpty()) stack.removeLast() else 0.0
    }

}