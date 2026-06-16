package com.itmbu.itmleadcell.model

data class City(
    val id: Int,
    val name: String
) {
    override fun toString(): String {
        return name
    }
}
