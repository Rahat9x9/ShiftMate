package com.rahatgul.shiftmate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rahatgul.shiftmate.data.model.UserRole
import com.rahatgul.shiftmate.ui.checkin.CheckInScreen
import com.rahatgul.shiftmate.ui.dashboard.DashboardScreen
import com.rahatgul.shiftmate.ui.incident.IncidentReportScreen
import com.rahatgul.shiftmate.ui.login.LoginScreen
import com.rahatgul.shiftmate.ui.manager.ManagerScreen
import com.rahatgul.shiftmate.ui.patrol.PatrolScreen
import com.rahatgul.shiftmate.ui.safety.SafetyScreen
import com.rahatgul.shiftmate.ui.shifts.ShiftsScreen
import com.rahatgul.shiftmate.ui.theme.ShiftMateTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single-Activity app. All screens are Compose destinations; the
 * signed-in user's role decides the home destination after login.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ShiftMateTheme {
                ShiftMateNavHost()
            }
        }
    }
}

@Composable
fun ShiftMateNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login") {

        composable("login") {
            LoginScreen(onSignedIn = { user ->
                val home = if (user.role == UserRole.MANAGER) "manager" else "dashboard"
                navController.navigate(home) {
                    popUpTo("login") { inclusive = true }
                }
            })
        }

        composable("dashboard") {
            DashboardScreen(
                onCheckInClick = { shiftId ->
                    navController.navigate("checkin/$shiftId")
                },
                onReportIncidentClick = { shiftId ->
                    navController.navigate("incident/$shiftId")
                },
                onViewAllShiftsClick = { navController.navigate("shifts") }
            )
        }

        composable("shifts") { ShiftsScreen() }

        composable(
            route = "checkin/{shiftId}",
            arguments = listOf(navArgument("shiftId") { type = NavType.StringType })
        ) {
            // isCheckOut is derived from the shift status in a full build;
            // the screen/ViewModel already support both flows.
            CheckInScreen(
                isCheckOut = false,
                onDone = { navController.popBackStack() }
            )
        }

        composable(
            route = "incident/{shiftId}",
            arguments = listOf(navArgument("shiftId") { type = NavType.StringType })
        ) {
            IncidentReportScreen(
                onTakePhotoClick = { /* launch camera intent, pass path to VM */ },
                onDone = { navController.popBackStack() }
            )
        }

        composable("manager") { ManagerScreen() }

        // Lone-worker safety: welfare checks + SOS for the active shift.
        composable(
            route = "safety/{shiftId}/{siteName}",
            arguments = listOf(
                navArgument("shiftId") { type = NavType.StringType },
                navArgument("siteName") { type = NavType.StringType }
            )
        ) { SafetyScreen() }

        // QR/NFC patrol checkpoints for the active shift/site.
        composable(
            route = "patrol/{shiftId}/{siteName}",
            arguments = listOf(
                navArgument("shiftId") { type = NavType.StringType },
                navArgument("siteName") { type = NavType.StringType }
            )
        ) {
            PatrolScreen(
                onScanQrClick = { /* launch CameraX + ML Kit scanner */ }
            )
        }
    }
}
