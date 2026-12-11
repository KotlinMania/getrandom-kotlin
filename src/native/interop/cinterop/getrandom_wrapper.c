#include "getrandom_sys_impl.h"
#include "getrandom_wrapper.h"

int32_t getrandomSysHostKind(void) {
    return km_getrandom_host_kind();
}

int32_t getrandomSysLastErrno(void) {
    return km_getrandom_last_errno();
}

void getrandomSysSetErrno(int32_t errnum) {
    km_getrandom_set_errno(errnum);
}

int32_t getrandomSysErrnoConstant(int32_t kind) {
    return km_getrandom_errno_constant(kind);
}

uint32_t getrandomSysGrndRandomFlag(void) {
    return km_getrandom_grnd_random_flag();
}

int32_t getrandomSysStrerrorR(int32_t errnum, void* buf, uint64_t buflen) {
    return km_getrandom_strerror_r(errnum, buf, buflen);
}

int32_t getrandomSysCCRandomGenerateBytes(void* bytes, uint64_t size) {
    return km_getrandom_cc_random_generate_bytes(bytes, size);
}

int32_t getrandomSysGetentropy(void* buf, uint64_t buflen) {
    return km_getrandom_getentropy(buf, buflen);
}

int64_t getrandomSysGetrandomSyscall(void* buf, uint64_t buflen, uint32_t flags) {
    return km_getrandom_syscall(buf, buflen, flags);
}

int64_t getrandomSysLibcGetrandom(void* buf, uint64_t buflen, uint32_t flags) {
    return km_getrandom_libc_getrandom(buf, buflen, flags);
}

void* getrandomSysDlsym(const char* symbol) {
    return km_getrandom_dlsym(symbol);
}

int64_t getrandomSysCallGetrandomFn(void* fnPtr, void* buf, uint64_t buflen, uint32_t flags) {
    return km_getrandom_call_fn(fnPtr, buf, buflen, flags);
}

int32_t getrandomSysOpenReadonly(const char* path) {
    return km_getrandom_open_readonly(path);
}

int64_t getrandomSysReadFd(int32_t fd, void* buf, uint64_t count) {
    return km_getrandom_read_fd(fd, buf, count);
}

int32_t getrandomSysCloseFd(int32_t fd) {
    return km_getrandom_close_fd(fd);
}

int32_t getrandomSysPollReadReady(int32_t fd) {
    return km_getrandom_poll_read_ready(fd);
}

void* getrandomSysMutexAlloc(void) {
    return km_getrandom_mutex_alloc();
}

int32_t getrandomSysMutexLock(void* mutex) {
    return km_getrandom_mutex_lock(mutex);
}

int32_t getrandomSysMutexUnlock(void* mutex) {
    return km_getrandom_mutex_unlock(mutex);
}

uint32_t getrandomSysBCryptGenRandom(void* hAlgorithm, void* pBuffer, uint32_t cbBuffer, uint32_t dwFlags) {
    return km_getrandom_bcrypt_gen_random(hAlgorithm, pBuffer, cbBuffer, dwFlags);
}

uint8_t getrandomSysRtlGenRandom(void* randomBuffer, uint32_t randomBufferLength) {
    return km_getrandom_rtl_gen_random(randomBuffer, randomBufferLength);
}

int64_t getrandomSysNetbsdKernArnd(void* buf, uint64_t buflen) {
    return km_getrandom_netbsd_kern_arnd(buf, buflen);
}

int32_t getrandomSysIsRdrandSupported(void) {
    return km_getrandom_is_rdrand_supported();
}

int32_t getrandomSysRdrand64Step(void* outVal) {
    return km_getrandom_rdrand64_step(outVal);
}

int32_t getrandomSysZxCprngDraw(void* buf, uint64_t len) {
    return km_getrandom_zx_cprng_draw(buf, len);
}

int32_t getrandomSysVxworksRandSecure(void) {
    return km_getrandom_vxworks_rand_secure();
}

int32_t getrandomSysVxworksRandABytes(void* buf, int32_t len) {
    return km_getrandom_vxworks_rand_abytes(buf, len);
}

int32_t getrandomSysUsleep(uint32_t usec) {
    return km_getrandom_usleep(usec);
}

int64_t getrandomSysHermitReadEntropy(void* buf, uint64_t len, uint32_t flags) {
    return km_getrandom_hermit_read_entropy(buf, len, flags);
}

int32_t getrandomSysSolidSampleRandomBytes(void* buf, uint64_t len) {
    return km_getrandom_solid_sample_random_bytes(buf, len);
}

int32_t getrandomSysEspFillRandom(void* buf, uint64_t len) {
    return km_getrandom_esp_fill_random(buf, len);
}
