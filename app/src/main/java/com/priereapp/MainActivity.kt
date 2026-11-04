package com.priereapp

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.priereapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        // Les destinations de premier niveau affichent l'icône hamburger
        appBarConfiguration = AppBarConfiguration(
            setOf(R.id.prayersFragment, R.id.timerFragment, R.id.journalFragment, R.id.remindersFragment, R.id.mediaFragment),
            binding.drawerLayout
        )

        // Utilisation directe de setupWithNavController sur la Toolbar pour un meilleur contrôle du style
        binding.toolbar.setupWithNavController(navController, appBarConfiguration)
        binding.toolbar.setNavigationIconTint(getColor(R.color.white))
        
        navController.addOnDestinationChangedListener { _, destination, _ ->
            // Reset to default state
            binding.rightButtonsContainer.visibility = View.GONE
            binding.toolbarTitle.visibility = View.VISIBLE
            binding.toolbar.title = "" 

            when (destination.id) {
                R.id.prayersFragment -> {
                    binding.rightButtonsContainer.visibility = View.VISIBLE
                    binding.toolbarTitle.text = getString(R.string.app_name)
                }
                R.id.mediaFragment -> {
                    binding.toolbarTitle.text = getString(R.string.media_title)
                }
                R.id.journalFragment -> {
                    binding.toolbarTitle.text = getString(R.string.journal_title)
                }
                R.id.timerFragment -> {
                    binding.toolbarTitle.text = getString(R.string.nav_meditation)
                }
                R.id.remindersFragment -> {
                    binding.toolbarTitle.text = getString(R.string.reminders_title)
                }
                R.id.calendarFragment -> {
                    binding.toolbarTitle.text = getString(R.string.desc_calendar)
                }
                R.id.wayOfCrossFragment -> {
                    binding.toolbarTitle.text = getString(R.string.chemin_de_croix)
                }
                else -> {
                    binding.toolbarTitle.text = destination.label
                }
            }
        }

        binding.customSearchBtn.setOnClickListener {
            // This is a bit tricky since the logic is in the fragment. 
            // We can use an interface or just trigger a broadcast/event.
            // For now, let's look for the fragment.
            val fragment = navHostFragment.childFragmentManager.fragments.firstOrNull()
            if (fragment is com.priereapp.prayers.PrayersFragment) {
                fragment.toggleSearch()
            }
        }

        binding.customCalendarBtn.setOnClickListener {
            navController.navigate(R.id.calendarFragment)
        }

        binding.bottomNav.setupWithNavController(navController)
        binding.navView.setupWithNavController(navController)

        setupDrawerContent()
    }

    private fun setupDrawerContent() {
        binding.navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_rating -> {
                    Toast.makeText(this, getString(R.string.toast_play_store), Toast.LENGTH_SHORT).show()
                }
                R.id.nav_help -> {
                    Toast.makeText(this, getString(R.string.toast_help), Toast.LENGTH_SHORT).show()
                }
                R.id.nav_support -> {
                    val supportNumber = getString(R.string.support_number)
                    com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                        .setTitle(getString(R.string.support_dialog_title))
                        .setMessage(getString(R.string.support_dialog_message) + "\n\n" + supportNumber)
                        .setIcon(R.drawable.ic_journal) // Ou une icône de don si elle existe
                        .setPositiveButton(getString(R.string.btn_copy_number)) { _, _ ->
                            val clipboard = getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.util.ClipboardManager
                            val clip = android.util.ClipData.newPlainText("MVola", supportNumber)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(this, getString(R.string.toast_number_copied), Toast.LENGTH_SHORT).show()
                        }
                        .setNegativeButton(getString(R.string.btn_close), null)
                        .show()
                }
                R.id.nav_about -> {
                    com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                        .setTitle(getString(R.string.menu_about))
                        .setMessage("${getString(R.string.about_developer)}\nTSIAMBANIMPANAHY Célino Viviano")
                        .setIcon(R.mipmap.ic_launcher)
                        .setPositiveButton(getString(R.string.btn_close), null)
                        .show()
                }
                R.id.nav_lang_fr -> {
                    setAppLocale("fr")
                }
                R.id.nav_lang_mg -> {
                    setAppLocale("mg")
                }
                else -> {
                    // Gestion par défaut pour les destinations de navigation
                    val handled = androidx.navigation.ui.NavigationUI.onNavDestinationSelected(menuItem, navController)
                    if (handled) binding.drawerLayout.closeDrawers()
                    return@setNavigationItemSelectedListener handled
                }
            }
            binding.drawerLayout.closeDrawers()
            true
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }

    private fun setAppLocale(languageCode: String) {
        val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(languageCode)
        AppCompatDelegate.setApplicationLocales(appLocale)
    }
}
