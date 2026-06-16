package com.itmbu.itmleadcell.model

data class Branch(
    val bid: Int,
    val cid: Int,
    val name: String,
    val desc: String,
    val status: Int,
    val created: String,
){
    override fun toString(): String {
        return name
    }
}
