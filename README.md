VCAR Free — open-source virtual camera for rooted Android
=========================================================

Free, no-paywall build of the virtual camera module, built from the GPL-3.0 sources of
[Android CamSwap](https://github.com/zensu357/Android-CamSwap-OpenSource) (by zensu357 and
contributors), which is the engine the commercial "Virtual Camera Android Root" (VCAR 2.0.x)
APK is built on top of.

Why this repository exists
--------------------------
VCAR 2.0.29 "protected" (package `com.virtualcamera.androidroot.phone.preview200`) is, by its
own `assets/vcar-NOTICE.txt`, a GPL-3.0 derivative of CamSwap with a PayPal paywall in front
of the camera engine ("Unlock gallery video and video audio", 30-day licence, licence account,
recovery code, auto-update channel). The engine itself is open source and free to build.

This repo builds the same engine — every camera feature, no licence server, no payment —
with the upstream GPL source kept intact and the native hook compiled from source.

What you get
------------
* Camera1 + Camera2 hook: preview and capture replaced by a local video, an image, or a live
  stream (RTSP / RTMP / HLS / DASH).
* Audio replacement: audio from the video, a separate audio file, or mute, with a native
  AAudio / OpenSL ES PCM hook (Dobby inline hooks).
* Rotation (+90 / -90) and automatic orientation from the video metadata.
* Notification-bar controls and a floating overlay with a live Real-camera <-> Virtual-camera switch.
* Per-app scope, root mode, log management / diagnostics export.
* Material 3 Compose management UI, Chinese / English / system language.

Build (GitHub Actions)
----------------------
The `Build arm64 release APK` workflow builds the arm64-v8a release APK on GitHub's runners
(NDK 25.1.8937393 + CMake 3.22.1 compile the native hook from source):

    Actions -> Build arm64 release APK -> Run workflow
    # or
    gh workflow run build-apk.yml

The APK comes out as the artifact `vcar-free-arm64-v8a-release`.

Install
-------
1. Install the APK.
2. LSPosed manager -> Modules -> enable the module (id `io.github.zensu357.camswap`).
3. Set the scope: tick the apps whose camera you want replaced.
4. Put a video in the gallery, pick it in the app's Media tab.
5. Force-stop / reopen the target apps.

Licence
-------
GPL-3.0 (see LICENSE). This is a derivative of Android CamSwap by zensu357 and contributors;
keep the notices and publish your own source if you redistribute a modified binary.
Dobby (app/src/main/cpp/third_party/Dobby) is MIT licensed, see its own LICENSE.
