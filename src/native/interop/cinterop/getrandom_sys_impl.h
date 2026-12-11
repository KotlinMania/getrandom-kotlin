#ifndef GETRANDOM_SYS_IMPL_H
#define GETRANDOM_SYS_IMPL_H

#ifndef _GNU_SOURCE
#define _GNU_SOURCE
#endif

#include <errno.h>
#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#ifdef __APPLE__
#include <CommonCrypto/CommonRandom.h>
#include <TargetConditionals.h>
#if defined(TARGET_OS_OSX) && TARGET_OS_OSX
#include <sys/random.h>
#endif
#endif

#ifdef _WIN32
#ifndef WIN32_LEAN_AND_MEAN
#define WIN32_LEAN_AND_MEAN
#endif
#include <windows.h>
#include <bcrypt.h>
#else
#include <dlfcn.h>
#include <fcntl.h>
#include <poll.h>
#include <pthread.h>
#include <unistd.h>
#ifndef RTLD_DEFAULT
#define RTLD_DEFAULT ((void*)0)
#endif
#ifdef __linux__
#include <sys/syscall.h>
#endif
#ifdef __NetBSD__
#include <sys/sysctl.h>
#endif
#endif

#if (defined(__x86_64__) || defined(_M_X64)) && (defined(__GNUC__) || defined(__clang__))
#include <cpuid.h>
#include <immintrin.h>
#endif

static inline int32_t km_getrandom_host_kind(void) {
#if defined(_WIN32)
    return 1;
#elif defined(__APPLE__)
#if defined(TARGET_OS_OSX) && TARGET_OS_OSX
    return 2;
#else
    return 3;
#endif
#elif defined(__ANDROID__)
    return 5;
#elif defined(__linux__)
    return 4;
#elif defined(__FreeBSD__) || defined(__DragonFly__) || defined(__illumos__) || defined(__GNU__)
    return 6;
#elif defined(__OpenBSD__) || defined(__EMSCRIPTEN__) || defined(__vita__)
    return 7;
#elif defined(__NetBSD__)
    return 8;
#elif defined(__sun)
    return 9;
#elif defined(__HAIKU__) || defined(__redox__) || defined(__QNX__) || defined(_AIX)
    return 10;
#else
    return 0;
#endif
}

static inline int32_t km_getrandom_last_errno(void) {
    return (int32_t)errno;
}

static inline void km_getrandom_set_errno(int32_t errnum) {
    errno = (int)errnum;
}

static inline int32_t km_getrandom_errno_constant(int32_t kind) {
    switch (kind) {
        case 1:
#ifdef EINTR
            return (int32_t)EINTR;
#else
            return 4;
#endif
        case 2:
#ifdef EAGAIN
            return (int32_t)EAGAIN;
#else
            return 11;
#endif
        case 3:
#ifdef ENOSYS
            return (int32_t)ENOSYS;
#else
            return 38;
#endif
        case 4:
#ifdef EPERM
            return (int32_t)EPERM;
#else
            return 1;
#endif
        default:
            return 0;
    }
}

static inline uint32_t km_getrandom_grnd_random_flag(void) {
#ifdef GRND_RANDOM
    return (uint32_t)GRND_RANDOM;
#else
    return 0x0002u;
#endif
}

#ifndef _WIN32
#ifdef __cplusplus
static inline int32_t km_norm_strerror_result(int rc, char* buf, size_t buflen) {
    (void)buf;
    (void)buflen;
    return (int32_t)rc;
}

static inline int32_t km_norm_strerror_result(char* msg, char* buf, size_t buflen) {
    if (msg == NULL) {
        return -1;
    }
    if (msg != buf && buflen > 0) {
        snprintf(buf, buflen, "%s", msg);
    }
    return 0;
}
#else
static inline int32_t km_call_posix_strerror_r(
    int (*fn)(int, char*, size_t),
    int errnum,
    char* buf,
    size_t buflen
) {
    return (int32_t)fn(errnum, buf, buflen);
}

