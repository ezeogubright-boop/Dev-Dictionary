package com.example.data.repository

import com.example.data.local.dao.TermDao
import com.example.data.local.entity.SearchHistoryEntity
import com.example.data.local.entity.TermEntity
import com.example.data.local.seed.GitHubLibrariesDataset
import com.example.data.local.seed.InitialTechTerms
import com.example.data.local.seed.StackOverflowDataset
import com.example.data.local.seed.SyntaxTokensDataset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class TermRepository(
    private val termDao: TermDao
) {

    suspend fun initializeIfNeeded() = withContext(Dispatchers.IO) {
        val count = termDao.countTerms()
        if (count == 0) {
            // Seed Core, StackOverflow, GitHub Open Datasets, and Syntax Tokens
            termDao.insertTerms(InitialTechTerms.terms)
            termDao.insertTerms(StackOverflowDataset.terms)
            termDao.insertTerms(GitHubLibrariesDataset.terms)
            termDao.insertTerms(SyntaxTokensDataset.terms)
        } else {
            // Ensure dataset packs are present if updated
            val soCount = termDao.countTermsByDataset("StackOverflow")
            if (soCount == 0) {
                termDao.insertTerms(StackOverflowDataset.terms)
            }
            val ghCount = termDao.countTermsByDataset("GitHub")
            if (ghCount == 0) {
                termDao.insertTerms(GitHubLibrariesDataset.terms)
            }
            val synCount = termDao.countTermsByDataset("Syntax Tokens")
            if (synCount == 0) {
                termDao.insertTerms(SyntaxTokensDataset.terms)
            }
        }
    }

    fun getAllTerms(): Flow<List<TermEntity>> = termDao.getAllTerms()

    fun searchTerms(
        query: String,
        domain: String?,
        datasetSource: String? = null
    ): Flow<List<TermEntity>> {
        val cleanQuery = query.trim()
        val cleanDomain = domain?.takeIf { !it.equals("All", ignoreCase = true) && it.isNotBlank() }
        val cleanDataset = datasetSource?.takeIf { !it.equals("All", ignoreCase = true) && it.isNotBlank() }

        return when {
            cleanDataset != null -> {
                if (cleanQuery.isEmpty()) {
                    termDao.getTermsByDatasetSource(cleanDataset)
                } else {
                    termDao.searchTermsInDataset(cleanQuery, cleanDataset)
                }
            }
            cleanDomain != null -> {
                if (cleanQuery.isEmpty()) {
                    termDao.getTermsByDomain(cleanDomain)
                } else {
                    termDao.searchTermsInDomain(cleanQuery, cleanDomain)
                }
            }
            else -> {
                if (cleanQuery.isEmpty()) {
                    termDao.getAllTerms()
                } else {
                    termDao.searchTerms(cleanQuery)
                }
            }
        }
    }

    fun getSavedTerms(domain: String? = null): Flow<List<TermEntity>> {
        val cleanDomain = domain?.takeIf { !it.equals("All", ignoreCase = true) && it.isNotBlank() }
        return if (cleanDomain == null) {
            termDao.getSavedTerms()
        } else {
            termDao.getSavedTermsByDomain(cleanDomain)
        }
    }

    fun getHistoryTerms(): Flow<List<TermEntity>> = termDao.getHistoryTerms()

    fun getAllDomains(): Flow<List<String>> = termDao.getAllDomains()

    fun getAllDatasetSources(): Flow<List<String>> = termDao.getAllDatasetSources()

    suspend fun getDatasetStats(): Map<String, Int> = withContext(Dispatchers.IO) {
        mapOf(
            "Total" to termDao.countTerms(),
            "Core" to termDao.countTermsByDataset("Core"),
            "StackOverflow" to termDao.countTermsByDataset("StackOverflow"),
            "GitHub" to termDao.countTermsByDataset("GitHub"),
            "Syntax Tokens" to termDao.countTermsByDataset("Syntax Tokens"),
            "Kaggle / HF" to termDao.countTermsByDataset("Kaggle / HF")
        )
    }

    suspend fun installDatasetPack(packName: String): Result<Int> = withContext(Dispatchers.IO) {
        val termsToInsert = when (packName) {
            "StackOverflow" -> StackOverflowDataset.terms
            "GitHub" -> GitHubLibrariesDataset.terms
            "Syntax Tokens" -> SyntaxTokensDataset.terms
            else -> emptyList()
        }
        if (termsToInsert.isNotEmpty()) {
            termDao.insertTerms(termsToInsert)
            Result.success(termsToInsert.size)
        } else {
            Result.failure(IllegalArgumentException("Unknown dataset pack: $packName"))
        }
    }

    suspend fun removeDatasetPack(packName: String) = withContext(Dispatchers.IO) {
        termDao.deleteTermsByDataset(packName)
    }

    suspend fun getTermById(id: String): TermEntity? = withContext(Dispatchers.IO) {
        termDao.getTermById(id)
    }

    suspend fun getTermByName(name: String): TermEntity? = withContext(Dispatchers.IO) {
        termDao.getTermByName(name.trim())
    }

    suspend fun toggleSaved(id: String, currentSaved: Boolean) = withContext(Dispatchers.IO) {
        termDao.updateSavedStatus(id, !currentSaved)
    }

    suspend fun recordTermView(id: String) = withContext(Dispatchers.IO) {
        termDao.updateLastViewed(id, System.currentTimeMillis())
    }

    suspend fun removeFromHistory(id: String) = withContext(Dispatchers.IO) {
        termDao.removeFromHistory(id)
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) {
        termDao.clearHistory()
    }

    suspend fun clearAllSaved() = withContext(Dispatchers.IO) {
        termDao.clearAllSaved()
    }

    suspend fun addCustomTerm(
        name: String,
        domain: String,
        category: String,
        partOfSpeech: String,
        shortDefinition: String,
        fullExplanation: String,
        codeSnippet: String?,
        codeLanguage: String?,
        relatedTerms: String,
        sourceCitation: String
    ): Result<TermEntity> = withContext(Dispatchers.IO) {
        val trimmedName = name.trim()
        if (trimmedName.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Term name cannot be blank"))
        }
        if (shortDefinition.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Definition cannot be blank"))
        }

        val existing = termDao.getTermByName(trimmedName)
        if (existing != null) {
            return@withContext Result.failure(IllegalArgumentException("Term '$trimmedName' already exists in Dev Dictionary"))
        }

        val entity = TermEntity(
            id = "custom_" + UUID.randomUUID().toString().take(8),
            name = trimmedName,
            normalizedName = "$trimmedName ${domain.lowercase()} ${category.lowercase()} custom",
            category = category.ifBlank { "Developer Term" },
            partOfSpeech = partOfSpeech.ifBlank { "Noun • Tech Term" },
            domain = domain.ifBlank { "Software Engineering" },
            shortDefinition = shortDefinition.trim(),
            fullExplanation = fullExplanation.ifBlank { shortDefinition }.trim(),
            contextNote = "Contributed local custom entry in $domain.",
            codeSnippet = codeSnippet?.takeIf { it.isNotBlank() },
            codeLanguage = codeLanguage?.takeIf { it.isNotBlank() } ?: "bash",
            usageNotes = "User contributed developer reference.",
            relatedTerms = relatedTerms.trim(),
            sourceCitation = sourceCitation.ifBlank { "Community / Custom Submission" },
            datasetSource = "Custom",
            isCustom = true
        )
        termDao.insertTerm(entity)
        Result.success(entity)
    }

    /**
     * Parses raw JSON array or CSV keyword lists from Kaggle or Hugging Face dataset exports
     */
    suspend fun importKaggleHfTokens(rawText: String): Result<Int> = withContext(Dispatchers.IO) {
        val text = rawText.trim()
        if (text.isBlank()) return@withContext Result.failure(IllegalArgumentException("Input data is empty"))

        val parsedEntities = mutableListOf<TermEntity>()

        try {
            if (text.startsWith("[") && text.endsWith("]")) {
                // Parse JSON array format: [{"term": "name", "definition": "desc", ...}]
                val array = JSONArray(text)
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val termName = obj.optString("term", obj.optString("name", "")).trim()
                    val def = obj.optString("definition", obj.optString("desc", "Software engineering token.")).trim()
                    val domain = obj.optString("domain", "Software Engineering").trim()
                    val category = obj.optString("category", "Kaggle / HF Token").trim()
                    val snippet = obj.optString("code", obj.optString("snippet", "")).takeIf { it.isNotBlank() }
                    if (termName.isNotEmpty()) {
                        parsedEntities.add(
                            TermEntity(
                                id = "hf_" + UUID.randomUUID().toString().take(8),
                                name = termName,
                                normalizedName = "$termName ${domain.lowercase()} kaggle huggingface",
                                category = category,
                                partOfSpeech = "Noun • Token",
                                domain = domain,
                                shortDefinition = def,
                                fullExplanation = "Imported from open software engineering token dataset (Kaggle / Hugging Face).",
                                contextNote = "Tokenized dataset keyword.",
                                codeSnippet = snippet,
                                codeLanguage = "bash",
                                usageNotes = "Imported token.",
                                relatedTerms = "",
                                sourceCitation = "Kaggle / Hugging Face Open Dataset",
                                datasetSource = "Kaggle / HF"
                            )
                        )
                    }
                }
            } else {
                // Parse CSV or newline-delimited lines: Term, Definition, Domain
                val lines = text.lines().map { it.trim() }.filter { it.isNotBlank() }
                for (line in lines) {
                    if (line.startsWith("#") || line.startsWith("//")) continue
                    val parts = line.split(",").map { it.trim() }
                    val termName = parts.getOrNull(0) ?: continue
                    if (termName.equals("term", ignoreCase = true) || termName.equals("name", ignoreCase = true)) continue
                    val def = parts.getOrNull(1)?.ifBlank { null } ?: "Technical keyword from open software dataset."
                    val domain = parts.getOrNull(2)?.ifBlank { null } ?: "Software Engineering"
                    val category = parts.getOrNull(3)?.ifBlank { null } ?: "Code Token"

                    parsedEntities.add(
                        TermEntity(
                            id = "hf_" + UUID.randomUUID().toString().take(8),
                            name = termName,
                            normalizedName = "$termName ${domain.lowercase()} kaggle huggingface",
                            category = category,
                            partOfSpeech = "Noun • Token",
                            domain = domain,
                            shortDefinition = def,
                            fullExplanation = "Extracted from open code token dataset on Kaggle / Hugging Face.",
                            contextNote = "Software engineering syntax token.",
                            codeSnippet = null,
                            codeLanguage = "bash",
                            usageNotes = "Tokenized keyword.",
                            relatedTerms = "",
                            sourceCitation = "Kaggle / Hugging Face Code Dataset",
                            datasetSource = "Kaggle / HF"
                        )
                    )
                }
            }

            if (parsedEntities.isNotEmpty()) {
                termDao.insertTerms(parsedEntities)
                Result.success(parsedEntities.size)
            } else {
                Result.failure(IllegalArgumentException("No valid terms could be parsed from input"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun recordSearchQuery(query: String) = withContext(Dispatchers.IO) {
        if (query.isNotBlank()) {
            termDao.insertSearchQuery(SearchHistoryEntity(query = query.trim()))
        }
    }
}
