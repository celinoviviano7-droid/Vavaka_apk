package com.priereapp.timer

import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.priereapp.R
import com.priereapp.databinding.FragmentTimerBinding

class TimerFragment : Fragment() {

    private var _binding: FragmentTimerBinding? = null
    private val binding get() = _binding!!

    private var totalSeconds = 300
    private var timeLeft = 300
    private var countDownTimer: CountDownTimer? = null
    private var isRunning = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTimerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        updateDisplay()

        // Duration buttons
        val durations = mapOf(
            binding.btn5min to 300,
            binding.btn10min to 600,
            binding.btn15min to 900,
            binding.btn20min to 1200,
            binding.btn30min to 1800
        )

        durations.forEach { (btn, sec) ->
            btn.setOnClickListener {
                if (!isRunning) {
                    totalSeconds = sec
                    timeLeft = sec
                    resetDurationButtons(durations.keys.toList())
                    btn.isSelected = true
                    updateDisplay()
                    binding.timerStatus.text = getString(R.string.timer_status_ready)
                    binding.btnStartStop.text = getString(R.string.btn_timer_start)
                }
            }
        }
        binding.btn5min.isSelected = true

        binding.btnStartStop.setOnClickListener { toggleTimer() }
        binding.btnReset.setOnClickListener { resetTimer() }
    }

    private fun resetDurationButtons(buttons: List<Button>) {
        buttons.forEach { it.isSelected = false }
    }

    private fun toggleTimer() {
        if (isRunning) {
            countDownTimer?.cancel()
            isRunning = false
            binding.btnStartStop.text = getString(R.string.btn_timer_resume)
            binding.timerStatus.text = getString(R.string.timer_status_paused)
        } else {
            isRunning = true
            binding.btnStartStop.text = getString(R.string.btn_timer_pause)
            binding.timerStatus.text = getString(R.string.timer_status_running)
            countDownTimer = object : CountDownTimer(timeLeft * 1000L, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    timeLeft = (millisUntilFinished / 1000).toInt()
                    updateDisplay()
                }
                override fun onFinish() {
                    timeLeft = 0
                    isRunning = false
                    updateDisplay()
                    binding.timerStatus.text = getString(R.string.timer_status_finished)
                    binding.btnStartStop.text = getString(R.string.btn_timer_finished)
                }
            }.start()
        }
    }

    private fun resetTimer() {
        countDownTimer?.cancel()
        isRunning = false
        timeLeft = totalSeconds
        updateDisplay()
        binding.timerStatus.text = getString(R.string.timer_status_ready)
        binding.btnStartStop.text = getString(R.string.btn_timer_start)
    }

    private fun updateDisplay() {
        val minutes = timeLeft / 60
        val seconds = timeLeft % 60
        binding.timerDisplay.text = String.format("%02d:%02d", minutes, seconds)

        val progress = if (totalSeconds > 0) ((totalSeconds - timeLeft).toFloat() / totalSeconds * 100).toInt() else 0
        binding.timerProgress.progress = progress
    }

    override fun onDestroyView() {
        super.onDestroyView()
        countDownTimer?.cancel()
        _binding = null
    }
}
