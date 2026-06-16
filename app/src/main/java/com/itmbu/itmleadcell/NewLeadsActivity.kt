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

class NewLeadsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLeadDisplayBinding
    var pdDialog: ProgressDialog? = null
    var staffId: Int? = null
    private var selectedFilter: String? = null
    lateinit var leadsAdapter: LeadsDisplayAdapter
    lateinit var sharedPreference: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLeadDisplayBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor = getResources().getColor(R.color.theme_red)
        supportActionBar?.setBackgroundDrawable(ColorDrawable(resources.getColor(R.color.theme_red)))
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }


        sharedPreference = getSharedPreferences("itmleadPref", Context.MODE_PRIVATE)
        val bundle = intent.extras
        // Check if the Bundle is not null
        if (bundle != null) {
            staffId = bundle.getInt("staffId")
        }
        Log.e("LEAD", "onCreate: $staffId")

        init()
    }

    private fun init(){
        binding.imageFilter.setOnClickListener {
            val dialogView = layoutInflater.inflate(R.layout.dialog_lead_status, null)
            val bottomSheetDialog = BottomSheetDialog(this)
            bottomSheetDialog.setContentView(dialogView)

            val cb1 = dialogView.findViewById<CheckBox>(R.id.checkboxCold)
            val cb2 = dialogView.findViewById<CheckBox>(R.id.checkboxHot)
            val cb3 = dialogView.findViewById<CheckBox>(R.id.checkboxInter)
            val cb4 = dialogView.findViewById<CheckBox>(R.id.checkboxNotInter)
            val cb5 = dialogView.findViewById<CheckBox>(R.id.checkboxNoResp)
            val cb6 = dialogView.findViewById<CheckBox>(R.id.checkboxCompleted)
            val cb7 = dialogView.findViewById<CheckBox>(R.id.checkboxNew)
            val btnDone = dialogView.findViewById<Button>(R.id.btnDone)
            btnDone.visibility = View.GONE

            val checkboxes = listOf(cb1, cb2, cb3, cb4, cb5, cb6, cb7)

            // Restore previously selected
            when (selectedFilter) {
                "Cold" -> cb1.isChecked = true
                "Hot" -> cb2.isChecked = true
                "Interested" -> cb3.isChecked = true
                "Not Interested" -> cb4.isChecked = true
                "Not Response" -> cb5.isChecked = true
                "Completed" -> cb6.isChecked = true
                "New" -> cb7.isChecked = true
            }

            // Ensure only one is checked at a time
            checkboxes.forEach { checkbox ->
                checkbox.setOnCheckedChangeListener { buttonView, isChecked ->
                    if (isChecked) {
                        checkboxes.filter { it != buttonView }.forEach { it.isChecked = false }
                        selectedFilter = checkbox.text.toString() // Save selection
                        Toast.makeText(this, "Selected: $selectedFilter", Toast.LENGTH_SHORT).show()
                        leadsAdapter.filterByStatus(selectedFilter)
                        bottomSheetDialog.dismiss()
                    }
                }
            }

            bottomSheetDialog.show()
        }


        callLeadsApi()

    }

    // look at this section
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        val inflater: MenuInflater = menuInflater
        inflater.inflate(R.menu.filter_menu,menu)
        return super.onCreateOptionsMenu(menu)
    }

    private fun callLeadsApi() {
        pdDialog = ProgressDialog(this@NewLeadsActivity)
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
                        val leadStatusId = recordObj.getInt("leadstatusid")
                        val leadStatus = recordObj.getString("leadstatus_text")

//                        val sid = recordObj.getInt("sid")
//                        val sname = recordObj.getString("sname")
//                        val semail = recordObj.getString("semail")
//                        val smob = recordObj.getString("smob")
//                        val city = recordObj.getString("city")
//                        val grade12 = recordObj.getString("grade_12")
//                        val grade10 = recordObj.getString("grade_10")
//                        val created = recordObj.getString("created_at")
//                        val status = recordObj.getString("status")
//                        val source = recordObj.getString("source")
//                        val courseId = recordObj.getString("cid")
//                        val courseName = recordObj.getString("cname")
//                        val allocatedOn = recordObj.getString("allocated_on")
//
//                        val lead = LeadsList(
//                            sid, sname, semail, smob, city, grade12, grade10, created,
//                            status, source, courseId, courseName, allocatedOn
//                        )
                        val lead = NewLeadsList(leadId,sName,"",leadStatusId,leadStatus)
                        leadsList.add(lead)
                    }

                    // Setup RecyclerView
                    leadsAdapter = LeadsDisplayAdapter(this, leadsList)
                    binding.recycleCategory.layoutManager = LinearLayoutManager(this)
                    binding.recycleCategory.adapter = leadsAdapter
                    val totalCount = leadsList.size
                    val editor = sharedPreference.edit()
                    editor.putInt("new_lead_count", totalCount)
                    editor.apply()

                    leadsAdapter.onCategoryItemClickListener = object : LeadsDisplayAdapter.OnCategoryItemClickListener {
                        override fun onCategoryItemClick(leads: NewLeadsList) {
                            val bundle = Bundle()
                            bundle.putInt("leadId", leads.leadId)
                            bundle.putString("studentName", leads.sName)
                            bundle.putInt("leadStatusId", leads.leadStatusId)
                            bundle.putString("leadStatus", leads.leadStatus)
                            bundle.putInt("staffId", staffId!!)

                            val intent = Intent(this@NewLeadsActivity, ViewLeadActivity::class.java)
                            intent.putExtras(bundle)
                            startActivity(intent)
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
                return params
            }
        }
        val requestQueue: RequestQueue = Volley.newRequestQueue(this)
        requestQueue.add(stringRequest)
    }

}