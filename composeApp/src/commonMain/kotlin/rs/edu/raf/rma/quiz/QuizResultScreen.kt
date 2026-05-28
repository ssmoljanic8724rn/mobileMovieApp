package rs.edu.raf.rma.quiz

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import rs.edu.raf.rma.quiz.model.QuizSessionResult

@Composable
fun QuizResultScreen(
    result: QuizSessionResult,
    onFinish: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Quiz Result",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(24.dp))

        Text("Score: ${result.score}")
        Text("Correct: ${result.correctAnswers}")
        Text("Wrong: ${result.wrongAnswers}")
        Text("Used time: ${result.usedTimeSeconds}s")

        Spacer(Modifier.height(24.dp))

        Button(onClick = onFinish) {
            Text("Back to movies")
        }
    }
}