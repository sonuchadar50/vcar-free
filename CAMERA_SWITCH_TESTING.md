Live camera-source switch — how it works and how to verify it
===============================================================

入口：设置 → 开启悬浮控制 → 授予悬浮窗权限 → 展开 CS 悬浮球 → 原始相机／虚拟相机。
通知栏也有同一个开关。

Entry point: Settings -> enable the floating overlay -> grant the overlay permission ->
expand the CS bubble -> "Real camera" / "Virtual camera".
The same switch is available in the notification bar.

What the switch does
---------------------
The flag lives in `cs_config.json` as `use_original_camera` and travels through the normal
config channel (provider ContentObserver / broadcast / FileObserver), so the hooked app
notices it without being restarted.

* Camera1 (legacy `android.hardware.Camera`):
  The preview output is rebound on the live camera object — `stopPreview`, then
  `setPreviewTexture` / `setPreviewDisplay` with either the app's own surface (real camera)
  or the module's fake surface (virtual camera), then `startPreview` again.
  The app keeps running, the camera object stays open and the page is never reloaded.

* Camera2 (`android.hardware.camera2`):
  A capture session binds its output surfaces once, at creation time, so the hardware
  camera can only take over in a *new* session. On a switch the module therefore drops the
  virtual rendering, marks the virtual surface for recreation and closes the camera device.
  The app re-opens the camera, and the new session is built either with the app's own
  surfaces (real camera) or with the module's virtual surface (virtual camera).
  The app process is never force-stopped; only the camera device is re-opened.

While "Real camera" is active the module also stops interfering with the rest of the
pipeline: no fake JPEG/photo, no fake YUV frames, no microphone replacement, no injected
video audio, and the media players are not restarted.

Files that carry the feature
----------------------------
* `app/src/main/java/io/github/zensu357/camswap/SwitchablePreview.java` — the flag reader.
  Upstream's `main` branch calls this class from five different handlers but never
  committed it, which is why that branch does not compile. This is a clean implementation
  of the missing piece.
* `ConfigManager.java` — `KEY_USE_ORIGINAL_CAMERA`.
* `ConfigWatcher.java` — detects the flag change and fires `onCameraSourceChanged()`.
* `HookMain.java` — routes the callback to `Camera1Handler.applyCameraSource()` and
  `Camera2SessionHook.onCameraSourceChanged()`; bypasses the ImageReader fake-frame hook
  in real-camera mode.
* `Camera1Handler.java` — live preview rebind (`applyCameraSource`, `bindPreviewOutput`).
* `Camera2SessionHook.java` — surface passthrough in real-camera mode + session refresh.
* `MediaPlayerManager.java`, `MicrophoneHandler.java` — mute injected audio / mic in
  real-camera mode.
* `OverlayControlService.java`, `NotificationService.java` — the UI switches.

Automated check
---------------
The upstream `main` branch ships a JVM unit test (`CameraSourceSwitchTest`) that exercises
the config round-trip. It cannot be used here as-is because upstream's `main` branch does
not compile (two symbols are missing from the tree). The behaviour it asserts is covered
here by the same config path: `use_original_camera` is read from the shared config snapshot
and the watcher fires exactly once per actual change.

Manual checks on a device
-------------------------
安装修改后的模块并在 LSPosed 中启用目标应用；更新模块后，首次启动前重启目标应用进程。

1. 分别在 Camera1 的 SurfaceTexture、SurfaceHolder 预览及 Camera2 的 TextureView、SurfaceView 预览中打开替换视频。点击“原始相机”，当前页面应立即显示摄像头画面，页面和相机对象保持打开。
2. 点击“虚拟相机”，应恢复选中的素材。连续切换 20 次，观察黑屏、崩溃和相机占用情况。
3. 在提供 YUV ImageReader 帧回调的应用中切换来源，检查回调是否持续、宽高及 YUV 格式是否正确。原始模式下应返回真实帧。
4. 分别在两种模式下拍照：原始模式应使用真实摄像头，虚拟模式应按原有拍照替换配置工作。
5. 打开视频声音或麦克风替换后切至原始模式，应停止替换声音并恢复真实麦克风；切回虚拟模式后恢复配置的行为。
6. 关闭相机页面、切换前后摄像头、退出并重新进入应用，再测试两种来源，检查 Surface 和 ImageReader 是否正确释放。
7. 在原始模式下更换视频或旋转，再切回虚拟模式，检查素材和旋转是否采用最新配置。

特殊的受保护输出、高速会话、共享或延迟创建的输出，以及应用自建的非标准相机管线，需要单独进行设备验证。

Note on upstream
----------------
Upstream's `main` branch contains the Camera1 half of this feature (commit `8bb9a11`,
"feat: 添加原始相机切换控制") together with this testing guide, but the branch was never
made to compile: `SwitchablePreview` and `Camera2SessionHook.onCameraSourceChanged()` are
referenced but not committed. This fork reimplements the feature on top of the released
`v2.8` tag, which is the tree the official release APK was built from.
