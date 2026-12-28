#include <jni.h>
#include <android/log.h>
#include <dlfcn.h>
#include <stdint.h>

#define LOG_TAG "ScorikaPitchBend"
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

typedef int (*fluid_pitch_wheel_sens_fn)(void *, int, int);
typedef int (*fluid_pitch_bend_fn)(void *, int, int);
typedef int (*fluid_control_change_fn)(void *, int, int, int);

static void *fluidsynth_handle;
static fluid_pitch_wheel_sens_fn set_wheel_sensitivity;
static fluid_pitch_bend_fn set_pitch_bend;

static int ensure_fluidsynth_api(void) {
    if (set_pitch_bend && set_wheel_sensitivity) return 1;

    if (!fluidsynth_handle) {
        fluidsynth_handle = dlopen("libfluidsynth.so", RTLD_NOW | RTLD_LOCAL);
    }
    if (!fluidsynth_handle) {
        LOGE("Unable to load libfluidsynth.so: %s", dlerror());
        return 0;
    }

    set_wheel_sensitivity = (fluid_pitch_wheel_sens_fn)dlsym(
        fluidsynth_handle, "fluid_synth_pitch_wheel_sens");
    set_pitch_bend = (fluid_pitch_bend_fn)dlsym(
        fluidsynth_handle, "fluid_synth_pitch_bend");

    if (!set_pitch_bend || !set_wheel_sensitivity) {
        LOGE("FluidSynth pitch-bend symbols are unavailable: %s", dlerror());
        return 0;
    }
    return 1;
}

JNIEXPORT jboolean JNICALL
Java_ir_scorika_app_audio_FluidSynthPitchBendBridge_setPitchBend(
    JNIEnv *env, jobject thiz, jlong synth_pointer, jint channel, jint cents) {
    (void)env;
    (void)thiz;

    if (!synth_pointer || channel < 0 || channel > 15 || cents < 0 || cents > 99) {
        return JNI_FALSE;
    }
    if (!ensure_fluidsynth_api()) return JNI_FALSE;

    void *synth = (void *)(intptr_t)synth_pointer;
    // A one-semitone wheel range is enough for the normalized 0..99 cent offset.
    if (set_wheel_sensitivity(synth, channel, 1) != 0) return JNI_FALSE;

    const int wheel = 8192 + (cents * 8191 + 50) / 100;
    return set_pitch_bend(synth, channel, wheel) == 0 ? JNI_TRUE : JNI_FALSE;
}

static fluid_control_change_fn send_control_change;

static int ensure_control_change_api(void) {
    if (send_control_change) return 1;

    if (!fluidsynth_handle) {
        fluidsynth_handle = dlopen("libfluidsynth.so", RTLD_NOW | RTLD_LOCAL);
    }
    if (!fluidsynth_handle) {
        LOGE("Unable to load libfluidsynth.so: %s", dlerror());
        return 0;
    }

    send_control_change = (fluid_control_change_fn)dlsym(
        fluidsynth_handle, "fluid_synth_cc");
    if (!send_control_change) {
        LOGE("FluidSynth control-change symbol is unavailable: %s", dlerror());
        return 0;
    }
    return 1;
}

JNIEXPORT jboolean JNICALL
Java_ir_scorika_app_audio_FluidSynthPitchBendBridge_setChannelVolume(
    JNIEnv *env, jobject thiz, jlong synth_pointer, jint channel, jint volume) {
    (void)env;
    (void)thiz;

    if (!synth_pointer || channel < 0 || channel > 15 || volume < 0 || volume > 127) {
        return JNI_FALSE;
    }
    if (!ensure_control_change_api()) return JNI_FALSE;

    void *synth = (void *)(intptr_t)synth_pointer;
    return send_control_change(synth, channel, 7, volume) == 0 ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jboolean JNICALL
Java_ir_scorika_app_audio_FluidSynthPitchBendBridge_setSustainEnabled(
    JNIEnv *env, jobject thiz, jlong synth_pointer, jint channel, jboolean enabled) {
    (void)env;
    (void)thiz;

    if (!synth_pointer || channel < 0 || channel > 15) return JNI_FALSE;
    if (!ensure_control_change_api()) return JNI_FALSE;

    void *synth = (void *)(intptr_t)synth_pointer;
    const int value = enabled == JNI_TRUE ? 127 : 0;
    return send_control_change(synth, channel, 64, value) == 0 ? JNI_TRUE : JNI_FALSE;
}
