# Complete Project Documentation Index

## 📁 Project: quarkus-kotlin-module-reproducer

**Location**: `~/zwift/quarkus-kotlin-module-reproducer`

**Purpose**: Reproducer that proves jackson-module-kotlin incompatibility with Quarkus reflection-free serializers

### 📄 Documentation Files

1. **README.md** - Main project documentation
   - Overview of features tested
   - How to run tests
   - Quick start guide
   - **Updated with actual test results**

2. **PROJECT_SUMMARY.md** - Executive summary
   - Purpose and goals
   - Key findings
   - Test result summary
   - Recommendations

3. **ACTUAL_TEST_RESULTS.md** - Detailed test analysis
   - Complete test run results
   - JSON output comparisons
   - Proof that PR #55216 is not in 3.37.0
   - Feature compatibility matrix

4. **TEST_RESULTS_EXPLAINED.md** - Technical deep dive
   - Why each feature works or fails
   - Architecture mismatch explanation
   - Code-level analysis

### 💻 Source Code

5. **src/main/kotlin/com/zwift/reproducer/KotlinFeaturesDtos.kt**
   - `PersonWithDefaults` - Default parameter values
   - `UserWithNullability` - Nullable types
   - `StatusWithIsPrefix` - Boolean "is" prefix
   - `ComplexDto` - Multiple Kotlin features

6. **src/main/kotlin/com/zwift/reproducer/TestResource.kt**
   - REST endpoints for GET/POST operations
   - Tests serialization and deserialization

### 🧪 Test Files

7. **src/test/kotlin/.../KotlinModuleFeaturesTestBase.kt**
   - ⭐ Base class with ALL test logic (8 tests)
   - Abstract class that both test suites extend
   - Zero code duplication

8. **src/test/kotlin/.../KotlinModuleFeaturesWithReflectionFreeDisabledTest.kt**
   - Extends base class (just 8 lines of code!)
   - 8 tests - ALL PASS ✅
   - Demonstrates working jackson-module-kotlin
   - Reflection-free disabled via QuarkusTestProfile

9. **src/test/kotlin/.../KotlinModuleFeaturesWithReflectionFreeEnabledTest.kt**
   - Extends base class (just 13 lines of code!)
   - 8 tests - 6 FAIL ❌
   - Demonstrates broken Kotlin serialization
   - Reflection-free enabled via QuarkusTestProfile

### 🔧 Configuration

9. **pom.xml** - Maven configuration
   - Quarkus 3.37.0
   - Kotlin 2.4.0
   - jackson-module-kotlin dependency
   - Kotlin Maven plugin configuration

10. **src/main/resources/application.properties** - Empty
    - Tests use QuarkusTestProfile for configuration

11. **.gitignore** - Standard Java/Kotlin/Maven ignores

---

## 📁 Related Project: quarkus-kotlin-jackson-reflection-free

**Location**: `~/zwift/quarkus-kotlin-jackson-reflection-free`

**Purpose**: Original bug reproducer and research documentation

### 📄 Key Documentation Files

1. **README.md** - Original reproducer documentation
   - Two bugs documented
   - Issue 1: Boolean "is" prefix
   - Issue 2: @JsonProperty duplicates

2. **FINDINGS.md** - Root cause analysis
   - 368 lines of detailed analysis
   - Code locations in Quarkus
   - Timing problem explanation
   - Fix strategies

3. **TEST_RESULTS.md** - Original test results
   - Test execution details
   - Impact analysis
   - Workarounds

4. **OBJECTMAPPER_CUSTOMIZER_ANALYSIS.md** - NEW
   - Does reflection-free load ObjectMapperCustomizers?
   - What works vs what doesn't
   - How PR #55216 addresses visibility

5. **CUSTOMIZER_COMPATIBILITY.md** - NEW
   - Which customizers work with reflection-free
   - Which customizers don't work
   - Decision matrix

6. **JACKSON_KOTLIN_MODULE_EXPLAINED.md** - NEW
   - What does jackson-module-kotlin do?
   - All features explained
   - Why reflection-free breaks it
   - Summary comparison table

7. **QUARKUS_DOCS_ANALYSIS.md** - NEW
   - Analysis of misleading Quarkus documentation
   - What the docs claim vs reality
   - Evidence that claims are false
   - Recommended doc corrections

### 💻 Source Code (Original Reproducer)

- `src/main/kotlin/.../TestWithIsDto.kt` - Boolean "is" prefix bug
- `src/main/kotlin/.../TestWithJsonPropertyDto.kt` - @JsonProperty duplicate bug
- `src/main/kotlin/.../TestResource.kt` - REST endpoints
- Test files demonstrating both bugs

