#include "getrandom_sys_impl.h"

#if defined(__has_include)
#  if __has_include(<jni.h>)
#    include <jni.h>
#    define KM_HAS_JNI_H 1
#  endif
#endif

#ifndef KM_HAS_JNI_H
typedef uint8_t jboolean;
typedef int8_t jbyte;
typedef uint16_t jchar;
typedef int16_t jshort;
typedef int32_t jint;
typedef int64_t jlong;
typedef float jfloat;
typedef double jdouble;
typedef jint jsize;
typedef void* jobject;
typedef jobject jclass;
typedef jobject jstring;
typedef jobject jthrowable;
typedef jobject jarray;
typedef jarray jbyteArray;
struct JNINativeInterface_;
typedef const struct JNINativeInterface_* JNIEnv;
struct JNINativeInterface_ {
    const char* (*GetStringUTFChars)(JNIEnv*, jstring, jboolean*);
    void (*ReleaseStringUTFChars)(JNIEnv*, jstring, const char*);
};
#ifdef _WIN32
#  define JNIEXPORT __declspec(dllexport)
#  define JNICALL __stdcall
#else
#  define JNIEXPORT __attribute__((visibility("default")))
#  define JNICALL
#endif
#endif

#define KM_GETRANDOM_JNI(Name) Java_io_github_kotlinmania_getrandom_GetrandomJniBridge_##Name

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysHostKind)(JNIEnv* env, jclass clazz) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_host_kind();
}

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysLastErrno)(JNIEnv* env, jclass clazz) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_last_errno();
}

JNIEXPORT void JNICALL KM_GETRANDOM_JNI(getrandomSysSetErrno)(JNIEnv* env, jclass clazz, jint errnum) {
    (void)env;
    (void)clazz;
    km_getrandom_set_errno((int32_t)errnum);
}

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysErrnoConstant)(JNIEnv* env, jclass clazz, jint kind) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_errno_constant((int32_t)kind);
}

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysGrndRandomFlag)(JNIEnv* env, jclass clazz) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_grnd_random_flag();
}

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysStrerrorR)(
    JNIEnv* env,
    jclass clazz,
    jint errnum,
    jlong buf,
    jlong buflen
) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_strerror_r((int32_t)errnum, (void*)(uintptr_t)buf, (uint64_t)buflen);
}

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysCCRandomGenerateBytes)(
    JNIEnv* env,
    jclass clazz,
    jlong bytes,
    jlong size
) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_cc_random_generate_bytes((void*)(uintptr_t)bytes, (uint64_t)size);
}

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysGetentropy)(
    JNIEnv* env,
    jclass clazz,
    jlong buf,
    jlong buflen
) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_getentropy((void*)(uintptr_t)buf, (uint64_t)buflen);
}

JNIEXPORT jlong JNICALL KM_GETRANDOM_JNI(getrandomSysGetrandomSyscall)(
    JNIEnv* env,
    jclass clazz,
    jlong buf,
    jlong buflen,
    jint flags
) {
    (void)env;
    (void)clazz;
    return (jlong)km_getrandom_syscall((void*)(uintptr_t)buf, (uint64_t)buflen, (uint32_t)flags);
}

JNIEXPORT jlong JNICALL KM_GETRANDOM_JNI(getrandomSysLibcGetrandom)(
    JNIEnv* env,
    jclass clazz,
    jlong buf,
    jlong buflen,
    jint flags
) {
    (void)env;
    (void)clazz;
    return (jlong)km_getrandom_libc_getrandom((void*)(uintptr_t)buf, (uint64_t)buflen, (uint32_t)flags);
}

JNIEXPORT jlong JNICALL KM_GETRANDOM_JNI(getrandomSysDlsym)(
    JNIEnv* env,
    jclass clazz,
    jlong symbol
) {
    (void)env;
    (void)clazz;
    return (jlong)(uintptr_t)km_getrandom_dlsym((const char*)(uintptr_t)symbol);
}

JNIEXPORT jlong JNICALL KM_GETRANDOM_JNI(getrandomSysCallGetrandomFn)(
    JNIEnv* env,
    jclass clazz,
    jlong fnPtr,
    jlong buf,
    jlong buflen,
    jint flags
) {
    (void)env;
    (void)clazz;
    return (jlong)km_getrandom_call_fn(
        (void*)(uintptr_t)fnPtr,
        (void*)(uintptr_t)buf,
        (uint64_t)buflen,
        (uint32_t)flags
    );
}

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysOpenReadonly)(
    JNIEnv* env,
    jclass clazz,
    jlong path
) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_open_readonly((const char*)(uintptr_t)path);
}

