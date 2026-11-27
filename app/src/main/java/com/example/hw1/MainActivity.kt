package com.example.hw1

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.VibratorManager
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.hw1.logic.GameManager
import com.example.hw1.utilities.Constants
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var gameManager: GameManager

    private lateinit var main_FAB_left: ExtendedFloatingActionButton

    private lateinit var main_FAB_right: ExtendedFloatingActionButton

    private lateinit var main_IMG_hearts: Array<AppCompatImageView>

    private lateinit var main_IMG_obstacles: Array<Array<AppCompatImageView>>

    private lateinit var main_IMG_students: Array<AppCompatImageView>

    private val handler: Handler = Handler(Looper.getMainLooper())

    private var runnable = object : Runnable {
        override fun run() {
            Log.d("Timer Runnable:", "${SystemClock.elapsedRealtime()}")
            tick()
            // Reschedule:
            handler.postDelayed(this, Constants.Timer.DELAY)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViews()
        gameManager = GameManager(main_IMG_hearts.size)
        initViews()
    }

    override fun onStart() {
        super.onStart()
        startTicking()
    }

    override fun onStop() {
        super.onStop()
        stopTicking()
    }

    private fun startTicking() {
        // never schedule the same Runnable twice
        handler.removeCallbacks(runnable)
        handler.post(runnable)
    }

    private fun stopTicking() {
        handler.removeCallbacks(runnable)
    }

    private fun initViews() {
        main_FAB_left.setOnClickListener { moveStudent(left = true) }
        main_FAB_right.setOnClickListener { moveStudent(left = false) }
        refreshUI()
    }

    private fun moveStudent(left: Boolean) {
        if (left)
            gameManager.moveLeft()
        else
            gameManager.moveRight()
        refreshUI()
    }

    private fun tick() {
        val crashed = gameManager.tick()
        if (crashed) {
            Toast.makeText(this, R.string.crash, Toast.LENGTH_SHORT).show()
            vibrate()
        }
        refreshUI()
    }

    private fun vibrate() {
        val vibratorManager = getSystemService(VibratorManager::class.java)
        vibratorManager.defaultVibrator.vibrate(
            VibrationEffect.createOneShot(
                Constants.Vibration.DURATION,
                VibrationEffect.DEFAULT_AMPLITUDE
            )
        )
    }

    private fun refreshUI() {
        // obstacles:
        main_IMG_obstacles.forEachIndexed { row, lanes ->
            lanes.forEachIndexed { lane, obstacle ->
                obstacle.visibility = if (gameManager.hasObstacle(row, lane))
                    View.VISIBLE
                else
                    View.INVISIBLE
            }
        }
        // student:
        main_IMG_students.forEachIndexed { index, student ->
            student.visibility = if (index == gameManager.studentLane)
                View.VISIBLE
            else
                View.INVISIBLE
        }
        // hearts:
        val heartsLeft = main_IMG_hearts.size - gameManager.crashes
        main_IMG_hearts.forEachIndexed { index, heart ->
            heart.visibility = if (index < heartsLeft)
                View.VISIBLE
            else
                View.INVISIBLE
        }
    }

    private fun findViews() {
        main_FAB_left = findViewById(R.id.main_FAB_left)
        main_FAB_right = findViewById(R.id.main_FAB_right)
        main_IMG_hearts = arrayOf(
            findViewById(R.id.main_IMG_heart0),
            findViewById(R.id.main_IMG_heart1),
            findViewById(R.id.main_IMG_heart2)
        )
        main_IMG_obstacles = arrayOf(
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_0_0),
                findViewById(R.id.main_IMG_obstacle_0_1),
                findViewById(R.id.main_IMG_obstacle_0_2)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_1_0),
                findViewById(R.id.main_IMG_obstacle_1_1),
                findViewById(R.id.main_IMG_obstacle_1_2)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_2_0),
                findViewById(R.id.main_IMG_obstacle_2_1),
                findViewById(R.id.main_IMG_obstacle_2_2)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_3_0),
                findViewById(R.id.main_IMG_obstacle_3_1),
                findViewById(R.id.main_IMG_obstacle_3_2)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_4_0),
                findViewById(R.id.main_IMG_obstacle_4_1),
                findViewById(R.id.main_IMG_obstacle_4_2)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_5_0),
                findViewById(R.id.main_IMG_obstacle_5_1),
                findViewById(R.id.main_IMG_obstacle_5_2)
            )
        )
        main_IMG_students = arrayOf(
            findViewById(R.id.main_IMG_student0),
            findViewById(R.id.main_IMG_student1),
            findViewById(R.id.main_IMG_student2)
        )
    }

}
