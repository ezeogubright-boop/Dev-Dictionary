package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.TermEntity
import com.example.ui.components.DictionaryTopBar
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.CodeBackground
import com.example.ui.theme.CodeText
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.PrimaryGreenContainer
import com.example.ui.theme.TagBackground
import com.example.ui.theme.TagText
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.DictionaryViewModel
import java.util.Locale

@Composable
fun TermDetailScreen(
    termId: String,
    viewModel: DictionaryViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val selectedTerm by viewModel.selectedTerm.collectAsState()

    // Handle back button smoothly
    BackHandler {
        viewModel.navigateBack()
    }

    LaunchedEffect(termId) {
        viewModel.refreshSelectedTerm(termId)
    }

    // Android Text-to-Speech Engine
    var tts: TextToSpeech? by remember { mutableStateOf(null) }
    var isTtsReady by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val speechEngine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isTtsReady = true
            }
        }
        tts = speechEngine
        onDispose {
            speechEngine.stop()
            speechEngine.shutdown()
        }
    }

    val term = selectedTerm

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            // Top Bar
            DictionaryTopBar(
                title = "Dev Dictionary",
                showBackButton = true,
                onBackClick = { viewModel.navigateBack() },
                showCategoryButton = false
            )

            if (term != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 32.dp)
                ) {
                    // 1. Green Hero Card (Matching center screenshot)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PrimaryGreen)
                            .padding(horizontal = 24.dp, vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = term.name,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 28.sp
                                ),
                                modifier = Modifier.testTag("detail_term_name")
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "${term.partOfSpeech} • ${term.domain}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 13.sp
                                )
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // 4 Action Buttons matching reference layout: Copy, Bookmark, Share, TTS Audio
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Action 1: Copy
                                DetailActionButton(
                                    icon = Icons.Outlined.ContentCopy,
                                    contentDescription = "Copy definition",
                                    onClick = {
                                        copyToClipboard(context, term.name, "${term.name}: ${term.shortDefinition}")
                                        viewModel.showSnackbar("Copied definition to clipboard")
                                    },
                                    testTag = "detail_action_copy"
                                )

                                // Action 2: Bookmark
                                DetailActionButton(
                                    icon = if (term.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = if (term.isSaved) "Saved" else "Save",
                                    onClick = { viewModel.toggleSelectedTermBookmark() },
                                    tint = if (term.isSaved) PrimaryGreen else Color.White,
                                    backgroundColor = if (term.isSaved) Color.White else Color.White.copy(alpha = 0.25f),
                                    testTag = "detail_action_bookmark"
                                )

                                // Action 3: Share
                                DetailActionButton(
                                    icon = Icons.Outlined.Share,
                                    contentDescription = "Share definition",
                                    onClick = {
                                        shareTerm(context, term)
                                    },
                                    testTag = "detail_action_share"
                                )

                                // Action 4: Audio / Text-to-Speech
                                DetailActionButton(
                                    icon = Icons.Outlined.VolumeUp,
                                    contentDescription = "Pronounce term",
                                    onClick = {
                                        if (isTtsReady) {
                                            tts?.language = Locale.US
                                            tts?.speak(
                                                "${term.name}. ${term.shortDefinition}",
                                                TextToSpeech.QUEUE_FLUSH,
                                                null,
                                                "TermPronunciation"
                                            )
                                            viewModel.showSnackbar("Pronouncing '${term.name}'")
                                        } else {
                                            viewModel.showSnackbar("Speech synthesis initializing...")
                                        }
                                    },
                                    testTag = "detail_action_audio"
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Content Sections in Clean Rounded Cards (NO border lines)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Section: Meaning / Short Definition (Matching reference "Meaning / Defination" card)
                        DetailCard(
                            title = "Meaning [Concise]",
                            actionIcon = Icons.Outlined.ContentCopy,
                            onActionClick = {
                                copyToClipboard(context, term.name, term.shortDefinition)
                                viewModel.showSnackbar("Copied concise meaning")
                            }
                        ) {
                            Text(
                                text = term.shortDefinition,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp,
                                    color = TextPrimary
                                )
                            )
                        }

                        // Section: In-Depth Explanation
                        DetailCard(
                            title = "Full Technical Explanation"
                        ) {
                            Text(
                                text = term.fullExplanation,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 14.sp,
                                    lineHeight = 21.sp,
                                    color = TextPrimary
                                )
                            )
                        }

                        // Section: Multi-Domain Context Nuance
                        DetailCard(
                            title = "Context & Nuance"
                        ) {
                            Text(
                                text = term.contextNote,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 13.5.sp,
                                    lineHeight = 20.sp,
                                    color = TextSecondary
                                )
                            )
                        }

                        // Section: Code or Practical Snippet (if available)
                        if (!term.codeSnippet.isNullOrBlank()) {
                            DetailCard(
                                title = "Code Example [${term.codeLanguage ?: "Code"}]",
                                actionIcon = Icons.Outlined.ContentCopy,
                                onActionClick = {
                                    copyToClipboard(context, "${term.name} snippet", term.codeSnippet)
                                    viewModel.showSnackbar("Code snippet copied")
                                }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CodeBackground)
                                        .padding(14.dp)
                                ) {
                                    Text(
                                        text = term.codeSnippet,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 12.5.sp,
                                            color = CodeText,
                                            lineHeight = 18.sp
                                        )
                                    )
                                }
                            }
                        }

                        // Section: Usage Notes & Pitfalls
                        DetailCard(
                            title = "Developer Notes & Pitfalls"
                        ) {
                            Text(
                                text = term.usageNotes,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 13.5.sp,
                                    lineHeight = 20.sp,
                                    color = TextPrimary
                                )
                            )
                        }

                        // Section: Related Terms (Clickable Chips)
                        if (term.relatedTerms.isNotBlank()) {
                            DetailCard(
                                title = "Related Concepts"
                            ) {
                                val relatedList = term.relatedTerms.split(",").map { it.trim() }.filter { it.isNotBlank() }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    relatedList.forEach { relatedName ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(20.dp))
                                                .background(TagBackground)
                                                .clickable { viewModel.openTermByName(relatedName) }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = relatedName,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    color = TagText,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Section: Authoritative Citation / Source
                        DetailCard(
                            title = "Source & Standard"
                        ) {
                            Text(
                                text = term.sourceCitation,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = Color.White,
    backgroundColor: Color = Color.White.copy(alpha = 0.25f),
    testTag: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "btnScale"
    )

    Box(
        modifier = Modifier
            .size(46.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun DetailCard(
    title: String,
    actionIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onActionClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = null // Explicitly zero border lines
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen,
                        fontSize = 14.sp
                    )
                )

                if (actionIcon != null && onActionClick != null) {
                    IconButton(
                        onClick = onActionClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = actionIcon,
                            contentDescription = "Action",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            content()
        }
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText(label, text)
    clipboard.setPrimaryClip(clip)
}

private fun shareTerm(context: Context, term: TermEntity) {
    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(
            Intent.EXTRA_TEXT,
            """
            📘 ${term.name} (${term.domain})
            
            ${term.shortDefinition}
            
            ${term.fullExplanation}
            
            Shared from Dev Dictionary
            """.trimIndent()
        )
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Share ${term.name}")
    context.startActivity(shareIntent)
}
