package com.example.karflex.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.karflex.LoginActivity
import com.example.karflex.LocationActivity
import com.example.karflex.RentalHistoryActivity
import com.example.karflex.data.DatabaseHelper
import com.example.karflex.databinding.FragmentProfileBinding
import com.example.karflex.util.SessionManager

/**
 * Tab Profile: menampilkan data user dan tombol navigasi.
 * Sudah berfungsi (data user, navigasi, logout).
 */
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val context = requireContext()
        val session = SessionManager(context)

        val user = DatabaseHelper(context).getUserById(session.getUserId())
        binding.tvUsername.text = user?.username.orEmpty()
        binding.tvPhone.text = user?.phoneNumber.orEmpty()

        binding.btnHistory.setOnClickListener {
            startActivity(Intent(context, RentalHistoryActivity::class.java))
        }
        binding.btnLocation.setOnClickListener {
            startActivity(Intent(context, LocationActivity::class.java))
        }
        binding.btnLogout.setOnClickListener {
            session.logout()
            startActivity(
                Intent(context, LoginActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
