package com.rogo.spending.tracker.entity

import com.rogo.spending.tracker.dto.CreateSpendingRequest
import com.rogo.spending.tracker.dto.GetManySpendingsRequest
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UuidGenerator
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Entity(name = "spending")
data class Spending(
    @Id
    @UuidGenerator(style = UuidGenerator.Style.TIME)
    val id: UUID? = null,
    val amount: BigDecimal,
    val description: String,
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    val category: Category,
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "source_id", nullable = false)
    val source: Source,
    @CreationTimestamp val createdAt: Instant? = null,
) {
    companion object {
        fun from(
            request: CreateSpendingRequest,
            category: Category,
            source: Source,
        ): Spending =
            Spending(
                amount = request.amount,
                description = request.description,
                category = category,
                source = source,
            )
    }
}

data class GetManySpendingProjection(
    val amount: BigDecimal,
    val id: UUID,
    val description: String,
    val createdAt: Instant,
    val categoryName: String,
    val sourceName: String,
)

@Repository
interface SpendingRepository : JpaRepository<Spending, String> {
    @Query(
        """
        select
          spending.id, spending.amount, spending.description, category.name as category_name, source.name as source_name, spending.created_at
        from spending
        join
          category on category.id = spending.category_id
        join
          source on source.id = spending.source_id
        where spending.category_id = COALESCE(CAST(:#{#params.categoryId} AS uuid), spending.category_id)
        and
          (spending.source_id = COALESCE(CAST(:#{#params.sourceId} AS uuid), spending.source_id))
        and
          spending.created_at >= :#{#params.createdAt.fromInclusive}::timestamp
        and
          spending.created_at < :#{#params.createdAt.toExclusive}::timestamp
        and case
          when #{#params.descriptionKeywordsVectorQuery()} = '' THEN true
          else to_tsvector('simple', spending.description) @@ to_tsquery('simple', #{#params.descriptionKeywordsVectorQuery()})
        end
        order by
          spending.created_at desc,
          category.priority asc
    """,
        nativeQuery = true,
    )
    fun getMany(params: GetManySpendingsRequest): List<GetManySpendingProjection>
}
