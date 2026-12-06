package io.github.zensu357.camswap;

import io.github.zensu357.camswap.utils.LogUtil;
import io.github.zensu357.camswap.utils.VideoManager;

/**
 * Live switch between the physical camera and the virtual one.
 *
 * <p>The flag lives in {@code cs_config.json} under
 * {@link ConfigManager#KEY_USE_ORIGINAL_CAMERA} and is read through the same
 * cached config snapshot every other hook flag uses, so the toggle in the
 * overlay bubble / notification bar reaches hooked apps through the config
 * observer without restarting the target app.
 *
 * <p>Upstream's {@code main} branch calls this helper from the camera
 * handlers, the microphone hook, the media players and the config watcher but
 * never committed the class, so that branch does not compile. This is the
 * implementation the missing class needs.
 */
public final class SwitchablePreview {

    private SwitchablePreview() {
    }

    /**
     * @return true when the user asked for the real camera (the virtual camera is bypassed).
     */
    public static boolean useOriginalCamera() {
        try {
            ConfigManager config = VideoManager.getConfig();
            if (config == null) {
                return false;
            }
            return config.getBoolean(ConfigManager.KEY_USE_ORIGINAL_CAMERA, false);
        } catch (Throwable t) {
            LogUtil.log("\u3010CS\u3011SwitchablePreview read failed: " + t);
            return false;
        }
    }
}
