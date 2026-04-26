package com.example.myapplication.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import java.util.UUID

enum class IssueStatus(val label: String) {
    REPORTED("Reported"),
    UNDER_REVIEW("Under Review"),
    ASSIGNED("Assigned"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved")
}

@Entity(tableName = "issues")
data class Issue(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val category: String,
    val latitude: Double,
    val longitude: Double,
    val state: String = "",
    val district: String = "",
    val imageUrl: String? = null,
    val priority: Int = 0,
    val votes: Int = 0,
    val votedUserIds: List<String> = emptyList(),
    val status: IssueStatus = IssueStatus.REPORTED,
    val userId: String,
    val createdAt: Long = System.currentTimeMillis()
)

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return value.joinToString(",")
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        return if (value.isEmpty()) emptyList() else value.split(",")
    }

    @TypeConverter
    fun fromStatus(status: IssueStatus): String {
        return status.name
    }

    @TypeConverter
    fun toStatus(value: String): IssueStatus {
        return IssueStatus.valueOf(value)
    }
}

data class Category(
    val id: String,
    val name: String
)

data class User(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val email: String,
    val phoneNumber: String = "",
    val bio: String = "",
    val profileImageUrl: String? = null,
    val role: String = "user",
    val latitude: Double = 12.8237,
    val longitude: Double = 80.0401,
    val state: String = "",
    val district: String = "",
    val aadhaarNumber: String = ""
)
