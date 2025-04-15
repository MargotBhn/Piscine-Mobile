package com.example.calculator_app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import org.mariuszgromada.math.mxparser.Expression


class CalculatorViewModel : ViewModel() {

    val numericList = listOf("00", "0", "1", "2", "3", "4", "5", "6", "7", "8", "9")
    val signList = listOf("+", "-")
    val operationList = listOf("+", "-", "x", "/")
    val multDivList = listOf("x", "/")


    var enteredValue by mutableStateOf("")
        private set
    var resultValue by mutableStateOf("")
        private set
    var errorMessage by mutableStateOf("")
        private set
    var previousResult = ""
        private set


    fun checkSyntax(input: String) {
        errorMessage = ""
        when (input) {
            "C" -> removeLastCharacter()
            "AC" -> eraseAll()
            in operationList -> addOperation(input)
            "=" -> calculateResult()
            "." -> addDot()
            else -> addNumber(input)
        }
    }

    private fun removeLastCharacter() {
        enteredValue = if (enteredValue.isNotEmpty()) enteredValue.dropLast(1) else ""

        // Recalculate the result if:
        // 1. The expression becomes empty, or
        // 2. The last remaining character is a number
        // This ensures we update the result after removing operators
        // and helps prevent "NaN" results from incomplete expressions
        if (enteredValue.isEmpty() || enteredValue.last().toString() in numericList
        ) {
            resolveEquation()
        }
    }

    private fun eraseAll() {
        enteredValue = ""
        resultValue = ""
        previousResult = ""
    }

    private fun addOperation(input: String) {

        // If no value has been entered yet, handle first operation sign
        if (enteredValue.isEmpty()) {
            firstSign(input)
            return
        }

        // If the last character is not an operation, simply append the new operation
        if (enteredValue.last().toString() !in operationList) {
            enteredValue += input
            return
        }
        // Handle case when last character is a multiplication or division
        // Replace * with / or allow combination like *+
        if (enteredValue.last().toString() in multDivList) {
            if (input in multDivList) {
                enteredValue = enteredValue.dropLast(1) + input
            } else
                enteredValue += input
            return
        }
        // Handle case when last character is a multiplication or division
        // Replace * with / or allow combination like *+
        if (enteredValue.last().toString() in signList) {
            if (input in signList) {
                enteredValue = enteredValue.dropLast(1) + input
                return
            }
        }
        // If none of the above conditions are met, set error message
        errorMessage = "Invalid Format"
    }


    private fun firstSign(input: String) {

        // For empty expressions with no previous result, only + or - are allowed as first signs
        if (previousResult.isEmpty() && input in signList) {
            enteredValue += input
            return
        }

        // If there's a previous result, apply the operation to that result
        if (previousResult.isNotEmpty()) {
            enteredValue = previousResult + input
            previousResult = ""
            return
        }
        // If none of the above conditions are met, set error message
        errorMessage = "Invalid Format"
    }


    private fun addDot() {
        previousResult = ""

        // Check if the number length exceeds the maximum allowed characters
        if (numberLength(enteredValue) >= 15) {
            errorMessage = "Input cannot exceed 15 characters."
        }
        // Ensure we're not adding a second decimal point to a number that's already a float
        else if (!numberIsFloat(enteredValue)) {
            // If input is empty or just 0/00, replace with "0."
            if (enteredValue.isEmpty() || enteredValue == "0" || enteredValue == "00") {
                enteredValue = "0."
            }
            // If the last character is an operation, add "0." after it like x0.
            else if (enteredValue.last().toString() in operationList) {
                enteredValue += "0."
            }
            // Special case for handling numbers ending with "00" replace it by 0.
            else if (enteredValue.endsWith("00")) {
                enteredValue = enteredValue.dropLast(1) + "."
            }
            // For normal cases, simply add the decimal point
            else
                enteredValue += "."
        }
        // Show error if attempting to add a decimal point to a number that's already a float
        else errorMessage = "Wrong Format."
    }


    private fun addNumber(input: String) {
        previousResult = ""

        // Convert "00" to "0" when entered as the first character
        if (enteredValue.isEmpty() && input == "00") {
            enteredValue = "0"
        }
        // Check if the number length exceeds the maximum allowed characters
        if (numberLength(enteredValue) >= 15) {
            errorMessage = "Input cannot exceed 15 characters."
            return
        }

        // Handle special cases for inputs of "0" and "00"
        if ((input == "0" || input == "00")) {
            // If the current number is not a float (doesn't contain a decimal point)
            if (!numberIsFloat(enteredValue)) {
                // Only add zeros if the current number is not already zero
                if (isNumberEqualZero(enteredValue)) {
                    println("add nb = 0")
                    if (numberLength(enteredValue) == 0) {
                        enteredValue += "0"
                    }
                } else {
                    println("add nb != 0")
                    enteredValue += input
                }

            }
            // If the current number is a float (contains a decimal point)
            else {
                // Handle character limit when adding "00" to a float
                enteredValue += if (input == "00" && numberLength(enteredValue) >= 14) {
                    "0"
                } else
                    input
            }
        }
        // Handle cases to avoid invalid formats like "2+02"
        else if (!numberIsFloat(enteredValue)) {
            // Replace the trailing zero with the new input to avoid leading zeros
            if (enteredValue.isNotEmpty() && isNumberEqualZero(enteredValue) && enteredValue.last() == '0') {
                enteredValue = enteredValue.dropLast(1) + input
            } else enteredValue += input
        } else
            enteredValue += input

        resolveEquation()
    }

    // return the length of the last number
    private fun numberLength(text: String): Int {
        var length = 0
        for (i in text.length - 1 downTo 0) {
            val c = text[i]
            if (c.toString() !in numericList && c != '.') {

                break
            }
            length++
        }
        return length
    }

    // Return if typed number is float or not
    private fun numberIsFloat(text: String): Boolean {
        for (i in text.length - 1 downTo 0) {
            val c = text[i]
            if (c == '.')
                return true
            if (c.toString() !in numericList) {
                break
            }
        }
        return false
    }

    // Return if last entered number == 0
    private fun isNumberEqualZero(text: String): Boolean {
        for (i in text.length - 1 downTo 0) {
            val c = text[i]
            if (c.toString() !in numericList) {
                break
            } else if (c != '0')
                return false
        }
        return true
    }

    fun clearError() {
        errorMessage = ""
    }


    private fun resolveEquation() {
        if (enteredValue.isEmpty()) {
            resultValue = ""
            previousResult = ""
            return
        }

        try {
            // Replace 'x' with '*' to ensure compatibility with the Expression evaluator
            val enteredValueFormat = enteredValue.replace('x', '*')
            val expression = Expression(enteredValueFormat)
            val resultDouble = expression.calculate()

            // Format the result: if it's a whole number, display as integer (without decimal point)
            // Otherwise, display as a floating-point number
            resultValue =
                if (resultDouble == resultDouble.toLong().toDouble()) resultDouble.toLong()
                    .toString() else resultDouble.toString()
        } catch (e: Exception) {
            resultValue = ""
            println(e)
        }
    }

    private fun calculateResult() {
        resolveEquation()
        // Store the result as previous result for potential use in future calculations
        // If the result is "NaN" (Not a Number), store an empty string instead
        previousResult = if (resultValue != "NaN") resultValue.toString() else ""
        enteredValue = ""
    }


}