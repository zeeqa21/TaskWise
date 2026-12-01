package com.example.taskwise

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray

class TasksActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task)

        val tasksContainer =
            findViewById<LinearLayout>(R.id.llTasksContainer)

        val taskCount =
            findViewById<TextView>(R.id.tvTaskCount)

        val preferences = getSharedPreferences(
            "TaskWiseData",
            MODE_PRIVATE
        )

        val savedTasks = preferences.getString("tasks", "[]")
        val taskArray = JSONArray(savedTasks)

        taskCount.text = "Your Saved Tasks (${taskArray.length()})"

        if (taskArray.length() == 0) {

            val emptyMessage = TextView(this).apply {
                text = "No tasks saved yet.\nGo to Planner to add your first task!"
                textSize = 15f
                setTextColor(Color.LTGRAY)
                gravity = Gravity.CENTER
                setPadding(24, 48, 24, 48)
            }

            tasksContainer.addView(emptyMessage)

        } else {

            for (i in 0 until taskArray.length()) {

                val task = taskArray.getJSONObject(i)

                val name = task.getString("name")
                val subject = task.getString("subject")
                val category = task.getString("category")
                val difficulty = task.getString("difficulty")
                val hours = task.getDouble("hours")

                val taskCard = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(20, 20, 20, 20)
                    setBackgroundColor(Color.rgb(35, 36, 52))
                }

                val title = TextView(this).apply {
                    text = name
                    textSize = 18f
                    setTextColor(Color.rgb(185, 165, 255))
                    setTypeface(null, Typeface.BOLD)
                }

                val details = TextView(this).apply {
                    text = """
                        Subject: $subject
                        Category: $category
                        Difficulty: $difficulty
                        Estimated Hours: $hours hours
                    """.trimIndent()

                    textSize = 14f
                    setTextColor(Color.WHITE)
                    setLineSpacing(8f, 1f)
                }

                taskCard.addView(title)
                taskCard.addView(details)

                val cardParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )

                cardParams.bottomMargin = 16

                tasksContainer.addView(taskCard, cardParams)
            }
        }
    }
}
