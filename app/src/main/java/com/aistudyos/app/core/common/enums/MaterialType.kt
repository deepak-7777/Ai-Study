package com.aistudyos.app.core.common.enums

enum class MaterialType(val value: String) {
    PDF("PDF"),
    AUDIO("AUDIO"),
    VIDEO("VIDEO"),
    TEXT("TEXT");

    companion object {
        fun from(value: String) = values().firstOrNull { it.value == value } ?: PDF
    }
}
