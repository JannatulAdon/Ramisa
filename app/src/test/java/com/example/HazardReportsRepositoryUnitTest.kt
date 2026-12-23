package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.HazardReportsRepositoryImpl
import com.example.domain.model.HazardCategory
import com.example.domain.model.HazardVerificationStatus
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HazardReportsRepositoryUnitTest {

  @Test
  fun reportsStartUnverifiedConfirmAtTwoAndExpireAfterTtl() = runTest {
    val context = ApplicationProvider.getApplicationContext<Application>()
    File(context.noBackupFilesDir, "hazard-reports.json").delete()

    var now = 1_000_000L
    val repo = HazardReportsRepositoryImpl(context, clock = { now })

    assertTrue(repo.getActiveHazardReports(now).isEmpty())

    assertTrue(
      repo.submitHazardReport(
        title = "Unlit footbridge stairs",
        areaName = "Farmgate",
        observation = "Streetlights out on east staircase",
        category = HazardCategory.POOR_LIGHTING,
        ttlHours = 6,
        lat = 23.757,
        lng = 90.389,
        nowMillis = now
      )
    )

    val initial = repo.getActiveHazardReports(now).single()
    assertEquals(HazardVerificationStatus.UNVERIFIED_REPORT, initial.verificationStatus)
    assertEquals(1, initial.confirmationsCount)

    assertTrue(repo.confirmHazardReport(initial.id, now + 60_000L))
    val confirmed = repo.getActiveHazardReports(now + 60_000L).single()
    assertEquals(HazardVerificationStatus.COMMUNITY_CONFIRMED, confirmed.verificationStatus)
    assertEquals(2, confirmed.confirmationsCount)

    // Advance past 6-hour TTL
    now += 6 * 3_600_000L + 1_000L
    assertTrue(repo.getActiveHazardReports(now).isEmpty())
    assertFalse(repo.confirmHazardReport(initial.id, now))
  }
}
