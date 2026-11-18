package com.securex.core.data.history

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "url_history")
data class UrlHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val host: String,
    val checkedAtMillis: Long,
    val verdict: String,
    val confidence: String,
    val engineKind: String,
    val engineVersion: String,
    val policyVersion: String
)

@Dao
interface UrlHistoryDao {
    @Query("SELECT * FROM url_history ORDER BY id DESC LIMIT 100")
    fun observe(): Flow<List<UrlHistoryEntity>>

    @Insert suspend fun insert(entry: UrlHistoryEntity)

    @Query(
        "DELETE FROM url_history WHERE id NOT IN (SELECT id FROM url_history ORDER BY id DESC LIMIT 100)"
    )
    suspend fun trim()

    @Query("DELETE FROM url_history")
    suspend fun clear()
}

@Database(entities = [UrlHistoryEntity::class], version = 1, exportSchema = true)
abstract class UrlHistoryDatabase : RoomDatabase() {
    abstract fun historyDao(): UrlHistoryDao
}
