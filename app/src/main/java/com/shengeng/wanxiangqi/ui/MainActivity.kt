package com.shengeng.wanxiangqi.ui

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.shengeng.wanxiangqi.R
import com.shengeng.wanxiangqi.input.ShizukuShell

/**
 * 主界面只做状态检查与启停说明：
 * 1) Shizuku 是否运行（无线调试配对启动） 2) 是否已授权本应用。
 * 真正的自动循环在校准坐标、授权截屏后由悬浮窗控制启停，
 * 结算界面识别后自动停止，不自动连开下一局。
 */
class MainActivity : AppCompatActivity() {

    private lateinit var statusView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        statusView = findViewById(R.id.status)
        findViewById<Button>(R.id.request_permission).setOnClickListener {
            ShizukuShell.requestPermission(REQUEST_CODE)
            refreshStatus()
        }
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun refreshStatus() {
        statusView.text = when {
            !ShizukuShell.isRunning() ->
                "Shizuku 未运行：请先按 docs/shizuku-wireless.md 用无线调试配对启动。"
            !ShizukuShell.hasPermission() ->
                "Shizuku 已运行，但尚未授权本应用：点下方按钮授权。"
            else ->
                "Shizuku 已授权。校准坐标后，进入对局即可开始自动游玩（见 README）。"
        }
    }

    companion object {
        private const val REQUEST_CODE = 1001
    }
}
