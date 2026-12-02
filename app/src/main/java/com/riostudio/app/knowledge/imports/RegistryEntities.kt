package com.riostudio.app.knowledge.imports

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "registry_entries")
data class RegistryEntryEntity(
    @PrimaryKey val entryId: String,
    @ColumnInfo(name = "type") val type: String,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "version") val version: Int,
    @ColumnInfo(name = "state") val state: String,
    @ColumnInfo(name = "manifest_json") val manifestJson: String?,
    @ColumnInfo(name = "source_uri") val sourceUri: String?,
    @ColumnInfo(name = "source_checksum") val sourceChecksum: String?,
    @ColumnInfo(name = "storage_path") val storagePath: String?,
    @ColumnInfo(name = "knowledge_only") val knowledgeOnly: Boolean,
    @ColumnInfo(name = "imported_at_ms") val importedAtMs: Long,
    @ColumnInfo(name = "updated_at_ms") val updatedAtMs: Long
)

@Entity(tableName = "import_reports")
data class ImportReportEntity(
    @PrimaryKey val itemId: String,
    @ColumnInfo(name = "display_name") val displayName: String,
    @ColumnInfo(name = "classification") val classification: String,
    @ColumnInfo(name = "approved") val approved: Boolean,
    @ColumnInfo(name = "installed") val installed: Boolean,
    @ColumnInfo(name = "report_json") val reportJson: String,
    @ColumnInfo(name = "received_at_ms") val receivedAtMs: Long
)
