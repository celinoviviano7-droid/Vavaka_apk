package com.priereapp.prayers

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.priereapp.R

class PrayersFragment : Fragment() {

    private lateinit var prayersContainer: LinearLayout
    private lateinit var searchEditText: android.widget.EditText
    private lateinit var staticContent: LinearLayout
    private var searchBarView: View? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val scroll = android.widget.ScrollView(requireContext())
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (16 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
            backgroundColor = ContextCompat.getColor(requireContext(), R.color.white_ivory)
        }
        scroll.addView(layout)

        // Header (Moved to Toolbar)

        // Search Bar (Initially hidden)
        val searchBar = com.google.android.material.textfield.TextInputLayout(requireContext(), null, com.google.android.material.R.attr.textInputStyle).apply {
            id = View.generateViewId()
            hint = getString(R.string.search_hint)
            boxBackgroundMode = com.google.android.material.textfield.TextInputLayout.BOX_BACKGROUND_OUTLINE
            setBoxCornerRadii(20f * resources.displayMetrics.density, 20f * resources.displayMetrics.density, 20f * resources.displayMetrics.density, 20f * resources.displayMetrics.density)
            visibility = View.GONE
            endIconMode = com.google.android.material.textfield.TextInputLayout.END_ICON_CLEAR_TEXT
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.bottomMargin = (16 * resources.displayMetrics.density).toInt()
            layoutParams = lp
        }
        searchEditText = com.google.android.material.textfield.TextInputEditText(searchBar.context).apply {
            maxLines = 1
            inputType = android.text.InputType.TYPE_CLASS_TEXT
            addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    filterPrayers(s?.toString() ?: "")
                }
                override fun afterTextChanged(s: android.text.Editable?) {}
            })
        }
        searchBar.addView(searchEditText)
        layout.addView(searchBar)
        this.searchBarView = searchBar

        // Static Content (Verse + Special Buttons)
        staticContent = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }
        layout.addView(staticContent)

        // Verse of the day card
        staticContent.addView(createVerseCard())

        // Chemin de Croix Button
        val cheminBtn = com.google.android.material.button.MaterialButton(requireContext(), null, com.google.android.material.R.attr.materialButtonStyle).apply {
            text = getString(R.string.chemin_de_croix)
            icon = ContextCompat.getDrawable(requireContext(), android.R.drawable.ic_menu_directions)
            setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.or))
            setTextColor(ContextCompat.getColor(requireContext(), R.color.text_on_dark))
            cornerRadius = (20 * resources.displayMetrics.density).toInt()
            isAllCaps = false
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.bottomMargin = (16 * resources.displayMetrics.density).toInt()
            layoutParams = lp
            setOnClickListener {
                androidx.navigation.fragment.NavHostFragment.findNavController(this@PrayersFragment)
                    .navigate(R.id.wayOfCrossFragment)
            }
        }
        staticContent.addView(cheminBtn)

        // Prayers Container
        prayersContainer = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }
        layout.addView(prayersContainer)

        // Initial prayer cards
        filterPrayers("")

        return scroll
    }

    fun toggleSearch() {
        searchBarView?.let {
            if (it.visibility == View.GONE) {
                it.visibility = View.VISIBLE
                searchEditText.requestFocus()
                val imm = requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
                imm.showSoftInput(searchEditText, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT)
            } else {
                it.visibility = View.GONE
                searchEditText.text?.clear()
                val imm = requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
                imm.hideSoftInputFromWindow(searchEditText.windowToken, 0)
            }
        }
    }

    private fun filterPrayers(query: String) {
        prayersContainer.removeAllViews()
        
        // Hide static content if searching
        staticContent.visibility = if (query.isEmpty()) View.VISIBLE else View.GONE

        val filtered = if (query.isEmpty()) {
            PrayerData.prayers
        } else {
            PrayerData.prayers.filter {
                getString(it.titleRes).contains(query, ignoreCase = true) ||
                getString(it.textRes).contains(query, ignoreCase = true) ||
                getString(it.categoryRes).contains(query, ignoreCase = true)
            }
        }

        if (filtered.isEmpty()) {
            val emptyText = TextView(requireContext()).apply {
                text = getString(R.string.no_prayer_found, query)
                gravity = android.view.Gravity.CENTER
                val pad = (32 * resources.displayMetrics.density).toInt()
                setPadding(pad, pad, pad, pad)
                setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary))
            }
            prayersContainer.addView(emptyText)
        } else {
            filtered.forEach { prayer ->
                prayersContainer.addView(createPrayerCard(prayer))
            }
        }
    }

    private fun createVerseCard(): View {
        val density = resources.displayMetrics.density
        val card = CardView(requireContext()).apply {
            radius = 16 * density
            cardElevation = 0f
            setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.surface))
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                // Approximate stroke using a custom background or just rely on layout padding/margin if stroke isn't easily available programmatically on base CardView
                // For simplicity in this programmatic UI, we'll keep it clean.
            }
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.bottomMargin = (16 * density).toInt()
            layoutParams = lp
        }
        val inner = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (16 * density).toInt()
            setPadding(pad, pad, pad, pad)
        }
        val ref = TextView(requireContext()).apply {
            text = getString(R.string.verse_of_day_prefix, getString(PrayerData.verseOfDayRes.first))
            textSize = 13f
            textStyle = android.graphics.Typeface.BOLD
            setTextColor(ContextCompat.getColor(requireContext(), R.color.or))
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.bottomMargin = (6 * density).toInt()
            layoutParams = lp
        }
        val verse = TextView(requireContext()).apply {
            text = getString(PrayerData.verseOfDayRes.second)
            textSize = 14f
            setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
            setTypeface(null, android.graphics.Typeface.ITALIC)
            setLineSpacing(0f, 1.5f)
        }
        inner.addView(ref)
        inner.addView(verse)
        card.addView(inner)
        return card
    }

    private fun createPrayerCard(prayer: Prayer): View {
        val density = resources.displayMetrics.density
        var expanded = false

        val card = CardView(requireContext()).apply {
            radius = 16 * density
            cardElevation = 0f
            setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.surface))
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.bottomMargin = (12 * density).toInt()
            layoutParams = lp
        }

        val inner = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (16 * density).toInt()
            setPadding(pad, pad, pad, pad)
        }

        val badge = TextView(requireContext()).apply {
            text = getString(prayer.categoryRes)
            textSize = 11f
            textStyle = android.graphics.Typeface.BOLD
            setTextColor(ContextCompat.getColor(requireContext(), R.color.text_on_dark))
            background = ContextCompat.getDrawable(requireContext(), R.drawable.badge_background)
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.bottomMargin = (8 * density).toInt()
            layoutParams = lp
            val hpad = (10 * density).toInt()
            val vpad = (3 * density).toInt()
            setPadding(hpad, vpad, hpad, vpad)
        }

        val titleView = TextView(requireContext()).apply {
            text = getString(prayer.titleRes)
            textSize = 16f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.bottomMargin = (8 * density).toInt()
            layoutParams = lp
        }

        // Preview (first 2 lines)
        val fullText = getString(prayer.textRes)
        val previewText = fullText.split("\n").take(2).joinToString("\n") + "…"
        val prayerTextView = TextView(requireContext()).apply {
            text = previewText
            textSize = 14f
            setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary))
            setTypeface(null, android.graphics.Typeface.ITALIC)
            setLineSpacing(0f, 1.6f)
        }

        val expandBtn = TextView(requireContext()).apply {
            text = getString(R.string.read_full_prayer)
            textSize = 13f
            textStyle = android.graphics.Typeface.BOLD
            setTextColor(ContextCompat.getColor(requireContext(), R.color.or))
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.topMargin = (8 * density).toInt()
            layoutParams = lp
            isClickable = true
            isFocusable = true
        }

        expandBtn.setOnClickListener {
            expanded = !expanded
            if (expanded) {
                prayerTextView.text = fullText
                expandBtn.text = getString(R.string.collapse_prayer)
            } else {
                prayerTextView.text = previewText
                expandBtn.text = getString(R.string.read_full_prayer)
            }
        }

        inner.addView(badge)
        inner.addView(titleView)
        inner.addView(prayerTextView)
        inner.addView(expandBtn)
        card.addView(inner)
        return card
    }

    private var View.backgroundColor: Int
        get() = 0 // Not used
        set(value) { setBackgroundColor(value) }
    
    private var TextView.textStyle: Int
        get() = 0 // Not used
        set(value) { setTypeface(null, value) }
}
