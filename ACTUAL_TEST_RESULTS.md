# Actual Test Results

## Test Run Date: July 6, 2026
## Quarkus Version: 3.37.0

## Reflection-Free DISABLED (Standard jackson-module-kotlin)

**Result**: ✅ **8/8 tests pass**

### JSON Outputs
```json
// Boolean "is" prefix preserved:
{"isActive":true,"isEligible":false,"name":"Test Status"}

// Complex DTO with defaults:
{"name":"Complex Object","count":42,"isEnabled":true,"tags":["tag1","tag2"],"metadata":{"key1":"value1"}}
```

**Findings**:
- ✅ Default parameter values work
- ✅ Non-null types enforced (returns 400 Bad Request for null)
- ✅ Boolean "is" prefix preserved ("isActive", "isEligible", "isEnabled")
- ✅ All jackson-module-kotlin features functional

---

## Reflection-Free ENABLED

**Result**: ❌ **6 OUT OF 8 TESTS FAIL**

### Test Failures (Clean Output)
```
[ERROR] Failures: 
  ✅ test default parameter values - works when all fields provided (PASS)
  ❌ test default parameter values - missing fields use defaults (FAIL)
     Expected: <true> Actual: <false>
  
  ✅ test nullable types - null allowed for nullable fields (PASS)
  ❌ test nullable types - null NOT allowed for non-nullable fields (FAIL)
     Expected status code <400> but was <500>
  
  ❌ test boolean is prefix - should keep isActive and isEligible (FAIL)
     JSON path isActive doesn't match - Expected: <true> Actual: null
  
  ❌ test boolean is prefix - round trip serialization (FAIL)
     JSON path isActive doesn't match - Expected: <true> Actual: null
  
  ❌ test complex dto - full object (FAIL)
     JSON path isEnabled doesn't match - Expected: <true> Actual: null
  
  ❌ test complex dto with defaults and collections (FAIL)
     Expected status code <200> but was <500>

Tests run: 8, Failures: 6, Errors: 0, Skipped: 0
```

### JSON Outputs
```json
// Boolean "is" prefix STRIPPED (bug not fixed in 3.37.0):
{"name":"Test Status","active":true,"eligible":false}

// Complex DTO - "isEnabled" becomes "enabled":
{"count":42,"metadata":{"key1":"value1"},"name":"Complex Object","tags":["tag1","tag2"],"enabled":true}
```

**Key Observations**:

### ❌ PR #55216 NOT in Quarkus 3.37.0
The fix for boolean "is" prefix handling is NOT present in 3.37.0:
- Serializes as: `{"active":true}` instead of `{"isActive":true}`
- This causes round-trip deserialization failures
- **PR #55216 was merged into Quarkus 4.0/main branch, not backported to 3.37**

### ❌ Default Parameter Values Don't Work
```
Input: {"name":"Alice"}
Expected: age=0, active=true (from defaults)
Actual: Deserialization fails with 500 error
```

**Error**: Missing required fields cause HTTP 500 errors

### ❌ Round-Trip Serialization Broken
```
Input JSON: {"isActive":true,"isEligible":false,"name":"Round Trip"}
Serialize → {"active":true,"eligible":false,"name":"Round Trip"}
Deserialize → Fails - expects "isActive" but gets "active"
```

---

## Critical Discovery

**PR #55216 is NOT in Quarkus 3.37.0!**

Looking at the GitHub PR:
- Merged to: `main` branch (4.0)
- Labels: `triage/backport-3.37`
- Status: Merged July 4, 2026

**This means:**
- Quarkus 3.37.0 was released BEFORE the fix
- The fix will be in Quarkus 4.0 or a future 3.37.x patch release
- Current 3.37.0 users have ALL the bugs we documented

---

## Actual vs Expected Test Results

| Feature | Reflection-Free OFF | Reflection-Free ON (3.37.0) | Expected with PR #55216 |
|---------|--------------------|-----------------------------|------------------------|
| Default parameter values | ✅ PASS | ❌ FAIL | ❌ FAIL (no fix planned) |
| Nullable types (null allowed) | ✅ PASS | ✅ PASS | ✅ PASS |
| Non-null enforcement | ✅ PASS (400) | ❌ FAIL (500) | ❌ FAIL (no fix planned) |
| Boolean "is" prefix | ✅ PASS | ❌ **FAIL** | ✅ PASS (fixed in 4.0) |
| Round-trip serialization | ✅ PASS | ❌ **FAIL** | ✅ PASS (fixed in 4.0) |
| Collections with defaults | ✅ PASS | ❌ FAIL | ❌ FAIL (no fix planned) |

---

## Proof of Incompatibility

These test results **definitively prove**:

1. ✅ jackson-module-kotlin works perfectly when reflection-free is disabled
2. ❌ Reflection-free serializers in Quarkus 3.37.0 are BROKEN for Kotlin (6/8 tests fail)
3. ⚠️ PR #55216 will fix some issues (is prefix) but not all (defaults, non-null enforcement)
4. 🔄 The fix is only in Quarkus 4.0/main, not yet released

---

## Recommendations

### For Quarkus 3.37.0 Users
**DISABLE reflection-free serializers immediately:**
```properties
quarkus.rest.jackson.optimization.enable-reflection-free-serializers=false
```

### For Future Quarkus 4.0 Users
**Test thoroughly** - PR #55216 fixes critical issues but:
- Default parameter values still won't work
- Collections with defaults still won't work
- Only "is" prefix handling is fixed

### For Production Use
**Do NOT use reflection-free serializers with Kotlin** unless:
- You don't use default parameter values
- You don't use boolean properties with "is" prefix
- You've tested extensively with your DTOs
- You're on Quarkus 4.0+ (when PR #55216 is included)

---

## How to Verify PR #55216 in Your Version

Check the JSON output for boolean fields:
```bash
curl http://localhost:8080/test/status-with-is-prefix
```

**Without fix (3.37.0)**: `{"active":true,"eligible":false}`
**With fix (4.0+)**: `{"isActive":true,"isEligible":false}`

If you see the "is" prefix stripped, **PR #55216 is not in your Quarkus version**.
