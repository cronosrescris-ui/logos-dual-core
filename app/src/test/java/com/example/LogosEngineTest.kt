package com.example

import com.example.core.LogosConstants
import com.example.core.SelfTestRunner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigInteger

class LogosEngineTest {

  @Test
  fun constants_areExact() {
    assertEquals(BigInteger.TEN.pow(18), LogosConstants.ONE)
    assertEquals(BigInteger("1618033988749894848"), LogosConstants.PHI)
    assertEquals(BigInteger("3105620015141858"), LogosConstants.DELTA_ZERO)
    assertEquals(BigInteger("55728090000841209"), LogosConstants.RADICAL_0)
  }

  @Test
  fun selfTest_allChecksPass() {
    val report = SelfTestRunner.runAll()
    val failures = report.checks.filter { !it.passed }
      .joinToString(separator = "\n") { "${it.suite} / ${it.name}: ${it.detail}" }
    assertTrue("Self-test failures:\n$failures", failures.isEmpty())
    assertEquals(report.total, report.passed)
    assertEquals(0, report.failed)
  }
}
