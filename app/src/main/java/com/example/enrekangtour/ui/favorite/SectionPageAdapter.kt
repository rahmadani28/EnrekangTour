package com.example.enrekangtour.ui.favorite

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter


class SectionPageAdapter(fragment: Fragment): FragmentStateAdapter(fragment) {
    override fun getItemCount(): Int {
        return 3
    }

    override fun createFragment(position: Int): Fragment {
        if (position == 0) {
            val fragment = CulinaryFavoriteFragment()
            return fragment
        } else if (position == 1) {
            val fragment = ReligiFavoriteFragment()
            return fragment
        } else {
            val fragment = NatureFavoriteFragment()
            return fragment
        }
    }
}