package com.example.taskwise

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray

class StudyActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_study)

        val availableHoursInput =
            findViewById<EditText>(R.id.etAvailableHours)

        val generateButton =
            findViewById<Button>(R.id.btnGeneratePlan)

        val resultsContainer =
            findViewById<LinearLayout>(R.id.llStudyResults)

        generateButton.setOnClickListener {

            val availableHours =
                availableHoursInput.text.toString().toDoubleOrNull()

            if (availableHours == null ||
                availableHours <= 0 ||
                availableHours > 24
            ) {
                availableHoursInput.error =
                    "Enter hours between 0 and 24"
                return@setOnClickListener
            }

            val preferences = getSharedPreferences(
                "TaskWiseData",
                MODE_PRIVATE
            )

            val savedTasks =
                preferences.getString("tasks", "[]")

            val taskArray = JSONArray(savedTasks)

            if (taskArray.length() == 0) {
                Toast.makeText(
                    this,
                    "Please save tasks in Academic Planner first.",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            resultsContainer.removeAllViews()

            val weights = mapOf(
                "Easy" to 1.0,
                "Medium" to 2.0,
                "Hard" to 3.0
            )

            val taskWeights = mutableListOf<Double>()

            for (i in 0 until taskArray.length()) {
                val task = taskArray.getJSONObject(i)
                val difficulty = task.getString("difficulty")

                val weight = weights[difficulty] ?: 1.0
                taskWeights.add(weight)
            }

            val totalWeight = taskWeights.sum()

            var remainingHours = availableHours

            for (i in 0 until taskArray.length()) {

                val task = taskArray.getJSONObject(i)

                val name = task.getString("name")
                val subject = task.getString("subject")
                val difficulty = task.getString("difficulty")

                val allocatedHours = if (i == taskArray.length() - 1) {
                    remainingHours
                } else {
                    val allocation =
                        availableHours * taskWeights[i] / totalWeight

                    val rounded = Math.round(allocation * 100) / 100.0

                    minOf(rounded, remainingHours)
                }

                remainingHours -= allocatedHours

                val taskCard = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(20, 20, 20, 20)
                    setBackgroundColor(Color.rgb(35, 36, 52))
                }

                val taskTitle = TextView(this).apply {
                    text = name
                    textSize = 18f
                    setTextColor(Color.rgb(185, 165, 255))
                    setTypeface(null, Typeface.BOLD)
                }

                val taskDetails = TextView(this).apply {
                    text = """
                        Subject: $subject
                        Difficulty: $difficulty
                        Recommended Study Time: $allocatedHours hours
                    """.trimIndent()

                    textSize = 14f
                    setTextColor(Color.WHITE)
                    setPadding(0, 12, 0, 0)
                    setLineSpacing(6f, 1f)
                }

                taskCard.addView(taskTitle)
                taskCard.addView(taskDetails)

                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )

                params.bottomMargin = 16

                resultsContainer.addView(taskCard, params)
            }

            Toast.makeText(
                this,
                "Study plan generated successfully!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
