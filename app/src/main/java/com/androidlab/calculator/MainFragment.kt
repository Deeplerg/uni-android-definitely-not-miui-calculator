package com.androidlab.calculator

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.androidlab.calculator.databinding.FragmentMainBinding
import dev.androidbroadcast.vbpd.viewBinding

class MainFragment : Fragment(R.layout.fragment_main) {

    private enum class OperatorType(val fancyAlias: String) {
        Percent("%"),
        Divide("÷"),
        Multiply("×"),
        Minus("−"),
        Plus("+"),
    }

    private val binding: FragmentMainBinding by viewBinding(FragmentMainBinding::bind)

    private val calculator = ExpressionEvaluator()

    var expression = "0"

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

    private fun handleDigit(digit: Int) {
        if(expression == "0") {
            expression = digit.toString()
            binding.currentExpression.text = digit.toString()
            tryUpdateResult();
            return
        }

        expression += digit.toString()
        appendToCurrentExpression(digit.toString())
        tryUpdateResult();
    }

    private fun handleOperator(operator: OperatorType) {
        val evaluatorOperatorMap = mapOf(
            OperatorType.Percent to "%",
            OperatorType.Divide to "/",
            OperatorType.Multiply to "*",
            OperatorType.Minus to "-",
            OperatorType.Plus to "+"
        )

        expression += evaluatorOperatorMap[operator];
        appendToCurrentExpression(operator.fancyAlias)
        tryUpdateResult();
    }

    private fun handleBackspace() {
        if(expression.length == 1) {
            handleClear()
            return
        }

        expression = expression.dropLast(1);

        val currentExpression = binding.currentExpression.text.toString();
        binding.currentExpression.text = currentExpression.dropLast(1);
        tryUpdateResult();
    }

    private fun handleClear() {
        expression = "0"
        binding.currentExpression.text = "0"
        binding.result.text = "= 0"
    }

    private fun handlePoint() {
        expression += "."
        appendToCurrentExpression(".")
        tryUpdateResult();
    }

    private fun handleEquals() {
        try {
            val calc = ExpressionEvaluator()
            val result = calc.evaluate(expression)
            val stringResult = result.toString()

            binding.result.text = "= $stringResult"

            binding.currentExpression.text = stringResult
            expression = stringResult
        }
        catch (e: Exception) {
            binding.result.text = "Error"
        }
    }

    private fun tryUpdateResult() {
        try {
            val result = calculator.evaluate(expression)
            binding.result.text = "= $result"
        } catch (e: Exception) { }
    }

    private fun appendToCurrentExpression(value: String) {
        val currentExpression = binding.currentExpression.text.toString();
        binding.currentExpression.text = currentExpression + value;
    }
}