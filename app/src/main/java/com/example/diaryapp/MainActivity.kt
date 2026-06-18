package com.example.diaryapp

import android.graphics.Color
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar) //set toolbar as app's action bar
        toolbar.setTitleTextColor(Color.WHITE)

        val tabLayout = findViewById<TabLayout>(R.id.tab_layout)

        //add three tabs to layout
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_page1))
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_page2))
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_page3))
        tabLayout.tabGravity = TabLayout.GRAVITY_FILL //spread tab evenly across screen

        //viewpager for swiping between pages/fragments
        val viewPager = findViewById<ViewPager2>(R.id.pager)
        val adapter = PageAdapter(this, 3)
        viewPager.adapter = adapter

        //link tab layout with viewpager
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            //set tab text based on page position
            tab.text = when (position) {
                0 -> getString(R.string.tab_page1)
                1 -> getString(R.string.tab_page2)
                2 -> getString(R.string.tab_page3)
                else -> "Page ${position + 1}" //incase more pages are added.
            }
        }.attach()
    }
}
