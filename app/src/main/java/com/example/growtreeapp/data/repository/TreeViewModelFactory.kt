package com.example.growtreeapp.data.repository

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.growtreeapp.data.model.TreeViewModel

// 1. 工厂类，持有我们要传入的仓库repo
class TreeViewModelFactory(private val treeRepository: TreeRepository): ViewModelProvider.Factory {

    // 2. 必须重写create方法，系统创建ViewModel时会调用这个方法
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // 3. 判断：当前要创建的是不是TreeViewModel
        if (modelClass.isAssignableFrom(TreeViewModel::class.java)) {
            // 4. 手动new ViewModel,把 treeRepository 传进去，强制类型转换返回
            return TreeViewModel(treeRepository) as T
        }
        // 5. 如果不是对应ViewModel，抛异常
        throw IllegalArgumentException("Unknown ViewModel class")
    }


}