package com.rogo.spending.tracker.controller

import com.rogo.spending.tracker.dto.CreateSpendingRequest
import com.rogo.spending.tracker.dto.SpendingResponse
import com.rogo.spending.tracker.service.SpendingService
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/spendings")
class SpendingController(
    private val spendingService: SpendingService,
) {
    @PostMapping
    fun createManySpendings(
        @Valid @RequestBody request: List<CreateSpendingRequest>,
    ) = spendingService.createMany(request).map { SpendingResponse.fromSpending(it) }
}
