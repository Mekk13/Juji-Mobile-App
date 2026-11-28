package com.example.juji.ui.form

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.juji.R
import com.example.juji.ui.components.JujiButton
import com.example.juji.ui.components.VideoPlayer
import com.example.juji.ui.theme.DarkGreen
import com.example.juji.ui.theme.LimeGreen
import com.example.juji.ui.theme.PaleGreen


@Composable
fun CompactRowEntry(
    text1: String,
    text2: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text1, style = MaterialTheme.typography.labelLarge,fontSize = 25.sp)
        Spacer(modifier = Modifier.padding(5.dp))
        Text(text2, style = MaterialTheme.typography.bodyLarge,fontSize = 18.sp)
    }
}
@Composable
fun MoveDetailsScreen(
    onBack: () -> Unit,
    viewModel: MoveDetailsViewModel = viewModel())
{
    val move = viewModel.move
    var fullscreen by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        JujiButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.TopStart).padding(16.dp).width(70.dp),
            borderColor = DarkGreen,
            containerColor = LimeGreen,
            text = "Back",
            contentColor = DarkGreen,
            height = 42.dp,
            fontSize = 18.sp
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = PaleGreen
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {

            Column(
                modifier = Modifier
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    move!!.name, style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    textAlign = TextAlign.Center
                )

                CompactRowEntry(
                    text1 = "Category:",
                    text2 = move.category.label
                )

                if (move.startingPosition != null) {
                    CompactRowEntry(
                        text1 = "Starting position:",
                        text2 = move.startingPosition
                    )
                }

                if(move.attempted && move.lastAttempt != null){
                     CompactRowEntry(
                         text1 = "Last attempt:",
                         text2 = move.lastAttempt.toString(),
                     )
                }

                CompactRowEntry(
                    text1 = "Times practiced:",
                    text2 = move.timesPracticed.toString(),
                )

                if( move.proficiency != null) {
                    CompactRowEntry(
                        text1 = "Proficiency: ",
                        text2 = move.proficiency.toString() + " /10",
                    )
                }

                Spacer(modifier = Modifier.padding(5.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(Color.Black, RoundedCornerShape(16.dp))
                        .border( 4.dp, color = Color.White, shape = RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center,
                ){
                    val path = viewModel.move.videoPath
                    if (path == null) {
                        Text("No video available", style = MaterialTheme.typography.labelLarge)
                    } else {
                        VideoPlayer(path, Modifier.fillMaxSize())
                        IconButton(
                            modifier = Modifier.align(Alignment.BottomEnd),
                            onClick = {fullscreen = true}
                        ){
                            Icon(painterResource(R.drawable.outline_fullscreen_24), contentDescription = "Fullscreen", tint = Color.White)
                        }
                    }
                    if (fullscreen && path !=null){
                        Dialog(
                            onDismissRequest = { fullscreen = false },
                            properties = DialogProperties(usePlatformDefaultWidth = false)
                        ) {
                            Box(Modifier.fillMaxSize().background(Color.Black)) {
                                VideoPlayer(path, Modifier.fillMaxSize())
                                IconButton(
                                    onClick = { fullscreen = false },
                                    modifier = Modifier.align(Alignment.BottomEnd)
                                ) {
                                    Icon(painterResource(R.drawable.outline_fullscreen_24), contentDescription = "Exit fullscreen", tint = Color.White)
                                }
                            }
                        }
                    }
                }



            }
        }
    }
}