package com.itmbu.itmleadcell

import android.app.ProgressDialog
import android.content.Intent
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.RequestQueue
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.itmbu.itmleadcell.adapter.LeadsDisplayAdapter
import com.itmbu.itmleadcell.api.Api
import com.itmbu.itmleadcell.databinding.ActivityLeadDisplayBinding
import com.itmbu.itmleadcell.databinding.ActivitySearchLeadBinding
import com.itmbu.itmleadcell.model.NewLeadsList
import org.json.JSONObject

class SearchLeadActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLeadDisplayBinding
    private var mobile = ""
    private var staffId = 0
    var pdDialog: ProgressDialog? = null
    lateinit var leadsAdapter: LeadsDisplayAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLeadDisplayBinding.inflate(layoutInflater)
        setContentView(binding.root)

        mobile = intent.getStringExtra("mobile").toString()
        staffId = intent.getIntExtra("staffId", 0)
        Log.e("mobile", "onCreate: $staffId")

        window.statusBarColor = getResources().getColor(R.color.theme_red)
        supportActionBar?.setBackgroundDrawable(ColorDrawable(resources.getColor(R.color.theme_red)))
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        searchLead() //
        binding.imageFilter.visibility = View.GONE
    }

    private fun searchLead() {
        pdDialog = ProgressDialog(this@SearchLeadActivity)
        pdDialog!!.setTitle("Please wait...")
        pdDialog!!.setCancelable(false)

        val url = Api.GET_STAFF_LEAD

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
                        val leadStatusId = recordObj.optString("leadstatusid")
                            .trim()
                            .toIntOrNull() ?: 1
                        val mobileNo = recordObj.getString("smob")
                        val leadStatus = recordObj.getString("leadstatus_text")


                        // Filter using mobile number
                        if (mobileNo.contains(mobile)) {

                            val lead = NewLeadsList(
                                leadId,
                                sName,
                                mobileNo,
                                leadStatusId,
                                leadStatus
                            )

                            leadsList.add(lead)
                        }
                    }
                    
                    if (leadsList.isNotEmpty()) {

                        leadsAdapter = LeadsDisplayAdapter(this, leadsList)

                        binding.recycleCategory.layoutManager =
                            LinearLayoutManager(this)

                        binding.recycleCategory.adapter = leadsAdapter

                        leadsAdapter.onCategoryItemClickListener =
                            object : LeadsDisplayAdapter.OnCategoryItemClickListener {

                                override fun onCategoryItemClick(leads: NewLeadsList) {

                                    val bundle = Bundle()

                                    bundle.putInt("leadId", leads.leadId)
                                    bundle.putString("studentName", leads.sName)
                                    bundle.putInt("leadStatusId", leads.leadStatusId)
                                    bundle.putString("leadStatus", leads.leadStatus)
                                    bundle.putInt("staffId", staffId!!)

                                    val intent = Intent(
                                        this@SearchLeadActivity,
                                        ViewLeadActivity::class.java
                                    )

                                    intent.putExtras(bundle)

                                    startActivity(intent)
                                }
                            }

                    } else {

                        Toast.makeText(
                            this,
                            "Lead Not Found",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                    Log.e("category_error", "Error: ${e.message}")
                }

            },
            Response.ErrorListener { error ->
                pdDialog!!.dismiss()
                Log.e("RequestError", "Registration Error: $error")
                Toast.makeText(applicationContext, "Something went wrong", Toast.LENGTH_LONG)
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
}