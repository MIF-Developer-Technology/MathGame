package com.mifdev.mathgame

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.util.Locale
import kotlin.random.Random

class GameActivity : AppCompatActivity() {

    lateinit var textScore : TextView
    lateinit var textLife : TextView
    lateinit var textTime : TextView

    lateinit var textQuestion : TextView
    lateinit var editTextAnswer : EditText

    lateinit var buttonOk : Button
    lateinit var buttonNext : Button

    var correctAnswer = 0
    var userScore = 0
    var userLife = 3

    lateinit var timer : CountDownTimer
    private val startTimerInMillis : Long = 20000
    var timeLeftInMillis : Long = startTimerInMillis
    
    var operation = "ADDITION"
    var difficulty = "EASY"
    
    lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        operation = intent.getStringExtra("OPERATION") ?: "ADDITION"
        difficulty = intent.getStringExtra("DIFFICULTY") ?: "EASY"
        
        supportActionBar?.title = operation.lowercase().replaceFirstChar { it.titlecase() }

        textScore = findViewById(R.id.textViewScore)
        textLife = findViewById(R.id.textViewLife)
        textTime = findViewById(R.id.textViewTime)
        textQuestion = findViewById(R.id.textViewQuestion)
        editTextAnswer = findViewById(R.id.editTextAnswer)
        buttonOk = findViewById(R.id.buttonOk)
        buttonNext = findViewById(R.id.buttonNext)
        
        sharedPreferences = getSharedPreferences("MathGamePrefs", Context.MODE_PRIVATE)

        updateLifeUI()
        
        buttonNext.isEnabled = false

        gameContinue()

        buttonOk.setOnClickListener {
            val input = editTextAnswer.text.toString()

            if(input == "") {
                Toast.makeText(applicationContext, "Please write an answer", Toast.LENGTH_SHORT).show()
            } else {
                pauseTimer()
                buttonOk.isEnabled = false // Prevent double click
                
                try {
                    val userAnswer = input.toInt()

                    if (userAnswer == correctAnswer) {
                        userScore += 10
                        textQuestion.text = "Correct! ✅"
                        textScore.text = userScore.toString()
                        textQuestion.setBackgroundColor(Color.parseColor("#4CAF50")) // Green
                    } else {
                        userLife -= 1
                        textQuestion.text = "Wrong! ❌"
                        updateLifeUI()
                        textQuestion.setBackgroundColor(Color.parseColor("#F44336")) // Red
                    }
                } catch (e: Exception) {
                    Toast.makeText(applicationContext, "Invalid input!", Toast.LENGTH_SHORT).show()
                    startTimer()
                    buttonOk.isEnabled = true
                    return@setOnClickListener
                }
                
                buttonNext.isEnabled = true
            }
        }
        
        buttonNext.setOnClickListener {
            // Restore default blue color
            textQuestion.setBackgroundColor(ContextCompat.getColor(this, R.color.blue))
            editTextAnswer.setText("")
            
            if (userLife <= 0) {
                Toast.makeText(applicationContext, "Game Over!", Toast.LENGTH_LONG).show()
                saveHighScore()
                val intent = Intent(this@GameActivity, ResultActivity::class.java)
                intent.putExtra("score", userScore)
                startActivity(intent)
                finish()
            } else {
                buttonOk.isEnabled = true
                buttonNext.isEnabled = false
                resetTimer()
                gameContinue()
            }
        }
    }

    private fun updateLifeUI() {
        val hearts = when(userLife) {
            3 -> "❤️❤️❤️"
            2 -> "❤️❤️🤍"
            1 -> "❤️🤍🤍"
            else -> "🤍🤍🤍"
        }
        textLife.text = hearts
    }
    
    private fun saveHighScore() {
        val currentHighScore = sharedPreferences.getInt("HIGH_SCORE", 0)
        if (userScore > currentHighScore) {
            sharedPreferences.edit().putInt("HIGH_SCORE", userScore).apply()
        }
    }

    fun gameContinue() {
        val range = when(difficulty) {
            "EASY" -> Pair(1, 10)
            "MEDIUM" -> Pair(10, 50)
            "HARD" -> Pair(10, 100)
            else -> Pair(1, 10)
        }

        val number1 = Random.nextInt(range.first, range.second)
        var number2 = Random.nextInt(range.first, range.second)

        when(operation) {
            "ADDITION" -> {
                textQuestion.text = "$number1 + $number2"
                correctAnswer = number1 + number2
            }
            "SUBTRACTION" -> {
                val max = maxOf(number1, number2)
                val min = minOf(number1, number2)
                textQuestion.text = "$max - $min"
                correctAnswer = max - min
            }
            "MULTIPLICATION" -> {
                textQuestion.text = "$number1 * $number2"
                correctAnswer = number1 * number2
            }
            "DIVISION" -> {
                val divisorRange = when(difficulty) {
                    "EASY" -> Pair(1, 10)
                    "MEDIUM" -> Pair(1, 20)
                    "HARD" -> Pair(1, 50)
                    else -> Pair(1, 10)
                }
                val divisor = Random.nextInt(divisorRange.first, divisorRange.second)
                val quotient = Random.nextInt(1, 10)
                val dividend = divisor * quotient
                textQuestion.text = "$dividend / $divisor"
                correctAnswer = quotient
            }
        }

        startTimer()
    }

    fun startTimer() {
        timer = object : CountDownTimer(timeLeftInMillis,1000){
            override fun onTick(millisUntilFinished: Long) {
                timeLeftInMillis = millisUntilFinished
                updateText()
            }

            override fun onFinish() {
                pauseTimer()
                updateText()
                
                userLife--
                updateLifeUI()
                textQuestion.text = "Time's up! ⏰"
                textQuestion.setBackgroundColor(Color.parseColor("#F44336")) // Red
                
                buttonOk.isEnabled = false
                buttonNext.isEnabled = true
            }
        }.start()
    }

    fun updateText() {
        val remainingTime : Int = (timeLeftInMillis/1000).toInt()
        textTime.text = String.format(Locale.getDefault(),"%02d",remainingTime)
    }

    fun pauseTimer() {
        if (::timer.isInitialized) {
            timer.cancel()
        }
    }

    fun resetTimer() {
        timeLeftInMillis = startTimerInMillis
        updateText()
    }
}