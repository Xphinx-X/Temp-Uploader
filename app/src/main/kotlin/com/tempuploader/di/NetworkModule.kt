package com.tempuploader.di

import android.content.Context
import androidx.room.Room
import com.tempuploader.data.local.AppDatabase
import com.tempuploader.data.local.UploadHistoryDao
import com.tempuploader.data.remote.BuzzheavierUploader
import com.tempuploader.data.remote.CatboxUploader
import com.tempuploader.data.remote.FileUploader
import com.tempuploader.data.remote.GofileUploader
import com.tempuploader.data.remote.TempShUploader
import com.tempuploader.data.remote.TmpfilesUploader
import com.tempuploader.data.remote.VikingFileUploader
import com.tempuploader.data.remote.WaifuvaultUploader
import com.tempuploader.data.repository.UploadRepositoryImpl
import com.tempuploader.domain.model.Host
import com.tempuploader.domain.repository.UploadRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideHttpClient(): HttpClient {
        return HttpClient(OkHttp) {
            expectSuccess = false
            engine {
                config {
                    connectTimeout(30, TimeUnit.SECONDS)
                    // Large uploads can spend a while streaming and waiting for the
                    // host to process and respond; these are per-operation stalls.
                    readTimeout(300, TimeUnit.SECONDS)
                    writeTimeout(300, TimeUnit.SECONDS)
                }
            }
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    encodeDefaults = false
                })
            }
        }
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "upload_history.db"
        ).addMigrations(AppDatabase.MIGRATION_1_2).build()
    }

    @Provides
    @Singleton
    fun provideUploadHistoryDao(database: AppDatabase): UploadHistoryDao {
        return database.uploadHistoryDao()
    }

    @Provides
    @Singleton
    fun provideGofileUploader(client: HttpClient): FileUploader = GofileUploader(client)

    @Provides
    @Singleton
    fun provideBuzzheavierUploader(client: HttpClient): FileUploader = BuzzheavierUploader(client)

    @Provides
    @Singleton
    fun provideCatboxUploader(client: HttpClient): FileUploader = CatboxUploader(client)

    @Provides
    @Singleton
    fun provideTmpfilesUploader(client: HttpClient): FileUploader = TmpfilesUploader(client)

    @Provides
    @Singleton
    fun provideWaifuvaultUploader(client: HttpClient): FileUploader = WaifuvaultUploader(client)

    @Provides
    @Singleton
    fun provideTempShUploader(client: HttpClient): FileUploader = TempShUploader(client)

    @Provides
    @Singleton
    fun provideVikingFileUploader(client: HttpClient): FileUploader = VikingFileUploader(client)

    @Provides
    @Singleton
    fun provideUploaders(
        gofile: GofileUploader,
        buzzheavier: BuzzheavierUploader,
        catbox: CatboxUploader,
        tmpfiles: TmpfilesUploader,
        waifuvault: WaifuvaultUploader,
        tempSh: TempShUploader,
        vikingFile: VikingFileUploader
    ): Map<Host, FileUploader> {
        return mapOf(
            Host.GOFILE to gofile,
            Host.BUZZHEAVIER to buzzheavier,
            Host.CATBOX to catbox,
            Host.TMPFILES to tmpfiles,
            Host.WAIFUVAULT to waifuvault,
            Host.TEMPSH to tempSh,
            Host.VIKINGFILE to vikingFile
        )
    }

    @Provides
    @Singleton
    fun provideUploadRepository(
        uploaders: Map<Host, @JvmSuppressWildcards FileUploader>,
        dao: UploadHistoryDao
    ): UploadRepository = UploadRepositoryImpl(uploaders, dao)
}
