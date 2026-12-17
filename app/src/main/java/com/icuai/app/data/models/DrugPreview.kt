package com.icuai.app.data.models

/**
 * Structured drug catalog item.
 */
data class DrugPreview(
    val id: String,
    val genericName: String,
    val drugClass: String,
    val classBannerLabel: String,
    val categoryFilter: String,
    val formulation: String,
    val formulationBannerDetail: String
) {
    companion object {
        fun findById(drugId: String): DrugPreview? = null
    }
}
