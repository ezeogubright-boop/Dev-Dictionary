package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.DictionaryTopBar
import com.example.ui.navigation.Screen
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.PrimaryGreenContainer
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.DictionaryViewModel

@Composable
fun AddWordScreen(
    viewModel: DictionaryViewModel,
    modifier: Modifier = Modifier
) {
    val allDomains by viewModel.allDomains.collectAsState()

    var name by remember { mutableStateOf("") }
    var selectedDomain by remember { mutableStateOf(allDomains.firstOrNull() ?: "Web Development") }
    var category by remember { mutableStateOf("") }
    var partOfSpeech by remember { mutableStateOf("Noun • Tech Term") }
    var shortDefinition by remember { mutableStateOf("") }
    var fullExplanation by remember { mutableStateOf("") }
    var codeSnippet by remember { mutableStateOf("") }
    var codeLanguage by remember { mutableStateOf("javascript") }
    var relatedTerms by remember { mutableStateOf("") }
    var sourceCitation by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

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
            DictionaryTopBar(
                title = "Add Tech Word",
                showBackButton = true,
                onBackClick = { viewModel.navigateTo(Screen.Home) },
                showCategoryButton = false
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp)
                    .padding(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Intro Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryGreenContainer),
                    elevation = CardDefaults.cardElevation(0.dp),
                    border = null // No borders
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Expand Your Tech Dictionary",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = PrimaryGreen
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Contribute a new programming language term, cloud service, or framework definition to your local dictionary repository.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextSecondary,
                                lineHeight = 18.sp
                            )
                        )
                    }
                }

                // Domain Selector Chips
                Column {
                    Text(
                        text = "Discipline / Domain *",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allDomains.forEach { domain ->
                            val isSelected = domain == selectedDomain
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isSelected) PrimaryGreen else Color.White)
                                    .clickable { selectedDomain = domain }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = domain,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (isSelected) Color.White else TextSecondary,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }
                }

                // Input Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(1.dp),
                    border = null
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Word Name
                        CustomInputField(
                            value = name,
                            onValueChange = { name = it; errorMessage = null },
                            label = "Term Name (e.g., Supabase, GraphQL, Hydration) *",
                            testTag = "input_term_name"
                        )

                        // Category
                        CustomInputField(
                            value = category,
                            onValueChange = { category = it },
                            label = "Category (e.g., Backend, Protocol, Database)",
                            testTag = "input_term_category"
                        )

                        // Part of Speech
                        CustomInputField(
                            value = partOfSpeech,
                            onValueChange = { partOfSpeech = it },
                            label = "Part of Speech / Type (e.g., Noun • Framework)",
                            testTag = "input_term_part_of_speech"
                        )

                        // Short Definition
                        CustomInputField(
                            value = shortDefinition,
                            onValueChange = { shortDefinition = it; errorMessage = null },
                            label = "Short Definition (1-2 sentences) *",
                            singleLine = false,
                            minLines = 2,
                            testTag = "input_term_short_def"
                        )

                        // Full Explanation
                        CustomInputField(
                            value = fullExplanation,
                            onValueChange = { fullExplanation = it },
                            label = "In-Depth Technical Explanation",
                            singleLine = false,
                            minLines = 3,
                            testTag = "input_term_full_exp"
                        )

                        // Code Snippet
                        CustomInputField(
                            value = codeSnippet,
                            onValueChange = { codeSnippet = it },
                            label = "Code Example or CLI Command (optional)",
                            singleLine = false,
                            minLines = 3,
                            testTag = "input_term_code"
                        )

                        // Related Concepts
                        CustomInputField(
                            value = relatedTerms,
                            onValueChange = { relatedTerms = it },
                            label = "Related Terms (comma separated, e.g. React, Virtual DOM)",
                            testTag = "input_term_related"
                        )

                        // Source Citation
                        CustomInputField(
                            value = sourceCitation,
                            onValueChange = { sourceCitation = it },
                            label = "Authoritative Source / URL / Documentation",
                            testTag = "input_term_source"
                        )

                        if (errorMessage != null) {
                            Text(
                                text = errorMessage ?: "",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Submit Button (NO borders)
                        Button(
                            onClick = {
                                if (name.isBlank()) {
                                    errorMessage = "Please enter the tech term name."
                                    return@Button
                                }
                                if (shortDefinition.isBlank()) {
                                    errorMessage = "Please enter a short definition."
                                    return@Button
                                }

                                viewModel.addCustomWord(
                                    name = name,
                                    domain = selectedDomain,
                                    category = category,
                                    partOfSpeech = partOfSpeech,
                                    definition = shortDefinition,
                                    fullExplanation = fullExplanation,
                                    codeSnippet = codeSnippet,
                                    codeLanguage = codeLanguage,
                                    relatedTerms = relatedTerms,
                                    source = sourceCitation,
                                    onSuccess = {
                                        name = ""
                                        category = ""
                                        shortDefinition = ""
                                        fullExplanation = ""
                                        codeSnippet = ""
                                        relatedTerms = ""
                                        sourceCitation = ""
                                    }
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("btn_add_term_submit"),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                            shape = RoundedCornerShape(25.dp),
                            border = null // No borders
                        ) {
                            Icon(Icons.Outlined.Check, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Save to Dev Dictionary",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    singleLine: Boolean = true,
    minLines: Int = 1,
    testTag: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 13.sp) },
        singleLine = singleLine,
        minLines = minLines,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            focusedContainerColor = Color(0xFFF3F7F4),
            unfocusedContainerColor = Color(0xFFF3F7F4),
            focusedLabelColor = PrimaryGreen,
            unfocusedLabelColor = TextSecondary
        ),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = if (singleLine) ImeAction.Next else ImeAction.Default
        )
    )
}
