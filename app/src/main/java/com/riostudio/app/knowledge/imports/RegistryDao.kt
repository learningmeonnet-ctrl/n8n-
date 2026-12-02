package com.riostudio.app.knowledge.imports

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface RegistryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: RegistryEntryEntity)

    @Query("SELECT * FROM registry_entries WHERE entryId = :id")
    suspend fun getEntry(id: String): RegistryEntryEntity?

    @Query("SELECT * FROM registry_entries ORDER BY importedAtMs DESC")
    suspend fun getAllEntries(): List<RegistryEntryEntity>

    @Query("DELETE FROM registry_entries WHERE entryId = :id")
    suspend fun deleteEntry(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ImportReportEntity)

    @Query("SELECT * FROM import_reports WHERE itemId = :id")
    suspend fun getReport(id: String): ImportReportEntity?

    @Query("SELECT * FROM import_reports ORDER BY receivedAtMs DESC")
    suspend fun getAllReports(): List<ImportReportEntity>
}
