package com.itmbu.itmleadcell

import android.app.Activity
import android.app.ProgressDialog
import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.itmbu.itmleadcell.adapter.LeadsDisplayAdapter
import com.itmbu.itmleadcell.databinding.ActivityDashboardBinding
import com.itmbu.itmleadcell.databinding.ActivityDummyHome2Binding

class Dummy : AppCompatActivity() {
    private lateinit var binding: ActivityDummyHome2Binding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDummyHome2Binding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}