package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.SearchHistoryEntity
import com.example.data.local.entity.TermEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TermDao {

    @Query("SELECT * FROM tech_terms ORDER BY name COLLATE NOCASE ASC")
    fun getAllTerms(): Flow<List<TermEntity>>

    @Query("SELECT * FROM tech_terms WHERE domain = :domain ORDER BY name COLLATE NOCASE ASC")
    fun getTermsByDomain(domain: String): Flow<List<TermEntity>>

    @Query("SELECT * FROM tech_terms WHERE datasetSource = :source ORDER BY name COLLATE NOCASE ASC")
    fun getTermsByDatasetSource(source: String): Flow<List<TermEntity>>

    @Query("""
        SELECT * FROM tech_terms 
        WHERE name LIKE '%' || :query || '%' 
           OR normalizedName LIKE '%' || :query || '%' 
           OR shortDefinition LIKE '%' || :query || '%'
           OR category LIKE '%' || :query || '%'
        ORDER BY 
            CASE 
                WHEN LOWER(name) = LOWER(:query) THEN 1
                WHEN LOWER(name) LIKE LOWER(:query) || '%' THEN 2
                WHEN LOWER(shortDefinition) LIKE '%' || LOWER(:query) || '%' THEN 3
                ELSE 4
            END,
            name COLLATE NOCASE ASC
    """)
    fun searchTerms(query: String): Flow<List<TermEntity>>

    @Query("""
        SELECT * FROM tech_terms 
        WHERE domain = :domain AND (
            name LIKE '%' || :query || '%' 
            OR normalizedName LIKE '%' || :query || '%' 
            OR shortDefinition LIKE '%' || :query || '%'
            OR category LIKE '%' || :query || '%'
        )
        ORDER BY 
            CASE 
                WHEN LOWER(name) = LOWER(:query) THEN 1
                WHEN LOWER(name) LIKE LOWER(:query) || '%' THEN 2
                ELSE 3
            END,
            name COLLATE NOCASE ASC
    """)
    fun searchTermsInDomain(query: String, domain: String): Flow<List<TermEntity>>

    @Query("""
        SELECT * FROM tech_terms 
        WHERE datasetSource = :source AND (
            name LIKE '%' || :query || '%' 
            OR normalizedName LIKE '%' || :query || '%' 
            OR shortDefinition LIKE '%' || :query || '%'
            OR category LIKE '%' || :query || '%'
        )
        ORDER BY 
            CASE 
                WHEN LOWER(name) = LOWER(:query) THEN 1
                WHEN LOWER(name) LIKE LOWER(:query) || '%' THEN 2
                ELSE 3
            END,
            name COLLATE NOCASE ASC
    """)
    fun searchTermsInDataset(query: String, source: String): Flow<List<TermEntity>>

    @Query("SELECT * FROM tech_terms WHERE isSaved = 1 ORDER BY name COLLATE NOCASE ASC")
    fun getSavedTerms(): Flow<List<TermEntity>>

    @Query("SELECT * FROM tech_terms WHERE isSaved = 1 AND domain = :domain ORDER BY name COLLATE NOCASE ASC")
    fun getSavedTermsByDomain(domain: String): Flow<List<TermEntity>>

    @Query("SELECT * FROM tech_terms WHERE lastViewedAt IS NOT NULL ORDER BY lastViewedAt DESC")
    fun getHistoryTerms(): Flow<List<TermEntity>>

    @Query("SELECT * FROM tech_terms WHERE id = :id LIMIT 1")
    suspend fun getTermById(id: String): TermEntity?

    @Query("SELECT * FROM tech_terms WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun getTermByName(name: String): TermEntity?

    @Query("SELECT COUNT(*) FROM tech_terms")
    suspend fun countTerms(): Int

    @Query("SELECT COUNT(*) FROM tech_terms WHERE datasetSource = :source")
    suspend fun countTermsByDataset(source: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTerms(terms: List<TermEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTerm(term: TermEntity)

    @Update
    suspend fun updateTerm(term: TermEntity)

    @Query("UPDATE tech_terms SET isSaved = :isSaved WHERE id = :id")
    suspend fun updateSavedStatus(id: String, isSaved: Boolean)

    @Query("UPDATE tech_terms SET lastViewedAt = :timestamp WHERE id = :id")
    suspend fun updateLastViewed(id: String, timestamp: Long)

    @Query("UPDATE tech_terms SET lastViewedAt = NULL WHERE id = :id")
    suspend fun removeFromHistory(id: String)

    @Query("UPDATE tech_terms SET lastViewedAt = NULL")
    suspend fun clearHistory()

    @Query("UPDATE tech_terms SET isSaved = 0")
    suspend fun clearAllSaved()

    @Query("DELETE FROM tech_terms WHERE datasetSource = :source")
    suspend fun deleteTermsByDataset(source: String)

    @Query("SELECT DISTINCT domain FROM tech_terms ORDER BY domain ASC")
    fun getAllDomains(): Flow<List<String>>

    @Query("SELECT DISTINCT datasetSource FROM tech_terms ORDER BY datasetSource ASC")
    fun getAllDatasetSources(): Flow<List<String>>

    // Search query history
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearchQuery(search: SearchHistoryEntity)

    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT 20")
    fun getRecentSearchQueries(): Flow<List<SearchHistoryEntity>>

    @Query("DELETE FROM search_history")
    suspend fun clearSearchQueries()
}
