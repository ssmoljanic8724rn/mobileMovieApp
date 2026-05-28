package rs.edu.raf.rma.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    onFinish: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    var showAbandonDialog by remember { mutableStateOf(false) }

    if (state.isFinished && state.result != null) {
        QuizResultScreen(
            result = state.result!!,
            onFinish = onFinish
        )
        return
    }

    if (showAbandonDialog) {
        AlertDialog(
            onDismissRequest = {
                showAbandonDialog = false
            },
            title = {
                Text("Abandon quiz?")
            },
            text = {
                Text("Your progress will be lost.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAbandonDialog = false
                        viewModel.onEvent(QuizContract.Event.AbandonQuiz)
                        onFinish()
                    }
                ) {
                    Text("Abandon")
                }
            },
            dismissButton = {
                Button(
                    onClick = {
                        showAbandonDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    when {
        state.isLoading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        state.error != null -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(state.error!!.message ?: "Quiz error")
            }
        }

        else -> {
            QuizContent(
                state = state,
                onAnswerClick = { index ->
                    viewModel.onEvent(
                        QuizContract.Event.AnswerClicked(index)
                    )
                },
                onBackClick = {
                    showAbandonDialog = true
                }
            )
        }
    }
}

@Composable
private fun QuizContent(
    state: QuizContract.UiState,
    onAnswerClick: (Int) -> Unit,
    onBackClick: () -> Unit
) {
    val question = state.currentQuestion ?: return

    val imageUrl = question.imagePath?.let {
        "${state.imageBaseUrl.trimEnd('/')}/w500/${it.trimStart('/')}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(
                onClick = onBackClick
            ) {
                Text("Back")
            }

            Text(
                text = "Time left: ${state.timeLeftSeconds}s",
                style = MaterialTheme.typography.titleMedium
            )
        }


        Spacer(Modifier.height(8.dp))

        Text(
            text = "Question ${state.currentQuestionIndex + 1}/${state.questions.size}",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = question.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(16.dp))

        AsyncImage(
            model = imageUrl,
            contentDescription = question.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(16.dp))
        )

        Spacer(Modifier.height(24.dp))

        question.answers.forEachIndexed { index, answer ->
            val selected = state.selectedAnswerIndex == index

            val backgroundColor = when {
                state.selectedAnswerIndex != null && answer.isCorrect -> Color(0xFF4CAF50)
                selected && !answer.isCorrect -> Color(0xFFF44336)
                else -> MaterialTheme.colorScheme.surfaceVariant
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(backgroundColor)
                    .clickable(enabled = state.selectedAnswerIndex == null) {
                        onAnswerClick(index)
                    }
                    .padding(16.dp)
            ) {
                Text(
                    text = answer.text,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}