package com.homecon.app.data.remote

import com.homecon.app.model.HouseholdTask

// Contrato opcional para exportar tareas a Google Calendar solo si el usuario lo activa.
interface GoogleCalendarSyncAdapter {
    suspend fun upsertEvent(task: HouseholdTask): CloudResult<Unit>
    suspend fun deleteEvent(taskId: String): CloudResult<Unit>
}

// Implementacion segura por defecto sin acoplar SDK externo hasta activarlo.
class NoOpGoogleCalendarSyncAdapter : GoogleCalendarSyncAdapter {
    override suspend fun upsertEvent(task: HouseholdTask): CloudResult<Unit> =
        CloudResult.Success(Unit)

    override suspend fun deleteEvent(taskId: String): CloudResult<Unit> =
        CloudResult.Success(Unit)
}