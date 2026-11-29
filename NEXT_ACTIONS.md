# Immediate Actions - High-Value Files

Based on AST analysis, here are the concrete next steps.

## Summary

- **Files Present:** 23/24 (95.8%)
- **Function parity:** 55/56 matched (target 101) — 98.2%
- **Class/type parity:** 8/8 matched (target 32) — 100.0%
- **Combined symbol parity:** 63/64 matched (target 133) — 98.4%
- **Average inline-code cosine:** 0.07 (function body across 23 matched files)
- **Average documentation cosine:** 0.42 (doc text across 23 matched files)
- **Cheat-zeroed Files:** 0
- **Critical Issues:** 23 files with <0.60 function similarity
- **Needs Review:** 0 files with 0.60-0.84 function similarity
- **Excellent:** 0 files with >=0.85 function similarity

## Priority 1: Fix Incomplete High-Dependency Files

### 1. error
- **Similarity:** 0.17 (needs 68% improvement)
- **Dependencies:** 11
- **Priority Score:** 11010908.0
- **Functions:** 7/8 matched (target 19)
- **Missing functions:** `test_size`
- **Types:** 1/1 matched (target 2)
- **Missing types:** _none_
- **Symbol Deficit:** 1 (functions: 1, types: 0)
- **Missing Tests:** 1 of 1 `#[test]` functions have no Kotlin counterpart
- **Action:** Deep review - likely missing major functionality

## Priority 2: Port Missing High-Value Files

Critical missing files (>10 dependencies):

No missing high-value files detected.

## Detailed Work Items

Every matched file is listed below with function and type symbol parity.

### 1. error

- **Target:** `Error`
- **Similarity:** 0.17
- **Dependents:** 11
- **Priority Score:** 11010908.0
- **Functions:** 7/8 matched (target 19)
- **Missing functions:** `test_size`
- **Types:** 1/1 matched (target 2)
- **Missing types:** _none_
- **Tests:** 0/1 matched

### 2. use_file

- **Target:** `UseFile`
- **Similarity:** 0.06
- **Dependents:** 0
- **Priority Score:** 1009.4
- **Functions:** 8/8 matched (target 9)
- **Missing functions:** _none_
- **Types:** 2/2 matched (target 3)
- **Missing types:** _none_

### 3. util_libc

- **Target:** `UtilLibc`
- **Similarity:** 0.15
- **Dependents:** 0
- **Priority Score:** 708.5
- **Functions:** 6/6 matched (target 8)
- **Missing functions:** _none_
- **Types:** 1/1 matched (target 2)
- **Missing types:** _none_

### 4. lazy

- **Target:** `Lazy`
- **Similarity:** 0.20
- **Dependents:** 0
- **Priority Score:** 608.0
- **Functions:** 4/4 matched
- **Missing functions:** _none_
- **Types:** 2/2 matched
- **Missing types:** _none_

### 5. rdrand

- **Target:** `Rdrand`
- **Similarity:** 0.09
- **Dependents:** 0
- **Priority Score:** 509.1
- **Functions:** 5/5 matched (target 7)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 6. util

- **Target:** `Util`
- **Similarity:** 0.02
- **Dependents:** 0
- **Priority Score:** 409.8
- **Functions:** 4/4 matched (target 9)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 7. js

- **Target:** `Js`
- **Similarity:** 0.03
- **Dependents:** 0
- **Priority Score:** 409.7
- **Functions:** 3/3 matched (target 6)
- **Missing functions:** _none_
- **Types:** 1/1 matched (target 4)
- **Missing types:** _none_

### 8. netbsd

- **Target:** `Netbsd`
- **Similarity:** 0.04
- **Dependents:** 0
- **Priority Score:** 309.6
- **Functions:** 2/2 matched (target 3)
- **Missing functions:** _none_
- **Types:** 1/1 matched (target 2)
- **Missing types:** _none_

### 9. linux_android_with_fallback

- **Target:** `LinuxAndroidWithFallback`
- **Similarity:** 0.04
- **Dependents:** 0
- **Priority Score:** 209.6
- **Functions:** 2/2 matched (target 5)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 10. linux_android

- **Target:** `LinuxAndroid`
- **Similarity:** 0.03
- **Dependents:** 0
- **Priority Score:** 109.7
- **Functions:** 1/1 matched (target 2)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 11. windows

- **Target:** `Windows`
- **Similarity:** 0.04
- **Dependents:** 0
- **Priority Score:** 109.6
- **Functions:** 1/1 matched (target 2)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 12. vxworks

- **Target:** `Vxworks`
- **Similarity:** 0.04
- **Dependents:** 0
- **Priority Score:** 109.6
- **Functions:** 1/1 matched (target 2)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 13. solid

- **Target:** `Solid`
- **Similarity:** 0.05
- **Dependents:** 0
- **Priority Score:** 109.5
- **Functions:** 1/1 matched (target 2)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 14. solaris

- **Target:** `Solaris`
- **Similarity:** 0.05
- **Dependents:** 0
- **Priority Score:** 109.5
- **Functions:** 1/1 matched (target 2)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 15. wasi

- **Target:** `Wasi`
- **Similarity:** 0.05
- **Dependents:** 0
- **Priority Score:** 109.5
- **Functions:** 1/1 matched (target 2)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 16. getentropy

- **Target:** `Getentropy`
- **Similarity:** 0.05
- **Dependents:** 0
- **Priority Score:** 109.5
- **Functions:** 1/1 matched (target 2)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 17. getrandom

- **Target:** `GetrandomMod`
- **Similarity:** 0.05
- **Dependents:** 0
- **Priority Score:** 109.5
- **Functions:** 1/1 matched (target 2)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 18. apple-other

- **Target:** `AppleOther`
- **Similarity:** 0.07
- **Dependents:** 0
- **Priority Score:** 109.3
- **Functions:** 1/1 matched (target 2)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 19. hermit

- **Target:** `Hermit`
- **Similarity:** 0.08
- **Dependents:** 0
- **Priority Score:** 109.2
- **Functions:** 1/1 matched (target 2)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 20. custom

- **Target:** `Custom`
- **Similarity:** 0.08
- **Dependents:** 0
- **Priority Score:** 109.2
- **Functions:** 1/1 matched (target 4)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 21. espidf

- **Target:** `Espidf`
- **Similarity:** 0.09
- **Dependents:** 0
- **Priority Score:** 109.1
- **Functions:** 1/1 matched (target 2)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 22. fuchsia

- **Target:** `Fuchsia`
- **Similarity:** 0.09
- **Dependents:** 0
- **Priority Score:** 109.1
- **Functions:** 1/1 matched (target 2)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 23. error_impls

- **Target:** `ErrorImpls`
- **Similarity:** 0.14
- **Dependents:** 0
- **Priority Score:** 108.6
- **Functions:** 1/1 matched (target 3)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

## Success Criteria

For each file to be considered "complete":
- **Similarity ≥ 0.85** (Excellent threshold)
- All public APIs ported
- All tests ported
- Documentation ported
- port-lint header present

## Reexport / Wiring Modules

These files match `reexport_modules` patterns in `.ast_distance_config.json`. They are filtered out of
normal priority and missing-file ladders because they are wiring
modules, not direct logic ports. Consult them for call-site routing;
do not treat them as the next implementation target by default.

### Missing

| Source | Expected target | Deps | Source path | Expected path |
|--------|-----------------|------|-------------|---------------|
| `lib` | `Lib` | 0 | `lib.rs` | `Lib.kt` |

