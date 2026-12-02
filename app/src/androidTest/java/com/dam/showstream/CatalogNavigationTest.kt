package com.dam.showstream

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dam.showstream.domain.Show
import com.dam.showstream.ui.CatalogListContent
import org.junit.Rule
import org.junit.Test

/** Prueba UI aislada del servidor: comprueba un clic y su ruta real de Compose Navigation. */
class CatalogNavigationTest {
    @get:Rule val rule = createComposeRule()
    @Test fun clickOnShowNavigatesToDetail() {
        val sample = Show(1, "Under the Dome", emptyList(), null, null, null, null, null, null, null, null, null, null)
        rule.setContent {
            val nav = rememberNavController()
            NavHost(navController = nav, startDestination = "catalog") {
                composable("catalog") {
                    CatalogListContent(shows = listOf(sample), onSelect = { nav.navigate("detail/$it") })
                }
                composable("detail/{id}") { Text("Detalle de la serie") }
            }
        }
        rule.onNodeWithText("Under the Dome").performClick()
        rule.onNodeWithText("Detalle de la serie").assertIsDisplayed()
    }
}
