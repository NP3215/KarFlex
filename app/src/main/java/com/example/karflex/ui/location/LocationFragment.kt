package com.example.karflex.ui.location

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.karflex.R
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

/**
 * Tab Store Location: peta dengan marker "KarFlex".
 * Agar peta tampil, isi Google Maps API key di AndroidManifest.xml.
 */
class LocationFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_location, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync { googleMap ->
            val store = LatLng(-6.201733, 106.781592)
            googleMap.addMarker(MarkerOptions().position(store).title("KarFlex"))
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(store, 15f))
        }
    }
}
