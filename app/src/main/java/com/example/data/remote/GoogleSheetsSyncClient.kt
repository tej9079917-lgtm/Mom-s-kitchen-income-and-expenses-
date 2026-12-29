package com.example.data.remote

import com.example.data.local.AppDefaults
import com.example.data.local.CustomerBalanceEntity
import com.example.data.local.TransactionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.TimeUnit

data class SheetSyncPayload(
    val transactions: List<TransactionEntity>,
    val balances: List<CustomerBalanceEntity>
)

@Serializable
private data class SyncRequestDto(
    val action: String = "sync",
    val transactions: List<TransactionDto>,
    val balances: List<BalanceDto>
)

@Serializable
private data class TransactionDto(
    val id: Long,
    val type: String,
    val date: String,
    val product: String,
    val qty: Int,
    val amount: Double,
    val category: String? = null,
    val time: String? = null,
    val paymentMethod: String? = null,
    val updatedAt: Long? = null
)

@Serializable
private data class BalanceDto(
    val id: Long,
    val name: String,
    val date: String,
    val product: String,
    val qty: Int,
    val amount: Double,
    val status: String,
    val updatedAt: Long? = null
)

class GoogleSheetsSyncClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    suspend fun pullFromSheet(scriptUrl: String): Result<SheetSyncPayload> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url(scriptUrl)
                    .get()
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error("HTTP ${response.code}: Failed to fetch from Google Sheet")
                    }
                    val body = response.body?.string().orEmpty()
                    if (body.isBlank()) {
                        error("Empty response from Google Sheet")
                    }
                    val root = json.parseToJsonElement(body).jsonObject
                    val status = root["status"]?.jsonPrimitive?.contentOrNull
                    if (status != "success") {
                        error("Sheet returned status: ${status ?: "unknown"}")
                    }

                    val txList = parseTransactions(root["transactions"])
                    val balList = parseBalances(root["balances"])
                    SheetSyncPayload(transactions = txList, balances = balList)
                }
            }
        }

    suspend fun pushToSheet(
        scriptUrl: String,
        transactions: List<TransactionEntity>,
        balances: List<CustomerBalanceEntity>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val dto = SyncRequestDto(
                action = "sync",
                transactions = transactions.map {
                    TransactionDto(
                        id = it.id,
                        type = it.type,
                        date = it.date,
                        product = it.product,
                        qty = it.qty,
                        amount = it.amount,
                        category = it.category,
                        time = it.time,
                        paymentMethod = it.paymentMethod,
                        updatedAt = it.updatedAt
                    )
                },
                balances = balances.map {
                    BalanceDto(
                        id = it.id,
                        name = it.name,
                        date = it.date,
                        product = it.product,
                        qty = it.qty,
                        amount = it.amount,
                        status = it.status,
                        updatedAt = it.updatedAt
                    )
                }
            )
            val payloadString = json.encodeToString(dto)
            val mediaType = "text/plain;charset=utf-8".toMediaType()
            val request = Request.Builder()
                .url(scriptUrl)
                .post(payloadString.toRequestBody(mediaType))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful && response.code !in 300..399) {
                    error("HTTP ${response.code}: Failed to sync to Google Sheet")
                }
            }
        }
    }

    private fun parseTransactions(element: JsonElement?): List<TransactionEntity> {
        val array = element as? JsonArray ?: return emptyList()
        return array.mapIndexedNotNull { index, item ->
            val obj = item as? JsonObject ?: return@mapIndexedNotNull null
            val id = obj.longValue("id") ?: (System.currentTimeMillis() + index)
            val type = obj.stringValue("type").ifBlank { "sale" }
            val date = normalizeSheetDate(obj.stringValue("date"))
            val product = obj.stringValue("product")
            val qty = obj.intValue("qty")?.coerceAtLeast(1) ?: 1
            val amount = obj.doubleValue("amount") ?: 0.0
            val category = obj.stringValue("category").takeIf { it.isNotBlank() }
            val time = normalizeSheetTime(obj.stringValue("time"))
            val rawPayment = obj.stringValue("paymentMethod")
                .ifBlank { obj.stringValue("payment_method") }
                .takeIf { it.isNotBlank() }
            val paymentMethod = if (type == "sale") {
                rawPayment ?: AppDefaults.DEFAULT_PAYMENT_METHOD
            } else {
                null
            }
            val updatedAt = obj.longValue("updatedAt") ?: obj.longValue("updated_at") ?: 0L
            TransactionEntity(
                id = id,
                type = type,
                date = date,
                product = product,
                qty = qty,
                amount = amount,
                category = category,
                time = time,
                paymentMethod = paymentMethod,
                updatedAt = updatedAt
            )
        }
    }

    private fun parseBalances(element: JsonElement?): List<CustomerBalanceEntity> {
        val array = element as? JsonArray ?: return emptyList()
        return array.mapIndexedNotNull { index, item ->
            val obj = item as? JsonObject ?: return@mapIndexedNotNull null
            val id = obj.longValue("id") ?: (System.currentTimeMillis() + index)
            val name = obj.stringValue("name")
            val date = normalizeSheetDate(obj.stringValue("date"))
            val product = obj.stringValue("product")
            val qty = obj.intValue("qty")?.coerceAtLeast(1) ?: 1
            val amount = obj.doubleValue("amount") ?: 0.0
            val status = obj.stringValue("status").ifBlank { "Unpaid" }
            val updatedAt = obj.longValue("updatedAt") ?: obj.longValue("updated_at") ?: 0L
            CustomerBalanceEntity(
                id = id,
                name = name,
                date = date,
                product = product,
                qty = qty,
                amount = amount,
                status = status,
                updatedAt = updatedAt
            )
        }
    }

    private fun JsonObject.stringValue(key: String): String {
        val prim = this[key] as? JsonPrimitive ?: return ""
        return prim.contentOrNull?.trim() ?: ""
    }

    private fun JsonObject.longValue(key: String): Long? {
        val prim = this[key] as? JsonPrimitive ?: return null
        return prim.longOrNull ?: prim.doubleOrNull?.toLong() ?: prim.contentOrNull?.toLongOrNull()
    }

    private fun JsonObject.intValue(key: String): Int? {
        val prim = this[key] as? JsonPrimitive ?: return null
        return prim.intOrNull ?: prim.doubleOrNull?.toInt() ?: prim.contentOrNull?.toIntOrNull()
    }

    private fun JsonObject.doubleValue(key: String): Double? {
        val prim = this[key] as? JsonPrimitive ?: return null
        return prim.doubleOrNull ?: prim.contentOrNull?.toDoubleOrNull()
    }

    companion object {
        private val TIME_24H_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.US)

        fun todayString(): String = LocalDate.now().toString()

        fun currentTimeString(): String = LocalTime.now().format(TIME_24H_FORMATTER)

        fun currentDisplayDateTime(): String {
            val time = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a", Locale.US))
            return "${todayString()} • $time"
        }

        fun normalizeSheetTime(raw: String?): String? {
            if (raw.isNullOrBlank()) return null
            val trimmed = raw.trim()
            if (Regex("^\\d{2}:\\d{2}$").matches(trimmed)) {
                return trimmed
            }
            if (Regex("^\\d{1,2}:\\d{2}:\\d{2}$").matches(trimmed)) {
                return runCatching {
                    LocalTime.parse(trimmed).format(TIME_24H_FORMATTER)
                }.getOrNull()
            }
            runCatching {
                val instant = Instant.parse(trimmed)
                return instant.atZone(ZoneId.systemDefault()).toLocalTime().format(TIME_24H_FORMATTER)
            }
            runCatching {
                val zdt = ZonedDateTime.parse(trimmed)
                return zdt.withZoneSameInstant(ZoneId.systemDefault()).toLocalTime().format(TIME_24H_FORMATTER)
            }
            return trimmed.takeIf { it.length <= 12 }
        }

        fun normalizeSheetDate(raw: String?): String {
            if (raw.isNullOrBlank()) return todayString()
            val trimmed = raw.trim()
            if (Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(trimmed)) {
                return trimmed
            }
            runCatching {
                val instant = Instant.parse(trimmed)
                return instant.atZone(ZoneId.systemDefault()).toLocalDate().toString()
            }
            runCatching {
                val zdt = ZonedDateTime.parse(trimmed)
                return zdt.withZoneSameInstant(ZoneId.systemDefault()).toLocalDate().toString()
            }
            runCatching {
                return LocalDate.parse(trimmed.take(10)).toString()
            }
            return if (trimmed.length >= 10 && trimmed[4] == '-' && trimmed[7] == '-') {
                trimmed.take(10)
            } else {
                todayString()
            }
        }
    }
}
