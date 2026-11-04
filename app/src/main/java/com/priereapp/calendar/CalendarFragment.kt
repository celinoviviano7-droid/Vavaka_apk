package com.priereapp.calendar

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.view.MonthDayBinder
import com.kizitonwose.calendar.view.ViewContainer
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import com.priereapp.R
import com.priereapp.calendar.api.LiturgicalDayResponse
import com.priereapp.calendar.api.RetrofitClient
import com.priereapp.databinding.FragmentCalendarBinding
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

class CalendarFragment : Fragment() {

    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!

    private var selectedDate: LocalDate? = null
    private val liturgicalData = mutableMapOf<LocalDate, LiturgicalDayResponse>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val currentMonth = YearMonth.now()
        // Elargir la plage pour permettre une navigation plus longue (10 ans avant/après)
        val startMonth = currentMonth.minusMonths(120)
        val endMonth = currentMonth.plusMonths(120)
        val daysOfWeek = daysOfWeek(firstDayOfWeek = DayOfWeek.MONDAY)

        binding.calendarView.setup(startMonth, endMonth, daysOfWeek.first())
        binding.calendarView.scrollToMonth(currentMonth)

        // Sélection automatique d'aujourd'hui au démarrage
        selectDate(LocalDate.now())

        // Navigation boutons
        binding.previousMonthButton.setOnClickListener {
            binding.calendarView.findFirstVisibleMonth()?.let {
                binding.calendarView.smoothScrollToMonth(it.yearMonth.minusMonths(1))
            }
        }

        binding.nextMonthButton.setOnClickListener {
            binding.calendarView.findFirstVisibleMonth()?.let {
                binding.calendarView.smoothScrollToMonth(it.yearMonth.plusMonths(1))
            }
        }

        binding.todayButton.setOnClickListener {
            val today = LocalDate.now()
            selectDate(today)
        }

        binding.calendarMonthText.setOnClickListener {
            showMonthYearPicker()
        }

        binding.retryButton.setOnClickListener {
            binding.calendarView.findFirstVisibleMonth()?.let {
                fetchMonthData(it.yearMonth)
            }
        }

        binding.shareButton.setOnClickListener {
            selectedDate?.let { shareLiturgicalDetails(it) }
        }

        binding.calendarView.dayBinder = object : MonthDayBinder<DayViewContainer> {
            override fun create(view: View) = DayViewContainer(view)
            override fun bind(container: DayViewContainer, data: CalendarDay) {
                container.day = data
                container.textView.text = data.date.dayOfMonth.toString()

                if (data.position == DayPosition.MonthDate) {
                    container.textView.alpha = 1f
                    // GESTION DU TEXTE ET DU CONTRASTE (Thème Bleu Sacré)
                    if (data.date == selectedDate) {
                        container.view.setBackgroundResource(R.drawable.selected_day_bg)
                        // Texte Bleu Nuit sur disque Or pour un contraste royal
                        container.textView.setTextColor(ContextCompat.getColor(requireContext(), R.color.deep_blue))
                    } else {
                        container.view.background = null
                        val dayData = liturgicalData[data.date]
                        if (dayData != null) {
                            container.indicator.visibility = View.VISIBLE
                            val colorRes = getLiturgyColor(dayData.celebrations.firstOrNull()?.colour)
                            container.indicator.backgroundTintList = ColorStateList.valueOf(
                                ContextCompat.getColor(requireContext(), colorRes)
                            )

                            // Texte sombre sur couleurs claires, Texte blanc sur couleurs sombres
                            val textColor = if (colorRes == R.color.liturgy_white || colorRes == R.color.liturgy_gold) {
                                ContextCompat.getColor(requireContext(), R.color.deep_blue)
                            } else {
                                ContextCompat.getColor(requireContext(), R.color.white)
                            }
                            container.textView.setTextColor(textColor)
                        } else {
                            container.indicator.visibility = View.INVISIBLE
                            // Date par défaut en BLANC sur le fond BLEU NUIT
                            container.textView.setTextColor(ContextCompat.getColor(requireContext(), R.color.calendar_text))
                        }
                    }
                } else {
                    container.textView.alpha = 0.3f
                    container.indicator.visibility = View.INVISIBLE
                }
            }
        }

