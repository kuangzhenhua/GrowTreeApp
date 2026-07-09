package com.example.growtreeapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.growtreeapp.data.entity.TreeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TreeDao {
    // 实时监听数据变化，返回Flow给ViewModel
    @Query("select * from user_tree where id = 1")
    fun getTreeData(): Flow<TreeEntity?>

    // 初始化插入默认数据
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTree(tree: TreeEntity)

    // 更新全部字段
    @Query("UPDATE user_tree SET water=:water,level=:level,progress=:progress,lastGenerateTime=:time WHERE id=1")
    suspend fun updateTree(water: Int, level: Int, progress: Float, time: Long)
}