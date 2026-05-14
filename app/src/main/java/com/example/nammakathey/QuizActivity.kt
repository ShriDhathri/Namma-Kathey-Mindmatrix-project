package com.example.nammakathey

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.nammakathey.databinding.ActivityQuizBinding
import com.example.nammakathey.databinding.DialogBadgeBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class QuizActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuizBinding
    private var currentQuestionIndex = 0
    private var score = 0

    private val questions = listOf(
        Question(
            "Who was the brave queen of Kittur who fought the British?",
            listOf("Kittur Rani Chennamma", "Keladi Chennamma", "Onake Obavva", "Abbakka Chowta"),
            0
        ),
        Question(
            "Which city is known as the 'Garden City' of Karnataka?",
            listOf("Mysuru", "Bengaluru", "Hubballi", "Mangaluru"),
            1
        ),
        Question(
            "What is the state flower of Karnataka?",
            listOf("Rose", "Jasmine", "Lotus", "Marigold"),
            2
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupQuestion()

        binding.btnNext.setOnClickListener {
            checkAnswer()
        }

        binding.btnBack.setOnClickListener { finish() }
    }

    private fun setupQuestion() {
        if (currentQuestionIndex < questions.size) {
            val q = questions[currentQuestionIndex]
            val progressText = "Question ${currentQuestionIndex + 1} of ${questions.size}"
            binding.tvQuestionCount.text = progressText
            binding.tvQuestion.text = q.question
            binding.quizProgress.progress = ((currentQuestionIndex + 1) * 100) / questions.size

            binding.rbOption1.text = q.options[0]
            binding.rbOption2.text = q.options[1]
            binding.rbOption3.text = q.options[2]
            binding.rbOption4.text = q.options[3]

            binding.rgOptions.clearCheck()
            binding.btnNext.text = if (currentQuestionIndex == questions.size - 1) "Finish" else "Next"
        }
    }

    private fun checkAnswer() {
        val selectedId = binding.rgOptions.checkedRadioButtonId
        if (selectedId == -1) {
            Toast.makeText(this, "Please select an answer", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedRadioButton = findViewById<RadioButton>(selectedId)
        val selectedIndex = binding.rgOptions.indexOfChild(selectedRadioButton)

        if (selectedIndex == questions[currentQuestionIndex].correctAnswerIndex) {
            score++
        }

        currentQuestionIndex++
        if (currentQuestionIndex < questions.size) {
            setupQuestion()
        } else {
            showBadgeDialog()
        }
    }

    private fun showBadgeDialog() {
        if (score == questions.size) {
            val sharedPref = getSharedPreferences("user_prefs", MODE_PRIVATE)
            sharedPref.edit().putBoolean("badge_quiz_perfect", true).apply()
        }

        val dialogBinding = DialogBadgeBinding.inflate(LayoutInflater.from(this))
        val dialog = MaterialAlertDialogBuilder(this)
            .setView(dialogBinding.root)
            .setCancelable(false)
            .create()

        dialogBinding.tvBadgeMessage.text = "You scored $score out of ${questions.size}!\nKeep exploring Karnataka!"
        
        dialogBinding.btnClose.setOnClickListener {
            dialog.dismiss()
            finish()
        }

        dialog.show()
    }

    data class Question(
        val question: String,
        val options: List<String>,
        val correctAnswerIndex: Int
    )
}