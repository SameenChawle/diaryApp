package com.example.diaryapp

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

//adapter that will decide with fragment to show for each tab
class PageAdapter(fa: FragmentActivity, private val mNumOfTabs: Int) : FragmentStateAdapter(fa) {
    override fun getItemCount(): Int = mNumOfTabs //how many pages the viewpager should display

    //creates and returns correct fragment for a given tab position
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> DateFragment() //tab 1 lets user select a date
            1 -> EntryFragment() //tab 2 lets user enter diary entry
            2 -> DisplayFragment() //tab 3 shows all entries
            else -> DateFragment() //fallback foe errors or wrong position
        }
    }
}
