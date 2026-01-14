package com.androidlab.calculator

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.Fragment
import com.androidlab.calculator.databinding.FragmentMainBinding
import dev.androidbroadcast.vbpd.viewBinding

class MainFragment : Fragment(R.layout.fragment_main) {

    private enum class OperatorType(val alias: String) {
        Percent("%"),
        Divide("÷"),
        Multiply("×"),
        Minus("−"),
        Plus("+"),
    }

    private val binding: FragmentMainBinding by viewBinding(FragmentMainBinding::bind)

    private var firstNumber : Double = 0.0;
    private var secondNumber : Double? = null;
    private var currentOperator : OperatorType? = null;
    private var isCursorPastPoint = false;

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupButtonListeners()
        setupOperators()
        setupActions()
    }

    private fun setupButtonListeners() {
        val digitButtons = listOf(
            binding.button0,
            binding.button1,
            binding.button2,
            binding.button3,
            binding.button4,
            binding.button5,
            binding.button6,
            binding.button7,
            binding.button8,
            binding.button9,
        )

        digitButtons.forEach { btn ->
            val digit = Integer.parseInt(btn.tag.toString())

            btn.setOnClickListener {
                handleDigit(digit)
            }
        }
    }

    private fun setupOperators() {
        binding.buttonPercent.setOnClickListener { handleOperator(OperatorType.Percent) }
        binding.buttonDivide.setOnClickListener { handleOperator(OperatorType.Divide) }
        binding.buttonMultiply.setOnClickListener { handleOperator(OperatorType.Multiply) }
        binding.buttonMinus.setOnClickListener { handleOperator(OperatorType.Minus) }
        binding.buttonPlus.setOnClickListener { handleOperator(OperatorType.Plus) }
    }

    private fun setupActions() {
        binding.buttonBackspace.setOnClickListener { handleBackspace() }
        binding.buttonClear.setOnClickListener { handleClear() }
        binding.buttonEquals.setOnClickListener { handleEquals() }
        binding.buttonPoint.setOnClickListener { handlePoint() }
    }

    private fun logHandle(value: String) {
        Log.w("calc", "- " + value)
        Log.w("calc", firstNumber.toString())
        Log.w("calc", secondNumber.toString())
        Log.w("calc", currentOperator.toString())
        Log.w("calc", isCursorPastPoint.toString())
    }

    private fun handleDigit(digit: Int) {
        logHandle("digit")

        if(binding.currentExpression.text == "0") {
            firstNumber = digit.toDouble()
            binding.currentExpression.text = digit.toString();
            return
        }

        if(currentOperator == null && !isCursorPastPoint)
            firstNumber = firstNumber * 10.0 + digit.toDouble()

        else if(currentOperator == null && isCursorPastPoint)
            firstNumber = (firstNumber.toString() + digit.toString()).toDouble()

        else if(currentOperator != null && secondNumber == null)
            secondNumber = digit.toDouble();

        else if(secondNumber != null && !isCursorPastPoint)
            secondNumber = secondNumber!! * 10.0 + digit.toDouble()

        else if(secondNumber != null && isCursorPastPoint)
            secondNumber = (secondNumber.toString() + digit.toString()).toDouble()

        appendToCurrentExpression(digit.toString())
    }

    private fun handleOperator(operator: OperatorType) {
        logHandle("operator")

        if(currentOperator != null) return

        isCursorPastPoint = false
        currentOperator = operator
        appendToCurrentExpression(operator.alias)
    }

    private fun handleBackspace() {
        logHandle("backspace")

        val currentExpression = binding.currentExpression.text.toString();

        if(currentExpression == "0") return

        if(secondNumber != null && isCursorPastPoint && currentExpression.last().isDigit())
            secondNumber = secondNumber.toString().dropLast(1).toDouble()

        else if(secondNumber != null && isCursorPastPoint && !currentExpression.last().isDigit()) {
            isCursorPastPoint = false
        }

        else if(secondNumber != null && !isCursorPastPoint) {
            Log.w("log", "hello")
            secondNumber = secondNumber.toString().dropLast(3).toDoubleOrNull()
        }

        else if(currentOperator != null && secondNumber == null) {
            // nothing special required
        }

        else if(currentOperator == null && isCursorPastPoint && currentExpression.last().isDigit()) {
            firstNumber = firstNumber.toString().dropLast(1).toDouble()
        }

        else if(currentOperator == null && isCursorPastPoint && !currentExpression.last().isDigit()) {
            isCursorPastPoint = false
        }

        else if(currentOperator == null && !isCursorPastPoint && firstNumber < 10) {
            firstNumber = 0.0
            binding.currentExpression.text = "0"
            return
        }

        else if (currentOperator == null && !isCursorPastPoint && firstNumber >= 10) {
            firstNumber = firstNumber.toString().dropLast(3).toDoubleOrNull() ?: 0.0
        }

        binding.currentExpression.text = currentExpression.dropLast(1)
    }

    private fun handleClear() {
        logHandle("clear")

        firstNumber = 0.0
        secondNumber = null
        currentOperator = null
        isCursorPastPoint = false
        binding.currentExpression.text = "0";
        binding.result.text = "= 0";
    }

    private fun handlePoint() {
        logHandle("point")

        if (isCursorPastPoint)
            return

        if (currentOperator != null && secondNumber == null) {
            appendToCurrentExpression("0")
            secondNumber = 0.0;
        }

        isCursorPastPoint = true
        appendToCurrentExpression(".")
    }

    private fun handleEquals() {
        logHandle("equals")

        val result = calculate()
        if (result == null) binding.result.text = "Error"
        else binding.result.text = "= $result"
    }

    private fun calculate() : Double? {
        if(secondNumber == null) return null
        if(currentOperator == null) return null

        return when (currentOperator) {
            OperatorType.Percent -> firstNumber % secondNumber!!
            OperatorType.Divide -> firstNumber / secondNumber!!
            OperatorType.Multiply -> firstNumber * secondNumber!!
            OperatorType.Minus -> firstNumber - secondNumber!!
            OperatorType.Plus -> firstNumber + secondNumber!!
            else -> null
        }
    }

    private fun appendToCurrentExpression(value: String) {
        val currentExpression = binding.currentExpression.text.toString();
        binding.currentExpression.text = currentExpression + value;
    }
}