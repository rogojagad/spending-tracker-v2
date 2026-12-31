package com.rogo.spending.tracker.controller

import com.rogo.spending.tracker.dto.CreateSpendingRequest
import com.rogo.spending.tracker.dto.GetManySpendingsParam
import com.rogo.spending.tracker.dto.SpendingResponse
import com.rogo.spending.tracker.service.SpendingService
import jakarta.validation.Valid
import jakarta.validation.constraints.NotEmpty
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate
import java.util.UUID

@RestController
@RequestMapping("/spendings")
class SpendingController(
    private val spendingService: SpendingService,
) {
    @PostMapping("/bulk")
    fun createManySpendings(
        @RequestBody @NotEmpty request: List<@Valid CreateSpendingRequest>,
    ) = spendingService.createMany(request).map { SpendingResponse.fromSpending(it) }

    @GetMapping
    fun getManySpendings(
        @RequestParam fromInclusive: LocalDate?,
        @RequestParam toExclusive: LocalDate?,
        @RequestParam categoryId: UUID?,
        @RequestParam sourceId: UUID?,
    ) = spendingService.getMany(
        GetManySpendingsParam.from(
            categoryId = categoryId,
            sourceId = sourceId,
            fromInclusive = fromInclusive,
            toExclusive = toExclusive,
        ),
    )
}
