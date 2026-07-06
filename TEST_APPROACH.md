# Test Approach: Shared Test Code, Different Results

## Philosophy

**All test logic is in ONE place**: `KotlinModuleFeaturesTestBase.kt`

Both test suites simply extend this base class:
- `KotlinModuleFeaturesWithReflectionFreeDisabledTest` - extends base
- `KotlinModuleFeaturesWithReflectionFreeEnabledTest` - extends base

The only difference is the `QuarkusTestProfile` configuration.

## Code Structure

```kotlin
// Base class with ALL test logic
abstract class KotlinModuleFeaturesTestBase {
    @Test
    fun `test boolean is prefix`() {
        // Test expectations here
    }
    // ... all other tests
}

// Profile for disabled (passes)
@QuarkusTest
@TestProfile(ReflectionFreeDisabledProfile::class)
class KotlinModuleFeaturesWithReflectionFreeDisabledTest 
    : KotlinModuleFeaturesTestBase()

// Profile for enabled (fails)
@QuarkusTest
@TestProfile(ReflectionFreeEnabledProfile::class)
class KotlinModuleFeaturesWithReflectionFreeEnabledTest 
    : KotlinModuleFeaturesTestBase()
```

**Zero duplication. Same tests. Different configuration.**

## Why This Works

This approach clearly demonstrates that:
1. The test expectations are **correct** (they pass with reflection-free disabled)
2. The **same tests fail** when reflection-free is enabled
3. It's not about "different behavior" - it's about **broken behavior**
4. **Zero code duplication** - all tests in one base class

## Test Results

### With Reflection-Free DISABLED ✅
```
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
```

**All assertions pass** - This proves jackson-module-kotlin works correctly.

### With Reflection-Free ENABLED ❌
```
Tests run: 8, Failures: 6, Errors: 0, Skipped: 0
```

**Same assertions fail** - This proves reflection-free breaks Kotlin features.

## Example: Boolean "is" Prefix Test

### Test Code (IDENTICAL in both suites)
```kotlin
@Test
fun `test boolean is prefix - should keep isActive and isEligible`() {
    given()
        .`when`()
        .get("/test/status-with-is-prefix")
        .then()
        .statusCode(200)
        .body("isActive", `is`(true))      // Expects "isActive"
        .body("isEligible", `is`(false))   // Expects "isEligible"
        .body("name", `is`("Test Status"))
}
```

### Result with Reflection-Free DISABLED ✅
```
JSON: {"isActive":true,"isEligible":false,"name":"Test Status"}
Result: PASS ✅
```

### Result with Reflection-Free ENABLED ❌
```
JSON: {"name":"Test Status","active":true,"eligible":false}
Result: FAIL ❌
  JSON path isActive doesn't match.
  Expected: is <true>
  Actual: null
```

**The test didn't change. The behavior changed.**

## Benefits of This Approach

1. **Clear**: Same test, different results = clearly broken
2. **Maintainable**: Single source of truth for all test logic
3. **DRY**: Zero code duplication
4. **Honest**: Tests fail when things are broken (no try/catch hiding failures)
5. **Obvious**: Anyone can see jackson-module-kotlin features are essential

## Running the Tests

### See Everything Work
```bash
mvn test -Dtest=KotlinModuleFeaturesWithReflectionFreeDisabledTest
```
Output: **8/8 tests pass** ✅

### See Everything Break
```bash
mvn test -Dtest=KotlinModuleFeaturesWithReflectionFreeEnabledTest
```
Output: **6/8 tests fail** ❌

### Compare Side by Side
```bash
mvn clean test
```
Output: First suite passes, second suite fails - same code!

## What The Failures Mean

| Test | Disabled | Enabled | What This Proves |
|------|----------|---------|------------------|
| Default params - missing | ✅ PASS | ❌ FAIL | jackson-module-kotlin applies defaults |
| Default params - all fields | ✅ PASS | ✅ PASS | Works when no defaults needed |
| Nullable - null allowed | ✅ PASS | ✅ PASS | Basic Jackson feature |
| **Nullable - null rejected** | ✅ PASS (400) | ❌ FAIL (500) | jackson-module-kotlin enforces non-null |
| Boolean "is" prefix (GET) | ✅ PASS | ❌ FAIL | Reflection-free strips "is" |
| Boolean "is" prefix (POST) | ✅ PASS | ❌ FAIL | Round-trip broken |
| Complex DTO (GET) | ✅ PASS | ❌ FAIL | "isEnabled" → "enabled" |
| Complex DTO (POST) | ✅ PASS | ❌ FAIL | Defaults not applied |

## Conclusion

This testing approach **proves beyond doubt** that:
- jackson-module-kotlin is **essential** for Kotlin serialization
- Reflection-free serializers **break** these essential features
- The same valid expectations **fail** when reflection-free is enabled

No confusion, no hiding failures, just clear evidence.
