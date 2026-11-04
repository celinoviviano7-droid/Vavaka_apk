package com.priereapp.journal

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.priereapp.R
import com.priereapp.databinding.FragmentJournalBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

import androidx.recyclerview.widget.DiffUtil
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class JournalFragment : Fragment() {

    private var _binding: FragmentJournalBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private lateinit var adapter: JournalAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentJournalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getDatabase(requireContext())

        adapter = JournalAdapter(
            onDelete = { entry -> showDeleteConfirmation(entry) },
            onShare = { entry -> shareEntry(entry) }
        )
        
        binding.recyclerJournal.apply {
            adapter = this@JournalFragment.adapter
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())
            setHasFixedSize(true)
        }

        binding.btnSave.setOnClickListener {
            val text = binding.editJournal.text.toString().trim()
            if (text.isNotEmpty()) {
                lifecycleScope.launch {
                    db.journalDao().insert(JournalEntry(text = text))
                    binding.editJournal.setText("")
                    binding.editJournal.clearFocus()
                    hideKeyboard()
                    loadEntries()
                    Toast.makeText(requireContext(), getString(R.string.toast_journal_saved), Toast.LENGTH_SHORT).show()
                }
            }
        }
        loadEntries()
    }

    private fun showDeleteConfirmation(entry: JournalEntry) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.dialog_delete_title))
            .setMessage(getString(R.string.dialog_delete_message))
            .setNegativeButton(getString(R.string.btn_no), null)
            .setPositiveButton(getString(R.string.btn_yes)) { _, _ ->
                lifecycleScope.launch {
                    db.journalDao().delete(entry)
                    loadEntries()
                }
            }
            .show()
    }

    private fun hideKeyboard() {
        val imm = requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
        imm.hideSoftInputFromWindow(binding.editJournal.windowToken, 0)
    }

    private fun shareEntry(entry: JournalEntry) {
        val pattern = getString(R.string.journal_date_format)
        val dateStr = SimpleDateFormat(pattern, Locale.getDefault()).format(Date(entry.date))
        val shareMessage = "📝 *Vavaka firaketana (%s)*\n\n%s".format(dateStr, entry.text)
        
        val sendIntent: android.content.Intent = android.content.Intent().apply {
            action = android.content.Intent.ACTION_SEND
            putExtra(android.content.Intent.EXTRA_TEXT, shareMessage)
            type = "text/plain"
        }
        startActivity(android.content.Intent.createChooser(sendIntent, null))
    }

    private fun loadEntries() {
        lifecycleScope.launch {
            val entries = db.journalDao().getAll()
            adapter.updateEntries(entries)
            binding.emptyState.visibility = if (entries.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class JournalAdapter(
    private val onDelete: (JournalEntry) -> Unit,
    private val onShare: (JournalEntry) -> Unit
) : androidx.recyclerview.widget.RecyclerView.Adapter<JournalAdapter.ViewHolder>() {

    private var entries: List<JournalEntry> = emptyList()

    inner class ViewHolder(val binding: com.priereapp.databinding.ItemJournalBinding) :
        androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = com.priereapp.databinding.ItemJournalBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val entry = entries[position]
        val context = holder.itemView.context
        val pattern = context.getString(R.string.journal_date_format)
        val sdf = SimpleDateFormat(pattern, Locale.getDefault())
        
        holder.binding.entryDate.text = sdf.format(Date(entry.date))
        holder.binding.entryText.text = entry.text
        holder.binding.btnDelete.setOnClickListener { onDelete(entry) }
        holder.binding.btnShare.setOnClickListener { onShare(entry) }
    }

    override fun getItemCount() = entries.size

    fun updateEntries(newEntries: List<JournalEntry>) {
        val diffResult = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = entries.size
            override fun getNewListSize() = newEntries.size
            override fun areItemsTheSame(oldPos: Int, newPos: Int) = entries[oldPos].id == newEntries[newPos].id
            override fun areContentsTheSame(oldPos: Int, newPos: Int) = entries[oldPos] == newEntries[newPos]
        })
        entries = newEntries
        diffResult.dispatchUpdatesTo(this)
    }
}
