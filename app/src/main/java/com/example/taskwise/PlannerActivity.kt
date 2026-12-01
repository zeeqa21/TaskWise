package com.example.taskwise

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject

class PlannerActivity : AppCompatActivity() {

    private fun createDarkSpinnerAdapter(
        items: Array<String>
    ): ArrayAdapter<String> {

        return object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            items
        ) {

            override fun getView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {

                val view = super.getView(position, convertView, parent)

                (view as TextView).setTextColor(Color.WHITE)

                return view
            }

            override fun getDropDownView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {

                val view = super.getDropDownView(
                    position, convertView, parent
                )

                (view as TextView).apply {
                    setTextColor(Color.WHITE)
                    setBackgroundColor(Color.rgb(35, 36, 52))
                    setPadding(24, 24, 24, 24)
                }

                return view
            }
        }.apply {
            setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_planner)

        val categorySpinner =
            findViewById<Spinner>(R.id.spCategory)

        val difficultySpinner =
            findViewById<Spinner>(R.id.spDifficulty)

        // Dropdown options
        val categories = arrayOf(
            "Select Category",
            "Assignment",
            "Quiz",
            "Test",
            "Presentation",
            "Project"
        )

        val difficulties = arrayOf(
            "Select Difficulty",
            "Easy",
            "Medium",
            "Hard"
        )

        // Set dropdown adapters
        categorySpinner.adapter =
            createDarkSpinnerAdapter(categories)

        difficultySpinner.adapter =
            createDarkSpinnerAdapter(difficulties)

        // Find input fields
        val taskName =
            findViewById<EditText>(R.id.etTaskName)

        val subject =
            findViewById<EditText>(R.id.etSubject)

        val hours =
            findViewById<EditText>(R.id.etHours)

        val saveButton =
            findViewById<Button>(R.id.btnSaveTask)

        // Save Task button
        saveButton.setOnClickListener {

            val name = taskName.text.toString().trim()
            val subjectName = subject.text.toString().trim()
            val studyHours =
                hours.text.toString().toDoubleOrNull()

            when {

                name.isEmpty() -> {
                    taskName.error = "Please enter task name"
                }

                subjectName.isEmpty() -> {
                    subject.error = "Please enter subject"
                }

                categorySpinner.selectedItemPosition == 0 -> {
                    Toast.makeText(
                        this,
                        "Please select a category",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                difficultySpinner.selectedItemPosition == 0 -> {
                    Toast.makeText(
                        this,
                        "Please select difficulty",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                studyHours == null ||
                        studyHours <= 0 ||
                        studyHours > 24 -> {

                    hours.error = "Enter hours between 0 and 24"
                }

                else -> {

                    val category =
                        categorySpinner.selectedItem.toString()

                    val difficulty =
                        difficultySpinner.selectedItem.toString()

                    // Local storage
                    val preferences = getSharedPreferences(
                        "TaskWiseData",
                        MODE_PRIVATE
                    )

                    val savedTasks = preferences.getString(
                        "tasks",
                        "[]"
                    )

                    val taskArray = JSONArray(savedTasks)

                    // Create task
                    val newTask = JSONObject().apply {
                        put("name", name)
                        put("subject", subjectName)
                        put("category", category)
                        put("difficulty", difficulty)
                        put("hours", studyHours)
                    }

                    taskArray.put(newTask)

                    // Save task
                    preferences.edit()
                        .putString("tasks", taskArray.toString())
                        .apply()

                    Toast.makeText(
                        this,
                        "Task saved successfully!",
                        Toast.LENGTH_SHORT
                    ).show()

                    // Clear form
                    taskName.text.clear()
                    subject.text.clear()
                    hours.text.clear()

                    categorySpinner.setSelection(0)
                    difficultySpinner.setSelection(0)
                }
            }
        }
    }
}