---

## 🎯 Quick Reference: What to Read When

### "I need to understand the problem quickly"
→ Read: `quarkus-kotlin-module-reproducer/PROJECT_SUMMARY.md`

### "I want to see proof with tests"
→ Read: `quarkus-kotlin-module-reproducer/ACTUAL_TEST_RESULTS.md`
→ Run: `cd ~/zwift/quarkus-kotlin-module-reproducer && mvn test`

### "I need deep technical analysis"
→ Read: `quarkus-kotlin-jackson-reflection-free/FINDINGS.md`
→ Read: `quarkus-kotlin-module-reproducer/TEST_RESULTS_EXPLAINED.md`

### "What does jackson-module-kotlin do?"
→ Read: `quarkus-kotlin-jackson-reflection-free/JACKSON_KOTLIN_MODULE_EXPLAINED.md`

### "Can I use ObjectMapperCustomizer with reflection-free?"
→ Read: `quarkus-kotlin-jackson-reflection-free/OBJECTMAPPER_CUSTOMIZER_ANALYSIS.md`
→ Read: `quarkus-kotlin-jackson-reflection-free/CUSTOMIZER_COMPATIBILITY.md`

### "Is the Quarkus documentation wrong?"
→ Read: `quarkus-kotlin-jackson-reflection-free/QUARKUS_DOCS_ANALYSIS.md`

### "How do I fix this in my project?"
→ Add to `application.properties`:
```properties
quarkus.rest.jackson.optimization.enable-reflection-free-serializers=false
```

---

## 📊 Test Execution Commands

### Run New Reproducer Tests
```bash
cd ~/zwift/quarkus-kotlin-module-reproducer

# Run all tests (both suites)
mvn clean test

# Run with reflection-free DISABLED (should pass)
mvn test -Dtest=KotlinModuleFeaturesWithReflectionFreeDisabledTest

# Run with reflection-free ENABLED (should fail)
mvn test -Dtest=KotlinModuleFeaturesWithReflectionFreeEnabledTest
```

### Run Original Reproducer Tests
```bash
cd ~/zwift/quarkus-kotlin-jackson-reflection-free

# Run with reflection-free ENABLED (demonstrates bugs)
mvn test -Dtest=TestResourceWithReflectionFreeEnabledTest

# Run with reflection-free DISABLED (works correctly)
mvn test -Dtest=TestResourceWithReflectionFreeDisabledTest
```

---

## 🔗 Key GitHub References

- **PR #55216**: https://github.com/quarkusio/quarkus/pull/55216
  - Fixes: Issues #55142, #55214
  - Status: Merged to `main` (Quarkus 4.0)
  - Not in Quarkus 3.37.0

- **Issues**:
  - #55142 - Duplicate fields with @JsonProperty
  - #55214 - Kotlin boolean "is" prefix

---

## 📝 Summary of Findings

### ✅ Proven Facts
1. jackson-module-kotlin is essential for Kotlin serialization
2. Quarkus 3.37.0 reflection-free serializers break Kotlin (6/8 tests fail)
3. PR #55216 fixes some issues but not all
4. Non-null enforcement broken (returns 500 instead of 400)
5. Architecture mismatch makes full compatibility impossible
6. Quarkus documentation overstates ObjectMapperCustomizer capabilities

### ❌ Broken in Quarkus 3.37.0 with Reflection-Free
1. Boolean "is" prefix handling
2. Non-null enforcement (returns 500 instead of 400)
3. Default parameter values
4. Round-trip serialization
5. @JsonProperty (causes duplicates)

### ⚠️ Fixed in Quarkus 4.0 (with PR #55216)
1. Boolean "is" prefix handling ✅
2. @JsonProperty duplicates ✅
3. Default parameter values ❌ (still broken)
4. Non-null enforcement ❌ (still broken)

---

## 📧 What to Share

### To Quarkus Team
- `quarkus-kotlin-module-reproducer/` entire project
- `ACTUAL_TEST_RESULTS.md` - proof of issues
- `QUARKUS_DOCS_ANALYSIS.md` - documentation errors

### To Kotlin Users
- `PROJECT_SUMMARY.md` - quick overview
- `JACKSON_KOTLIN_MODULE_EXPLAINED.md` - understand the module
- `CUSTOMIZER_COMPATIBILITY.md` - what works/doesn't

### To Management/Stakeholders
- `PROJECT_SUMMARY.md` - executive summary
- Recommendation: Disable reflection-free for Kotlin projects

---

**Last Updated**: July 6, 2026
**Quarkus Version Tested**: 3.37.0
**Kotlin Version**: 2.4.0
