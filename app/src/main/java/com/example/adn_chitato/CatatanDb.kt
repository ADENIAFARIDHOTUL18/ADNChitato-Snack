package com.example.adn_chitato

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

@Entity(tableName = "catatan")
data class Catatan(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val isi: String
)

@Dao
interface CatatanDao {
    @Query("SELECT * FROM catatan ORDER BY id DESC")
    fun semua(): List<Catatan>

    @Insert
    fun tambah(catatan: Catatan)

    @Delete
    fun hapus(catatan: Catatan)
}

@Database(entities = [Catatan::class], version = 1, exportSchema = false)
abstract class CatatanDb : RoomDatabase() {
    abstract fun dao(): CatatanDao

    companion object {
        @Volatile
        private var instance: CatatanDb? = null

        fun get(context: Context): CatatanDb = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, CatatanDb::class.java, "catatan.db"
            ).build().also { instance = it }
        }
    }
}