        binding.calendarView.monthScrollListener = { month ->
            val title = "${month.yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${month.yearMonth.year}"
            binding.calendarMonthText.text = title.replaceFirstChar { it.uppercase() }
            fetchMonthData(month.yearMonth)
        }
    }

    private fun showMonthYearPicker() {
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(getString(R.string.calendar_picker_title))
            .setTheme(R.style.CalendarPickerDialogTheme)
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            val date = Instant.ofEpochMilli(selection).atZone(ZoneId.systemDefault()).toLocalDate()
            binding.calendarView.scrollToMonth(YearMonth.from(date))
            selectDate(date)
        }
        datePicker.show(parentFragmentManager, "DATE_PICKER")
    }

    private fun selectDate(date: LocalDate) {
        val oldDate = selectedDate
        selectedDate = date
        
        // Navigation automatique vers le mois de la date sélectionnée
        binding.calendarView.scrollToMonth(YearMonth.from(date))

        binding.calendarView.notifyDateChanged(date)
        oldDate?.let { binding.calendarView.notifyDateChanged(it) }
        showDetails(date)
    }

    private fun fetchMonthData(yearMonth: YearMonth) {
        // Ne pas recharger si déjà en cache pour ce mois
        val firstDayOfMonth = yearMonth.atDay(1)
        if (liturgicalData.containsKey(firstDayOfMonth)) {
            binding.calendarProgressBar.visibility = View.GONE
            binding.errorView.visibility = View.GONE
            return
        }

        binding.calendarProgressBar.visibility = View.VISIBLE
        binding.errorView.visibility = View.GONE
        
        viewLifecycleOwner.lifecycleScope.launch {
            var retryCount = 0
            val maxRetries = 3
            var success = false

            while (retryCount < maxRetries && !success) {
                try {
                    val response = RetrofitClient.instance.getMonthCalendar(yearMonth.year, yearMonth.monthValue)
                    response.forEach { day ->
                        val date = LocalDate.parse(day.date)
                        liturgicalData[date] = day
                    }
                    binding.calendarView.notifyMonthChanged(yearMonth)

                    // Mettre à jour les détails si la date sélectionnée est dans ce mois
                    selectedDate?.let {
                        if (YearMonth.from(it) == yearMonth) {
                            showDetails(it)
                        }
                    }
                    success = true
                    binding.errorView.visibility = View.GONE
                } catch (e: Exception) {
                    retryCount++
                    e.printStackTrace()
                    if (retryCount >= maxRetries) {
                        if (liturgicalData.filterKeys { YearMonth.from(it) == yearMonth }.isEmpty()) {
                            binding.errorView.visibility = View.VISIBLE
                        }
                        Snackbar.make(binding.root, getString(R.string.error_connexion, maxRetries), Snackbar.LENGTH_LONG)
                            .setAction(getString(R.string.btn_retry)) { fetchMonthData(yearMonth) }
                            .show()
                    } else {
                        kotlinx.coroutines.delay(2000) // Attendre avant de réessayer
                    }
                }
            }
            binding.calendarProgressBar.visibility = View.GONE
        }
    }

    private fun getLiturgyColor(colour: String?): Int {
        return when (colour) {
            "green" -> R.color.liturgy_green
            "violet" -> R.color.liturgy_violet
            "red" -> R.color.liturgy_red
            "white" -> R.color.liturgy_white
            "gold" -> R.color.liturgy_gold
            else -> R.color.liturgy_green
        }
    }

    inner class DayViewContainer(view: View) : ViewContainer(view) {
        val textView: TextView = view.findViewById(R.id.calendarDayText)
        val indicator: View = view.findViewById(R.id.liturgyIndicator)
        lateinit var day: CalendarDay

        init {
            view.setOnClickListener {
                if (day.position == DayPosition.MonthDate) {
                    val oldDate = selectedDate
                    selectedDate = day.date
                    binding.calendarView.notifyDateChanged(day.date)
                    oldDate?.let { binding.calendarView.notifyDateChanged(it) }
                    showDetails(day.date)
                }
            }
        }
    }

    private fun showDetails(date: LocalDate) {
        val dayData = liturgicalData[date]
        binding.detailCard.visibility = View.VISIBLE
        val pattern = getString(R.string.calendar_date_pattern)
        binding.detailDateText.text = date.format(java.time.format.DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
            .replaceFirstChar { it.uppercase() }
        
        if (dayData != null && dayData.celebrations.isNotEmpty()) {
            val celebration = dayData.celebrations.first()
            binding.detailTitleText.text = if (celebration.title.isNullOrEmpty()) {
                dayData.season.replaceFirstChar { it.uppercase() }
            } else {
                celebration.title
            }
            
            val colorLabel = when(celebration.colour) {
                "green" -> getString(R.string.liturgy_color_green)
                "violet" -> getString(R.string.liturgy_color_violet)
                "red" -> getString(R.string.liturgy_color_red)
                "white" -> getString(R.string.liturgy_color_white)
                else -> celebration.colour.replaceFirstChar { it.uppercase() }
            }
            binding.detailLiturgyText.text = "${celebration.rank}\n$colorLabel"

            // Affichage de l'Évangile si disponible
            if (!celebration.gospel.isNullOrEmpty()) {
                binding.gospelDivider.visibility = View.VISIBLE
                binding.gospelTitle.visibility = View.VISIBLE
                binding.gospelContent.visibility = View.VISIBLE
                binding.gospelContent.text = celebration.gospel
            } else {
                // Tenter de charger les détails spécifiques du jour pour l'évangile
                fetchDayDetails(date)
            }
        } else {
            binding.detailTitleText.text = getString(R.string.loading_text)
            binding.detailLiturgyText.text = getString(R.string.liturgy_loading)
            binding.gospelDivider.visibility = View.GONE
            binding.gospelTitle.visibility = View.GONE
            binding.gospelContent.visibility = View.GONE
            // Si les données manquent, on force le chargement du mois
            fetchMonthData(YearMonth.from(date))
        }
    }

    private fun fetchDayDetails(date: LocalDate) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getDayDetails(date.year, date.monthValue, date.dayOfMonth)
                liturgicalData[date] = response
                if (selectedDate == date) {
                    showDetails(date)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun shareLiturgicalDetails(date: LocalDate) {
        val dayData = liturgicalData[date]
        if (dayData == null || dayData.celebrations.isEmpty()) return

        val celebration = dayData.celebrations.first()
        val pattern = getString(R.string.calendar_date_pattern)
        val dateStr = date.format(java.time.format.DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
            .replaceFirstChar { it.uppercase() }
        
        val title = if (celebration.title.isNullOrEmpty()) {
            dayData.season.replaceFirstChar { it.uppercase() }
        } else {
            celebration.title
        }

        val shareText = """
            ${getString(R.string.share_body_prefix, dateStr)}
            
            ✨ *$title*
            ${getString(R.string.share_body_rank, celebration.rank)}
            ${getString(R.string.share_body_color, celebration.colour.replaceFirstChar { it.uppercase() })}
            
            ${getString(R.string.share_body_footer)}
        """.trimIndent()

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_subject, dateStr))
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(intent, getString(R.string.share_via)))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
