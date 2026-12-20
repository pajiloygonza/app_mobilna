package com.studenttaskmanager.controller

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import com.studenttaskmanager.R
import com.studenttaskmanager.controller.base.BaseActivity
import com.studenttaskmanager.controller.student.StudentListFragment
import com.studenttaskmanager.controller.task.TaskListFragment
import com.studenttaskmanager.databinding.ActivityMainBinding

/**
 * Ekrany główne jako fragmenty + BottomNavigationView. Fragmenty są ukrywane,
 * nie niszczone, więc przełączanie zakładek zachowuje filtry i przewinięcie.
 * „Wstecz” ze Studentów/Zadań wraca na Stronę główną, ze Strony głównej zamyka aplikację.
 */
class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding
    private var current = Tab.HOME

    private val backToHome = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() = select(Tab.HOME)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemInsets(binding.root, padBottom = false)
        onBackPressedDispatcher.addCallback(this, backToHome)

        binding.nav.bottomNav.setOnItemSelectedListener { item ->
            select(Tab.of(item.itemId))
            true
        }
        val start = savedInstanceState?.getString(STATE_TAB)?.let(Tab::valueOf) ?: tabFrom(intent) ?: Tab.HOME
        select(start)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        tabFrom(intent)?.let(::select)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_TAB, current.name)
    }

    fun select(tab: Tab) {
        current = tab
        backToHome.isEnabled = tab != Tab.HOME
        if (binding.nav.bottomNav.selectedItemId != tab.menuId) {
            binding.nav.bottomNav.selectedItemId = tab.menuId // wywoła listener → select ponownie
            return
        }
        val fm = supportFragmentManager
        val transaction = fm.beginTransaction().setReorderingAllowed(true)
        Tab.entries.forEach { other ->
            val fragment = fm.findFragmentByTag(other.name)
            when {
                other == tab && fragment == null -> transaction.add(R.id.fragment_container, create(tab), tab.name)
                other == tab -> transaction.show(fragment!!)
                fragment != null -> transaction.hide(fragment)
            }
        }
        transaction.commitNow()
    }

    private fun create(tab: Tab): Fragment = when (tab) {
        Tab.HOME -> DashboardFragment()
        Tab.STUDENTS -> StudentListFragment()
        Tab.TASKS -> TaskListFragment()
    }

    private fun tabFrom(intent: Intent?): Tab? = intent?.getStringExtra(EXTRA_TAB)?.let(Tab::valueOf)

    companion object {
        private const val EXTRA_TAB = "tab"
        private const val STATE_TAB = "current_tab"

        fun intent(context: Context, tab: Tab) = Intent(context, MainActivity::class.java)
            .putExtra(EXTRA_TAB, tab.name)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    }
}
