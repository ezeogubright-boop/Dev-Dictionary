package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tech_terms",
    indices = [
        Index(value = ["name"]),
        Index(value = ["normalizedName"]),
        Index(value = ["domain"]),
        Index(value = ["datasetSource"]),
        Index(value = ["isSaved"]),
        Index(value = ["lastViewedAt"])
    ]
)
data class TermEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val normalizedName: String,
    val category: String,
    val partOfSpeech: String,
    val domain: String,
    val shortDefinition: String,
    val fullExplanation: String,
    val contextNote: String,
    val codeSnippet: String? = null,
    val codeLanguage: String? = null,
    val usageNotes: String,
    val relatedTerms: String, // comma-separated strings
    val sourceCitation: String,
    val datasetSource: String = "Core", // "Core", "StackOverflow", "GitHub", "Syntax Tokens", "Kaggle / HF"
    val isSaved: Boolean = false,
    val lastViewedAt: Long? = null,
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
