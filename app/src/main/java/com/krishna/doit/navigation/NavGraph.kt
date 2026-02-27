package com.krishna.doit.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.krishna.doit.ui.addtask.AddEditTaskScreen
import com.krishna.doit.ui.tasklist.TaskListScreen

object Destinations {
    const val TASK_LIST = "task_list"
    const val ADD_EDIT_TASK = "add_edit_task"
}

@Composable
fun DoItNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Destinations.TASK_LIST,
    ) {
        composable(Destinations.TASK_LIST) {
            TaskListScreen(
                onAddTask = {
                    navController.navigate("${Destinations.ADD_EDIT_TASK}/-1")
                },
                onEditTask = { taskId ->
                    navController.navigate("${Destinations.ADD_EDIT_TASK}/$taskId")
                },
            )
        }
        composable(
            route = "${Destinations.ADD_EDIT_TASK}/{taskId}",
            arguments = listOf(
                navArgument("taskId") { type = NavType.LongType },
            ),
        ) {
            AddEditTaskScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}