static inline int32_t km_call_gnu_strerror_r(
    char* (*fn)(int, char*, size_t),
    int errnum,
    char* buf,
    size_t buflen
) {
    char* msg = fn(errnum, buf, buflen);
    if (msg == NULL) {
        return -1;
    }
    if (msg != buf && buflen > 0) {
        snprintf(buf, buflen, "%s", msg);
    }
    return 0;
}
#endif
#endif

static inline int32_t km_getrandom_strerror_r(int32_t errnum, void* buf, uint64_t buflen) {
    if (buf == NULL || buflen == 0) {
        return -1;
    }
#ifdef _WIN32
    return (int32_t)strerror_s((char*)buf, (size_t)buflen, (int)errnum);
#elif defined(__cplusplus)
    return km_norm_strerror_result(strerror_r((int)errnum, (char*)buf, (size_t)buflen), (char*)buf, (size_t)buflen);
#else
    return _Generic(
        &strerror_r,
        char* (*)(int, char*, size_t): km_call_gnu_strerror_r,
        default: km_call_posix_strerror_r
    )(&strerror_r, (int)errnum, (char*)buf, (size_t)buflen);
#endif
}

static inline int32_t km_getrandom_cc_random_generate_bytes(void* bytes, uint64_t size) {
#ifdef __APPLE__
    if (bytes == NULL && size > 0) {
        return -1;
    }
    return (int32_t)CCRandomGenerateBytes(bytes, (size_t)size);
#else
    (void)bytes;
    (void)size;
    errno = ENOSYS;
    return -1;
#endif
}

static inline int32_t km_getrandom_getentropy(void* buf, uint64_t buflen) {
#if defined(__APPLE__) && defined(TARGET_OS_OSX) && TARGET_OS_OSX
    return (int32_t)getentropy(buf, (size_t)buflen);
#elif !defined(_WIN32)
    typedef int (*km_getentropy_fn_t)(void*, size_t);
    static km_getentropy_fn_t fn = NULL;
    static bool init = false;
    if (!init) {
        fn = (km_getentropy_fn_t)dlsym(RTLD_DEFAULT, "getentropy");
        init = true;
    }
    if (fn != NULL) {
        return (int32_t)fn(buf, (size_t)buflen);
    }
    errno = ENOSYS;
    return -1;
#else
    (void)buf;
    (void)buflen;
    errno = ENOSYS;
    return -1;
#endif
}

static inline int64_t km_getrandom_syscall(void* buf, uint64_t buflen, uint32_t flags) {
#if defined(__linux__)
#if defined(SYS_getrandom)
    return (int64_t)syscall(SYS_getrandom, buf, (size_t)buflen, (unsigned int)flags);
#elif defined(__NR_getrandom)
    return (int64_t)syscall(__NR_getrandom, buf, (size_t)buflen, (unsigned int)flags);
#else
    (void)buf;
    (void)buflen;
    (void)flags;
    errno = ENOSYS;
    return -1;
#endif
#else
    (void)buf;
    (void)buflen;
    (void)flags;
    errno = ENOSYS;
    return -1;
#endif
}

static inline int64_t km_getrandom_libc_getrandom(void* buf, uint64_t buflen, uint32_t flags) {
#ifndef _WIN32
    typedef ssize_t (*km_getrandom_fn_t)(void*, size_t, unsigned int);
    static km_getrandom_fn_t fn = NULL;
    static bool init = false;
    if (!init) {
        fn = (km_getrandom_fn_t)dlsym(RTLD_DEFAULT, "getrandom");
        init = true;
    }
    if (fn != NULL) {
        return (int64_t)fn(buf, (size_t)buflen, (unsigned int)flags);
    }
#ifdef __linux__
    return km_getrandom_syscall(buf, buflen, flags);
#else
    errno = ENOSYS;
    return -1;
#endif
#else
    (void)buf;
    (void)buflen;
    (void)flags;
    errno = ENOSYS;
    return -1;
#endif
}

static inline void* km_getrandom_dlsym(const char* symbol) {
#ifndef _WIN32
    if (symbol == NULL) {
        return NULL;
    }
    return dlsym(RTLD_DEFAULT, symbol);
#else
    (void)symbol;
    return NULL;
#endif
}

