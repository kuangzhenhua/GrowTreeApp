package com.example.growtreeapp.data.repository

import com.example.growtreeapp.data.dao.TreeDao
import com.example.growtreeapp.data.entity.TreeEntity
import kotlinx.coroutines.flow.Flow

class TreeRepository(private val treeDao: TreeDao) {

    fun getTreeFlow(): Flow<TreeEntity?> = treeDao.getTreeData()

    suspend fun createDefaultTree() {
        val default = TreeEntity(
            water = 20,
            level = 1,
            progress = 0f,
            lastGenerateTime = System.currentTimeMillis()
        )
        treeDao.insertTree(default)
    }

    suspend fun saveTree(water: Int, level: Int, progress: Float) {
        treeDao.updateTree(water, level, progress, System.currentTimeMillis())
    }
}