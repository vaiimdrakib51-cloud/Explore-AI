package com.cyberaccount.ai.navigation

enum class CyberRoute(val route: String, val navLabel: String) {
    HOME("home", "HOME"),
    WEBSITE("website", "WEBSITE"),
    AUTOMATION("automation", "AUTOMATION"),
    HISTORY("history", "HISTORY"),
    SETTINGS("settings", "SETTINGS"),
    MANUAL_OTP("manual_otp", "OTP");

    companion object {
        val bottomNavItems = listOf(HOME, WEBSITE, AUTOMATION, HISTORY, SETTINGS)
    }
}
