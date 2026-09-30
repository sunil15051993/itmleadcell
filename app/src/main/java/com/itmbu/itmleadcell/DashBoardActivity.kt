package com.itmbu.itmleadcell

import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.itmbu.itmleadcell.adapter.LeadsDisplayAdapter
import com.itmbu.itmleadcell.api.Api
import com.itmbu.itmleadcell.databinding.ActivityDashboardBinding
import com.itmbu.itmleadsquare.LoginActivity
import org.json.JSONObject

class DashBoardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardBinding
    var pdDialog: ProgressDialog? = null
    private var staffId: Int? = null
    private var staffName: String? = ""
    var selectedFilter: String? = null
    lateinit var leadsAdapter: LeadsDisplayAdapter
    lateinit var sharedPreference: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        window.statusBarColor = getResources().getColor(R.color.theme_red)
        supportActionBar?.setBackgroundDrawable(ColorDrawable(resources.getColor(R.color.theme_red)))

        sharedPreference = getSharedPreferences("itmleadPref", Context.MODE_PRIVATE)
        callSharedPref()


        val bundle = intent.extras


        if (bundle != null) {
            staffId = bundle.getInt("staffId")
            staffName = bundle.getString("staffName")
        }
        Log.e("LEAD", "onCreate: $staffId")

        initView()
        callCountApi()
    }

    private fun callCountApi() {
        pdDialog = ProgressDialog(this@DashBoardActivity)
        pdDialog!!.setTitle("Please wait...")
        pdDialog!!.setCancelable(false)

        val url = Api.COUNT_LEAD
        Log.e("LOGIN", "res_login $url")
        pdDialog!!.show()
        val stringRequest = object : StringRequest(
            Request.Method.POST, url.toString(),
            Response.Listener<String> { response ->
                pdDialog!!.dismiss()
                Log.e("LOGIN", "res_login " + response!!)
                try {
                    val jsonObject = JSONObject(response)
                    val statusArray = jsonObject.getJSONArray("status_counts")

                    var new = 0
                    var follow = 0
                    var interested = 0
                    var noresp = 0
                    var cold = 0
                    var hot = 0
                    var dead = 0
                    var confirm = 0
                    var applicationInProcess = 0
                    var visit = 0

                    for (i in 0 until statusArray.length()) {
                        val obj = statusArray.getJSONObject(i)

                        val status = obj.getString("lead_status")
                        val count = obj.getInt("total_count")

                        when (status) {
                            "1" -> new = count
                            "2" -> hot = count
                            "3" -> interested = count
                            "4" -> cold = count
                            "5" -> confirm = count
                            "6" -> dead = count
                            "7" -> applicationInProcess = count
                            "8" -> visit = count
                            "9" -> noresp = count
                        }
                    }

                    // Set values
                    binding.textNew.text = new.toString()
                    binding.textHot.text = hot.toString()
                    binding.textInterested.text = interested.toString()
                    binding.textCold.text = cold.toString()
                    binding.textConfirm.text = confirm.toString()
                    binding.textDead.text = dead.toString()
                    binding.textApplicationProcess.text = applicationInProcess.toString()
                    binding.textVisit.text = visit.toString()
                    binding.textNoResp.text = noresp.toString()


                } catch (e: Exception) {
                    e.printStackTrace()
                    Log.e("API Error", "Exception: ${e.message}")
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
                return params
            }
        }
        val requestQueue: RequestQueue = Volley.newRequestQueue(this)
        requestQueue.add(stringRequest)
    }

    private fun initView() {
        binding.textView2.text = staffName

        binding.logOutB.setOnClickListener {
            callLoginTime(staffId)

        }
        binding.searchLead.setOnQueryTextListener(object :
            SearchView.OnQueryTextListener {

            override fun onQueryTextSubmit(query: String?): Boolean {

                if (!query.isNullOrEmpty()) {

                    if (query.length < 10) {
                        Toast.makeText(
                            this@DashBoardActivity,
                            "Enter valid mobile number",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {

                        val intent = Intent(
                            this@DashBoardActivity,
                            SearchLeadActivity::class.java
                        )

                        intent.putExtra("mobile", query)
                        intent.putExtra("staffId", staffId)

                        startActivity(intent)
                    }
                }

                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                return false
            }
        })
        binding.cardNewLead.setOnClickListener {
            val login = Intent(this@DashBoardActivity, AssignNewLeadActivity::class.java)
            val bundle = Bundle()
            bundle.putInt("staffId", staffId!!)
            login.putExtras(bundle)
            Log.e("LOGIN", "User ID $staffId")
            startActivity(login)

        }
        binding.cardTodays.setOnClickListener {
            val login = Intent(this@DashBoardActivity, TodaysFollowLeadActivity::class.java)
            val bundle = Bundle()
            bundle.putInt("staffId", staffId!!)
            login.putExtras(bundle)
            Log.e("LOGIN", "User ID $staffId")
            startActivity(login)
        }

        binding.cardInterested.setOnClickListener {
            val login = Intent(this@DashBoardActivity, InterestedLeadActivity::class.java)
            val bundle = Bundle()
            bundle.putInt("staffId", staffId!!)
            login.putExtras(bundle)
            Log.e("LOGIN", "User ID $staffId")
            startActivity(login)
        }

        binding.cardNoResp.setOnClickListener {
            val login = Intent(this@DashBoardActivity, NoResponseLeadActivity::class.java)
            val bundle = Bundle()
            bundle.putInt("staffId", staffId!!)
            login.putExtras(bundle)
            Log.e("LOGIN", "User ID $staffId")
            startActivity(login)
        }

        binding.cardCold.setOnClickListener {
            val login = Intent(this@DashBoardActivity, ColdLeadActivity::class.java)
            val bundle = Bundle()
            bundle.putInt("staffId", staffId!!)
            login.putExtras(bundle)
            Log.e("LOGIN", "User ID $staffId")
            startActivity(login)
        }

        binding.cardHot.setOnClickListener {
            val login = Intent(this@DashBoardActivity, HotLeadActivity::class.java)
            val bundle = Bundle()
            bundle.putInt("staffId", staffId!!)
            login.putExtras(bundle)
            Log.e("LOGIN", "User ID $staffId")
            startActivity(login)
        }

        binding.cardDead.setOnClickListener {
            val login = Intent(this@DashBoardActivity, DeadLeadActivity::class.java)
            val bundle = Bundle()
            bundle.putInt("staffId", staffId!!)
            login.putExtras(bundle)
            Log.e("LOGIN", "User ID $staffId")
            startActivity(login)
        }
        binding.cardApplication.setOnClickListener {
            val login = Intent(this@DashBoardActivity, CampusVisitLeadActivity::class.java)
            val bundle = Bundle()
            bundle.putInt("staffId", staffId!!)
            login.putExtras(bundle)
            Log.e("LOGIN", "User ID $staffId")
            startActivity(login)
        }
        binding.cardCompleted.setOnClickListener {
            val login = Intent(this@DashBoardActivity, CompletedLeadActivity::class.java)
            val bundle = Bundle()
            bundle.putInt("staffId", staffId!!)
            login.putExtras(bundle)
            Log.e("LOGIN", "User ID $staffId")
            startActivity(login)
        }
    }

    private fun callLoginTime(staffId: Int?) {
        pdDialog = ProgressDialog(this@DashBoardActivity)
        pdDialog!!.setTitle("Please wait...")
        pdDialog!!.setCancelable(false)

        val url = Api.LOGIN_TIME
        Log.e("LOGIN", "res_login " + url!!)
        pdDialog!!.show()
        val stringRequest = object : StringRequest(
            Request.Method.POST, url.toString(),
            Response.Listener<String> { response ->
                pdDialog!!.dismiss()
                Log.e("LOGIN", "res_login " + response!!)

                try {
                    val jsonObject = JSONObject(response)

                    val error = jsonObject.getBoolean("error")
                    val message = jsonObject.getString("message")
                    val i = Intent(this@DashBoardActivity, LoginActivity::class.java)
                    startActivity(i)
                    finish()
                    if (!error) {
                        Toast.makeText(this@DashBoardActivity, "Logout Success", Toast.LENGTH_LONG).show()

                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                    Log.e("API Error", "Exception: ${e.message}")
                }

            },
            Response.ErrorListener { error ->
                pdDialog!!.dismiss()
                Log.e("RequestError", "Registration Error: $error")
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params: MutableMap<String, String> = HashMap()
                params["employee_id"] = staffId.toString()
                params["action"] = "logout"
                return params
            }
        }
        val requestQueue: RequestQueue = Volley.newRequestQueue(this)
        requestQueue.add(stringRequest)
    }

    override fun onResume() {
        super.onResume()

        callSharedPref()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent) // VERY IMPORTANT

        if (intent?.getBooleanExtra("refresh", false) == true) {
            callCountApi()
        }
    }

    private fun callSharedPref() {
        val new = sharedPreference.getInt("new_lead_count", 0)
        val follow = sharedPreference.getInt("follow_lead_count", 0)
        val interested = sharedPreference.getInt("interested_lead_count", 0)
        val noresp = sharedPreference.getInt("no_resp_lead_count", 0)
        val cold = sharedPreference.getInt("cold_lead_count", 0)
        val hot = sharedPreference.getInt("hot_lead_count", 0)
        val dead = sharedPreference.getInt("dead_lead_count", 0)

//        binding.imageView1.text = new.toString()
//        binding.imageView20.text = follow.toString()
//        binding.imageView23.text = interested.toString()
//        binding.imageView.text = noresp.toString()
//        binding.textCold.text = cold.toString()
//        binding.textHot.text = hot.toString()
//        binding.textDead.text = dead.toString()
        binding.textToday.text = follow.toString()
    }

}