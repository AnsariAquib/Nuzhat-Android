package com.aquib.nuzhat.core.memory

import com.aquib.nuzhat.data.models.Macro
import com.aquib.nuzhat.data.repository.MemoryRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProceduralMemory @Inject constructor(
    private val memoryRepository: MemoryRepository
) {
    suspend fun saveMacro(macro: Macro) {
        memoryRepository.saveMacro(macro)
    }

    suspend fun getMacro(name: String): Macro? {
        return memoryRepository.getMacroByName(name)
    }
}
