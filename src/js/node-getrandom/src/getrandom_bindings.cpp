#include "getrandom_sys_impl.h"
#include <napi.h>
#include <cstdlib>
#include <string>

namespace {

int64_t parseI64(const Napi::Value& value) {
    if (value.IsString()) {
        std::string text = value.As<Napi::String>().Utf8Value();
        return static_cast<int64_t>(std::strtoll(text.c_str(), nullptr, 10));
    }
    if (value.IsBigInt()) {
        bool lossless = false;
        return value.As<Napi::BigInt>().Int64Value(&lossless);
    }
    return static_cast<int64_t>(value.ToNumber().Int64Value());
}

uint64_t parseU64(const Napi::Value& value) {
    if (value.IsString()) {
        std::string text = value.As<Napi::String>().Utf8Value();
        return static_cast<uint64_t>(std::strtoull(text.c_str(), nullptr, 10));
    }
    if (value.IsBigInt()) {
        bool lossless = false;
        return value.As<Napi::BigInt>().Uint64Value(&lossless);
    }
    return static_cast<uint64_t>(value.ToNumber().Int64Value());
}

Napi::String formatI64(Napi::Env env, int64_t value) {
    return Napi::String::New(env, std::to_string(value));
}

Napi::Number napiHostKind(const Napi::CallbackInfo& info) {
    return Napi::Number::New(info.Env(), km_getrandom_host_kind());
}

Napi::Number napiLastErrno(const Napi::CallbackInfo& info) {
    return Napi::Number::New(info.Env(), km_getrandom_last_errno());
}

void napiSetErrno(const Napi::CallbackInfo& info) {
    km_getrandom_set_errno(info[0].ToNumber().Int32Value());
}

Napi::Number napiErrnoConstant(const Napi::CallbackInfo& info) {
    return Napi::Number::New(info.Env(), km_getrandom_errno_constant(info[0].ToNumber().Int32Value()));
}

Napi::Number napiGrndRandomFlag(const Napi::CallbackInfo& info) {
    return Napi::Number::New(info.Env(), static_cast<int32_t>(km_getrandom_grnd_random_flag()));
}

Napi::Number napiStrerrorR(const Napi::CallbackInfo& info) {
    int32_t errnum = info[0].ToNumber().Int32Value();
    void* buf = reinterpret_cast<void*>(static_cast<uintptr_t>(parseI64(info[1])));
    uint64_t buflen = parseU64(info[2]);
    return Napi::Number::New(info.Env(), km_getrandom_strerror_r(errnum, buf, buflen));
}

Napi::Number napiCCRandomGenerateBytes(const Napi::CallbackInfo& info) {
    void* bytes = reinterpret_cast<void*>(static_cast<uintptr_t>(parseI64(info[0])));
    uint64_t size = parseU64(info[1]);
    return Napi::Number::New(info.Env(), km_getrandom_cc_random_generate_bytes(bytes, size));
}

Napi::Number napiGetentropy(const Napi::CallbackInfo& info) {
    void* buf = reinterpret_cast<void*>(static_cast<uintptr_t>(parseI64(info[0])));
    uint64_t buflen = parseU64(info[1]);
    return Napi::Number::New(info.Env(), km_getrandom_getentropy(buf, buflen));
}

Napi::String napiGetrandomSyscall(const Napi::CallbackInfo& info) {
    void* buf = reinterpret_cast<void*>(static_cast<uintptr_t>(parseI64(info[0])));
    uint64_t buflen = parseU64(info[1]);
    uint32_t flags = static_cast<uint32_t>(info[2].ToNumber().Uint32Value());
    return formatI64(info.Env(), km_getrandom_syscall(buf, buflen, flags));
}

Napi::String napiLibcGetrandom(const Napi::CallbackInfo& info) {
    void* buf = reinterpret_cast<void*>(static_cast<uintptr_t>(parseI64(info[0])));
    uint64_t buflen = parseU64(info[1]);
    uint32_t flags = static_cast<uint32_t>(info[2].ToNumber().Uint32Value());
    return formatI64(info.Env(), km_getrandom_libc_getrandom(buf, buflen, flags));
}

Napi::String napiDlsym(const Napi::CallbackInfo& info) {
    const char* sym = reinterpret_cast<const char*>(static_cast<uintptr_t>(parseI64(info[0])));
    return formatI64(info.Env(), static_cast<int64_t>(reinterpret_cast<uintptr_t>(km_getrandom_dlsym(sym))));
}

Napi::String napiCallGetrandomFn(const Napi::CallbackInfo& info) {
    void* fnPtr = reinterpret_cast<void*>(static_cast<uintptr_t>(parseI64(info[0])));
    void* buf = reinterpret_cast<void*>(static_cast<uintptr_t>(parseI64(info[1])));
    uint64_t buflen = parseU64(info[2]);
    uint32_t flags = static_cast<uint32_t>(info[3].ToNumber().Uint32Value());
    return formatI64(info.Env(), km_getrandom_call_fn(fnPtr, buf, buflen, flags));
}

Napi::Number napiOpenReadonly(const Napi::CallbackInfo& info) {
    const char* path = reinterpret_cast<const char*>(static_cast<uintptr_t>(parseI64(info[0])));
    return Napi::Number::New(info.Env(), km_getrandom_open_readonly(path));
}

Napi::String napiReadFd(const Napi::CallbackInfo& info) {
    int32_t fd = info[0].ToNumber().Int32Value();
    void* buf = reinterpret_cast<void*>(static_cast<uintptr_t>(parseI64(info[1])));
    uint64_t count = parseU64(info[2]);
    return formatI64(info.Env(), km_getrandom_read_fd(fd, buf, count));
}

Napi::Number napiCloseFd(const Napi::CallbackInfo& info) {
    return Napi::Number::New(info.Env(), km_getrandom_close_fd(info[0].ToNumber().Int32Value()));
}

Napi::Number napiPollReadReady(const Napi::CallbackInfo& info) {
    return Napi::Number::New(info.Env(), km_getrandom_poll_read_ready(info[0].ToNumber().Int32Value()));
}

Napi::String napiMutexAlloc(const Napi::CallbackInfo& info) {
    return formatI64(info.Env(), static_cast<int64_t>(reinterpret_cast<uintptr_t>(km_getrandom_mutex_alloc())));
}

Napi::Number napiMutexLock(const Napi::CallbackInfo& info) {
    void* mutex = reinterpret_cast<void*>(static_cast<uintptr_t>(parseI64(info[0])));
    return Napi::Number::New(info.Env(), km_getrandom_mutex_lock(mutex));
}

Napi::Number napiMutexUnlock(const Napi::CallbackInfo& info) {
    void* mutex = reinterpret_cast<void*>(static_cast<uintptr_t>(parseI64(info[0])));
    return Napi::Number::New(info.Env(), km_getrandom_mutex_unlock(mutex));
}

Napi::Number napiBCryptGenRandom(const Napi::CallbackInfo& info) {
    void* alg = reinterpret_cast<void*>(static_cast<uintptr_t>(parseI64(info[0])));
    void* buf = reinterpret_cast<void*>(static_cast<uintptr_t>(parseI64(info[1])));
    uint32_t len = info[2].ToNumber().Uint32Value();
    uint32_t flags = info[3].ToNumber().Uint32Value();
    return Napi::Number::New(info.Env(), static_cast<int32_t>(km_getrandom_bcrypt_gen_random(alg, buf, len, flags)));
}

Napi::Number napiRtlGenRandom(const Napi::CallbackInfo& info) {
    void* buf = reinterpret_cast<void*>(static_cast<uintptr_t>(parseI64(info[0])));
    uint32_t len = info[1].ToNumber().Uint32Value();
    return Napi::Number::New(info.Env(), static_cast<int32_t>(km_getrandom_rtl_gen_random(buf, len)));
}

Napi::String napiNetbsdKernArnd(const Napi::CallbackInfo& info) {
    void* buf = reinterpret_cast<void*>(static_cast<uintptr_t>(parseI64(info[0])));
    uint64_t len = parseU64(info[1]);
    return formatI64(info.Env(), km_getrandom_netbsd_kern_arnd(buf, len));
}

Napi::Number napiIsRdrandSupported(const Napi::CallbackInfo& info) {
    return Napi::Number::New(info.Env(), km_getrandom_is_rdrand_supported());
}

Napi::Number napiRdrand64Step(const Napi::CallbackInfo& info) {
    void* outVal = reinterpret_cast<void*>(static_cast<uintptr_t>(parseI64(info[0])));
    return Napi::Number::New(info.Env(), km_getrandom_rdrand64_step(outVal));
}

Napi::Number napiZxCprngDraw(const Napi::CallbackInfo& info) {
    void* buf = reinterpret_cast<void*>(static_cast<uintptr_t>(parseI64(info[0])));
    uint64_t len = parseU64(info[1]);
    return Napi::Number::New(info.Env(), km_getrandom_zx_cprng_draw(buf, len));
}

Napi::Number napiVxworksRandSecure(const Napi::CallbackInfo& info) {
    return Napi::Number::New(info.Env(), km_getrandom_vxworks_rand_secure());
}

Napi::Number napiVxworksRandABytes(const Napi::CallbackInfo& info) {
    void* buf = reinterpret_cast<void*>(static_cast<uintptr_t>(parseI64(info[0])));
    int32_t len = info[1].ToNumber().Int32Value();
    return Napi::Number::New(info.Env(), km_getrandom_vxworks_rand_abytes(buf, len));
}

Napi::Number napiUsleep(const Napi::CallbackInfo& info) {
    return Napi::Number::New(info.Env(), km_getrandom_usleep(info[0].ToNumber().Uint32Value()));
}

Napi::String napiHermitReadEntropy(const Napi::CallbackInfo& info) {
    void* buf = reinterpret_cast<void*>(static_cast<uintptr_t>(parseI64(info[0])));
    uint64_t len = parseU64(info[1]);
    uint32_t flags = info[2].ToNumber().Uint32Value();
    return formatI64(info.Env(), km_getrandom_hermit_read_entropy(buf, len, flags));
}

Napi::Number napiSolidSampleRandomBytes(const Napi::CallbackInfo& info) {
    void* buf = reinterpret_cast<void*>(static_cast<uintptr_t>(parseI64(info[0])));
    uint64_t len = parseU64(info[1]);
    return Napi::Number::New(info.Env(), km_getrandom_solid_sample_random_bytes(buf, len));
}

Napi::Number napiEspFillRandom(const Napi::CallbackInfo& info) {
    void* buf = reinterpret_cast<void*>(static_cast<uintptr_t>(parseI64(info[0])));
    uint64_t len = parseU64(info[1]);
    return Napi::Number::New(info.Env(), km_getrandom_esp_fill_random(buf, len));
}

Napi::Object initGetrandomAddon(Napi::Env env, Napi::Object exports) {
    exports.Set("getrandomSysHostKind", Napi::Function::New(env, napiHostKind));
    exports.Set("getrandomSysLastErrno", Napi::Function::New(env, napiLastErrno));
    exports.Set("getrandomSysSetErrno", Napi::Function::New(env, napiSetErrno));
    exports.Set("getrandomSysErrnoConstant", Napi::Function::New(env, napiErrnoConstant));
    exports.Set("getrandomSysGrndRandomFlag", Napi::Function::New(env, napiGrndRandomFlag));
    exports.Set("getrandomSysStrerrorR", Napi::Function::New(env, napiStrerrorR));
    exports.Set("getrandomSysCCRandomGenerateBytes", Napi::Function::New(env, napiCCRandomGenerateBytes));
    exports.Set("getrandomSysGetentropy", Napi::Function::New(env, napiGetentropy));
    exports.Set("getrandomSysGetrandomSyscall", Napi::Function::New(env, napiGetrandomSyscall));
    exports.Set("getrandomSysLibcGetrandom", Napi::Function::New(env, napiLibcGetrandom));
    exports.Set("getrandomSysDlsym", Napi::Function::New(env, napiDlsym));
    exports.Set("getrandomSysCallGetrandomFn", Napi::Function::New(env, napiCallGetrandomFn));
    exports.Set("getrandomSysOpenReadonly", Napi::Function::New(env, napiOpenReadonly));
    exports.Set("getrandomSysReadFd", Napi::Function::New(env, napiReadFd));
    exports.Set("getrandomSysCloseFd", Napi::Function::New(env, napiCloseFd));
    exports.Set("getrandomSysPollReadReady", Napi::Function::New(env, napiPollReadReady));
    exports.Set("getrandomSysMutexAlloc", Napi::Function::New(env, napiMutexAlloc));
    exports.Set("getrandomSysMutexLock", Napi::Function::New(env, napiMutexLock));
    exports.Set("getrandomSysMutexUnlock", Napi::Function::New(env, napiMutexUnlock));
    exports.Set("getrandomSysBCryptGenRandom", Napi::Function::New(env, napiBCryptGenRandom));
    exports.Set("getrandomSysRtlGenRandom", Napi::Function::New(env, napiRtlGenRandom));
    exports.Set("getrandomSysNetbsdKernArnd", Napi::Function::New(env, napiNetbsdKernArnd));
    exports.Set("getrandomSysIsRdrandSupported", Napi::Function::New(env, napiIsRdrandSupported));
    exports.Set("getrandomSysRdrand64Step", Napi::Function::New(env, napiRdrand64Step));
    exports.Set("getrandomSysZxCprngDraw", Napi::Function::New(env, napiZxCprngDraw));
    exports.Set("getrandomSysVxworksRandSecure", Napi::Function::New(env, napiVxworksRandSecure));
    exports.Set("getrandomSysVxworksRandABytes", Napi::Function::New(env, napiVxworksRandABytes));
    exports.Set("getrandomSysUsleep", Napi::Function::New(env, napiUsleep));
    exports.Set("getrandomSysHermitReadEntropy", Napi::Function::New(env, napiHermitReadEntropy));
    exports.Set("getrandomSysSolidSampleRandomBytes", Napi::Function::New(env, napiSolidSampleRandomBytes));
    exports.Set("getrandomSysEspFillRandom", Napi::Function::New(env, napiEspFillRandom));
    return exports;
}

} // namespace

NODE_API_MODULE(NODE_GYP_MODULE_NAME, initGetrandomAddon)
