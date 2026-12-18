package com.example.karflex.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.karflex.LoginActivity
import com.example.karflex.data.DatabaseHelper
import com.example.karflex.databinding.FragmentProfileBinding
import com.example.karflex.util.SessionManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

/**
 * Profil user, tampil sebagai panel yang muncul dari bawah saat ikon profil
 * di header Home ditekan. Menampilkan data user dan tombol Logout.
 */
class ProfileFragment : BottomSheetDialogFragment() {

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
