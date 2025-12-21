package com.example.gestureloading

import android.content.ClipData
import android.content.ClipDescription
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.draganddrop.dragAndDropSource
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.DragAndDropTransferData
import androidx.compose.ui.draganddrop.mimeTypes
import androidx.compose.ui.draganddrop.toAndroidDragEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.gestureloading.ui.theme.GestureLoadingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GestureLoadingTheme {
                DragMeText()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Greeting() {
    Column(
        modifier= Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Text(
            text = "Hello Android!",
            modifier = Modifier.dragAndDropSource{offset->
                DragAndDropTransferData(
                    ClipData.newPlainText("label", "🫳")
                )
            }.padding(vertical = 60.dp)
        )
        Box(
            modifier = Modifier.size(100.dp).background(Color.Green)
                .dragAndDropTarget(
                    shouldStartDragAndDrop = {event->
                        event.mimeTypes().contains(ClipDescription.MIMETYPE_TEXT_PLAIN)
                    },
                    target = remember {
                        object: DragAndDropTarget {
                            override fun onDrop(event: DragAndDropEvent): Boolean {
                                val draggedData = event.toAndroidDragEvent().clipData.getItemAt(0).text
                                println("Dropped $draggedData on the Box")
                                return true
                            }
                        }
                    }
                )
        )
    }

}