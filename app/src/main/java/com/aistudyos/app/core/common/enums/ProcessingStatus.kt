package com.aistudyos.app.core.common.enums

enum class ProcessingStatus(val value: String) {
    PENDING("PENDING"),
    PROCESSING("PROCESSING"),
    COMPLETED("COMPLETED"),
    FAILED("FAILED");

    companion object {
        fun from(value: String) = values().firstOrNull { it.value == value } ?: PENDING
    }
}
