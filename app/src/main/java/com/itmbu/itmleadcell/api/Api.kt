package com.itmbu.itmleadcell.api

object Api {
    const val BASE_URL = "http://itmslscrm.com/itm/api/api.php?apicall="
//    const val BASE_URL = "http://akshar.online/itm/api/api.php?apicall="
    const val LOGIN = BASE_URL + "login"
    const val GET_STAFF_LEAD = BASE_URL + "get_staff_short_leads"
    const val VIEW_STAFF_LEAD = BASE_URL + "get_staff_leads_byleadid"
    const val STAFF_LEAD_POST = BASE_URL + "save_call_record"
    const val STATE_NAME = BASE_URL + "getallstate"
    const val CITY_NAME = BASE_URL + "getallcity"
    const val OUTCOME = BASE_URL + "getallstatus"
    const val COURSE = BASE_URL + "getallcourse"
    const val BRANCH = BASE_URL + "getallbranch"
    const val TODAYS_LEAD = BASE_URL + "getFollowupsByDate"
    const val STATUS_LEAD = BASE_URL + "getFollowupsByStaffIdAndStatus"
    const val COUNT_LEAD = BASE_URL + "get_lead_status_count"
    const val LOGIN_TIME = BASE_URL + "employee_login"
    const val LOG_POST = BASE_URL + "fetch_call_duration"

}