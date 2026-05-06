package com.vkr.diary.data
import androidx.room.Entity
import androidx.room.PrimaryKey
import android.os.Parcelable
import kotlinx.parcelize.Parcelize
@Parcelize
@Entity(tableName = "health_records")
data class HealthRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val mood_level: Int,
    val activity_score: Int,
    val sleep_hours: Int,
    val symptoms: String,
    val note: String
) : Parcelable