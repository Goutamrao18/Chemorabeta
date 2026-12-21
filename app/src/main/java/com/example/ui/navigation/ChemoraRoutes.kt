package com.example.ui.navigation

object ChemoraRoutes {
    const val HOME = "home"
    const val KNOW = "know"
    const val CHALLENGE = "challenge"
    const val PROGRESS = "progress"
    const val SETTINGS = "settings"
    const val QUIZ = "quiz/{level}"

    fun quizRoute(level: Int): String = "quiz/$level"
}
