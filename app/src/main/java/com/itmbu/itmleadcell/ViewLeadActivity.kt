package com.itmbu.itmleadcell

import android.Manifest
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.Dialog
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.CallLog
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.itmbu.itmleadcell.databinding.ActivityViewLeadBinding
import com.itmbu.itmleadcell.api.Api
import com.itmbu.itmleadcell.model.Branch
import com.itmbu.itmleadcell.model.City
import com.itmbu.itmleadcell.model.Course
import com.itmbu.itmleadcell.model.NewLeadsList
import com.itmbu.itmleadcell.model.Outcome
import com.itmbu.itmleadcell.model.State
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ViewLeadActivity : AppCompatActivity() {
    private var parsedDate: Date? = null
    private lateinit var binding: ActivityViewLeadBinding
    private var pdDialog: ProgressDialog? = null
    private var leadId: Int? = null
    private var studentName: String? = ""
    private var leadStatusId: Int? = null
    private var leadStatus: String? = ""
    private var createdOn: String? = ""
    private lateinit var telephonyManager: TelephonyManager
    private var isCalling = false
    private var totalDuration: Int? = null
    private var mobNumber: String? = null
    private var callingType: String? = "Uncontactable"
    private var callingStatus: String? = "Not connected"
    private var callingDate: String? = null
    private var followupDate: String? = null
    private var needBroucher: Int? = 0
    private var selectedCallDisposition: String = ""
    private var selectedReason: String = ""
    private var selectedBroucher: String = ""
    private var selectedLeadStatus: String = ""
    private var selectedCallOutcome: String = ""
    private var selectedCourseId: String = ""
    private var selectedBranchId: String = ""
    private var selectedOutcomeId: String = "1"
    private var selectedStateId: String = ""
    private var selectedCityId: String = ""
    private var staffId: Int? = null
    // Convert to display format
    private val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val outputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    private val cityList = ArrayList<City>()
    private val stateList = ArrayList<State>()
    private val outcomeList = ArrayList<Outcome>()
    private val courseList = ArrayList<Course>()
    private val branchList = ArrayList<Branch>()
    var selectedCityIdFromApi: Int? = null
    var apiCourseId: Int? = null
    var apiStateId: Int? = null
    var apiCityId: Int? = null
    var apiStatusId: Int? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewLeadBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        val navIcon = binding.toolbar.navigationIcon
        navIcon?.setTint(ContextCompat.getColor(this, R.color.white))
        binding.toolbar.navigationIcon = navIcon
        supportActionBar?.title = "Leads Data"

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
//            val login = Intent(this@ViewLeadActivity, NewLeadsActivity::class.java)
//            val bundle = Bundle()
//            bundle.putInt("staffId", staffId!!)
//            login.putExtras(bundle)
//            startActivity(login)
//            finish()
        }


        val bundle = intent.extras

        // Check if the Bundle is not null
        if (bundle != null) {
            staffId = bundle.getInt("staffId")
            leadId = bundle.getInt("leadId")
            studentName = bundle.getString("studentName")
            leadStatusId = bundle.getInt("leadStatusId")
            leadStatus = bundle.getString("leadStatus")
        }
        Log.e("LEAD", "onCreate: $leadId")

        // Listen to call state
        telephonyManager = getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_PHONE_STATE
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            // Permission already granted, now start listening
            telephonyManager.listen(callStateListener, PhoneStateListener.LISTEN_CALL_STATE)
        } else {
            // Ask for permission
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_PHONE_STATE),
                101
            )
        }

        init()
    }

    private fun init() {

        callStateApi()

        val labelDis = "Call Disposition"
        val asterisk = " *"
        val coloredDis = SpannableString(labelDis + asterisk)
        coloredDis.setSpan(ForegroundColorSpan(Color.RED), labelDis.length, coloredDis.length, 0)
        binding.textCallDisposition.hint = coloredDis

        val labelOut = "Outcome"
        val coloredOut = SpannableString(labelOut + asterisk)
        coloredOut.setSpan(ForegroundColorSpan(Color.RED), labelOut.length, coloredOut.length, 0)
        binding.spinnerOutcome.hint = coloredOut

        val labelRes = "Reason"
        val coloredRes = SpannableString(labelRes + asterisk)
        coloredRes.setSpan(ForegroundColorSpan(Color.RED), labelRes.length, coloredRes.length, 0)
        binding.textCallReason.hint = coloredRes

        val labelFollow = "Next FollowUp Date"
        val coloredFollow = SpannableString(labelFollow + asterisk)
        coloredFollow.setSpan(
            ForegroundColorSpan(Color.RED),
            labelFollow.length,
            coloredFollow.length,
            0
        )
        binding.textCallFollowUp.hint = coloredFollow

        val labelLeadStatus = "Lead Status"
        val coloredLead = SpannableString(labelLeadStatus + asterisk)
        coloredLead.setSpan(
            ForegroundColorSpan(Color.RED),
            labelLeadStatus.length,
            coloredLead.length,
            0
        )

        binding.imageCall.setOnClickListener {
            val sMob = binding.textMobile.text.toString()
            Log.e("mob", "onCreate: $sMob")
            if (!sMob.isNullOrEmpty()) {
                val callPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                val logPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG)

                if (callPermission == PackageManager.PERMISSION_GRANTED &&
                    logPermission == PackageManager.PERMISSION_GRANTED) {

                    // Both permissions are granted, proceed with the call
                    Log.e("VIEWLEAD", "callLeadsViewApi: $sMob")
                    val intent = Intent(Intent.ACTION_CALL).apply {
                        data = Uri.parse("tel:$sMob")
                    }
                    startActivity(intent)

                } else {
                    // Request both permissions if not granted
                    ActivityCompat.requestPermissions(
                        this,
                        arrayOf(Manifest.permission.CALL_PHONE, Manifest.permission.READ_CALL_LOG),
                        1
                    )
                }
            }
        }

        binding.imageWA.setOnClickListener {
            val sMob = binding.textMobile.text.toString().trim()

            if (sMob.isEmpty()) {
                Toast.makeText(this, "Mobile number not available", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val mobileNo = sMob.replace(Regex("[^0-9]"), "")

            // If number is Indian and contains only 10 digits
            val whatsappNumber = if (mobileNo.length == 10) {
                "91$mobileNo"
            } else {
                mobileNo
            }

            // Admission message
            val message = """
        Hello Student,
        
        🎓 Admission Information
        
        We are pleased to inform you about the admission process.
        
        Please follow the steps:
        • Go to the ITM SLS Baroda University sites.
        • Click to Apply on the Home page.
        • Fill the Information as per the 12th Mark sheet.
        • Pay now the token amount.
        • Next step is the upload document.
        
        Thank you.
        
        Regards,
        Admission Department
    """.trimIndent()

            try {
                val url = "https://wa.me/$whatsappNumber?text=${Uri.encode(message)}"

                val intent = Intent(Intent.ACTION_VIEW)
                intent.data = Uri.parse(url)
                startActivity(intent)

            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    "WhatsApp is not available",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        binding.edittextCallDisposition.setOnClickListener {
            val dialogView = layoutInflater.inflate(R.layout.dialog_call_disposition, null)
            val bottomSheetDialog = BottomSheetDialog(this)
            bottomSheetDialog.setContentView(dialogView)

            val cb1 = dialogView.findViewById<CheckBox>(R.id.checkboxHadConversation)
            val cb2 = dialogView.findViewById<CheckBox>(R.id.checkboxUncontactable)
            val cb3 = dialogView.findViewById<CheckBox>(R.id.checkboxInvalid)
            val btnDone = dialogView.findViewById<Button>(R.id.btnDone)

            // Only one can be selected at a time
            val checkboxes = listOf(cb1, cb2, cb3)
            checkboxes.forEach { checkbox ->
                checkbox.setOnCheckedChangeListener { buttonView, isChecked ->
                    if (isChecked) {
                        checkboxes.filter { it != buttonView }.forEach { it.isChecked = false }
                    }
                }
            }

            // Restore checked state
            when (selectedCallDisposition) {
                "Had a Conversation" -> cb1.isChecked = true
                "Uncontactable" -> cb2.isChecked = true
                "Invalid" -> cb3.isChecked = true
            }

            btnDone.setOnClickListener {
                val result = when {
                    cb1.isChecked -> "Had a Conversation"
                    cb2.isChecked -> "Uncontactable"
                    cb3.isChecked -> "Invalid"
                    else -> ""
                }

                selectedCallDisposition = result
                binding.edittextCallDisposition.setText(result)

                // Show/hide fields based on result
                when {
                    result.contains("Had a Conversation") -> {
//                        binding.TextInputLayoutOutcome.visibility = View.VISIBLE
                        binding.textCallReason.visibility = View.VISIBLE
                        binding.textNeedBroucher.visibility = View.VISIBLE
                    }

                    result.contains("Uncontactable") || result.contains("Invalid") -> {
//                        binding.TextInputLayoutOutcome.visibility = View.GONE
                        binding.textCallReason.visibility = View.VISIBLE
//                        binding.textCallFollowUp.visibility = View.VISIBLE
                    }

                    else -> {
//                        binding.TextInputLayoutOutcome.visibility = View.GONE
                        binding.textCallReason.visibility = View.GONE
//                        binding.textCallFollowUp.visibility = View.GONE
                        binding.textNeedBroucher.visibility = View.GONE
                    }
                }
                bottomSheetDialog.dismiss()
            }

            bottomSheetDialog.show()
        }

//        binding.edittextReason.setOnClickListener {
//            if (selectedCallOutcome == "Cold") {
//                val dialogView = layoutInflater.inflate(R.layout.dialog_call_reason_cold, null)
//                val bottomSheetDialog = BottomSheetDialog(this)
//                bottomSheetDialog.setContentView(dialogView)
//
//                val cb1 = dialogView.findViewById<CheckBox>(R.id.checkboxCallmelater)
//                val cb2 = dialogView.findViewById<CheckBox>(R.id.checkboxNeedtodiscuss)
//                val cb3 = dialogView.findViewById<CheckBox>(R.id.checkboxWaitingresult)
//                val cb4 = dialogView.findViewById<CheckBox>(R.id.checkboxNottherighttime)
//                val btnDone = dialogView.findViewById<Button>(R.id.btnDone)
//
//                // Restore checked state
//                selectedReason.split(", ").forEach { item ->
//                    when (item) {
//                        "Call me Later" -> cb1.isChecked = true
//                        "Need to Discuss" -> cb2.isChecked = true
//                        "Waiting for Results" -> cb3.isChecked = true
//                        "Not the Right Time" -> cb4.isChecked = true
//                    }
//                }
//
//                // Only one can be selected at a time
//                val checkboxes = listOf(cb1, cb2, cb3, cb4)
//                checkboxes.forEach { checkbox ->
//                    checkbox.setOnCheckedChangeListener { buttonView, isChecked ->
//                        if (isChecked) {
//                            checkboxes.filter { it != buttonView }
//                                .forEach { it.isChecked = false }
//                        }
//                    }
//                }
//
//                btnDone.setOnClickListener {
//                    val selected = mutableListOf<String>()
//                    if (cb1.isChecked) selected.add("Call me Later")
//                    if (cb2.isChecked) selected.add("Need to Discuss")
//                    if (cb3.isChecked) selected.add("Waiting for Results")
//                    if (cb4.isChecked) selected.add("Not the Right Time")
//
//                    val result = selected.joinToString(", ")
//                    selectedReason = result
//                    binding.edittextReason.setText(result)
//                    bottomSheetDialog.dismiss()
//                }
//                bottomSheetDialog.show()
//            } else if (selectedCallOutcome == "Interested") {
//                val dialogView = layoutInflater.inflate(R.layout.dialog_call_reason_interested, null)
//                val bottomSheetDialog = BottomSheetDialog(this)
//                bottomSheetDialog.setContentView(dialogView)
//
//                val cb1 = dialogView.findViewById<CheckBox>(R.id.checkboxVerypositive)
//                val cb2 = dialogView.findViewById<CheckBox>(R.id.checkboxNeedtovisitcampus)
//                val cb3 = dialogView.findViewById<CheckBox>(R.id.checkboxDiscusswithparents)
//                val cb4 = dialogView.findViewById<CheckBox>(R.id.checkboxContactmelater)
//                val btnDone = dialogView.findViewById<Button>(R.id.btnDone)
//
//                // Restore checked state
//                selectedReason.split(", ").forEach { item ->
//                    when (item) {
//                        "Very Positive" -> cb1.isChecked = true
//                        "Need to Visit Campus" -> cb2.isChecked = true
//                        "Discuss with Parents" -> cb3.isChecked = true
//                        "Contact me Later" -> cb4.isChecked = true
//                    }
//                }
//
//                // Only one can be selected at a time
//                val checkboxes = listOf(cb1, cb2, cb3, cb4)
//                checkboxes.forEach { checkbox ->
//                    checkbox.setOnCheckedChangeListener { buttonView, isChecked ->
//                        if (isChecked) {
//                            checkboxes.filter { it != buttonView }
//                                .forEach { it.isChecked = false }
//                        }
//                    }
//                }
//
//                btnDone.setOnClickListener {
//                    val selected = mutableListOf<String>()
//                    if (cb1.isChecked) selected.add("Very Positive")
//                    if (cb2.isChecked) selected.add("Need to Visit Campus")
//                    if (cb3.isChecked) selected.add("Discuss with Parents")
//                    if (cb4.isChecked) selected.add("Contact me Later")
//
//                    val result = selected.joinToString(", ")
//                    selectedReason = result
//                    binding.edittextReason.setText(result)
//                    bottomSheetDialog.dismiss()
//                }
//                bottomSheetDialog.show()
//            } else if (selectedCallOutcome == "Not Interested") {
//                val dialogView =
//                    layoutInflater.inflate(R.layout.dialog_call_reason_not_interested, null)
//                val bottomSheetDialog = BottomSheetDialog(this)
//                bottomSheetDialog.setContentView(dialogView)
//
//                val cb1 = dialogView.findViewById<CheckBox>(R.id.checkboxFeestructure)
//                val cb2 = dialogView.findViewById<CheckBox>(R.id.checkboxJoiningelsewhere)
//                val cb3 = dialogView.findViewById<CheckBox>(R.id.checkboxNotlooking)
//                val cb4 = dialogView.findViewById<CheckBox>(R.id.checkboxCalldisconnect)
//                val btnDone = dialogView.findViewById<Button>(R.id.btnDone)
//
//                // Restore checked state
//                selectedReason.split(", ").forEach { item ->
//                    when (item) {
//                        "Fee Structure" -> cb1.isChecked = true
//                        "Joining Elsewhere" -> cb2.isChecked = true
//                        "Not Looking for Any Program" -> cb3.isChecked = true
//                        "Call Disconnect" -> cb4.isChecked = true
//                    }
//                }
//
//                // Only one can be selected at a time
//                val checkboxes = listOf(cb1, cb2, cb3, cb4)
//                checkboxes.forEach { checkbox ->
//                    checkbox.setOnCheckedChangeListener { buttonView, isChecked ->
//                        if (isChecked) {
//                            checkboxes.filter { it != buttonView }
//                                .forEach { it.isChecked = false }
//                        }
//                    }
//                }
//
//                btnDone.setOnClickListener {
//                    val selected = mutableListOf<String>()
//                    if (cb1.isChecked) selected.add("Fee Structure")
//                    if (cb2.isChecked) selected.add("Joining Elsewhere")
//                    if (cb3.isChecked) selected.add("Not Looking for Any Program")
//                    if (cb4.isChecked) selected.add("Call Disconnect")
//
//                    val result = selected.joinToString(", ")
//                    selectedReason = result
//                    binding.edittextReason.setText(result)
//                    bottomSheetDialog.dismiss()
//                }
//                bottomSheetDialog.show()
//            } else if (selectedCallDisposition == "Uncontactable") {
//                val dialogView = layoutInflater.inflate(R.layout.dialog_call_reason_uncontact, null)
//                val bottomSheetDialog = BottomSheetDialog(this)
//                bottomSheetDialog.setContentView(dialogView)
//
//                val cb1 = dialogView.findViewById<CheckBox>(R.id.checkboxCallnotreceived)
//                val cb2 = dialogView.findViewById<CheckBox>(R.id.checkboxSwitchedOff)
//                val cb3 = dialogView.findViewById<CheckBox>(R.id.checkboxNotReachable)
//                val cb4 = dialogView.findViewById<CheckBox>(R.id.checkboxRinging)
//                val btnDone = dialogView.findViewById<Button>(R.id.btnDone)
//
//                // Restore checked state
//                selectedReason.split(", ").forEach { item ->
//                    when (item) {
//                        "Call not Received" -> cb1.isChecked = true
//                        "Switched Off" -> cb2.isChecked = true
//                        "Not Reachable" -> cb3.isChecked = true
//                        "Ringing" -> cb4.isChecked = true
//                    }
//                }
//
//                // Only one can be selected at a time
//                val checkboxes = listOf(cb1, cb2, cb3, cb4)
//                checkboxes.forEach { checkbox ->
//                    checkbox.setOnCheckedChangeListener { buttonView, isChecked ->
//                        if (isChecked) {
//                            checkboxes.filter { it != buttonView }
//                                .forEach { it.isChecked = false }
//                        }
//                    }
//                }
//
//                btnDone.setOnClickListener {
//                    val selected = mutableListOf<String>()
//                    if (cb1.isChecked) selected.add("Call not Received")
//                    if (cb2.isChecked) selected.add("Switched Off")
//                    if (cb3.isChecked) selected.add("Not Reachable")
//                    if (cb4.isChecked) selected.add("Ringing")
//
//                    val result = selected.joinToString(", ")
//                    selectedReason = result
//                    binding.edittextReason.setText(result)
//                    bottomSheetDialog.dismiss()
//                }
//                bottomSheetDialog.show()
//            } else if (selectedCallDisposition == "Invalid") {
//                val dialogView = layoutInflater.inflate(R.layout.dialog_call_reason_invalid, null)
//                val bottomSheetDialog = BottomSheetDialog(this)
//                bottomSheetDialog.setContentView(dialogView)
//
//                val cb1 = dialogView.findViewById<CheckBox>(R.id.checkboxNumberinvalid)
//                val cb2 = dialogView.findViewById<CheckBox>(R.id.checkboxWrongnumber)
//                val cb3 = dialogView.findViewById<CheckBox>(R.id.checkboxTemporaryout)
//                val cb4 = dialogView.findViewById<CheckBox>(R.id.checkboxIncomingnot)
//                val btnDone = dialogView.findViewById<Button>(R.id.btnDone)
//
//                // Restore checked state
//                selectedReason.split(", ").forEach { item ->
//                    when (item) {
//                        "Number Invalid" -> cb1.isChecked = true
//                        "Wrong Number" -> cb2.isChecked = true
//                        "Temporary Out of Service" -> cb3.isChecked = true
//                        "Incoming not Available" -> cb4.isChecked = true
//                    }
//                }
//
//                // Only one can be selected at a time
//                val checkboxes = listOf(cb1, cb2, cb3, cb4)
//                checkboxes.forEach { checkbox ->
//                    checkbox.setOnCheckedChangeListener { buttonView, isChecked ->
//                        if (isChecked) {
//                            checkboxes.filter { it != buttonView }
//                                .forEach { it.isChecked = false }
//                        }
//                    }
//                }
//
//                btnDone.setOnClickListener {
//                    val selected = mutableListOf<String>()
//                    if (cb1.isChecked) selected.add("Number Invalid")
//                    if (cb2.isChecked) selected.add("Wrong Number")
//                    if (cb3.isChecked) selected.add("Temporary Out of Service")
//                    if (cb4.isChecked) selected.add("Incoming not Available")
//
//                    val result = selected.joinToString(", ")
//                    selectedReason = result
//                    binding.edittextReason.setText(result)
//                    bottomSheetDialog.dismiss()
//                }
//                bottomSheetDialog.show()
//            }
//        }

        binding.edittextFollowUp.setOnClickListener {
            val calendar = Calendar.getInstance()
            parsedDate?.let { calendar.time = it }

            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePicker = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val selectedCalendar = Calendar.getInstance().apply {
                    set(selectedYear, selectedMonth, selectedDay)
                }

                val newDisplayDate = outputFormat.format(selectedCalendar.time)
                val newStorageDate = inputFormat.format(selectedCalendar.time)

                // Update EditText and storage variable
                binding.edittextFollowUp.setText(newDisplayDate)
                followupDate = newStorageDate
            }, year, month, day)
            datePicker.datePicker.minDate = System.currentTimeMillis() - 1000
            datePicker.show()
        }

        binding.edittextNeedBroucher.setOnClickListener {
            val dialogView = layoutInflater.inflate(R.layout.dialog_need_broucher, null)
            val bottomSheetDialog = BottomSheetDialog(this)
            bottomSheetDialog.setContentView(dialogView)

            val cb1 = dialogView.findViewById<CheckBox>(R.id.checkboxYes)
            val cb2 = dialogView.findViewById<CheckBox>(R.id.checkboxNo)
            val btnDone = dialogView.findViewById<Button>(R.id.btnDone)

            // Restore checked state
            selectedBroucher.split(", ").forEach { item ->
                when (item) {
                    "Yes" -> cb1.isChecked = true
                    "No" -> cb2.isChecked = true
                }
            }

            // Only one can be selected at a time
            val checkboxes = listOf(cb1, cb2)
            checkboxes.forEach { checkbox ->
                checkbox.setOnCheckedChangeListener { buttonView, isChecked ->
                    if (isChecked) {
                        checkboxes.filter { it != buttonView }.forEach { it.isChecked = false }
                    }
                }
            }

            btnDone.setOnClickListener {
                val selected = mutableListOf<String>()
                if (cb1.isChecked) selected.add("Yes")
                if (cb2.isChecked) selected.add("No")

                val result = selected.joinToString(", ")
                selectedBroucher = result
                binding.edittextNeedBroucher.setText(result)
                bottomSheetDialog.dismiss()
            }
            bottomSheetDialog.show()
        }


        binding.buttonSave.setOnClickListener {
            val broucher = binding.edittextNeedBroucher.text.toString()
            if (broucher == "Yes") {
                needBroucher == 1
            } else {
                needBroucher == 0
            }

            // Validate Call Disposition
            if (binding.edittextCallDisposition.text.isNullOrBlank()) {
                Toast.makeText(this@ViewLeadActivity, "Select Call Disposition", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }

            if (binding.edittextFollowUp.text.isNullOrBlank()) {
                Toast.makeText(this@ViewLeadActivity, "Select Follow Up Date", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }

            // Validate Call Outcome only if it's visible
            if (binding.spinnerOutcome.text.isNullOrBlank()) {
                Toast.makeText(this@ViewLeadActivity, "Select Call Outcome", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Validate Reason only if visible
            if (binding.textCallReason.isVisible && binding.edittextReason.text.isNullOrBlank()) {
                Toast.makeText(this@ViewLeadActivity, "Select Reason", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            callLogPostApi(totalDuration, mobNumber, callingType, callingStatus, callingDate)

        }

    }

    private fun callBranchApi(courseId: Int) {
        val url = Api.BRANCH
        val request = object : StringRequest(Method.POST, url,
            Response.Listener { response ->

                try {
                    val jsonObject = JSONObject(response)
                    val array = jsonObject.getJSONArray("records")
                    branchList.clear()

                    for (i in 0 until array.length()) {

                        val branchObj = array.getJSONObject(i)

                        val bId = branchObj.getInt("bid")
                        val cId = branchObj.getInt("cid")
                        val bName = branchObj.getString("bname")
                        val bDesc = branchObj.getString("bdesc")
                        val bStatus = branchObj.getInt("bstatus")
                        val created = branchObj.getString("created_at")

                        branchList.add(Branch(bId,cId, bName, bDesc, bStatus, created))
                    }

                    setBranchSpinner()

                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "Parsing error", Toast.LENGTH_SHORT).show()
                }

            },
            Response.ErrorListener {
                Toast.makeText(this, "City API Error", Toast.LENGTH_SHORT).show()
            }) {

            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["courseid"] = courseId.toString()
                return params
            }
        }

        Volley.newRequestQueue(this).add(request)

    }

    private fun setBranchSpinner() {
        val adapterBranch = ArrayAdapter(this@ViewLeadActivity,
            android.R.layout.simple_dropdown_item_1line,
            branchList
        )
        binding.spinnerBranch.setAdapter(adapterBranch)
        binding.spinnerBranch.threshold = 1

        binding.spinnerBranch.addTextChangedListener { text ->
            adapterBranch.filter.filter(text)
        }
        binding.spinnerBranch.setOnItemClickListener { parent, _, position, _ ->
            val selectedBranch = parent.getItemAtPosition(position) as Branch
            selectedBranchId = selectedBranch.bid.toString()
            val branchName = selectedBranch.name
            val branchId = selectedBranch.bid

            Log.d("STATION", "Name: $branchName, ID: $branchId")
        }
    }

    private fun callCourseApi() {
        val url = Api.COURSE
        Log.e("LOGIN", "res_login$url")
        showLoading()
        val stringRequest = object : StringRequest(
            Request.Method.POST, url.toString(), Response.Listener<String> { response ->

                Log.e("LOGIN","res_login "+ response!!)
                try {
                    val jsonObject = JSONObject(response)
                    val status = !jsonObject.getBoolean("error")
                    callOutcomeApi()
                    if (status) {
                        val dataArray = jsonObject.getJSONArray("records")

                        for (i in 0 until dataArray.length()) {
                            val courseObj = dataArray.getJSONObject(i)

                            val cId = courseObj.getInt("cid")
                            val cName = courseObj.getString("cname")
                            val cDesc = courseObj.getString("cdesc")
                            val cStatus = courseObj.getInt("cstatus")
                            val created = courseObj.getString("created_at")

                            courseList.add(Course(cId, cName, cDesc, cStatus, created))
                        }

                        val adapterCourse = ArrayAdapter(this@ViewLeadActivity,
                            android.R.layout.simple_dropdown_item_1line,
                            courseList
                        )
                        binding.spinnerCourse.setAdapter(adapterCourse)
                        binding.spinnerCourse.threshold = 1

                        binding.spinnerCourse.addTextChangedListener { text ->
                            adapterCourse.filter.filter(text)
                        }
                        binding.spinnerCourse.setOnItemClickListener { parent, _, position, _ ->
                            val selectedCourse = parent.getItemAtPosition(position) as Course
                            selectedCourseId = selectedCourse.id.toString()
                            val courseName = selectedCourse.name
                            val courseId = selectedCourse.id
                            callBranchApi(courseId)

                            Log.d("STATION", "Name: $courseName, ID: $courseId")
                        }

                    } else {
                        Toast.makeText(this@ViewLeadActivity, "Something went wrong!", Toast.LENGTH_LONG).show()
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                    Log.e("API Error", "Exception: ${e.message}")
                }
            },
            Response.ErrorListener { error ->
                hideLoading()
                Log.e("RequestError", "Registration Error: $error")
                Toast.makeText(this@ViewLeadActivity, "Something went wrong !!", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params: MutableMap<String, String> = HashMap()
                return params
            }
        }
        val requestQueue: RequestQueue = Volley.newRequestQueue(this)
        requestQueue.add(stringRequest)

    }

    private fun callOutcomeApi() {
        val url = Api.OUTCOME
        Log.e("LOGIN", "res_login$url")
        showLoading()
        val stringRequest = object : StringRequest(
            Request.Method.POST, url.toString(), Response.Listener<String> { response ->

                Log.e("LOGIN","res_login "+ response!!)
                try {
                    val jsonObject = JSONObject(response)
                    val status = !jsonObject.getBoolean("error")
                    callLeadsViewApi()
                    if (status) {
                        val dataArray = jsonObject.getJSONArray("records")

                        for (i in 0 until dataArray.length()) {
                            val stateObj = dataArray.getJSONObject(i)

                            val id = stateObj.getInt("st_id")
                            val statusName = stateObj.getString("st_name")

                            if (statusName.equals("New", ignoreCase = true)) continue
                            outcomeList.add(Outcome(id, statusName))
                        }

                        val adapterState = ArrayAdapter(this@ViewLeadActivity,
                            android.R.layout.simple_dropdown_item_1line,
                            outcomeList
                        )
                        binding.spinnerOutcome.setAdapter(adapterState)
                        binding.spinnerOutcome.threshold = 1

                        binding.spinnerOutcome.setOnClickListener {
                            binding.spinnerOutcome.showDropDown()
                        }

                         // Also open on focus
                        binding.spinnerOutcome.setOnFocusChangeListener { _, hasFocus ->
                            if (hasFocus) binding.spinnerOutcome.showDropDown()
                        }
                        binding.spinnerOutcome.setOnItemClickListener { parent, _, position, _ ->
                            val selectedStatus = parent.getItemAtPosition(position) as Outcome
                            selectedOutcomeId = selectedStatus.id.toString()
                            val statusName = selectedStatus.name
                            val statusId = selectedStatus.id

                            Log.d("STATION", "Name: $statusName, ID: $statusId")
                        }

                    } else {
                        Toast.makeText(this@ViewLeadActivity, "Something went wrong!", Toast.LENGTH_LONG).show()
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                    Log.e("API Error", "Exception: ${e.message}")
                }
            },
            Response.ErrorListener { error ->
                hideLoading()
                Log.e("RequestError", "Registration Error: $error")
                Toast.makeText(applicationContext, "Something went wrong !!", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params: MutableMap<String, String> = HashMap()
                return params
            }
        }
        val requestQueue: RequestQueue = Volley.newRequestQueue(this)
        requestQueue.add(stringRequest)
    }

    private fun callStateApi() {
        val url = Api.STATE_NAME
        Log.e("LOGIN", "res_login$url")
        showLoading()
        val stringRequest = object : StringRequest(
            Request.Method.GET, url.toString(), Response.Listener<String> { response ->

                Log.e("LOGIN","res_login "+ response!!)
                try {
                    val jsonObject = JSONObject(response)
                    val status = !jsonObject.getBoolean("error")
                    callCourseApi()
                    if (status) {
                        val dataArray = jsonObject.getJSONArray("records")

                        for (i in 0 until dataArray.length()) {
                            val stateObj = dataArray.getJSONObject(i)

                            val stateName = stateObj.getString("state_name")
                            val id = stateObj.getInt("s_id")

                            stateList.add(State(id, stateName))
                        }

                        val adapterState = ArrayAdapter(this@ViewLeadActivity,
                            android.R.layout.simple_dropdown_item_1line,
                            stateList
                        )
                        binding.spinnerState.setAdapter(adapterState)
                        binding.spinnerState.threshold = 1

                        binding.spinnerState.addTextChangedListener { text ->
                            adapterState.filter.filter(text)
                        }
                        binding.spinnerState.setOnItemClickListener { parent, _, position, _ ->
                            val selectedState = parent.getItemAtPosition(position) as State
                            selectedStateId = selectedState.id.toString()
                            val stateName = selectedState.name
                            val stateId = selectedState.id
                            callCityApi(stateId)

                            Log.d("STATION", "Name: $stateName, ID: $stateId")
                        }

                    } else {
                        Toast.makeText(this@ViewLeadActivity, "Something went wrong!", Toast.LENGTH_LONG).show()
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                    Log.e("API Error", "Exception: ${e.message}")
                }
            },
            Response.ErrorListener { error ->
                hideLoading()
                Log.e("RequestError", "Registration Error: $error")
                Toast.makeText(applicationContext, "Something went wrong !!", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params: MutableMap<String, String> = HashMap()
                return params
            }
        }
        val requestQueue: RequestQueue = Volley.newRequestQueue(this)
        requestQueue.add(stringRequest)
    }

    private fun callCityApi(stateId: Int) {
        val url = Api.CITY_NAME
        val request = object : StringRequest(Method.POST, url,
            Response.Listener { response ->

                try {
                    val jsonObject = JSONObject(response)
                    val array = jsonObject.getJSONArray("records")
                    cityList.clear()

                    for (i in 0 until array.length()) {

                        val obj = array.getJSONObject(i)

                        val cityId = obj.optInt("c_id")
                        val cityName = obj.optString("city_name")

                        cityList.add(City(cityId, cityName))
                    }

                    setCitySpinner()
                    //set selection
                    selectedCityIdFromApi?.let { cityId ->
                        val selectedCity = cityList.find { it.id == cityId }

                        selectedCity?.let {
                            binding.spinnerCity.setText(it.name, false)
                        }
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "Parsing error", Toast.LENGTH_SHORT).show()
                }

            },
            Response.ErrorListener {
                Toast.makeText(this, "City API Error", Toast.LENGTH_SHORT).show()
            }) {

            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["state_id"] = stateId.toString()
                return params
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    private fun setCitySpinner() {

        val adapterCity = ArrayAdapter(this@ViewLeadActivity,
            android.R.layout.simple_dropdown_item_1line,
            cityList
        )
        binding.spinnerCity.setAdapter(adapterCity)
        binding.spinnerCity.threshold = 1

        binding.spinnerCity.addTextChangedListener { text ->
            adapterCity.filter.filter(text)
        }
        binding.spinnerCity.setOnItemClickListener { parent, _, position, _ ->
            val selectedCity = parent.getItemAtPosition(position) as City
            selectedCityId = selectedCity.id.toString()
            val stateName = selectedCity.name
            val stateId = selectedCity.id

            Log.d("STATION", "Name: $stateName, ID: $stateId")
        }
    }

    private fun callLeadsViewApi() {
        val url = Api.VIEW_STAFF_LEAD

        showLoading()
        val stringRequest = object : StringRequest(
            Request.Method.POST, url.toString(),
            Response.Listener<String> { response ->
                hideLoading()
                try {
                    val responseObj = JSONObject(response)
                    Log.e("res_view_lead", response)
                    Log.e("LOGIN","res_login "+ response!!)

                    val error = responseObj.optBoolean("error")

                    if (!error) {

                        val recordsArray = responseObj.getJSONArray("records")
                        val leadsList = ArrayList<NewLeadsList>()

                        for (i in 0 until recordsArray.length()) {
                            val recordObj = recordsArray.getJSONObject(i)

                            val sId = recordObj.optInt("sid")
                            val sName = recordObj.optString("sname")
                            val sEmail = recordObj.optString("semail")
                            val sMob = recordObj.optString("smob")
                            val stateId = recordObj.optInt("stateid")
                            val cityId = recordObj.optInt("city")
                            val grade12 = recordObj.optString("grade_12")
                            val grade10 = recordObj.optString("grade_10")
                            val created = recordObj.optString("created_at")
                            val status = recordObj.optString("status")
                            val source = recordObj.optString("source")
                            val courseId = recordObj.optInt("courseid")
                            val branchId = recordObj.optString("branchid")
                            val allocatedOn = recordObj.optString("allocated_on")
                            val fId = recordObj.optString("fid")
                            val leadId = recordObj.optString("lead_id")
                            val notes = recordObj.optString("notes")
                            val nextFollowDate = recordObj.optString("next_followup")
                            val followedOn = recordObj.optString("followed_on")
                            val leadStatusTxt = recordObj.optString("leadstatus_text")
                            val leadStatusId = recordObj.optInt("leadstatusid")
                            val mobNo = recordObj.optString("mob_no")
                            val type = recordObj.optString("type")
                            val callStatus = recordObj.optString("call_status")
                            val duration = recordObj.optString("duration")
                            val whatsappSend = recordObj.optString("whatsapp_send")
                            val callDisposition = recordObj.optString("call_disposition")
                            val outcome = recordObj.optString("outcome")
                            val reason = recordObj.optString("reason")

                            binding.textName.text = sName
                            binding.textMobile.text = sMob
                            binding.textMobileNo.text = sMob
                            binding.textEmail.text = sEmail
                            binding.textSource.text = source
                            binding.textCreated.text = createdOn
                            binding.textStatus.text = leadStatusTxt
                            binding.textLastFollow.text = formatDate(followedOn)
                            Log.e("LEAD_DE", "callLeadsViewApi: $courseId", )
                            Log.e("LEAD_DE", "callLeadsViewApi: $stateId", )
                            Log.e("LEAD_DE", "callLeadsViewApi: $leadStatusId", )
                            apiCourseId = courseId
                            apiStateId = stateId
                            apiCityId = cityId
                            apiStatusId = leadStatusId

                            apiCourseId?.let { id ->

                                val selectedCourse = courseList.find { it.id == id }

                                selectedCourse?.let {
                                    binding.spinnerCourse.setText(it.name, false)
                                    binding.textCourse.text = it.name
                                    selectedCourseId = it.id.toString()

                                    callBranchApi(it.id)
                                }
                                if (selectedCourse == null) {
                                    val courseName = recordObj.optString("course_text")
                                    binding.spinnerCourse.setText(courseName, false)
                                }
                            }

                            apiStateId?.let { id ->
                                val selectedState = stateList.find { it.id == id }

                                selectedState?.let {
                                    binding.spinnerState.setText(it.name, false)
                                    selectedStateId = it.id.toString()
                                    Log.e("SelectedId", selectedStateId.toString())
                                    callCityApi(id)
                                }
                            }

                            apiCityId?.let { id ->
                                val selectedCity = cityList.find { it.id == id }

                                selectedCity?.let {
                                    binding.spinnerCity.setText(it.name, false)
                                    selectedCityId = it.id.toString()
                                    Log.e("SelectedId", selectedCityId.toString())
                                }
                            }

                            apiStatusId?.let { id ->
                                val selectedStatus = outcomeList.find { it.id == id }

                                selectedStatus?.let {
                                    binding.spinnerOutcome.setText(it.name, false)
                                    selectedOutcomeId = it.id.toString()
                                    Log.e("SelectedId", selectedOutcomeId.toString())
                                }
                            }

                            selectedCallDisposition = callDisposition
                            if (!selectedCallDisposition.isNullOrEmpty()) {

                                when {
                                    selectedCallDisposition.contains("Had a Conversation") -> {
//                                        binding.TextInputLayoutOutcome.visibility = View.VISIBLE
                                        binding.textCallReason.visibility = View.VISIBLE
                                        binding.textNeedBroucher.visibility = View.VISIBLE
                                    }

                                    selectedCallDisposition.contains("Uncontactable") ||
                                            selectedCallDisposition.contains("Invalid") -> {
//                                        binding.TextInputLayoutOutcome.visibility = View.GONE
                                        binding.textCallReason.visibility = View.VISIBLE
                                        binding.textNeedBroucher.visibility = View.GONE
                                    }

                                    else -> {
//                                        binding.TextInputLayoutOutcome.visibility = View.GONE
                                        binding.textCallReason.visibility = View.GONE
                                        binding.textNeedBroucher.visibility = View.GONE
                                    }
                                }

                            } else {
                                // No disposition selected → hide everything
//                                binding.TextInputLayoutOutcome.visibility = View.GONE
                                binding.textCallReason.visibility = View.GONE
                                binding.textNeedBroucher.visibility = View.GONE
                            }
                            binding.edittextCallDisposition.setText(selectedCallDisposition ?: "")
//                            selectedCallOutcome = outcome
//                            binding.spinnerOutcome.setText(selectedCallOutcome ?: "")
                            selectedReason = reason
                            binding.edittextReason.setText(selectedReason ?: "")

                            followupDate = if (nextFollowDate.trim().isNotEmpty()
                            ) nextFollowDate else allocatedOn


                            parsedDate = followupDate?.let { inputFormat.parse(it) }
                            val formattedDate = parsedDate?.let { outputFormat.format(it) }

                            selectedLeadStatus = leadStatus.toString()
                            selectedBroucher = if (whatsappSend == "1") "Yes" else "No"
                            binding.edittextNeedBroucher.setText(selectedBroucher ?: "")
                            binding.edittextNotes.setText(notes ?: "")

                        }
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                    Log.e("category_error", "Error: ${e.message}")
                }

            },
            Response.ErrorListener { error ->
                hideLoading()
                Log.e("RequestError", "Registration Error: $error")
                Toast.makeText(applicationContext, "Something went wrong !!", Toast.LENGTH_LONG)
                    .show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params: MutableMap<String, String> = HashMap()
                params["lead_id"] = leadId.toString()
                return params
            }
        }
        val requestQueue: RequestQueue = Volley.newRequestQueue(this)
        requestQueue.add(stringRequest)
    }

    fun formatDate(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault())

            val date = inputFormat.parse(dateString)
            outputFormat.format(date!!)
        } catch (e: Exception) {
            dateString
        }
    }

    private val callStateListener = object : PhoneStateListener() {
        override fun onCallStateChanged(state: Int, incomingNumber: String?) {
            when (state) {
                TelephonyManager.CALL_STATE_OFFHOOK -> {
                    isCalling = true
                }

                TelephonyManager.CALL_STATE_IDLE -> {
                    if (isCalling) {
                        isCalling = false
                        showLoading()
                        Handler(Looper.getMainLooper()).postDelayed({
                            showCallLog()
                        }, 2000) // Delay 2 seconds
                    }
                }
            }
        }
    }

    private fun showCallLog() {
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.READ_CALL_LOG
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            hideLoading()
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.READ_CALL_LOG), 2)
            return
        }

        try {
            val cursor = contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                null,
                null,
                null,
                CallLog.Calls.DATE + " DESC"
            )

            cursor?.use {
                if (it.moveToFirst()) {
                    val number = it.getString(it.getColumnIndexOrThrow(CallLog.Calls.NUMBER))
                    val type = it.getInt(it.getColumnIndexOrThrow(CallLog.Calls.TYPE))
                    val date = it.getLong(it.getColumnIndexOrThrow(CallLog.Calls.DATE))
                    val duration =
                        it.getString(it.getColumnIndexOrThrow(CallLog.Calls.DURATION)).toInt()

                    callingType = when (type) {
                        CallLog.Calls.OUTGOING_TYPE -> "Outgoing"
                        CallLog.Calls.INCOMING_TYPE -> "Incoming"
                        CallLog.Calls.MISSED_TYPE -> "Missed"
                        CallLog.Calls.REJECTED_TYPE -> "Rejected"
                        CallLog.Calls.BLOCKED_TYPE -> "Blocked"
                        else -> "Unknown"
                    }

//                val callStatus = if (duration > 0) "Answered" else "Unanswered"

                    callingStatus = when (type) {

                        // Incoming
                        CallLog.Calls.INCOMING_TYPE -> {
                            if (duration > 0) "Answered"
                            else "Not Answered"
                        }

                        // Outgoing
                        CallLog.Calls.OUTGOING_TYPE -> {
                            if (duration > 0)
                                "Answered"
                            else
                                "Not Answered"     // Busy / Cancelled / No Answer
                        }

                        // Missed
                        CallLog.Calls.MISSED_TYPE -> "Missed"

                        // Rejected
                        CallLog.Calls.REJECTED_TYPE -> "Rejected"

                        // Blocked
                        CallLog.Calls.BLOCKED_TYPE -> "Blocked"

                        else -> "Unknown"
                    }

                    val sdf = SimpleDateFormat("dd/MM/yyyy hh:mm:ss", Locale.getDefault())
                    val callDate = sdf.format(Date(date))

                    val minutes = duration / 60
                    val seconds = duration % 60
                    val totalCallTime = String.format("%02d:%02d", minutes, seconds)

                    // Now, to convert back from durationFormatted to total seconds:
                    val parts = totalCallTime.split(":")
                    val durationFormatted =
                        parts[0].toInt() * 60 + parts[1].toInt() // 2*60 + 30 = 150


                    val logText = """
                Number: $number
                Type: $callingType
                Status: $callingStatus
                Date: $callDate
                Duration: ${durationFormatted} sec
                 """.trimIndent()

//                Toast.makeText(this@ViewLeadActivity, duration.toString(), Toast.LENGTH_LONG).show()
                    Log.e("VIEWLEAD", "showCallLog: $logText")
                    totalDuration = durationFormatted
                    mobNumber = number
                    callingType = callingType
                    callingStatus = callingStatus
                    callingDate = callDate
                }
                it.close()
            }
        }catch (e: Exception){
            e.printStackTrace()
        }finally {
            hideLoading()

            if (totalDuration!! >= 0) {
                Handler(Looper.getMainLooper()).postDelayed({
                    showCallDialog()
                }, 500)
            }
        }
    }

    private fun showCallDialog() {

        if (isFinishing || isDestroyed) return

        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_yes_no)

        val txt = dialog.findViewById<TextView>(R.id.txtDetails)
        val btnWeb = dialog.findViewById<Button>(R.id.btnWeb)
        val btnApp = dialog.findViewById<Button>(R.id.btnApp)

        btnApp.setOnClickListener {
            dialog.dismiss()
        }

        btnWeb.setOnClickListener {

            // API call
            callLogApi(totalDuration, mobNumber, leadId, callingType, callingStatus)
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun callLogApi(
        totalDuration: Int?,
        mobNumber: String?,
        leadId: Int?,
        callingType: String?,
        callingStatus: String?
    ) {
        val url = Api.LOG_POST
        Log.e("LOGIN", "res_login" + url!!)
        showLoading()
        val stringRequest = object : StringRequest(
            Request.Method.POST, url.toString(),
            Response.Listener<String> { response ->
                pdDialog!!.dismiss()
                Log.e("LOGIN", "res_view_lead " + response!!)
                try {
                    val jsonObject = JSONObject(response)

                    val error = jsonObject.getBoolean("error")
                    val records = jsonObject.getJSONObject("records")

                    val success = records.getBoolean("success")
                    val message = records.getString("message")

                    if (!error && success) {

                        callThankyouDialog()

                        Toast.makeText(
                            this@ViewLeadActivity,
                            message,
                            Toast.LENGTH_LONG
                        ).show()

                    } else {

                        Toast.makeText(
                            this@ViewLeadActivity,
                            message,
                            Toast.LENGTH_LONG
                        ).show()
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                    Log.e("API Error", "Exception: ${e.message}")
                }

            },
            Response.ErrorListener { error ->
                hideLoading()
                Log.e("RequestError", "Registration Error: $error")
                Toast.makeText(applicationContext, "Registration Error !!", Toast.LENGTH_LONG)
                    .show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params: MutableMap<String, String> = HashMap()
                params["leadid"] = leadId.toString()
                params["mobile"] = mobNumber.toString()
                params["duration"] = totalDuration.toString()
                params["type"] = callingType.toString()
                params["call_status"] = callingStatus.toString()

                Log.e("VIEWLEAD", params.toString())
                return params
            }
        }
        val requestQueue: RequestQueue = Volley.newRequestQueue(this)
        requestQueue.add(stringRequest)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 101) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, now you can start listening
                telephonyManager.listen(callStateListener, PhoneStateListener.LISTEN_CALL_STATE)
            } else {
                Toast.makeText(this, "Permission denied to read phone state", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }

    private fun callLogPostApi(
        totalDuration: Int?,
        mobNumber: String?,
        callingType: String?,
        callingStatus: String?,
        callingDate: String?
    ) {


        val url = Api.STAFF_LEAD_POST
        Log.e("LOGIN", "res_login" + url!!)
        showLoading()
        val stringRequest = object : StringRequest(
            Request.Method.POST, url.toString(),
            Response.Listener<String> { response ->
                pdDialog!!.dismiss()
                Log.e("LOGIN", "res_view_lead " + response!!)
                try {
                    val jsonObject = JSONObject(response)

                    val error = jsonObject.getBoolean("error")
                    val records = jsonObject.getBoolean("records")

                    if (!error) {
                        callThankyouDialog()
                        Toast.makeText(this@ViewLeadActivity, "Success", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(
                            this@ViewLeadActivity,
                            "Something went wrong!!",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                    Log.e("API Error", "Exception: ${e.message}")
                }

            },
            Response.ErrorListener { error ->
                hideLoading()
                Log.e("RequestError", "Registration Error: $error")
                Toast.makeText(applicationContext, "Registration Error !!", Toast.LENGTH_LONG)
                    .show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params: MutableMap<String, String> = HashMap()
                params["lead_id"] = leadId.toString()
                params["duration"] = totalDuration.toString()
                params["type"] = callingType ?: "Uncontactable"
                params["notes"] = binding.edittextNotes.text.toString()
                params["next_followup"] = followupDate.toString()

//                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
//                val currentDt = LocalDateTime.now().format(formatter)
//                params["followed_on"] = currentDt

                params["stateid"] = selectedStateId
                params["city"] = selectedCityId
                params["courseid"] = selectedCourseId
                params["branchid"] = selectedBranchId
                params["status"] = selectedOutcomeId
                params["mob_no"] = mobNumber.toString()
                params["call_status"] = callingStatus ?: "Not Connected"
                params["call_disposition"] = binding.edittextCallDisposition.text.toString()
                params["outcome"] = selectedOutcomeId
                params["reason"] = binding.edittextReason.text.toString()
                params["whatsapp_send"] = needBroucher.toString()
                params["staff_id"] = staffId.toString()
                Log.e("VIEWLEAD", params.toString())
                return params
            }
        }
        val requestQueue: RequestQueue = Volley.newRequestQueue(this)
        requestQueue.add(stringRequest)
    }

    private fun callThankyouDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_thankyou, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()
        dialog.show()
        Handler(Looper.getMainLooper()).postDelayed({

            dialog.dismiss()

            val resultIntent = Intent().apply {
                putExtra("refresh", true)
                putExtra("staffId", staffId!!)
            }

            setResult(RESULT_OK, resultIntent)

            finish()

        }, 3000)
    }

    private fun showLoading(message: String = "Please wait...") {
        if (pdDialog == null) {
            pdDialog = ProgressDialog(this@ViewLeadActivity)
            pdDialog?.setCancelable(false)
        }

        pdDialog?.setMessage(message)

        if (!(pdDialog?.isShowing ?: false)) {
            pdDialog?.show()
        }
    }

    private fun hideLoading() {
        if (pdDialog?.isShowing == true) {
            pdDialog?.dismiss()
        }
    }

}