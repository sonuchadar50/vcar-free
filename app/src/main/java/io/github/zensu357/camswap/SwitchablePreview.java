package io.github.zensu357.camswap;

import io.github.zensu357.camswap.utils.LogUtil;
import io.github.zensu357.camswap.utils.VideoManager;

/**
 * Live switch between the physical camera and the virtual one.
 *
 * <p>Upstream's {@code main} branch calls this helper from the camera handlers, the microphone
 * hook, the media players and the config watcher, but the class itself was never committed, so
 * the branch does not compile as published. This implementation restores it.
 *
 * <p>The state lives in {@code cs_config.json} under {@link ConfigManager#KEY_USE_ORIGINAL_CAMERA}
 * and is read through the same cached config snapshot every other hook flag uses, so the toggle
 * in the notification bar / floating bubble propagates to hooked apps through the config
 * observer exactly like the microphone, photo and toast flags do.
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
            LogUtil.log("【CS】SwitchablePreview read failed: " + t);
            return false;
        }
    }
}
