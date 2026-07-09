package com.example.growtreeapp.data.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.growtreeapp.data.entity.TreeEntity
import com.example.growtreeapp.data.repository.TreeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class TreeViewModel(private val treeRepository: TreeRepository): ViewModel() {
    // 标记自动水滴任务
    private var autoWaterJob: Job? = null

    // 在流监听链路中自动初始化，数据库无数据自动创建默认树
    val treeFlow: Flow<TreeEntity?>

    init {
        viewModelScope.launch {
            // 构造函数启动时，一次性查询数据库，初始化兜底
            val initData = treeRepository.getTreeFlow().firstOrNull()
            if (initData == null) {
                // 数据库无数据，插入默认树木
                treeRepository.createDefaultTree()
            }
        }
        // 监听数据变化，处理自动水滴
        treeFlow = treeRepository.getTreeFlow()
            .onEach { treeEntity ->
                treeEntity ?: return@onEach
                // 有有效数据，启动定时产水滴，避免重复创建任务
                if (autoWaterJob?.isActive != true) {
                    autoWaterJob?.cancel()
                    autoWaterJob = startAutoGenerateWater(treeEntity)
                }
            }
    }

    // 弹窗状态： 点击查看广告弹窗
    private val _showAdDialog = MutableStateFlow(false)
    val showAdDialog: StateFlow<Boolean> = _showAdDialog

    // 浇水逻辑：消耗5水滴，增加进度
    fun waterTree(tree: TreeEntity) {
        viewModelScope.launch {
            if (tree.water >= 5) {
                var newProgress = tree.progress + 5f
                var newLevel = tree.level
                if (newProgress >= 100f) {
                    newLevel += 1
                    newProgress = 0f
                }
                treeRepository.saveTree(
                    water = tree.water - 5,
                    level = newLevel,
                    progress = newProgress
                )
            }
        }
    }

    // 自动每30s + 10 水滴
    fun startAutoGenerateWater(tree: TreeEntity): Job {
        println("进入自动定时产水滴")
        return viewModelScope.launch {
            while (true) {
                delay(30000.milliseconds)
                // 每次读取最新数据再更新，不缓存旧对象
                treeRepository.getTreeFlow().firstOrNull()?.let { tree ->
                    treeRepository.saveTree(
                        tree.water + 10,
                        tree.level,
                        tree.progress
                    )
                }
            }
        }
    }

    // ViewModel销毁自动终止循环
    override fun onCleared() {
        super.onCleared()
        autoWaterJob?.cancel()
    }

    // 打开广告弹窗（后续接入Bigo广告调用）
    fun openAdDialog() {
        _showAdDialog.value = true
    }

    // 领取广告奖励 100水滴
    fun getAdReward(tree: TreeEntity) {
        viewModelScope.launch {
            treeRepository.saveTree(
                water = tree.water + 100,
                level = tree.level,
                progress = tree.progress
            )
            _showAdDialog.value = false
        }
    }

    fun closeAdDialog() {
        _showAdDialog.value = false
    }

}