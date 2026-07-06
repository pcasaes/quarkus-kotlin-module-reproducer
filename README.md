# Quarkus Kotlin Module Reproducer

**CRITICAL**: This project proves that Quarkus 3.37.0 reflection-free serializers are **incompatible with jackson-module-kotlin** and Kotlin data classes.

This project demonstrates which jackson-module-kotlin features work (or don't work) with Quarkus reflection-free Jackson serializers.

## The Setup

- **Quarkus**: 3.37.0
- **Kotlin**: 2.4.0
- **jackson-module-kotlin**: Included
- **Reflection-free serializers**: Tested both enabled and disabled

## Features Tested

### 1. Default Parameter Values
```kotlin
data class PersonWithDefaults(
    val name: String,
    val age: Int = 0,           // Default value
    val active: Boolean = true, // Default value
    val email: String? = null   // Default null
)
```

**Expected with jackson-module-kotlin**: Missing JSON fields use Kotlin defaults

### 2. Nullable Types
```kotlin
data class UserWithNullability(
    val id: String,      // Non-nullable
    val email: String?,  // Nullable
    val phone: String? = null
)
```

**Expected**: Non-nullable fields reject null, nullable fields accept null

### 3. Boolean "is" Prefix
```kotlin
data class StatusWithIsPrefix(
    val isActive: Boolean,
    val isEligible: Boolean,
    val name: String
)
```

**Expected with jackson-module-kotlin**: Keep "isActive", don't strip to "active"

### 4. Collections with Defaults
```kotlin
data class ComplexDto(
    val name: String,
    val tags: List<String> = emptyList(),
    val metadata: Map<String, String>? = null
)
```

## Test Results

### With Reflection-Free DISABLED ✅
Run: `mvn test -Dtest=KotlinModuleFeaturesWithReflectionFreeDisabledTest`

**Result**: ✅ **8/8 tests pass** - All jackson-module-kotlin features work correctly
- ✅ Default parameter values applied
- ✅ Nullable types handled correctly  
- ✅ Non-null types enforced (returns 400 for invalid input)
- ✅ Boolean "is" prefix preserved
- ✅ Collections with defaults work

### With Reflection-Free ENABLED ❌
Run: `mvn test -Dtest=KotlinModuleFeaturesWithReflectionFreeEnabledTest`

**Result**: ❌ **6/8 tests fail** - Multiple Kotlin features broken
- ❌ Default parameter values NOT applied
- ✅ Nullable types work (basic Jackson feature)
- ❌ Non-null enforcement broken (returns 500 instead of 400)
- ❌ Boolean "is" prefix stripped (NOT fixed in 3.37.0)
- ❌ Round-trip serialization broken
- ❌ Default collections NOT applied

## Run All Tests
```bash
mvn clean test
```

This runs both test suites, demonstrating the differences.

## ⚠️ ACTUAL TEST RESULTS

**With Reflection-Free DISABLED**: ✅ **8/8 tests pass**
**With Reflection-Free ENABLED**: ❌ **6/8 tests fail**

The tests use **the same code** (shared base class) - they just fail when reflection-free is enabled!

See [ACTUAL_TEST_RESULTS.md](ACTUAL_TEST_RESULTS.md) and [FINAL_SUMMARY.md](FINAL_SUMMARY.md) for detailed analysis.

### Key Finding: PR #55216 NOT in Quarkus 3.37.0

The fix for Kotlin boolean "is" prefix handling (PR #55216) is **NOT included** in Quarkus 3.37.0. This means:
- Boolean fields serialize incorrectly: `{"active":true}` instead of `{"isActive":true}`
- Round-trip serialization is **BROKEN** for Kotlin classes
- Non-null enforcement is **BROKEN** (returns 500 instead of 400)
- The fix is only in Quarkus 4.0/main branch

**Proof**: Our tests show JSON output `{"active":true,"eligible":false}` instead of `{"isActive":true,"isEligible":false}`

## Key Findings

### What Works With Reflection-Free
1. **Nullable types (null allowed)** - Basic Jackson feature, not module-specific
2. **Basic serialization/deserialization** - Works when all fields provided

### What Doesn't Work With Reflection-Free (in Quarkus 3.37.0)
1. **Default parameter values** - Requires jackson-module-kotlin's runtime introspection
2. **Non-null enforcement** - Returns 500 instead of 400, poor error handling
3. **Boolean "is" prefix** - NOT fixed in 3.37.0 (will be fixed in 4.0 with PR #55216)
4. **Round-trip serialization** - Broken due to "is" prefix stripping
5. **Immutable collections** - Requires jackson-module-kotlin's custom deserializers
6. **Sealed class auto-detection** - Requires jackson-module-kotlin's runtime inspection
7. **Value class handling** - Requires jackson-module-kotlin's custom serializers

## Conclusion

**jackson-module-kotlin is fundamentally incompatible with reflection-free serializers** because:
- Reflection-free = build-time bytecode generation
- jackson-module-kotlin = runtime reflection-based introspection

**PR #55216 adds workarounds** for some issues (like "is" prefix) by detecting Kotlin classes at build time, but cannot provide full jackson-module-kotlin feature parity.

## Recommendation

If you use Kotlin and rely on jackson-module-kotlin features (especially default parameter values), **disable reflection-free serializers**:

```properties
quarkus.rest.jackson.optimization.enable-reflection-free-serializers=false
```

## Project Structure

```
src/
├── main/kotlin/com/zwift/reproducer/
│   ├── KotlinFeaturesDtos.kt        # DTOs demonstrating Kotlin features
│   └── TestResource.kt              # REST endpoints
└── test/kotlin/com/zwift/reproducer/
    ├── KotlinModuleFeaturesTestBase.kt                         # ⭐ ALL test logic
    ├── KotlinModuleFeaturesWithReflectionFreeDisabledTest.kt  # Extends base (passes)
    └── KotlinModuleFeaturesWithReflectionFreeEnabledTest.kt   # Extends base (fails)
```
