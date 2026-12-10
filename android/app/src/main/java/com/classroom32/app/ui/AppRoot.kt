package com.classroom32.app.ui

import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.classroom32.app.AppContainer
import com.classroom32.app.core.common.SafeLog

fun Context.findFragmentActivity(): FragmentActivity? {
    var c: Context = this
    while (c is ContextWrapper) {
        if (c is FragmentActivity) return c
        c = c.baseContext
    }
    return null
}

private val mainRoutes = listOf("home", "planner", "classroom", "exams", "reports")
private val mainTitles = mapOf("home" to "Home", "planner" to "Planner", "classroom" to "Classroom", "exams" to "Exams", "reports" to "Reports")
private val mainGlyphs = mapOf("home" to "H", "planner" to "P", "classroom" to "C", "exams" to "E", "reports" to "R")

@Composable
fun AppRoot(c: AppContainer, activity: FragmentActivity) {
    val nav = rememberNavController()
    var ready by remember { mutableStateOf(false) }
    var fatal by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            c.repo.seedBundled()
            c.repo.recoverSessions()
            ready = true
        } catch (e: Exception) {
            // Never erase data on a failure. Show the problem and stop.
            SafeLog.e("Startup", "database or content failure", e)
            fatal = "The study database could not be opened (" + e.javaClass.simpleName + "). Your data was not changed."
        }
    }

    if (c.lock.locked) {
        LockScreen(c, activity)
    } else if (fatal != null) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            ErrorState(fatal ?: "") { activity.recreate() }
        }
    } else if (!ready) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(Modifier.semantics { contentDescription = "Loading" })
        }
    } else {
        Shell(c, nav)
    }
}

@Composable
fun LockScreen(c: AppContainer, activity: FragmentActivity) {
    var message by remember { mutableStateOf("") }
    val available = c.lock.isAvailable(activity)

    fun attempt() {
        c.lock.authenticate(activity, "Unlock Classroom 32") { ok ->
            if (ok) c.lock.unlock() else message = "Authentication was cancelled or failed."
        }
    }

    LaunchedEffect(Unit) {
        if (available) {
            attempt()
        } else {
            // No usable screen lock on this device. Never lock the user out of their own data.
            c.settings.lockEnabled = false
            c.lock.unlock()
        }
    }

    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Classroom 32 is locked")
        if (message.isNotEmpty()) Text(message)
        Button(onClick = { attempt() }) { Text("Unlock") }
        Button(onClick = {
            // Emergency path that never traps the user: turning the lock off needs authentication too.
            c.lock.authenticate(activity, "Turn off app lock") { ok ->
                if (ok) {
                    c.settings.lockEnabled = false
                    c.lock.unlock()
                }
            }
        }) { Text("Turn off app lock") }
    }
}

@Composable
private fun Shell(c: AppContainer, navHost: NavHostController) {
    val entry by navHost.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    Scaffold(
        bottomBar = {
            if (route in mainRoutes) {
                NavigationBar {
                    mainRoutes.forEach { r ->
                        NavigationBarItem(
                            selected = route == r,
                            onClick = {
                                navHost.navigate(r) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Text(mainGlyphs[r] ?: "") },
                            label = { Text(mainTitles[r] ?: r) }
                        )
                    }
                }
            }
        }
    ) { pad ->
        Box(Modifier.padding(pad)) {
            NavHost(navHost, startDestination = if (c.settings.onboarded) "home" else "welcome") {
                composable("welcome") { WelcomeScreen(navHost) }
                composable("pledge") { PledgeScreen(navHost) }
                composable("applock_setup") { AppLockSetupScreen(c, navHost) }
                composable("admission") { AdmissionScreen(c, navHost) }
                composable("diagnostic") { DiagnosticScreen(c, navHost) }
                composable("home") { HomeScreen(c, navHost) }
                composable("planner") { PlannerScreen(c, navHost) }
                composable("classroom") { ClassroomScreen() }
                composable("exams") { ExamsScreen(c, navHost) }
                composable("reports") { ReportsScreen(c) }
                composable("quiz/{id}") { QuizScreen(c, navHost, it.arguments?.getString("id") ?: "") }
                composable("results/{id}") { ResultsScreen(c, navHost, it.arguments?.getString("id") ?: "") }
                composable("study/{id}") { StudyScreen(c, navHost, it.arguments?.getString("id") ?: "") }
                composable("recall") { RecallScreen(c, navHost) }
                composable("teacher") { TeacherScreen(c) }
                composable("syllabus") { SyllabusScreen(c, navHost) }
                composable("mycontent") { MyContentScreen(c, navHost) }
                composable("settings") { SettingsScreen(c, navHost) }
                composable("privacy") { PrivacyScreen(c, navHost) }
                composable("ai_settings") { AiSettingsScreen(c, navHost) }
            }
        }
    }
}
