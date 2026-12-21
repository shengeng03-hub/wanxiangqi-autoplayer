package com.shengeng.wanxiangqi.input

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import kotlin.random.Random

/**
 * 通过 Shizuku 以 shell 身份执行 input 命令。
 * 前提：Shizuku 已用无线调试配对启动，且用户已授权本应用。
 * 未运行/未授权时抛 IllegalStateException，调用方必须停止自动化，不得盲点。
 */
object ShizukuShell {

    fun isRunning(): Boolean = try {
        Shizuku.pingBinder()
    } catch (e: Exception) {
        false
    }

    fun hasPermission(): Boolean =
        isRunning() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED

    fun requestPermission(requestCode: Int) {
        if (isRunning() && !hasPermission()) {
            Shizuku.requestPermission(requestCode)
        }
    }

    private fun exec(command: String) {
        check(hasPermission()) { "Shizuku 未运行或未授权，请先用无线调试配对启动 Shizuku 并授权本应用" }
        val process = newRemoteProcess(arrayOf("sh", "-c", command))
        val exit = process.waitFor()
        check(exit == 0) { "shell 命令失败($exit): $command" }
    }

    /**
     * Shizuku 13.x 把 newProcess 改成了 private（api 13.1.5 编译期不可见），
     * 方法本身还在，用反射调用；返回的 ShizukuRemoteProcess 继承 Process，
     * waitFor 语义不变。反射失败时抛 IllegalStateException 让调用方停自动化。
     */
    private fun newRemoteProcess(cmd: Array<String>): Process {
        try {
            val method = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            method.isAccessible = true
            val args: Array<Any?> = arrayOf(cmd, null, null)
            return method.invoke(null, *args) as Process
        } catch (e: Exception) {
            throw IllegalStateException("Shizuku 远程进程不可用（API 版本不兼容？）: ${e.message}", e)
        }
    }

    /** 点击，带 ±6px 随机抖动，避免每次落点完全一致。 */
    fun tap(x: Int, y: Int) {
        val jx = x + Random.nextInt(-6, 7)
        val jy = y + Random.nextInt(-6, 7)
        exec("input tap $jx $jy")
    }

    fun swipe(x1: Int, y1: Int, x2: Int, y2: Int, durationMs: Int = 350) {
        exec("input swipe $x1 $y1 $x2 $y2 $durationMs")
    }

    /** 拟人延迟：两次操作间隔随机 450–1100ms。 */
    fun humanDelay() {
        Thread.sleep(Random.nextLong(450, 1101))
    }
}
