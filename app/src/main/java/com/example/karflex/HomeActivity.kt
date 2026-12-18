package com.example.karflex

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.karflex.databinding.ActivityHomeBinding
import com.example.karflex.ui.browse.BrowseFragment
import com.example.karflex.ui.profile.ProfileFragment
import com.example.karflex.ui.rental.MyRentalFragment
import com.example.karflex.util.applySystemBarsPadding

/**
 * Halaman utama dengan Bottom Navigation: Browse, My Rental, Profile.
 * Setiap tab adalah Fragment di package ui/.
 */
class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding(includeBottom = false)

        binding.bottomNav.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.nav_browse -> BrowseFragment()
                R.id.nav_rental -> MyRentalFragment()
                R.id.nav_profile -> ProfileFragment()
                else -> return@setOnItemSelectedListener false
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit()
            true
        }

        // Tab awal: Browse (hanya saat pertama dibuka, bukan setelah rotasi layar)
        if (savedInstanceState == null) {
            binding.bottomNav.selectedItemId = R.id.nav_browse
        }
    }
}
