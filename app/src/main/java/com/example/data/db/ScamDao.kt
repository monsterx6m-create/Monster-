package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScamDao {
    @Query("SELECT * FROM scan_history ORDER BY timestamp DESC LIMIT 50")
    fun getAllScanHistory(): Flow<List<ScanHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScanHistory(scan: ScanHistoryEntity)

    @Query("DELETE FROM scan_history")
    suspend fun clearScanHistory()

    @Query("SELECT * FROM community_scams ORDER BY timestamp DESC")
    fun getAllCommunityScams(): Flow<List<CommunityScamEntity>>

    @Query("SELECT * FROM community_scams WHERE target LIKE '%' || :query || '%' OR scamType LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchCommunityScams(query: String): Flow<List<CommunityScamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunityScam(scam: CommunityScamEntity)

    @Query("SELECT COUNT(*) FROM scan_history WHERE riskLevel = 'DANGEROUS' OR riskLevel = 'SUSPICIOUS'")
    fun getBlockedThreatsCount(): Flow<Int>
}
