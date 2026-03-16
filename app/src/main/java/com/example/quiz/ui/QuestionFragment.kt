package com.example.quiz.ui

import android.animation.ObjectAnimator
import android.content.Context
import android.os.Bundle
import android.os.Build
import android.os.CountDownTimer
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.quiz.QuizNavigator
import com.example.quiz.R
import com.example.quiz.model.QuestionResult
import android.media.ToneGenerator
import android.media.AudioManager

class QuestionFragment : Fragment() {

    private var navigator: QuizNavigator? = null
    private var timer: CountDownTimer? = null
    private var totalTimeSeconds: Int = 30
    private var elapsedSeconds: Int = 0

    override fun onAttach(context: Context) {
        super.onAttach(context)
        navigator = context as? QuizNavigator
    }

    override fun onDetach() {
        super.onDetach()
        navigator = null
        timer?.cancel()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_question, container, false)

        val controller = navigator?.getQuizController()
        val question = controller?.getCurrentQuestion()

        if (question == null) {
            navigator?.openResults()
            return view
        }

        val textQuestion: TextView = view.findViewById(R.id.text_question)
        val textHint: TextView = view.findViewById(R.id.text_hint)
        val buttonHint: Button = view.findViewById(R.id.button_hint)
        val timerText: TextView = view.findViewById(R.id.text_timer)
        val progressBar: ProgressBar = view.findViewById(R.id.progress_timer)

        val optionButtons = listOf<Button>(
            view.findViewById(R.id.button_option_1),
            view.findViewById(R.id.button_option_2),
            view.findViewById(R.id.button_option_3),
            view.findViewById(R.id.button_option_4)
        )

        textQuestion.text = question.text
        totalTimeSeconds = question.timeLimitSeconds
        elapsedSeconds = 0

        progressBar.max = totalTimeSeconds
        progressBar.progress = totalTimeSeconds
        timerText.text = getString(R.string.timer_seconds, totalTimeSeconds)

        question.options.forEachIndexed { index, option ->
            optionButtons[index].text = option.text
            optionButtons[index].isEnabled = true
            optionButtons[index].isClickable = true
            setAnswerBackground(optionButtons[index], R.drawable.bg_answer_default)
            optionButtons[index].setOnClickListener {
                val correctIndex = question.options.indexOfFirst { it.id == question.correctOptionId }
                val correctButton = optionButtons.getOrNull(correctIndex)
                handleAnswer(
                    selectedButton = optionButtons[index],
                    selectedOptionId = option.id,
                    correctOptionId = question.correctOptionId,
                    correctButton = correctButton,
                    allOptionButtons = optionButtons,
                    onAnswered = {
                        val result = QuestionResult(
                            questionId = question.id,
                            isCorrect = option.id == question.correctOptionId,
                            selectedOptionId = option.id,
                            timeSpentSeconds = elapsedSeconds
                        )
                        controller.answerCurrentQuestion(result)
                        goNextOrFinish()
                    }
                )
            }
        }

        buttonHint.setOnClickListener {
            textHint.visibility = View.VISIBLE
            textHint.text = question.hint
        }

        startTimer(timerText, progressBar, question.id)

        return view
    }

    private fun startTimer(timerText: TextView, progressBar: ProgressBar, questionId: Int) {
        timer?.cancel()
        timer = object : CountDownTimer(totalTimeSeconds * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsLeft = (millisUntilFinished / 1000L).toInt()
                elapsedSeconds = totalTimeSeconds - secondsLeft
                timerText.text = getString(R.string.timer_seconds, secondsLeft)
                progressBar.progress = secondsLeft
            }

            override fun onFinish() {
                elapsedSeconds = totalTimeSeconds
                vibrate()
                playTone(false)
                val controller = navigator?.getQuizController() ?: return
                controller.answerCurrentQuestion(
                    QuestionResult(
                        questionId = questionId,
                        isCorrect = false,
                        selectedOptionId = null,
                        timeSpentSeconds = elapsedSeconds
                    )
                )
                goNextOrFinish()
            }
        }.start()
    }

    private fun handleAnswer(
        selectedButton: Button,
        selectedOptionId: Int,
        correctOptionId: Int,
        correctButton: Button?,
        allOptionButtons: List<Button>,
        onAnswered: () -> Unit
    ) {
        timer?.cancel()

        val isCorrect = selectedOptionId == correctOptionId
        allOptionButtons.forEach { it.isClickable = false }

        if (isCorrect) {
            animateButton(selectedButton, true)
        } else {
            // selected = red
            animateButton(selectedButton, false)
            // correct = green
            correctButton?.let { setAnswerBackground(it, R.drawable.bg_answer_correct) }
            vibrate()
        }
        playTone(isCorrect)

        selectedButton.postDelayed({
            onAnswered()
        }, 600)
    }

    private fun goNextOrFinish() {
        val controller = navigator?.getQuizController() ?: return
        if (controller.isQuizFinished()) {
            navigator?.openResults()
        } else {
            parentFragmentManager
                .beginTransaction()
                .setCustomAnimations(
                    R.anim.slide_in_right,
                    R.anim.slide_out_left,
                    R.anim.slide_in_left,
                    R.anim.slide_out_right
                )
                .replace(R.id.fragment_container, newInstance())
                .commit()
        }
    }

    private fun vibrate() {
        val vibrator = context?.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = VibrationEffect.createOneShot(150, VibrationEffect.DEFAULT_AMPLITUDE)
            vibrator.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(150)
        }
    }

    private fun playTone(correct: Boolean) {
        val toneType = if (correct) {
            ToneGenerator.TONE_PROP_ACK
        } else {
            ToneGenerator.TONE_PROP_NACK
        }
        ToneGenerator(AudioManager.STREAM_MUSIC, 80).startTone(toneType, 150)
    }

    private fun animateButton(button: Button, correct: Boolean) {
        val scaleUpX = ObjectAnimator.ofFloat(button, View.SCALE_X, 1f, 1.05f)
        val scaleUpY = ObjectAnimator.ofFloat(button, View.SCALE_Y, 1f, 1.05f)
        val scaleDownX = ObjectAnimator.ofFloat(button, View.SCALE_X, 1.05f, 1f)
        val scaleDownY = ObjectAnimator.ofFloat(button, View.SCALE_Y, 1.05f, 1f)

        scaleUpX.duration = 150
        scaleUpY.duration = 150
        scaleDownX.duration = 150
        scaleDownY.duration = 150

        scaleUpX.start()
        scaleUpY.start()
        button.postDelayed({
            scaleDownX.start()
            scaleDownY.start()
        }, 150)
        setAnswerBackground(
            button,
            if (correct) R.drawable.bg_answer_correct else R.drawable.bg_answer_wrong
        )
    }

    private fun setAnswerBackground(button: Button, drawableRes: Int) {
        // Material theme may apply backgroundTint (purple) and override custom drawables.
        button.backgroundTintList = null
        button.backgroundTintMode = null
        button.setBackgroundResource(drawableRes)
    }

    companion object {
        fun newInstance() = QuestionFragment()
    }
}

