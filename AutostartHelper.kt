package com.dynamicisland.app.util

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build

/**
 * У Xiaomi, Huawei, Oppo, Vivo, Samsung и др. есть собственные «менеджеры автозапуска»,
 * которые убивают фоновые процессы независимо от настроек Android. Разрешить автозапуск
 * можно только вручную — здесь мы лишь открываем нужный экран.
 */
object AutostartHelper {

    data class Hint(val vendor: String, val text: String)

    private val manufacturer: String get() = Build.MANUFACTURER.lowercase()

    fun hint(): Hint? = when {
        manufacturer.contains("xiaomi") || manufacturer.contains("redmi") || manufacturer.contains("poco") ->
            Hint("Xiaomi / Redmi / POCO",
                "Безопасность → Разрешения → Автозапуск → включите Dynamic Island. " +
                    "Затем в настройках приложения выберите «Экономия энергии» → «Нет ограничений», " +
                    "а в «Недавних» закрепите приложение (замок).")
        manufacturer.contains("huawei") || manufacturer.contains("honor") ->
            Hint("Huawei / Honor",
                "Настройки → Приложения → Запуск приложений → Dynamic Island → «Управлять вручную» " +
                    "и включите все три переключателя (автозапуск, косвенный запуск, работа в фоне).")
        manufacturer.contains("samsung") ->
            Hint("Samsung",
                "Настройки → Обслуживание устройства → Батарея → Фоновые ограничения → " +
                    "уберите Dynamic Island из «Спящих» и «Глубоко спящих» приложений, " +
                    "добавьте в «Никогда не спящие».")
        manufacturer.contains("oppo") || manufacturer.contains("realme") || manufacturer.contains("oneplus") ->
            Hint("Oppo / Realme / OnePlus",
                "Настройки → Приложения → Автозапуск → включите Dynamic Island. " +
                    "В настройках батареи разрешите работу в фоне.")
        manufacturer.contains("vivo") || manufacturer.contains("iqoo") ->
            Hint("Vivo / iQOO",
                "i Менеджер → Менеджер приложений → Автозапуск → включите Dynamic Island. " +
                    "В настройках батареи разрешите высокое фоновое энергопотребление.")
        else -> null
    }

    private val candidates = listOf(
        // Xiaomi
        "com.miui.securitycenter" to "com.miui.permcenter.autostart.AutoStartManagementActivity",
        // Huawei / Honor
        "com.huawei.systemmanager" to "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity",
        "com.huawei.systemmanager" to "com.huawei.systemmanager.optimize.process.ProtectActivity",
        // Oppo / Realme
        "com.coloros.safecenter" to "com.coloros.safecenter.permission.startup.StartupAppListActivity",
        "com.oppo.safe" to "com.oppo.safe.permission.startup.StartupAppListActivity",
        // Vivo
        "com.vivo.permissionmanager" to "com.vivo.permissionmanager.activity.BgStartUpManagerActivity",
        "com.iqoo.secure" to "com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity",
        // Samsung
        "com.samsung.android.lool" to "com.samsung.android.sm.battery.ui.BatteryActivity",
        "com.samsung.android.sm_cn" to "com.samsung.android.sm.ui.battery.BatteryActivity"
    )

    /** Пытаемся открыть экран автозапуска производителя; иначе — страницу приложения. */
    fun open(ctx: Context) {
        for ((pkg, cls) in candidates) {
            try {
                val intent = Intent().setComponent(ComponentName(pkg, cls))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                ctx.startActivity(intent)
                return
            } catch (_: Exception) {
                // этот вариант не подошёл — пробуем следующий
            }
        }
        try {
            ctx.startActivity(PermissionUtils.appDetailsIntent(ctx))
        } catch (_: Exception) {
        }
    }
}
