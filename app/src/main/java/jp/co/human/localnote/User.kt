package jp.co.human.localnote

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val loginId: String,
    val password: String,
    val name: String
)