JNIEXPORT jlong JNICALL KM_GETRANDOM_JNI(getrandomSysReadFd)(
    JNIEnv* env,
    jclass clazz,
    jint fd,
    jlong buf,
    jlong count
) {
    (void)env;
    (void)clazz;
    return (jlong)km_getrandom_read_fd((int32_t)fd, (void*)(uintptr_t)buf, (uint64_t)count);
}

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysCloseFd)(
    JNIEnv* env,
    jclass clazz,
    jint fd
) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_close_fd((int32_t)fd);
}

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysPollReadReady)(
    JNIEnv* env,
    jclass clazz,
    jint fd
) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_poll_read_ready((int32_t)fd);
}

JNIEXPORT jlong JNICALL KM_GETRANDOM_JNI(getrandomSysMutexAlloc)(JNIEnv* env, jclass clazz) {
    (void)env;
    (void)clazz;
    return (jlong)(uintptr_t)km_getrandom_mutex_alloc();
}

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysMutexLock)(
    JNIEnv* env,
    jclass clazz,
    jlong mutex
) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_mutex_lock((void*)(uintptr_t)mutex);
}

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysMutexUnlock)(
    JNIEnv* env,
    jclass clazz,
    jlong mutex
) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_mutex_unlock((void*)(uintptr_t)mutex);
}

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysBCryptGenRandom)(
    JNIEnv* env,
    jclass clazz,
    jlong hAlgorithm,
    jlong pBuffer,
    jint cbBuffer,
    jint dwFlags
) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_bcrypt_gen_random(
        (void*)(uintptr_t)hAlgorithm,
        (void*)(uintptr_t)pBuffer,
        (uint32_t)cbBuffer,
        (uint32_t)dwFlags
    );
}

JNIEXPORT jbyte JNICALL KM_GETRANDOM_JNI(getrandomSysRtlGenRandom)(
    JNIEnv* env,
    jclass clazz,
    jlong randomBuffer,
    jint randomBufferLength
) {
    (void)env;
    (void)clazz;
    return (jbyte)km_getrandom_rtl_gen_random(
        (void*)(uintptr_t)randomBuffer,
        (uint32_t)randomBufferLength
    );
}

JNIEXPORT jlong JNICALL KM_GETRANDOM_JNI(getrandomSysNetbsdKernArnd)(
    JNIEnv* env,
    jclass clazz,
    jlong buf,
    jlong buflen
) {
    (void)env;
    (void)clazz;
    return (jlong)km_getrandom_netbsd_kern_arnd((void*)(uintptr_t)buf, (uint64_t)buflen);
}

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysIsRdrandSupported)(JNIEnv* env, jclass clazz) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_is_rdrand_supported();
}

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysRdrand64Step)(
    JNIEnv* env,
    jclass clazz,
    jlong outVal
) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_rdrand64_step((void*)(uintptr_t)outVal);
}

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysZxCprngDraw)(
    JNIEnv* env,
    jclass clazz,
    jlong buf,
    jlong len
) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_zx_cprng_draw((void*)(uintptr_t)buf, (uint64_t)len);
}

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysVxworksRandSecure)(JNIEnv* env, jclass clazz) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_vxworks_rand_secure();
}

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysVxworksRandABytes)(
    JNIEnv* env,
    jclass clazz,
    jlong buf,
    jint len
) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_vxworks_rand_abytes((void*)(uintptr_t)buf, (int32_t)len);
}

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysUsleep)(
    JNIEnv* env,
    jclass clazz,
    jint usec
) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_usleep((uint32_t)usec);
}

JNIEXPORT jlong JNICALL KM_GETRANDOM_JNI(getrandomSysHermitReadEntropy)(
    JNIEnv* env,
    jclass clazz,
    jlong buf,
    jlong len,
    jint flags
) {
    (void)env;
    (void)clazz;
    return (jlong)km_getrandom_hermit_read_entropy(
        (void*)(uintptr_t)buf,
        (uint64_t)len,
        (uint32_t)flags
    );
}

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysSolidSampleRandomBytes)(
    JNIEnv* env,
    jclass clazz,
    jlong buf,
    jlong len
) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_solid_sample_random_bytes((void*)(uintptr_t)buf, (uint64_t)len);
}

JNIEXPORT jint JNICALL KM_GETRANDOM_JNI(getrandomSysEspFillRandom)(
    JNIEnv* env,
    jclass clazz,
    jlong buf,
    jlong len
) {
    (void)env;
    (void)clazz;
    return (jint)km_getrandom_esp_fill_random((void*)(uintptr_t)buf, (uint64_t)len);
}
