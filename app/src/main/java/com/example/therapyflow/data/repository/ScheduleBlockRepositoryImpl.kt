package com.example.therapyflow.data.repository

import com.example.therapyflow.data.dao.ScheduleBlockDao
import com.example.therapyflow.data.entity.ScheduleBlockEntity
import com.example.therapyflow.domain.model.ScheduleBlock
import com.example.therapyflow.domain.repository.ScheduleBlockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ScheduleBlockRepositoryImpl(
    private val scheduleBlockDao: ScheduleBlockDao
) : ScheduleBlockRepository {
    override fun observeByPsychologistAndDate(psychologistId: Long, date: Long): Flow<List<ScheduleBlock>> {
        return scheduleBlockDao.observeByPsychologistAndDate(psychologistId, date).map { blocks ->
            blocks.map { it.toDomain() }
        }
    }

    override suspend fun findByPsychologistAndDate(psychologistId: Long, date: Long): List<ScheduleBlock> {
        return scheduleBlockDao.findByPsychologistAndDate(psychologistId, date).map { it.toDomain() }
    }

    override suspend fun save(block: ScheduleBlock): Long {
        return scheduleBlockDao.insert(block.toEntity())
    }

    override suspend fun delete(block: ScheduleBlock) {
        scheduleBlockDao.delete(block.toEntity())
    }

    private fun ScheduleBlock.toEntity(): ScheduleBlockEntity {
        return ScheduleBlockEntity(
            id = id,
            psychologistId = psychologistId,
            date = date,
            startMinute = startMinute,
            endMinute = endMinute,
            reason = reason
        )
    }
}
