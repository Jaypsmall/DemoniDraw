package com.jaylizapp.demonidraw.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import com.jaylizapp.demonidraw.service.DemoniAccessibilityService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class ActionResult(val userMessage: String?) {
    SUCCESS(null),
    ROOT_REQUIRED("Este comando necesita acceso ROOT."),
    ACCESSIBILITY_REQUIRED("Activa el servicio de accesibilidad para esta acción."),
    ACTION_NOT_FOUND("No se encontró la aplicación o acción asociada."),
    FAILED("Android no pudo iniciar esta acción.")
}

object HybridEngine {

    private var rootAvailable: Boolean? = null
    private const val MUSIC_CATEGORY_ACTION = "android.intent.category.APP_MUSIC"
    private const val LEGACY_CAMERA_PACKAGE = "com.android.camera"
    private const val LEGACY_MUSIC_PACKAGE = "com.android.music"
    private const val LEGACY_APP_DETAILS_ACTION = "android.settings.APPLICATION_DETAILS_SETTINGS"
    private const val BATTERY_SAVER_ACTION = "android.settings.BATTERY_SAVER_SETTINGS"

    suspend fun isRootAvailable(): Boolean = withContext(Dispatchers.IO) {
        if (rootAvailable == true) {
            true
        } else {
            ShellUtils.executeCommand("id").also { rootAvailable = it }
        }
    }

    suspend fun executeAction(context: Context, action: String, isShellCommand: Boolean): ActionResult {
        val trimmedAction = action.trim()
        if (trimmedAction.isEmpty()) return ActionResult.ACTION_NOT_FOUND

        if (isShellCommand) {
            return executeShellAction(trimmedAction)
        }

        val packageCandidates = when {
            trimmedAction.startsWith("android.") -> emptyList()
            trimmedAction.startsWith("http://", ignoreCase = true) -> emptyList()
            trimmedAction.startsWith("https://", ignoreCase = true) -> emptyList()
            else -> buildList {
                add(trimmedAction)
                if (!trimmedAction.contains('.')) add("com.$trimmedAction")
            }
        }

        for (packageName in packageCandidates) {
            val launchIntent = try {
                context.packageManager.getLaunchIntentForPackage(packageName)
            } catch (e: Exception) {
                Log.w("HybridEngine", "Could not find launch activity", e)
                null
            }
            if (launchIntent != null) {
                val result = startActivity(context, launchIntent)
                if (result == ActionResult.SUCCESS) return result
            }
        }

        val intentCandidates = when (trimmedAction) {
            LEGACY_CAMERA_PACKAGE -> listOf(
                Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA),
                Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            )
            LEGACY_MUSIC_PACKAGE, MUSIC_CATEGORY_ACTION -> listOf(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MUSIC)
            )
            LEGACY_APP_DETAILS_ACTION -> listOf(Intent(Settings.ACTION_APPLICATION_SETTINGS))
            BATTERY_SAVER_ACTION -> listOf(
                Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS),
                Intent(Settings.ACTION_SETTINGS)
            )
            else -> when {
                trimmedAction.startsWith("android.") -> listOf(Intent(trimmedAction))
                trimmedAction.startsWith("http://", ignoreCase = true) || trimmedAction.startsWith("https://", ignoreCase = true) ->
                    listOf(Intent(Intent.ACTION_VIEW, Uri.parse(trimmedAction)))
                else -> emptyList()
            }
        }

        var lastResult = ActionResult.ACTION_NOT_FOUND
        for (intent in intentCandidates) {
            val result = startActivity(context, intent)
            if (result == ActionResult.SUCCESS) return result
            if (result == ActionResult.FAILED) lastResult = result
        }
        return lastResult
    }

    private suspend fun executeShellAction(action: String): ActionResult {
        val accessibilityService = DemoniAccessibilityService.getInstance()
        when {
            action.equals("home", ignoreCase = true) || action.contains("keyevent 3", ignoreCase = true) -> {
                if (accessibilityService == null) return ActionResult.ACCESSIBILITY_REQUIRED
                accessibilityService.performHome()
                return ActionResult.SUCCESS
            }
            action.equals("back", ignoreCase = true) || action.contains("keyevent 4", ignoreCase = true) -> {
                if (accessibilityService == null) return ActionResult.ACCESSIBILITY_REQUIRED
                accessibilityService.performBack()
                return ActionResult.SUCCESS
            }
            action.equals("recents", ignoreCase = true) || action.contains("keyevent 187", ignoreCase = true) -> {
                if (accessibilityService == null) return ActionResult.ACCESSIBILITY_REQUIRED
                accessibilityService.performRecents()
                return ActionResult.SUCCESS
            }
        }

        if (!isRootAvailable()) return ActionResult.ROOT_REQUIRED
        return try {
            if (withContext(Dispatchers.IO) { ShellUtils.executeCommand(action) }) {
                ActionResult.SUCCESS
            } else {
                ActionResult.FAILED
            }
        } catch (e: Exception) {
            Log.e("HybridEngine", "Root command failed", e)
            ActionResult.FAILED
        }
    }

    private fun startActivity(context: Context, intent: Intent): ActionResult = try {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        ActionResult.SUCCESS
    } catch (e: ActivityNotFoundException) {
        Log.w("HybridEngine", "No activity handles configured action", e)
        ActionResult.ACTION_NOT_FOUND
    } catch (e: Exception) {
        Log.e("HybridEngine", "Could not start configured action", e)
        ActionResult.FAILED
    }
}
