package com.taskmanager.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.taskmanager.app.data.local.dao.AppSettingsDao
import com.taskmanager.app.data.local.dao.MonthlyCycleDao
import com.taskmanager.app.data.local.dao.SiteDao
import com.taskmanager.app.data.local.dao.TaskCompletionDao
import com.taskmanager.app.data.local.dao.TaskDefinitionDao
import com.taskmanager.app.data.local.entity.AppSettingsEntity
import com.taskmanager.app.data.local.entity.MonthlyCycleEntity
import com.taskmanager.app.data.local.entity.SiteEntity
import com.taskmanager.app.data.local.entity.TaskCompletionEntity
import com.taskmanager.app.data.local.entity.TaskDefinitionEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        SiteEntity::class,
        TaskDefinitionEntity::class,
        MonthlyCycleEntity::class,
        TaskCompletionEntity::class,
        AppSettingsEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class TaskManagerDatabase : RoomDatabase() {

    abstract fun siteDao(): SiteDao
    abstract fun taskDefinitionDao(): TaskDefinitionDao
    abstract fun monthlyCycleDao(): MonthlyCycleDao
    abstract fun taskCompletionDao(): TaskCompletionDao
    abstract fun appSettingsDao(): AppSettingsDao

    companion object {
        const val DATABASE_NAME = "task_manager.db"

        /**
         * Add future schema migrations here rather than falling back to destructive migration
         * so user sites and billing checklists are preserved across app updates.
         */
        val ALL_MIGRATIONS: Array<Migration> = emptyArray()

        fun build(context: Context): TaskManagerDatabase {
            lateinit var instance: TaskManagerDatabase
            instance = Room.databaseBuilder(
                context.applicationContext,
                TaskManagerDatabase::class.java,
                DATABASE_NAME
            )
                .addMigrations(*ALL_MIGRATIONS)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            seedDefaultsIfEmpty(instance)
                        }
                    }
                })
                .build()
            return instance
        }

        suspend fun seedDefaultsIfEmpty(database: TaskManagerDatabase) {
            if (database.taskDefinitionDao().countTasks() == 0) {
                database.taskDefinitionDao().insertTasks(DefaultDataSeeder.defaultTasks)
            }
        }

        fun deleteDatabaseFiles(context: Context) {
            context.deleteDatabase(DATABASE_NAME)
        }
    }
}
