
package jp.co.human.localnote

import androidx.room3.*

@Dao
interface UserDao {

    @Query("SELECT COUNT(*) FROM users")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(user: User): Long

    @Query("SELECT * FROM users WHERE loginId =  :id LIMIT 1")
    suspend fun findById(id: String):User?
}
