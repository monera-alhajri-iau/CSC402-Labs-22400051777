package edu.iau.cshj.csc402.lab05courses.navigation


import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import sa.edu.iau.cshj.lab05.ui.CourseDetailRoute
import sa.edu.iau.cshj.lab05.ui.CourseListRoute
import sa.edu.iau.cshj.lab05.ui.HomeRoute

@Composable
fun CourseApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Home) {
        composable<Home> {
            HomeRoute(onCoursesClick = { navController.navigate(CourseList) })
        }
        composable<CourseList> {
            CourseListRoute(
                onCourseClick = { code ->
                    navController.navigate(CourseDetail(code)) // TODO 1
                }
            )
        }
        composable<CourseDetail> { backStackEntry ->
            val detail: CourseDetail = backStackEntry.toRoute() // TODO 2
            CourseDetailRoute(
                code = detail.code, // TODO 3
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
