package com.example.taskwise

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray

class HistoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        val historyContainer =
            findViewById<LinearLayout>(R.id.llHistoryContainer)

        val historyCount =
            findViewById<TextView>(R.id.tvHistoryCount)

        val preferences = getSharedPreferences(
            "TaskWiseData",
            MODE_PRIVATE
        )

        val savedTasks = preferences.getString("tasks", "[]")
        val taskArray = JSONArray(savedTasks)

        historyCount.text =
            "Saved Records (${taskArray.length()})"

        if (taskArray.length() == 0) {

            val emptyMessage = TextView(this).apply {
                text = "No history available yet.\nYour saved tasks will appear here."
                textSize = 15f
                setTextColor(Color.LTGRAY)
                gravity = Gravity.CENTER
                setPadding(24, 48, 24, 48)
            }

            historyContainer.addView(emptyMessage)

        } else {

            for (i in taskArray.length() - 1 downTo 0) {

                val task = taskArray.getJSONObject(i)

                val name = task.getString("name")
                val subject = task.getString("subject")
                val category = task.getString("category")
                val difficulty = task.getString("difficulty")
                val hours = task.getDouble("hours")

                val historyCard = LinearLayout(this).apply {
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
                        Record: ${taskArray.length() - i}
                    """.trimIndent()

                    textSize = 14f
                    setTextColor(Color.WHITE)
                    setPadding(0, 12, 0, 0)
                    setLineSpacing(6f, 1f)
                }

                historyCard.addView(title)
                historyCard.addView(details)

                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )

                params.bottomMargin = 16

                historyContainer.addView(historyCard, params)
            }
        }
    }
}
