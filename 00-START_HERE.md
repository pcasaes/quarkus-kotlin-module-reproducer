# 🚀 START HERE

## What Is This Project?

A **complete reproducer** that proves jackson-module-kotlin is incompatible with Quarkus 3.37.0 reflection-free serializers.

## 🎯 Quick Start

```bash
cd ~/zwift/quarkus-kotlin-module-reproducer
mvn clean test
```

**Expected Results**:
- ✅ Tests with reflection-free DISABLED: **8/8 pass**
- ❌ Tests with reflection-free ENABLED: **6/8 fail**

**The tests use the same code** - they just fail when reflection-free breaks Kotlin features!

## 📖 What to Read First

### If you have 2 minutes:
Read the **Key Finding** section below

### If you have 5 minutes:
1. Read this file (you're here!)
2. Read `TEST_APPROACH.md` - explains why tests are identical

### If you have 15 minutes:
1. Read this file
2. Read `ACTUAL_TEST_RESULTS.md`
3. Run `mvn test` and observe failures

### If you have 30 minutes:
1. Read all of the above
2. Read `TEST_RESULTS_EXPLAINED.md`
3. Explore the source code

## 🔥 Key Finding

**Quarkus 3.37.0 reflection-free serializers are BROKEN for Kotlin:**

```json
// What you expect (with jackson-module-kotlin):
{"isActive":true, "isEligible":false, "name":"Test"}

// What you get (with reflection-free in 3.37.0):
{"name":"Test", "active":true, "eligible":false}
```

**The "is" prefix is stripped**, breaking round-trip serialization!

## ⚠️ Critical Information

### PR #55216 Status
- **Merged**: July 4, 2026
- **Target**: Quarkus 4.0/main
- **NOT in**: Quarkus 3.37.0
- **Backport**: Pending (label `triage/backport-3.37`)

### What This Means
If you're using Quarkus 3.37.0 with Kotlin:
1. Reflection-free is enabled by default
2. Your Kotlin serialization is broken
3. PR #55216 fix is not yet available
4. **You must disable reflection-free**

## 🛠️ Immediate Fix

Add to your `application.properties`:

```properties
quarkus.rest.jackson.optimization.enable-reflection-free-serializers=false
```

## 📊 What's Tested

| Feature | Without jackson-module-kotlin | With jackson-module-kotlin | With Reflection-Free (3.37.0) |
|---------|------------------------------|---------------------------|-------------------------------|
| Default param values | ❌ Broken | ✅ Works | ❌ Broken |
| Nullable types | ❌ Not enforced | ✅ Works | ✅ Works |
| Boolean "is" prefix | ❌ Strips to "active" | ✅ Keeps "isActive" | ❌ Strips to "active" |
| Round-trip serialization | ❌ Fails | ✅ Works | ❌ Fails |

## 🎪 Live Demo

### Test Boolean "is" Prefix Handling

**With reflection-free DISABLED** (works):
```bash
mvn test -Dtest=KotlinModuleFeaturesWithReflectionFreeDisabledTest#test\ boolean\ is\ prefix
```
Output: `{"isActive":true,"isEligible":false}` ✅

**With reflection-free ENABLED** (broken):
```bash
mvn test -Dtest=KotlinModuleFeaturesWithReflectionFreeEnabledTest#test\ boolean\ is\ prefix
```
Output: `{"active":true,"eligible":false}` ❌

### Test Default Parameter Values

**With reflection-free DISABLED** (works):
```bash
mvn test -Dtest=KotlinModuleFeaturesWithReflectionFreeDisabledTest#test\ default\ parameter
```
Result: All fields get default values ✅

**With reflection-free ENABLED** (broken):
```bash
mvn test -Dtest=KotlinModuleFeaturesWithReflectionFreeEnabledTest#test\ default\ parameter
```
Result: HTTP 500 error - missing required fields ❌

## 📚 Document Roadmap

### Core Documentation
1. **00-START_HERE.md** (this file) - Quick overview
2. **TEST_APPROACH.md** - Why same tests, different results ⭐
3. **PROJECT_SUMMARY.md** - Executive summary
4. **ACTUAL_TEST_RESULTS.md** - Test results and proof
5. **TEST_RESULTS_EXPLAINED.md** - Technical analysis

### Reference Documentation
5. **COMPLETE_INDEX.md** - Index of all documents
6. **README.md** - Standard project README

### Related Research (in ../quarkus-kotlin-jackson-reflection-free/)
7. **JACKSON_KOTLIN_MODULE_EXPLAINED.md** - What the module does
8. **OBJECTMAPPER_CUSTOMIZER_ANALYSIS.md** - Customizer compatibility
9. **CUSTOMIZER_COMPATIBILITY.md** - What works vs doesn't
10. **QUARKUS_DOCS_ANALYSIS.md** - Documentation issues
11. **FINDINGS.md** - Original root cause analysis

## 🎯 Project Goals

This reproducer proves:
1. ✅ jackson-module-kotlin is essential for Kotlin
2. ✅ Reflection-free breaks Kotlin in 3.37.0
3. ✅ PR #55216 is not in 3.37.0
4. ✅ Even with PR #55216, only partial compatibility
5. ✅ Architecture mismatch makes full compatibility impossible

## 🔗 Next Steps

### For Development Teams
- [ ] Run the tests to see failures
- [ ] Disable reflection-free in your Kotlin projects
- [ ] Add warning to team documentation

### For Quarkus Contributors
- [ ] Review test failures
- [ ] Accelerate backport of PR #55216 to 3.37.x
- [ ] Update documentation to warn about Kotlin incompatibility

### For Technical Writers
- [ ] Fix misleading ObjectMapperCustomizer claims
- [ ] Add Kotlin-specific warnings to REST guide
- [ ] Document known limitations

## 📞 Questions?

Read the documentation files in this order:
1. PROJECT_SUMMARY.md
2. ACTUAL_TEST_RESULTS.md
3. TEST_RESULTS_EXPLAINED.md

Everything is documented!

## 🏆 Success Criteria

You'll know this reproducer is successful when:
- ✅ Tests demonstrate the problem clearly
- ✅ JSON outputs show "is" prefix being stripped
- ✅ Documentation explains why it happens
- ✅ Recommendations are actionable

**Status**: ✅ All criteria met!

---

**Ready to dive in?** Start with:
```bash
mvn clean test
```

Then read `ACTUAL_TEST_RESULTS.md` to understand what you just saw.
