package com.nova.money.network

/**
 * API integration boundary for a later phase.
 * No endpoint, API key, HTTP client, or network permission is configured in this build.
 * Implement these interfaces only after choosing and reviewing a trusted provider/backend.
 */
data class ExchangeRate(
    val baseCurrency: String,
    val quoteCurrency: String,
    val rate: Double,
    val updatedAtEpochMillis: Long
)

interface ExchangeRateProvider {
    suspend fun latest(baseCurrency: String, quoteCurrencies: List<String>): List<ExchangeRate>
}

data class BackupEnvelope(
    val schemaVersion: Int,
    val encryptedPayload: ByteArray,
    val createdAtEpochMillis: Long
)

interface CloudBackupProvider {
    suspend fun upload(envelope: BackupEnvelope): String
    suspend fun download(backupId: String): BackupEnvelope
}
