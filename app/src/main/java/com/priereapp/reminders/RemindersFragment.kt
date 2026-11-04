package com.priereapp.reminders

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.fragment.app.Fragment
import com.priereapp.R
import com.priereapp.databinding.FragmentRemindersBinding
import java.util.Calendar

data class ReminderItem(val id: Int, val name: String, val hour: Int, val minute: Int, val icon: String)

class RemindersFragment : Fragment() {

    private var _binding: FragmentRemindersBinding? = null
    private val binding get() = _binding!!

    private val reminders by lazy {
        listOf(
            ReminderItem(1, getString(R.string.reminder_morning), 7, 0, "🌅"),
            ReminderItem(2, getString(R.string.reminder_angelus), 12, 0, "☀️"),
            ReminderItem(3, getString(R.string.reminder_rosary), 15, 0, "📿"),
            ReminderItem(4, getString(R.string.reminder_evening), 20, 0, "🌙"),
            ReminderItem(5, getString(R.string.reminder_bible), 21, 30, "📖")
        )
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permission granted, you can now show notifications.
        } else {
            Toast.makeText(context, getString(R.string.toast_notifications_disabled), Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRemindersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        createNotificationChannel()
        checkNotificationPermission()

        val prefs = requireContext().getSharedPreferences("reminders", Context.MODE_PRIVATE)
        val container = binding.remindersContainer

        reminders.forEach { reminder ->
            val itemView = layoutInflater.inflate(R.layout.item_reminder, container, false)
            val nameView = itemView.findViewById<android.widget.TextView>(R.id.reminder_name)
            val timeView = itemView.findViewById<android.widget.TextView>(R.id.reminder_time)
            val toggle = itemView.findViewById<androidx.appcompat.widget.SwitchCompat>(R.id.reminder_switch)

            nameView.text = "${reminder.icon} ${reminder.name}"
            timeView.text = String.format("%02d:%02d", reminder.hour, reminder.minute)
            toggle.isChecked = prefs.getBoolean("reminder_${reminder.id}", true)

            if (toggle.isChecked) scheduleReminder(reminder)

            toggle.setOnCheckedChangeListener { _, isChecked ->
                prefs.edit().putBoolean("reminder_${reminder.id}", isChecked).apply()
                if (isChecked) scheduleReminder(reminder) else cancelReminder(reminder)
            }
            container.addView(itemView)
        }
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun scheduleReminder(reminder: ReminderItem) {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), AlarmReceiver::class.java).apply {
            putExtra("reminder_name", reminder.name)
            putExtra("reminder_id", reminder.id)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(), reminder.id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, reminder.hour)
            set(Calendar.MINUTE, reminder.minute)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, cal.timeInMillis, AlarmManager.INTERVAL_DAY, pendingIntent)
    }

    private fun cancelReminder(reminder: ReminderItem) {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(), reminder.id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannelCompat.Builder("priere_channel", NotificationManagerCompat.IMPORTANCE_DEFAULT)
            .setName(getString(R.string.notif_channel_name))
            .setDescription(getString(R.string.notif_channel_desc))
            .build()
        NotificationManagerCompat.from(requireContext()).createNotificationChannel(channel)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val name = intent.getStringExtra("reminder_name") ?: context.getString(R.string.reminder_default)
        val id = intent.getIntExtra("reminder_id", 0)
        val notification = NotificationCompat.Builder(context, "priere_channel")
            .setSmallIcon(R.drawable.ic_pray)
            .setContentTitle(context.getString(R.string.notif_title))
            .setContentText(name)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(id, notification)
    }
}
