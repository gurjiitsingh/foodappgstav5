package com.it10x.foodappgstav5_1.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.*
import androidx.navigation.compose.*
import com.it10x.foodappgstav5_1.com.ui.settings.PrinterRoleSelectionScreen
import com.it10x.foodappgstav5_1.data.PrinterPreferences
import com.it10x.foodappgstav5_1.data.PrinterRole
import com.it10x.foodappgstav5_1.printer.PrinterManager
import com.it10x.foodappgstav5_1.ui.orders.OrdersScreen
import com.it10x.foodappgstav5_1.ui.settings.*
import com.it10x.foodappgstav5_1.viewmodel.*
import com.it10x.foodappgstav5_1.ui.home.HomeScreen
@Composable
fun NavigationHost(
    navController: NavHostController,
    printerManager: PrinterManager,
    printerPreferences: PrinterPreferences,
    realtimeOrdersViewModel: RealtimeOrdersViewModel,
    paddingValues: PaddingValues = PaddingValues(),
    onSavePrinterSettings: () -> Unit = {}
) {

    val printerSettingsViewModel: PrinterSettingsViewModel = viewModel(
        factory = PrinterSettingsViewModelFactory(
            prefs = printerPreferences,
            printerManager = printerManager
        )
    )

    // Use a single OrdersViewModel for all orders screen
    val ordersViewModel: OrdersViewModel = viewModel(
        factory = OrdersViewModelFactory(printerManager)
    )

    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = Modifier.padding(paddingValues)
    ) {

        // ✅ HOME (POS DASHBOARD)
        composable("home") {
            HomeScreen(navController = navController)
        }

        composable("orders") {
            OrdersScreen(
                printerManager = printerManager,
                ordersViewModel = ordersViewModel,        // ✅ pass same instance
                realtimeOrdersViewModel = realtimeOrdersViewModel
            )
        }

        composable("products") { Text("Products Screen (empty for now)") }
        composable("categories") { Text("Categories Screen (empty for now)") }

        // --- Printer Settings ---
        composable("printer_role_selection") {
            PrinterRoleSelectionScreen(
                prefs = printerPreferences,
                onBillingClick = { navController.navigate("printer_settings/BILLING") },
                onKitchenClick = { navController.navigate("printer_settings/KITCHEN") }
            )
        }

        composable(
            "printer_settings/{role}",
            arguments = listOf(navArgument("role") { type = NavType.StringType })
        ) { backStackEntry ->
            val role = PrinterRole.valueOf(backStackEntry.arguments!!.getString("role")!!)
            PrinterSettingsScreen(
                viewModel = printerSettingsViewModel,
                prefs = printerPreferences,
                role = role,
                onSave = {
                    onSavePrinterSettings()
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() },
                onBluetoothSelected = { navController.navigate("bluetooth_devices/${role.name}") },
                onUSBSelected = { navController.navigate("usb_devices/${role.name}") },
                onLanSelected = { navController.navigate("lan_printer_settings/${role.name}") }
            )
        }

        composable("lan_printer_settings/{role}") { backStackEntry ->
            val role = PrinterRole.valueOf(backStackEntry.arguments!!.getString("role")!!)
            LanPrinterSettingsScreen(
                viewModel = printerSettingsViewModel,
                role = role,
                onBack = { navController.popBackStack() }
            )
        }

        composable("bluetooth_devices/{role}") {
            BluetoothDeviceScreen(role = PrinterRole.valueOf(it.arguments!!.getString("role")!!))
        }

        composable("usb_devices/{role}") {
            USBPrinterScreen(role = PrinterRole.valueOf(it.arguments!!.getString("role")!!))
        }
    }
}
