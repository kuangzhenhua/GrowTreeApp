package com.example.growtreeapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_tree")
data class TreeEntity(
    @PrimaryKey
    val id: Int = 1,
    val water: Int,                // 当前水滴
    val level: Int,                // 树木等级
    val progress: Float,           // 成长进度 0~100
    val lastGenerateTime: Long     // 上次自动产水滴时间戳
)