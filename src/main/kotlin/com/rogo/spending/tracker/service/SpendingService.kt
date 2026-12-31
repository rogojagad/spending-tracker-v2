package com.rogo.spending.tracker.service

import com.rogo.spending.tracker.dto.CreateSpendingRequest
import com.rogo.spending.tracker.dto.GetManySpendingsParam
import com.rogo.spending.tracker.entity.CategoryRepository
import com.rogo.spending.tracker.entity.GetManySpendingProjection
import com.rogo.spending.tracker.entity.GetMonthlySummaryProjection
import com.rogo.spending.tracker.entity.SourceRepository
import com.rogo.spending.tracker.entity.Spending
import com.rogo.spending.tracker.entity.SpendingRepository
import com.rogo.spending.tracker.exception.Error
import com.rogo.spending.tracker.exception.SpendingTrackerException
import com.rogo.spending.tracker.util.Constants.JAKARTA_TIMEZONE
import com.rogo.spending.tracker.util.validator.bulkcreate.BulkCreateSpendingValidator
import com.rogo.spending.tracker.util.validator.getmany.GetManySpendingsValidator
import de.siegmar.fastcsv.writer.CsvWriter
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody
import java.time.YearMonth
import java.time.ZoneId

@Service
class SpendingService(
    private val spendingRepository: SpendingRepository,
    private val spendingBulkValidator: BulkCreateSpendingValidator,
    private val sourceRepository: SourceRepository,
    private val categoryRepository: CategoryRepository,
    private val getManySpendingsValidator: GetManySpendingsValidator,
) {
    fun createMany(createSpendingRequests: List<CreateSpendingRequest>): List<Spending> {
        val validationResult = spendingBulkValidator.validate(createSpendingRequests)
        if (validationResult.isFailed()) {
            throw SpendingTrackerException(
                Error.INVALID_CREATE_SPENDING_INPUT,
                details = validationResult.errors,
            )
        }

        return spendingRepository.saveAll(
            createSpendingRequests.map {
                // at this point, source and category existence by id already validated, safe for non-null coercion
                val source = sourceRepository.findByIdOrNull(it.sourceId)!!
                val category = categoryRepository.findByIdOrNull(it.categoryId)!!

                Spending.from(it, category, source)
            },
        )
    }

    fun getMany(request: GetManySpendingsParam): List<GetManySpendingProjection> {
        val validationResult = getManySpendingsValidator.validate(request)
        if (validationResult.isFailed()) {
            throw SpendingTrackerException(
                Error.INVALID_GET_SPENDING_PARAMS,
                details = validationResult.errors,
            )
        }

        return spendingRepository.getMany(request)
    }

    fun getMonthlySummary(): List<GetMonthlySummaryProjection> = spendingRepository.getMonthlySummary()

    fun generateMonthlySummaryCsvStream(): StreamingResponseBody {
        val summaries = getMonthlySummary()

        return StreamingResponseBody { output ->
            CsvWriter.builder().build(output.writer(Charsets.UTF_8)).use { csvWriter ->
                csvWriter.writeRecord("month", "category_name", "amount")
                summaries.forEach {
                    csvWriter.writeRecord(
                        YearMonth.from(it.month.atZone(ZoneId.of(JAKARTA_TIMEZONE))).toString(),
                        it.categoryName,
                        it.amount.toPlainString()
                    )
                }
            }
        }
    }
}
