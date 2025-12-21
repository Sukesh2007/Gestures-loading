package com.example.gestureloading

import android.content.ClipData
import android.content.ClipDescription
import androidx.compose.foundation.background
import androidx.compose.foundation.draganddrop.dragAndDropSource
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.DragAndDropTransferData
import androidx.compose.ui.draganddrop.mimeTypes
import androidx.compose.ui.draganddrop.toAndroidDragEvent
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Preview(showBackground = true)
@Composable
fun AdvancedDragAndDrop() {
    val sections = remember {
        listOf("A", "B", "C", "D", "E")
    }
    val itemsPerSection  = remember {
        (0..10).toList()
    }
    val emojis = remember {
        listOf("🔥", "👌", "👍", "👾", "🦁")
    }
    val listState = rememberLazyListState()

    val lazyRowContentHeight = 60.dp
    val lazyRowVerticalPadding = 16.dp
    val lazyRowTotalActualHeight = lazyRowContentHeight + (lazyRowVerticalPadding * 2)
    val floatingOffset = 20.dp
    val listBottomPadding = lazyRowTotalActualHeight + floatingOffset

    val scope = rememberCoroutineScope()
    var lazyColumnYInWindow  by remember {mutableFloatStateOf(0f)}
    var lazyColumnHeight by remember {mutableIntStateOf(0)}
    var scrollJob by remember {mutableStateOf<Job?>(null)}

    val listScrollDragTarget = remember {
        object: DragAndDropTarget {
            override fun onDrop(event: DragAndDropEvent): Boolean {
                scrollJob?.cancel()
                scrollJob = null

                val androidDropEvent = event.toAndroidDragEvent()
                val clipText = androidDropEvent.clipData.getItemAt(0).coerceToText(null).toString()

                val dropY  = androidDropEvent.y

                val dropYLocal = dropY - lazyColumnYInWindow
                val clampY = dropYLocal.coerceIn(0f , lazyColumnHeight.toFloat())

                val visible = listState.layoutInfo.visibleItemsInfo
                if(visible.isEmpty()){
                    println("Dropped $clipText but no visible items found")
                    return true
                }

                val hit = visible.firstOrNull{info->
                    clampY >= info.offset && clampY < info.offset + info.size
                } ?: visible.last()

                val targetIndex = hit.index
                var currentIndex = 0
                sections.forEachIndexed { sIndex , section->
                    if(targetIndex == currentIndex){
                        println("Dropped $clipText on Sections $section HEADER")
                        return true
                    }
                    currentIndex += 1

                    itemsPerSection.forEachIndexed { rowIndex, _ ->
                        if(targetIndex == currentIndex) {
                            println("Dropped $clipText on Section $section Row $rowIndex")
                            return true
                        }
                        currentIndex += 1
                    }
                }

                return true
            }

            override fun onMoved(event: DragAndDropEvent) {
                val dragEvent = event.toAndroidDragEvent()
                val currentYInWindow = dragEvent.y
                val relativeYToList = currentYInWindow - lazyColumnYInWindow
                val scrollZonePercentage = 0.20f
                val topScrollZone = lazyColumnHeight * scrollZonePercentage
                val bottomScrollZone = lazyColumnHeight * (1 - scrollZonePercentage)

                scrollJob?.cancel()

                if(relativeYToList < topScrollZone && relativeYToList > 0){
                    scrollJob = scope.launch {
                        while(true){
                            listState.scrollBy(-40f)
                            delay(50)
                        }
                    }
                }else if(relativeYToList > bottomScrollZone && relativeYToList < lazyColumnHeight){
                    scrollJob = scope.launch {
                        while(true){
                            listState.scrollBy(+40f)
                            delay(50)
                        }
                    }
                }
            }

            override fun onEnded(event: DragAndDropEvent) {
                scrollJob?.cancel()
            }

            override fun onExited(event: DragAndDropEvent) {
                scrollJob?.cancel()
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ){
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize()
                .onGloballyPositioned{coordinates ->
                    lazyColumnHeight = coordinates.size.height
                    lazyColumnYInWindow = coordinates.positionInWindow().y
                }.dragAndDropTarget(
                shouldStartDragAndDrop = {event->
                    event.mimeTypes().contains(ClipDescription.MIMETYPE_TEXT_PLAIN)
                },
                target = listScrollDragTarget
            ),
            contentPadding = PaddingValues(bottom = listBottomPadding)
        ) {
            sections.forEachIndexed {index , item->
                stickyHeader {
                    Text(
                        text = "Section $index: $item",
                        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer).padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                }
                items(itemsPerSection) {itemNo->
                    Text(
                        text = "Row $itemNo",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.fillMaxWidth().padding(
                            horizontal = 16.dp,
                            vertical = 12.dp
                        ).dragAndDropTarget(
                            shouldStartDragAndDrop = {event->
                                event.mimeTypes().contains(ClipDescription.MIMETYPE_TEXT_PLAIN)
                            },
                            target = remember(index , itemNo){
                                object: DragAndDropTarget{
                                    override fun onDrop(event: DragAndDropEvent): Boolean {
                                        val clipData = event.toAndroidDragEvent().clipData.getItemAt(0).text
                                        println("Dropped $clipData at section: $item content: row $itemNo")
                                        return true
                                    }
                                }
                            }
                        )
                    )
                }
            }
        }

        LazyRow(
            modifier = Modifier.align(Alignment.BottomCenter).padding(floatingOffset)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween

        ){
            items(emojis) {
                Box(
                    modifier = Modifier.size(lazyRowContentHeight).clip(
                        CircleShape
                    ).background(Color.Green.copy(0.7f)).dragAndDropSource{offset->
                        DragAndDropTransferData(
                            ClipData.newPlainText("label", it)
                        )
                    },
                    contentAlignment = Alignment.Center
                ){
                    Text(
                        text = it,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        fontSize = 24.sp
                    )
                }
            }
        }
    }
}