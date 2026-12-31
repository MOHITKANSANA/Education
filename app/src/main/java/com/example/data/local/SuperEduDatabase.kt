package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        BatchEntity::class,
        LectureEntity::class,
        VideoProgressEntity::class,
        CurrentAffairEntity::class,
        QuestionEntity::class,
        LectureNoteEntity::class,
        VocabCardEntity::class,
        ChatMessageEntity::class,
        StudyStatEntity::class,
        MainsAnswerEntity::class,
        CustomTrackItemEntity::class,
        PdfResourceEntity::class,
        OmrTestEntity::class,
        NotificationEntity::class,
        RajasthanSlideEntity::class,
        MainsScorecardEntity::class,
        CourseEnrollmentEntity::class,
        CourseDoubtEntity::class,
        TestSeriesEntity::class,
        SeriesTestEntity::class,
        SeriesQuestionEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class SuperEduDatabase : RoomDatabase() {
    abstract fun dao(): SuperEduDao

    companion object {
        @Volatile
        private var INSTANCE: SuperEduDatabase? = null

        fun getInstance(context: Context): SuperEduDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SuperEduDatabase::class.java,
                    "superedu_promax.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
