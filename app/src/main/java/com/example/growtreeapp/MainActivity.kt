package com.example.growtreeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.growtreeapp.data.database.AppDatabase
import com.example.growtreeapp.data.repository.TreeRepository
import com.example.growtreeapp.data.repository.TreeViewModelFactory
import com.example.growtreeapp.data.model.TreeViewModel
import com.example.growtreeapp.ui.theme.GrowTreeAppTheme

class MainActivity : ComponentActivity() {
    private lateinit var treeVM: TreeViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 初始化数据库、仓库、ViewModel
        val db = AppDatabase.getDatabase(this)
        val treeRepository = TreeRepository(db.treeDao())
        treeVM = ViewModelProvider(this, TreeViewModelFactory(treeRepository))[TreeViewModel::class.java]

        setContent {
            GrowTreeAppTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    GrowTreePage(
                        vm = treeVM,
                    )
                }
            }
        }
    }
}

@Composable
fun GrowTreePage(vm: TreeViewModel) {
    val treeData by vm.treeFlow.collectAsStateWithLifecycle(null)
    val showAdDialog by vm.showAdDialog.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize(), Alignment.Center) {
        treeData?.let { tree ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("树木等级：${tree.level}")
                Text("水滴数量：${tree.water}")
                LinearProgressIndicator(tree.progress / 100f, Modifier.size(240.dp,12.dp))
                Text("成长进度：${tree.progress.toInt()}%")
                Button({ vm.waterTree(tree) }) { Text("浇水 (-5水滴)") }
                Button({ vm.openAdDialog() }) { Text("看广告领100水滴") }
            }
        } ?: Text("初始化树木中...")

        // 广告弹窗代码不变
        if (showAdDialog && treeData != null) {
            AlertDialog(
                onDismissRequest = { vm.closeAdDialog() },
                title = { Text("广告奖励") },
                text = { Text("观看广告领取100水滴") },
                confirmButton = { Button({ vm.getAdReward(treeData!!) }) { Text("领取") } },
                dismissButton = { Button({ vm.closeAdDialog() }) { Text("取消") } }
            )
        }
    }
}