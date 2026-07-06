package com.zwift.reproducer

import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.junit.QuarkusTestProfile
import io.quarkus.test.junit.TestProfile

/**
 * Tests with reflection-free serializers ENABLED (default in Quarkus 3.37).
 * 
 * These tests inherit all test logic from KotlinModuleFeaturesTestBase.
 * Expected: MULTIPLE TESTS FAIL ❌
 * 
 * Why: Reflection-free serializers break jackson-module-kotlin features:
 * - Default parameter values not applied
 * - Boolean "is" prefix stripped (becomes "active" not "isActive")
 * - Round-trip serialization broken
 * 
 * THE SAME TEST CODE - different results prove reflection-free breaks Kotlin!
 */

class ReflectionFreeEnabledProfile : QuarkusTestProfile {
    override fun getConfigOverrides(): Map<String, String> {
        return mapOf(
            "quarkus.rest.jackson.optimization.enable-reflection-free-serializers" to "true"
        )
    }
}

@QuarkusTest
@TestProfile(ReflectionFreeEnabledProfile::class)
class KotlinModuleFeaturesWithReflectionFreeEnabledTest : KotlinModuleFeaturesTestBase()
