package com.example.taskflow

import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class FocusActivity : AppCompatActivity() {

    private lateinit var tvFocusTimer: TextView
    private lateinit var tvFocusStatus: TextView
    private lateinit var btnStartFocus: Button
    private lateinit var btnPauseFocus: Button
    private lateinit var btnFinishFocus: Button

    private var countDownTimer: CountDownTimer? = null

    private var timeRemaining = 25 * 60 * 1000L
    private var isRunning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_focus)
        val selectedTaskTitle = intent.getStringExtra("task_title")

        val tvFocusTaskTitle = findViewById<TextView>(R.id.tvFocusTaskTitle)

        tvFocusTaskTitle.text = selectedTaskTitle ?: "No task selected"

        tvFocusTimer = findViewById(R.id.tvFocusTimer)
        tvFocusStatus = findViewById(R.id.tvFocusStatus)

        btnStartFocus = findViewById(R.id.btnStartFocus)
        btnPauseFocus = findViewById(R.id.btnPauseFocus)
        btnFinishFocus = findViewById(R.id.btnFinishFocus)

        updateTimerDisplay()

        btnStartFocus.setOnClickListener {
            startTimer()
        }

        btnPauseFocus.setOnClickListener {
            pauseTimer()
        }

        btnFinishFocus.setOnClickListener {
            finishSession()
        }
    }

    private fun startTimer() {

        if (isRunning) return

        isRunning = true

        tvFocusStatus.text = "Stay focused!"

        btnStartFocus.isEnabled = false
        btnPauseFocus.isEnabled = true
        btnPauseFocus.text = "Pause"
        btnFinishFocus.isEnabled = true

        countDownTimer = object : CountDownTimer(
            timeRemaining,
            1000
        ) {

            override fun onTick(millisUntilFinished: Long) {
                timeRemaining = millisUntilFinished
                updateTimerDisplay()
            }

            override fun onFinish() {
                timeRemaining = 0
                isRunning = false

                updateTimerDisplay()

                tvFocusStatus.text = "Focus session completed!"

                btnStartFocus.isEnabled = false
                btnPauseFocus.isEnabled = false
                btnFinishFocus.isEnabled = false
            }

        }.start()
    }

    private fun pauseTimer() {

        countDownTimer?.cancel()
        countDownTimer = null

        isRunning = false

        tvFocusStatus.text = "Session paused"

        btnStartFocus.isEnabled = true
        btnPauseFocus.isEnabled = false
        btnFinishFocus.isEnabled = true
    }

    private fun finishSession() {

        countDownTimer?.cancel()
        countDownTimer = null

        isRunning = false
        timeRemaining = 25 * 60 * 1000L

        updateTimerDisplay()

        tvFocusStatus.text = "Session finished"

        btnStartFocus.isEnabled = true
        btnPauseFocus.isEnabled = false
        btnFinishFocus.isEnabled = false
    }

    private fun updateTimerDisplay() {

        val minutes = (timeRemaining / 1000) / 60
        val seconds = (timeRemaining / 1000) % 60

        tvFocusTimer.text = String.format(
            "%02d:%02d",
            minutes,
            seconds
        )
    }

    override fun onDestroy() {
        countDownTimer?.cancel()
        super.onDestroy()
    }
}
