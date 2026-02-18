package com.example.somethingapp.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Dashboard : Screen("dashboard")
    data object MembersList : Screen("members_list")
    data object MemberDetail : Screen("member_detail/{memberId}") {
        fun createRoute(memberId: Long) = "member_detail/$memberId"
    }
    data object AddEditMember : Screen("add_edit_member?memberId={memberId}") {
        fun createRoute(memberId: Long? = null) =
            if (memberId != null) "add_edit_member?memberId=$memberId"
            else "add_edit_member"
    }
    data object RecordPayment : Screen("record_payment/{memberId}") {
        fun createRoute(memberId: Long) = "record_payment/$memberId"
    }
    data object Plans : Screen("plans")
    data object Reports : Screen("reports")
    data object Settings : Screen("settings")
    data object Onboarding : Screen("onboarding")
}
