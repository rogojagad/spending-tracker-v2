package com.rogo.spending.tracker.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("app.config")
data class ApplicationProperties(
    val creditCardSettlementDate: Int,
)
