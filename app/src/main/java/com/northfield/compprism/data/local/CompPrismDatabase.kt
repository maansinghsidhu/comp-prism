package com.northfield.compprism.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import com.northfield.compprism.domain.model.JobOffer
import com.northfield.compprism.domain.model.VestingCurve
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "job_offers")
data class JobOfferEntity(
    @PrimaryKey val id: String,
    val companyName: String,
    val roleTitle: String,
    val cityName: String,
    val colaIndex: Double,
    val baseSalary: Double,
    val annualBaseGrowthPct: Double,
    val targetBonusPct: Double,
    val stretchBonusPct: Double,
    val signOnTotal: Double,
    val signOnClawbackMonths: Int,
    val relocationBonus: Double,
    val match401kPct: Double,
    val rsuTotalGrant: Double,
    val vestingCurveName: String,
    val hasOneYearCliff: Boolean,
    val effectiveTaxRatePct: Double,
    val isActiveInComparison: Boolean,
    val updatedAtEpochMs: Long,
) {
    fun toDomain(): JobOffer = JobOffer(
        id = id,
        companyName = companyName,
        roleTitle = roleTitle,
        cityName = cityName,
        colaIndex = colaIndex,
        baseSalary = baseSalary,
        annualBaseGrowthPct = annualBaseGrowthPct,
        targetBonusPct = targetBonusPct,
        stretchBonusPct = stretchBonusPct,
        signOnTotal = signOnTotal,
        signOnClawbackMonths = signOnClawbackMonths,
        relocationBonus = relocationBonus,
        match401kPct = match401kPct,
        rsuTotalGrant = rsuTotalGrant,
        vestingCurve = runCatching { VestingCurve.valueOf(vestingCurveName) }
            .getOrDefault(VestingCurve.STANDARD_EQUAL),
        hasOneYearCliff = hasOneYearCliff,
        effectiveTaxRatePct = effectiveTaxRatePct,
        isActiveInComparison = isActiveInComparison,
        updatedAtEpochMs = updatedAtEpochMs,
    )

    companion object {
        fun fromDomain(offer: JobOffer): JobOfferEntity = JobOfferEntity(
            id = offer.id,
            companyName = offer.companyName,
            roleTitle = offer.roleTitle,
            cityName = offer.cityName,
            colaIndex = offer.colaIndex,
            baseSalary = offer.baseSalary,
            annualBaseGrowthPct = offer.annualBaseGrowthPct,
            targetBonusPct = offer.targetBonusPct,
            stretchBonusPct = offer.stretchBonusPct,
            signOnTotal = offer.signOnTotal,
            signOnClawbackMonths = offer.signOnClawbackMonths,
            relocationBonus = offer.relocationBonus,
            match401kPct = offer.match401kPct,
            rsuTotalGrant = offer.rsuTotalGrant,
            vestingCurveName = offer.vestingCurve.name,
            hasOneYearCliff = offer.hasOneYearCliff,
            effectiveTaxRatePct = offer.effectiveTaxRatePct,
            isActiveInComparison = offer.isActiveInComparison,
            updatedAtEpochMs = offer.updatedAtEpochMs,
        )
    }
}

@Dao
interface JobOfferDao {
    @Query("SELECT * FROM job_offers ORDER BY updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<JobOfferEntity>>

    @Query("SELECT * FROM job_offers ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllOnce(): List<JobOfferEntity>

    @Upsert
    suspend fun upsert(entity: JobOfferEntity)

    @Upsert
    suspend fun upsertAll(entities: List<JobOfferEntity>)

    @Query("DELETE FROM job_offers WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM job_offers")
    suspend fun deleteAll()
}

@Database(
    entities = [JobOfferEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class CompPrismDatabase : RoomDatabase() {
    abstract fun jobOfferDao(): JobOfferDao

    companion object {
        @Volatile
        private var instance: CompPrismDatabase? = null

        fun getInstance(context: Context): CompPrismDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CompPrismDatabase::class.java,
                    "comp_prism.db",
                ).build().also { instance = it }
            }
        }
    }
}

class OfferRepository(private val dao: JobOfferDao) {
    fun observeOffers(): Flow<List<JobOffer>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun getOffersOnce(): List<JobOffer> =
        dao.getAllOnce().map { it.toDomain() }

    suspend fun upsertOffer(offer: JobOffer) {
        dao.upsert(JobOfferEntity.fromDomain(offer))
    }

    suspend fun upsertOffers(offers: List<JobOffer>) {
        dao.upsertAll(offers.map { JobOfferEntity.fromDomain(it) })
    }

    suspend fun deleteOffer(id: String) {
        dao.deleteById(id)
    }
}
