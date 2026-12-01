package com.example.taskwise

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AboutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        val studentName =
            findViewById<TextView>(R.id.tvStudentName)

        val studentNumber =
            findViewById<TextView>(R.id.tvStudentNumber)

        val studentGroup =
            findViewById<TextView>(R.id.tvStudentGroup)

        val programme =
            findViewById<TextView>(R.id.tvProgramme)

        val github =
            findViewById<TextView>(R.id.tvGithub)

        studentName.text =
            "Student Name: Nurin Haziqah Binti Halmi"

        studentNumber.text =
            "Student ID: 2025477636"

        studentGroup.text =
            "Class/Group: 3B2"

        programme.text =
            "Programme Code: CS270"

        github.text =
            "GitHub Repository\nhttps://github.com/zeeqa21/TaskWise"

        github.setOnClickListener {
            val browserIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://github.com/zeeqa21/TaskWise")
            )
            startActivity(browserIntent)
        }
    }
}
