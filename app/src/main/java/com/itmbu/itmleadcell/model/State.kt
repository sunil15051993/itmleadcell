package com.itmbu.itmleadcell.model

data class State(
    val id: Int,
    val name: String
) {
    override fun toString(): String {
        return name
    }
}
