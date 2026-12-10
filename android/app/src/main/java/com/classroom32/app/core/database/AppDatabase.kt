package com.classroom32.app.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Profile::class, ExamGoal::class, Subject::class, Topic::class, TopicPrerequisite::class,
        Commitment::class, AvailabilitySlot::class, Task::class, StudySession::class,
        Question::class, QuestionOption::class, Assessment::class, AssessmentQuestionSnapshot::class,
        AssessmentAnswer::class, RecallEvent::class, TopicMastery::class, ConsentRecord::class,
        AuditEvent::class, LearningResource::class, ReportSnapshot::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AppDao

    companion object {
        /**
         * No destructive fallback on purpose. If a future migration is missing or fails, Room throws
         * and the app shows an error instead of silently erasing the user's data.
         */
        fun build(ctx: Context): AppDatabase =
            Room.databaseBuilder(ctx.applicationContext, AppDatabase::class.java, "classroom32.db").build()
    }
}
