package tn.esprit.dam.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
fun PenaltyShootoutDialog(
    team1Name: String,
    team2Name: String,
    onDismiss: () -> Unit,
    onSubmit: (penaltyScore1: Int, penaltyScore2: Int) -> Unit
) {
    var team1Score by remember { mutableIntStateOf(0) }
    var team2Score by remember { mutableIntStateOf(0) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1E293B)
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Title
                Text(
                    text = "⚽ Penalty Shootout",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Match ended in a draw",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Team 1 Score
                PenaltyScoreSelector(
                    teamName = team1Name,
                    score = team1Score,
                    onScoreChange = { team1Score = it },
                    teamColor = Color(0xFF3B82F6) // Blue
                )

                Spacer(modifier = Modifier.height(24.dp))

                // VS Divider
                Text(
                    text = "VS",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Team 2 Score
                PenaltyScoreSelector(
                    teamName = team2Name,
                    score = team2Score,
                    onScoreChange = { team2Score = it },
                    teamColor = Color(0xFFEF4444) // Red
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF475569)
                        )
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            if (team1Score != team2Score) {
                                onSubmit(team1Score, team2Score)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = team1Score != team2Score,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF59E0B),
                            disabledContainerColor = Color.Gray
                        )
                    ) {
                        Text("Submit & End Match")
                    }
                }

                if (team1Score == team2Score && (team1Score > 0 || team2Score > 0)) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "⚠️ Penalty scores cannot be equal",
                        fontSize = 12.sp,
                        color = Color.Red,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun PenaltyScoreSelector(
    teamName: String,
    score: Int,
    onScoreChange: (Int) -> Unit,
    teamColor: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = teamName,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = teamColor
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Decrease Button
            Button(
                onClick = { if (score > 0) onScoreChange(score - 1) },
                enabled = score > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF475569)
                ),
                modifier = Modifier.size(48.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("-", fontSize = 24.sp)
            }

            // Score Display
            Text(
                text = score.toString(),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 24.dp),
                textAlign = TextAlign.Center
            )

            // Increase Button
            Button(
                onClick = { if (score < 20) onScoreChange(score + 1) },
                enabled = score < 20,
                colors = ButtonDefaults.buttonColors(
                    containerColor = teamColor
                ),
                modifier = Modifier.size(48.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("+", fontSize = 24.sp)
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (score == 1) "1 goal" else "$score goals",
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}
