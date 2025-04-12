package com.example.calculator_app

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.calculator_app.ui.theme.Calculator_appTheme
import org.mariuszgromada.math.mxparser.License


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Calculator_appTheme {
                License.iConfirmNonCommercialUse("42 Calculator App")
                CalculatorLayout()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorLayout() {

    // The remember keyword is crucial here to preserve the snackbar state across recompositions
    // Recomposition occurs with any state change (button press, snackbar appearing or disappearing)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchErrorSnackbar(snackbarHostState)

    Scaffold(
        topBar = { CalculatorTopBar() },
        snackbarHost = { CalculatorSnackBar(snackbarHostState = snackbarHostState) }
    )
    { contentPadding ->
        CalculatorContent(
            contentPadding = contentPadding
        )
    }
}

@Composable
fun LaunchErrorSnackbar(
    snackbarHostState: SnackbarHostState,
    viewModel: CalculatorViewModel = viewModel()
) {

    // LaunchedEffect launches a coroutine that reacts to changes in the errorMessage
    // The effect is re-triggered whenever the errorMessage value changes

    LaunchedEffect(viewModel.errorMessage) {
        if (viewModel.errorMessage.isNotEmpty()) {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = viewModel.errorMessage,
                duration = SnackbarDuration.Short
            )
            viewModel.clearError()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorTopBar() {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = "Calculator",
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif
            )
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.primary
        ),
        expandedHeight = 40.dp
    )

}

@Composable
fun CalculatorSnackBar(
    snackbarHostState: SnackbarHostState
) {
    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
            .alpha(0.8f)
    )
}


@Composable
fun CalculatorContent(
    contentPadding: PaddingValues,
    viewModel: CalculatorViewModel = viewModel()
) {
    val isPortrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT

    // Allocate screen proportions differently based on orientation
    val displayWeight = if (isPortrait) 0.5f else 0.4f
    val keypadWeight = if (isPortrait) 0.5f else 0.6f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .background(color = MaterialTheme.colorScheme.background)

    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(displayWeight)
                .padding(16.dp),

            ) {
            CalculatorDisplay(
                resultValue = viewModel.resultValue,
                enteredValue = viewModel.enteredValue
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(keypadWeight)
                .padding(4.dp)
        )
        {
            CalculatorKeypad()
        }
    }

}

@Composable
fun CalculatorDisplay(
    enteredValue: String,
    resultValue: String
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val screenHeight = configuration.screenHeightDp

    // Calculate adaptive font sizes based on the smallest screen dimension
    val adaptiveFontSizeCalculation = (minOf(screenWidth, screenHeight) / 10).sp
    val adaptiveFontSizeResult = (minOf(screenWidth, screenHeight) / 14).sp

    val isPortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT


    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Display handling differs based on orientation:
        // - Portrait: Multi-line with vertical scrolling
        // - Landscape: Single line with horizontal scrolling
        if (isPortrait) {
            // Portrait mode: Allow multiple lines with vertical scrolling
            val verticalScrollState = rememberScrollState()

            // Auto-scroll to view the latest input
            LaunchedEffect(enteredValue) {
                if (enteredValue.isNotEmpty()) {
                    verticalScrollState.animateScrollTo(Int.MAX_VALUE)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(adaptiveFontSizeCalculation.value.dp * 3)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.BottomEnd
            ) {
                Text(
                    text = enteredValue,
                    fontSize = adaptiveFontSizeCalculation,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    lineHeight = adaptiveFontSizeCalculation,
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(state = verticalScrollState)
                )
            }
        } else {
            // Landscape mode: Single line with horizontal scrolling for wider viewing area
            val horizontalScrollState = rememberScrollState()
            LaunchedEffect(enteredValue) {
                if (enteredValue.isNotEmpty()) {
                    horizontalScrollState.animateScrollTo(Int.MAX_VALUE)
                }
            }
            Box (
                modifier = Modifier
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopEnd
            ) {
                Text(
                    text = enteredValue,
                    fontSize = adaptiveFontSizeCalculation,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding (8.dp)
                        .horizontalScroll(state = horizontalScrollState)
                )
            }
        }

        // Result display (always single line, no scrolling needed)
        Text(
            text = resultValue,
            fontSize = adaptiveFontSizeResult,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier
                .fillMaxWidth()
               // .padding(8.dp)
        )
    }
}


@Composable
fun CalculatorKeypad() {
    val calculatorList = listOf(
        listOf("7", "8", "9", "C", "AC"),
        listOf("4", "5", "6", "+", "-"),
        listOf("1", "2", "3", "x", "/"),
        listOf("0", ".", "00", "=")
    )
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        calculatorList.forEach { line ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                line.forEach { buttonName ->
                    Box(
                        modifier = Modifier
                            .weight(if (buttonName == "=") 2f else 1f)
                            .padding(3.dp)
                            .fillMaxHeight()
                    ) {
                        CalculatorButton(
                            buttonName,
                            modifier = Modifier
                                .fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(
    buttonName: String,
    modifier: Modifier,
    viewModel: CalculatorViewModel = viewModel()
) {
    val buttonColor = when (buttonName) {
        "C", "AC" -> MaterialTheme.colorScheme.errorContainer
        "+", "-", "x", "/" -> MaterialTheme.colorScheme.secondaryContainer
        "=" -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val screenHeight = configuration.screenHeightDp

    val adaptiveFontSize = (minOf(screenWidth, screenHeight) / 30).sp

    androidx.compose.material3.Button(
        onClick = {
            viewModel.checkSyntax(buttonName)
        },
        modifier = modifier
            .fillMaxWidth(),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = buttonColor,
            contentColor = MaterialTheme.colorScheme.secondary
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp,
            pressedElevation = 1.dp
        )
    ) {
        Text(
            text = buttonName,
            fontSize = adaptiveFontSize,
            fontFamily = FontFamily.Monospace,
        //    fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface

        )
    }
}


@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Calculator_appTheme {
        CalculatorLayout()
    }
}