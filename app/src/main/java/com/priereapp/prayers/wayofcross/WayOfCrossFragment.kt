package com.priereapp.prayers.wayofcross

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.priereapp.R

class WayOfCrossFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val root = ScrollView(requireContext()).apply {
            backgroundColor = ContextCompat.getColor(requireContext(), R.color.background)
        }

        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
        }
        root.addView(layout)

        // Header Image
        val headerImage = ImageView(requireContext()).apply {
            setImageResource(R.drawable.chemin_de_croix_header)
            scaleType = ImageView.ScaleType.CENTER_CROP
            adjustViewBounds = true
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        layout.addView(headerImage)

        // Stations Title
        val title = TextView(requireContext()).apply {
            text = "Les 14 Stations"
            textSize = 22f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
            val pad = (16 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, (8 * resources.displayMetrics.density).toInt())
        }
        layout.addView(title)

        // Stations Buttons
        val stations = listOf(
            "I - Jésus est condamné à mort",
            "II - Jésus est chargé de sa croix",
            "III - Jésus tombe pour la première fois",
            "IV - Jésus rencontre sa très sainte Mère",
            "V - Simon de Cyrène aide Jésus à porter sa croix",
            "VI - Véronique essuie le visage de Jésus",
            "VII - Jésus tombe pour la deuxième fois",
            "VIII - Jésus console les filles de Jérusalem",
            "IX - Jésus tombe pour la troisième fois",
            "X - Jésus est dépouillé de ses vêtements",
            "XI - Jésus est attaché à la croix",
            "XII - Jésus meurt sur la croix",
            "XIII - Jésus est déposé de la croix",
            "XIV - Jésus est mis dans le sépulcre"
        )

        val density = resources.displayMetrics.density
        stations.forEachIndexed { index, station ->
            val btn = Button(requireContext(), null, 0, R.style.OutlineButton).apply {
                text = station
                isAllCaps = false
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                lp.setMargins((16 * density).toInt(), (4 * density).toInt(), (16 * density).toInt(), (4 * density).toInt())
                layoutParams = lp
                
                setOnClickListener {
                    Toast.makeText(requireContext(), "Station ${index + 1} bientôt disponible", Toast.LENGTH_SHORT).show()
                }
            }
            layout.addView(btn)
        }

        // Space at the bottom
        layout.addView(View(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(1, (32 * density).toInt())
        })

        return root
    }

    private var View.backgroundColor: Int
        get() = 0
        set(value) { setBackgroundColor(value) }
}