static inline int64_t km_getrandom_call_fn(void* fnPtr, void* buf, uint64_t buflen, uint32_t flags) {
#ifndef _WIN32
    if (fnPtr == NULL) {
        errno = ENOSYS;
        return -1;
    }
    typedef ssize_t (*km_getrandom_fn_t)(void*, size_t, unsigned int);
    km_getrandom_fn_t fn = (km_getrandom_fn_t)fnPtr;
    return (int64_t)fn(buf, (size_t)buflen, (unsigned int)flags);
#else
    (void)fnPtr;
    (void)buf;
    (void)buflen;
    (void)flags;
    errno = ENOSYS;
    return -1;
#endif
}

static inline int32_t km_getrandom_open_readonly(const char* path) {
#ifndef _WIN32
    if (path == NULL) {
        errno = EINVAL;
        return -1;
    }
    int flags = O_RDONLY;
#ifdef O_CLOEXEC
    flags |= O_CLOEXEC;
#endif
    return (int32_t)open(path, flags);
#else
    (void)path;
    errno = ENOSYS;
    return -1;
#endif
}

static inline int64_t km_getrandom_read_fd(int32_t fd, void* buf, uint64_t count) {
#ifndef _WIN32
    return (int64_t)read((int)fd, buf, (size_t)count);
#else
    (void)fd;
    (void)buf;
    (void)count;
    errno = ENOSYS;
    return -1;
#endif
}

static inline int32_t km_getrandom_close_fd(int32_t fd) {
#ifndef _WIN32
    return (int32_t)close((int)fd);
#else
    (void)fd;
    errno = ENOSYS;
    return -1;
#endif
}

static inline int32_t km_getrandom_poll_read_ready(int32_t fd) {
#ifndef _WIN32
    struct pollfd pfd;
    pfd.fd = (int)fd;
    pfd.events = POLLIN;
    pfd.revents = 0;
    return (int32_t)poll(&pfd, 1, -1);
#else
    (void)fd;
    errno = ENOSYS;
    return -1;
#endif
}

static inline void* km_getrandom_mutex_alloc(void) {
#ifdef _WIN32
    CRITICAL_SECTION* cs = (CRITICAL_SECTION*)malloc(sizeof(CRITICAL_SECTION));
    if (cs != NULL) {
        InitializeCriticalSection(cs);
    }
    return (void*)cs;
#else
    pthread_mutex_t* m = (pthread_mutex_t*)malloc(sizeof(pthread_mutex_t));
    if (m != NULL) {
        if (pthread_mutex_init(m, NULL) != 0) {
            free(m);
            return NULL;
        }
    }
    return (void*)m;
#endif
}

static inline int32_t km_getrandom_mutex_lock(void* mutex) {
    if (mutex == NULL) {
        return -1;
    }
#ifdef _WIN32
    EnterCriticalSection((CRITICAL_SECTION*)mutex);
    return 0;
#else
    return (int32_t)pthread_mutex_lock((pthread_mutex_t*)mutex);
#endif
}

static inline int32_t km_getrandom_mutex_unlock(void* mutex) {
    if (mutex == NULL) {
        return -1;
    }
#ifdef _WIN32
    LeaveCriticalSection((CRITICAL_SECTION*)mutex);
    return 0;
#else
    return (int32_t)pthread_mutex_unlock((pthread_mutex_t*)mutex);
#endif
}

static inline uint32_t km_getrandom_bcrypt_gen_random(
    void* hAlgorithm,
    void* pBuffer,
    uint32_t cbBuffer,
    uint32_t dwFlags
) {
#ifdef _WIN32
    return (uint32_t)BCryptGenRandom(
        (BCRYPT_ALG_HANDLE)hAlgorithm,
        (PUCHAR)pBuffer,
        (ULONG)cbBuffer,
        (ULONG)dwFlags
    );
#else
    (void)hAlgorithm;
    (void)pBuffer;
    (void)cbBuffer;
    (void)dwFlags;
    errno = ENOSYS;
    return 0xC0000001u;
#endif
}

