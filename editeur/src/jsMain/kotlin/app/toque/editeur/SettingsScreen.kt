package app.toque.editeur

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.attributes.selected
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.Input
import org.jetbrains.compose.web.dom.Option
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Select
import org.jetbrains.compose.web.dom.Text

@Composable
fun SettingsScreen(app: AppState) {
    var settings by remember { mutableStateOf<WebSettings?>(null) }
    var loadError by remember { mutableStateOf("") }

    var ckEmail by remember { mutableStateOf("") }
    var ckPassword by remember { mutableStateOf("") }
    var ckRegion by remember { mutableStateOf("fr") }
    var ckBusy by remember { mutableStateOf(false) }
    var ckError by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        try {
            val s = Api.settings()
            settings = s
            ckEmail = s.cookidoo.email
            ckRegion = s.cookidoo.region.ifBlank { "fr" }
        } catch (e: Throwable) {
            loadError = e.message ?: ""
        }
    }

    Div({ classes(S.header) }) {
        H1({ classes(S.title) }) { Text(tr("Réglages")) }
        PillButton(tr("Mes recettes"), Icon.BACK, "ghost") { app.go("#/") }
    }

    if (loadError.isNotEmpty()) P({ classes(S.error) }) { Text(loadError) }
    val st = settings ?: run {
        if (loadError.isEmpty()) P({ classes(S.muted) }) { Text(tr("Chargement…")) }
        return
    }

    if (st.cookidoo.supported) {
        val ck = st.cookidoo
        Div({ classes(S.card) }) {
            Div({ classes(S.row); style { property("margin-bottom", "8px") } }) {
                Icon.Show(Icon.COOKIDOO, 24)
                H2({ style { property("margin", "0") } }) { Text(tr("Cookidoo")) }
            }
            if (ck.loggedIn) {
                Div({ classes(S.row); style { property("margin-top", "8px") } }) {
                    Chip(tr("Connecté : %s (%s)", ck.user, ck.region.uppercase()), "ok", Icon.CHECK)
                    Div({ classes(S.grow) }) {}
                    PillButton(tr("Déconnexion"), Icon.LOGOUT, "ghost", enabled = !ckBusy) {
                        ckBusy = true
                        ckError = ""
                        app.scope.launch {
                            try {
                                val updated = Api.cookidooLogout()
                                settings = settings?.copy(cookidoo = updated)
                            } catch (e: Throwable) {
                                ckError = e.message ?: tr("Erreur Cookidoo")
                            }
                            ckBusy = false
                        }
                    }
                }
            } else {
                P({ classes(S.muted) }) { Text(tr("Non connecté à Cookidoo")) }
                Div({ style { property("display", "grid"); property("gap", "12px"); property("margin-top", "12px") } }) {
                    if (ck.regions.isNotEmpty()) {
                        Field(tr("Région")) {
                            Select({
                                classes(S.input)
                                onChange { e -> e.value?.let { ckRegion = it } }
                            }) {
                                ck.regions.forEach { r ->
                                    Option(r.code, attrs = { if (r.code == ckRegion) selected() }) {
                                        Text(r.label)
                                    }
                                }
                            }
                        }
                    }
                    Field(tr("E-mail Cookidoo")) {
                        Input(InputType.Email) {
                            classes(S.input)
                            attr("autocomplete", "username")
                            value(ckEmail)
                            onInput { ckEmail = it.value; ckError = "" }
                        }
                    }
                    Field(tr("Mot de passe Cookidoo")) {
                        Input(InputType.Password) {
                            classes(S.input)
                            attr("autocomplete", "current-password")
                            value(ckPassword)
                            onInput { ckPassword = it.value; ckError = "" }
                        }
                    }
                }
                if (ckError.isNotEmpty()) P({ classes(S.error) }) { Text(ckError) }
                Div({ style { property("margin-top", "14px") } }) {
                    PillButton(
                        if (ckBusy) tr("Connexion à Cookidoo…") else tr("Se connecter"),
                        Icon.CHECK,
                        "primary",
                        enabled = ckEmail.isNotBlank() && ckPassword.isNotBlank() && !ckBusy,
                    ) {
                        ckBusy = true
                        ckError = ""
                        app.scope.launch {
                            try {
                                val updated = Api.cookidooLogin(ckEmail.trim(), ckPassword, ckRegion)
                                ckPassword = ""
                                settings = settings?.copy(cookidoo = updated)
                                app.message(tr("Connecté à Cookidoo : %s", updated.user))
                            } catch (e: Throwable) {
                                ckError = e.message ?: tr("Erreur Cookidoo")
                            }
                            ckBusy = false
                        }
                    }
                }
            }
        }
    }
}
