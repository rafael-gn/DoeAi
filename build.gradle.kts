// Arquivo de build do projeto inteiro: só declara os plugins usados no módulo "app"
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.kotlin.serialization) apply false   // JSON da API do Mapa
    alias(libs.plugins.google.services) apply false        // lê o google-services.json (Firebase)
}