static inline uint8_t km_getrandom_rtl_gen_random(void* randomBuffer, uint32_t randomBufferLength) {
#ifdef _WIN32
    typedef BOOLEAN (WINAPI *km_rtl_gen_random_fn_t)(PVOID, ULONG);
    static km_rtl_gen_random_fn_t fn = NULL;
    static bool init = false;
    if (!init) {
        HMODULE advapi = GetModuleHandleW(L"advapi32.dll");
        if (advapi == NULL) {
            advapi = LoadLibraryW(L"advapi32.dll");
        }
        if (advapi != NULL) {
            fn = (km_rtl_gen_random_fn_t)(void*)GetProcAddress(advapi, "SystemFunction036");
        }
        init = true;
    }
    if (fn != NULL) {
        return (uint8_t)fn((PVOID)randomBuffer, (ULONG)randomBufferLength);
    }
    typedef BOOL (WINAPI *km_process_prng_fn_t)(PBYTE, SIZE_T);
    static km_process_prng_fn_t prngFn = NULL;
    static bool prngInit = false;
    if (!prngInit) {
        HMODULE prim = GetModuleHandleW(L"bcryptprimitives.dll");
        if (prim == NULL) {
            prim = LoadLibraryW(L"bcryptprimitives.dll");
        }
        if (prim != NULL) {
            prngFn = (km_process_prng_fn_t)(void*)GetProcAddress(prim, "ProcessPrng");
        }
        prngInit = true;
    }
    if (prngFn != NULL) {
        return prngFn((PBYTE)randomBuffer, (SIZE_T)randomBufferLength) ? 1u : 0u;
    }
    return 0u;
#else
    (void)randomBuffer;
    (void)randomBufferLength;
    errno = ENOSYS;
    return 0u;
#endif
}

static inline int64_t km_getrandom_netbsd_kern_arnd(void* buf, uint64_t buflen) {
#ifdef __NetBSD__
    static const int mib[2] = { CTL_KERN, KERN_ARND };
    size_t len = (size_t)buflen;
    if (sysctl(mib, 2, buf, &len, NULL, 0) == -1) {
        return -1;
    }
    return (int64_t)len;
#else
    (void)buf;
    (void)buflen;
    errno = ENOSYS;
    return -1;
#endif
}

static inline int32_t km_getrandom_is_rdrand_supported(void) {
#if (defined(__x86_64__) || defined(_M_X64)) && (defined(__GNUC__) || defined(__clang__))
    unsigned int eax0 = 0;
    unsigned int ebx0 = 0;
    unsigned int ecx0 = 0;
    unsigned int edx0 = 0;
    if (!__get_cpuid(0, &eax0, &ebx0, &ecx0, &edx0) || eax0 < 1u) {
        return 0;
    }
    unsigned int eax1 = 0;
    unsigned int ebx1 = 0;
    unsigned int ecx1 = 0;
    unsigned int edx1 = 0;
    if (!__get_cpuid(1, &eax1, &ebx1, &ecx1, &edx1)) {
        return 0;
    }
    if (ebx0 == 0x68747541u && edx0 == 0x69746e65u && ecx0 == 0x444d4163u) {
        unsigned int family = (eax1 >> 8) & 0xFu;
        if (family == 0xFu) {
            family += (eax1 >> 20) & 0xFFu;
        }
        if (family < 0x17u) {
            return 0;
        }
    }
    return ((ecx1 & (1u << 30)) != 0u) ? 1 : 0;
#else
    return 0;
#endif
}

#if (defined(__x86_64__) || defined(_M_X64)) && (defined(__GNUC__) || defined(__clang__))
__attribute__((target("rdrnd")))
static inline int32_t km_getrandom_rdrand64_step_x86(uint64_t* outVal) {
    unsigned long long val = 0;
    int ok = _rdrand64_step(&val);
    if (ok == 1 && outVal != NULL) {
        *outVal = (uint64_t)val;
        return 1;
    }
    return 0;
}
#endif

