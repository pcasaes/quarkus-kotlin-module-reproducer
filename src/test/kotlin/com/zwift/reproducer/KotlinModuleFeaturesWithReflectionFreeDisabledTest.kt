package com.zwift.reproducer

import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.junit.QuarkusTestProfile
import io.quarkus.test.junit.TestProfile

/**
 * Tests with reflection-free serializers DISABLED.
 * 
 * These tests inherit all test logic from KotlinModuleFeaturesTestBase.
 * Expected: ALL TESTS PASS ✅
 * 
 * Why: jackson-module-kotlin works correctly when reflection-free is disabled.
 */

class ReflectionFreeDisabledProfile : QuarkusTestProfile {
    override fun getConfigOverrides(): Map<String, String> {
        return mapOf(
            "quarkus.rest.jackson.optimization.enable-reflection-free-serializers" to "false"
        )
    }
}

@QuarkusTest
@TestProfile(ReflectionFreeDisabledProfile::class)
class KotlinModuleFeaturesWithReflectionFreeDisabledTest : KotlinModuleFeaturesTestBase()
