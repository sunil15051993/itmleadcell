package com.itmbu.itmleadcell

import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuInflater
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.RequestQueue
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.itmbu.itmleadcell.databinding.ActivityLeadDisplayBinding
import com.itmbu.itmleadcell.adapter.LeadsDisplayAdapter
import com.itmbu.itmleadcell.api.Api
import com.itmbu.itmleadsquare.LoginActivity
import com.itmbu.itmleadcell.model.NewLeadsList
import org.json.JSONObject
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class TodaysFollowLeadActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLeadDisplayBinding
    var pdDialog: ProgressDialog? = null
    var staffId: Int? = null
    var selectedFilter: String? = null
    lateinit var leadsAdapter: LeadsDisplayAdapter
    lateinit var sharedPreference: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLeadDisplayBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor = getResources().getColor(R.color.theme_red)
        supportActionBar?.setBackgroundDrawable(ColorDrawable(resources.getColor(R.color.theme_red)))
        binding.toolbar.setNavigationOnClickListener {
            onBack()
        }


        sharedPreference = getSharedPreferences("itmleadPref", Context.MODE_PRIVATE)
        val bundle = intent.extras
        if (bundle != null) {
            staffId = bundle.getInt("staffId")
        }
        Log.e("LEAD", "onCreate: $staffId")

        init()
    }

    private fun init(){
        binding.imageFilter.visibility = View.GONE
        callLeadsApi()
    }

//    override fun onNewIntent(intent: Intent) {
//        super.onNewIntent(intent)
//        setIntent(intent)
//
//        if (intent?.getBooleanExtra("refresh", false) == true) {
//            callLeadsApi()
//        }
//    }

    private fun callLeadsApi() {
        pdDialog = ProgressDialog(this@TodaysFollowLeadActivity)
        pdDialog!!.setTitle("Please wait...")
        pdDialog!!.setCancelable(false)

        val url = Api.TODAYS_LEAD

        pdDialog!!.show()
        val stringRequest = object : StringRequest(
            Method.POST, url.toString(),
            Response.Listener<String> { response ->
                pdDialog!!.dismiss()
                try {
                    val responseObj = JSONObject(response)
                    Log.e("res_category", response)

                    val recordsArray = responseObj.getJSONArray("records")
                    val leadsList = ArrayList<NewLeadsList>()

                    for (i in 0 until recordsArray.length()) {
                        val recordObj = recordsArray.getJSONObject(i)

                        val sName = recordObj.getString("sname")
                        val leadId = recordObj.getInt("lead_id")
                        val leadStatusId = recordObj.getInt("lead_statusid")
                        val leadStatus = recordObj.getString("lead_statustext")

                        val lead = NewLeadsList(leadId,sName,"",leadStatusId,leadStatus)
                        leadsList.add(lead)
                    }

                    // Setup RecyclerView
                    leadsAdapter = LeadsDisplayAdapter(this, leadsList)
                    binding.recycleCategory.layoutManager = LinearLayoutManager(this)
                    binding.recycleCategory.adapter = leadsAdapter

                    val totalCount = leadsList.size
                    val editor = sharedPreference.edit()
                    editor.putInt("follow_lead_count", totalCount)
                    editor.apply()

                    leadsAdapter.onCategoryItemClickListener = object : LeadsDisplayAdapter.OnCategoryItemClickListener {
                        override fun onCategoryItemClick(leads: NewLeadsList) {
                            val bundle = Bundle()
                            bundle.putInt("leadId", leads.leadId)
                            bundle.putString("studentName", leads.sName)
                            bundle.putInt("leadStatusId", leads.leadStatusId)
                            bundle.putString("leadStatus", leads.leadStatus)
                            bundle.putInt("staffId", staffId!!)

                            val intent = Intent(this@TodaysFollowLeadActivity, ViewLeadActivity::class.java)
                            intent.putExtras(bundle)
                            refreshLauncher.launch(intent)
//                            finish()
                        }
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                    Log.e("category_error", "Error: ${e.message}")
                }

            },
            Response.ErrorListener { error ->
                pdDialog!!.dismiss()
                Log.e("RequestError", "Registration Error: $error")
                Toast.makeText(applicationContext, "Registration Error !!", Toast.LENGTH_LONG)
                    .show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params: MutableMap<String, String> = HashMap()
                params["staff_id"] = staffId.toString()

                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                val currentDt = LocalDateTime.now().format(formatter)
                params["date"] = currentDt
                Log.e("res_category", "getParams: $params")
                return params
            }
        }
        val requestQueue: RequestQueue = Volley.newRequestQueue(this)
        requestQueue.add(stringRequest)
    }

    private val refreshLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->

        if (result.resultCode == RESULT_OK) {

            val refresh =
                result.data?.getBooleanExtra("refresh", false)

            if (refresh == true) {
                callLeadsApi()
            }
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        onBack()
    }

    private fun onBack() {
        val intent = Intent(this, DashBoardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("staffId", staffId!!)
            putExtra("refresh", true)
        }
        startActivity(intent)
        finish()
    }

}