static inline int32_t km_getrandom_rdrand64_step(void* outVal) {
#if (defined(__x86_64__) || defined(_M_X64)) && (defined(__GNUC__) || defined(__clang__))
    if (outVal == NULL || km_getrandom_is_rdrand_supported() == 0) {
        return 0;
    }
    return km_getrandom_rdrand64_step_x86((uint64_t*)outVal);
#else
    (void)outVal;
    return 0;
#endif
}

static inline int32_t km_getrandom_zx_cprng_draw(void* buf, uint64_t len) {
#ifndef _WIN32
    typedef void (*km_zx_fn_t)(void*, size_t);
    static km_zx_fn_t fn = NULL;
    static bool init = false;
    if (!init) {
        fn = (km_zx_fn_t)dlsym(RTLD_DEFAULT, "zx_cprng_draw");
        init = true;
    }
    if (fn != NULL) {
        fn(buf, (size_t)len);
        return 0;
    }
#else
    (void)buf;
    (void)len;
#endif
    errno = ENOSYS;
    return -1;
}

static inline int32_t km_getrandom_vxworks_rand_secure(void) {
#ifndef _WIN32
    typedef int (*km_fn_t)(void);
    static km_fn_t fn = NULL;
    static bool init = false;
    if (!init) {
        fn = (km_fn_t)dlsym(RTLD_DEFAULT, "randSecure");
        init = true;
    }
    if (fn != NULL) {
        return (int32_t)fn();
    }
#endif
    errno = ENOSYS;
    return -1;
}

static inline int32_t km_getrandom_vxworks_rand_abytes(void* buf, int32_t len) {
#ifndef _WIN32
    typedef int (*km_fn_t)(void*, int);
    static km_fn_t fn = NULL;
    static bool init = false;
    if (!init) {
        fn = (km_fn_t)dlsym(RTLD_DEFAULT, "randABytes");
        init = true;
    }
    if (fn != NULL) {
        return (int32_t)fn(buf, (int)len);
    }
#else
    (void)buf;
    (void)len;
#endif
    errno = ENOSYS;
    return -1;
}

static inline int32_t km_getrandom_usleep(uint32_t usec) {
#ifdef _WIN32
    Sleep((DWORD)((usec + 999u) / 1000u));
    return 0;
#else
    return (int32_t)usleep((useconds_t)usec);
#endif
}

static inline int64_t km_getrandom_hermit_read_entropy(void* buf, uint64_t len, uint32_t flags) {
#ifndef _WIN32
    typedef ssize_t (*km_fn_t)(void*, size_t, uint32_t);
    static km_fn_t fn = NULL;
    static bool init = false;
    if (!init) {
        fn = (km_fn_t)dlsym(RTLD_DEFAULT, "sys_read_entropy");
        init = true;
    }
    if (fn != NULL) {
        return (int64_t)fn(buf, (size_t)len, flags);
    }
#else
    (void)buf;
    (void)len;
    (void)flags;
#endif
    return -38;
}

static inline int32_t km_getrandom_solid_sample_random_bytes(void* buf, uint64_t len) {
#ifndef _WIN32
    typedef int32_t (*km_fn_t)(void*, size_t);
    static km_fn_t fn = NULL;
    static bool init = false;
    if (!init) {
        fn = (km_fn_t)dlsym(RTLD_DEFAULT, "SOLID_RNG_SampleRandomBytes");
        init = true;
    }
    if (fn != NULL) {
        return fn(buf, (size_t)len);
    }
#else
    (void)buf;
    (void)len;
#endif
    return -38;
}

static inline int32_t km_getrandom_esp_fill_random(void* buf, uint64_t len) {
#ifndef _WIN32
    typedef uint32_t (*km_fn_t)(void*, size_t);
    static km_fn_t fn = NULL;
    static bool init = false;
    if (!init) {
        fn = (km_fn_t)dlsym(RTLD_DEFAULT, "esp_fill_random");
        init = true;
    }
    if (fn != NULL) {
        (void)fn(buf, (size_t)len);
        return 0;
    }
#else
    (void)buf;
    (void)len;
#endif
    errno = ENOSYS;
    return -1;
}

#endif /* GETRANDOM_SYS_IMPL_H */
