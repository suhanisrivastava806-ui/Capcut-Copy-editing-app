package com.example.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ProjectRepository(private val dao: ProjectDao) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
    private val adapter = moshi.adapter(VideoProject::class.java)

    val projects: Flow<List<VideoProject>> = dao.observeAllProjects().map { entities ->
        entities.mapNotNull { entity ->
            runCatching { adapter.fromJson(entity.payloadJson) }.getOrNull()
        }
    }

    suspend fun getProject(id: String): VideoProject? = withContext(Dispatchers.IO) {
        dao.getProjectById(id)?.let { entity ->
            runCatching { adapter.fromJson(entity.payloadJson) }.getOrNull()
        }
    }

    suspend fun saveProject(project: VideoProject) = withContext(Dispatchers.IO) {
        val updated = project.copy(updatedAtMs = System.currentTimeMillis())
        val json = adapter.toJson(updated)
        val thumb = updated.mainClips.firstOrNull()?.uriString
        dao.upsertProject(
            ProjectEntity(
                id = updated.id,
                title = updated.title,
                updatedAtMs = updated.updatedAtMs,
                durationMs = updated.totalDurationMs,
                aspectLabel = updated.aspectRatio.label,
                thumbnailUri = thumb,
                payloadJson = json
            )
        )
    }

    suspend fun deleteProject(id: String) = withContext(Dispatchers.IO) {
        dao.deleteProjectById(id)
    }
}
