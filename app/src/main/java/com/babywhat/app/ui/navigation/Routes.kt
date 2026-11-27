package com.babywhat.app.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

/** autoStart가 true면 화면에 들어오자마자 녹음을 시작한다 (홈의 "울음 분석 시작" 버튼). */
@Serializable
data class CryRoute(val autoStart: Boolean = false)

@Serializable
data object LogRoute

@Serializable
data object GuideRoute

@Serializable
data class ArticleRoute(val id: String)

@Serializable
data object VaccineRoute

@Serializable
data object MilestoneRoute

@Serializable
data object CryHistoryRoute

@Serializable
data object SettingsRoute

@Serializable
data object ChatRoute

@Serializable
data object MindCareRoute

@Serializable
data object SelfCheckRoute

@Serializable
data object BreathingRoute
