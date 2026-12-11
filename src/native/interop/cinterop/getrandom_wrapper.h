#ifndef GETRANDOM_WRAPPER_H
#define GETRANDOM_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

int32_t getrandomSysHostKind(void);
int32_t getrandomSysLastErrno(void);
void getrandomSysSetErrno(int32_t errnum);
int32_t getrandomSysErrnoConstant(int32_t kind);
uint32_t getrandomSysGrndRandomFlag(void);
int32_t getrandomSysStrerrorR(int32_t errnum, void* buf, uint64_t buflen);
int32_t getrandomSysCCRandomGenerateBytes(void* bytes, uint64_t size);
int32_t getrandomSysGetentropy(void* buf, uint64_t buflen);
int64_t getrandomSysGetrandomSyscall(void* buf, uint64_t buflen, uint32_t flags);
int64_t getrandomSysLibcGetrandom(void* buf, uint64_t buflen, uint32_t flags);
void* getrandomSysDlsym(const char* symbol);
int64_t getrandomSysCallGetrandomFn(void* fnPtr, void* buf, uint64_t buflen, uint32_t flags);
int32_t getrandomSysOpenReadonly(const char* path);
int64_t getrandomSysReadFd(int32_t fd, void* buf, uint64_t count);
int32_t getrandomSysCloseFd(int32_t fd);
int32_t getrandomSysPollReadReady(int32_t fd);
void* getrandomSysMutexAlloc(void);
int32_t getrandomSysMutexLock(void* mutex);
int32_t getrandomSysMutexUnlock(void* mutex);
uint32_t getrandomSysBCryptGenRandom(void* hAlgorithm, void* pBuffer, uint32_t cbBuffer, uint32_t dwFlags);
uint8_t getrandomSysRtlGenRandom(void* randomBuffer, uint32_t randomBufferLength);
int64_t getrandomSysNetbsdKernArnd(void* buf, uint64_t buflen);
int32_t getrandomSysIsRdrandSupported(void);
int32_t getrandomSysRdrand64Step(void* outVal);
int32_t getrandomSysZxCprngDraw(void* buf, uint64_t len);
int32_t getrandomSysVxworksRandSecure(void);
int32_t getrandomSysVxworksRandABytes(void* buf, int32_t len);
int32_t getrandomSysUsleep(uint32_t usec);
int64_t getrandomSysHermitReadEntropy(void* buf, uint64_t len, uint32_t flags);
int32_t getrandomSysSolidSampleRandomBytes(void* buf, uint64_t len);
int32_t getrandomSysEspFillRandom(void* buf, uint64_t len);

#ifdef __cplusplus
}
#endif

#endif /* GETRANDOM_WRAPPER_H */
