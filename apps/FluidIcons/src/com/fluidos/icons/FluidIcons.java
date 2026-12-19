// SPDX-License-Identifier: Apache-2.0
package com.fluidos.icons;

import android.content.Context;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;

/** Shared by the desktop and Launcher. Leave live calendar and clock icons to the host. */
public final class FluidIcons {
    private FluidIcons() {}

    public static Drawable get(Context context, String packageName) {
        switch (packageName) {
            case "com.android.contacts":
            case "com.google.android.contacts":
                return layers(context, R.drawable.fluid_contacts_recbg,
                        R.drawable.fluid_contacts_recfg);
            case "com.android.dialer":
            case "com.google.android.dialer":
                return layers(context, R.drawable.fluid_dialer_recbg,
                        R.drawable.fluid_dialer_recfg);
            case "com.android.settings":
                return layers(context, R.drawable.fluid_settings_recbg,
                        R.drawable.fluid_settings_recfg);
            case "com.android.email":
            case "com.google.android.gm":
                return layers(context, R.drawable.fluid_email_recbg,
                        R.drawable.fluid_email_recfg);
            case "com.android.mms":
            case "com.google.android.apps.messaging":
            case "com.android.messaging":
                return layers(context, R.drawable.fluid_mms_recbg,
                        R.drawable.fluid_mms_recfg);
            case "com.android.fmradio":
            case "com.caf.fmradio":
                return layers(context, R.drawable.fluid_fmradio_recbg,
                        R.drawable.fluid_fmradio_recfg);
            case "com.coloros.calculator":
            case "com.android.calculator2":
            case "com.google.android.calculator":
                return layers(context, R.drawable.fluid_calculator_recbg,
                        R.drawable.fluid_calculator_recfg);
            case "com.coloros.filemanager":
            case "com.android.documentsui":
            case "com.google.android.documentsui":
            case "com.google.android.apps.nbu.files":
                return layers(context, R.drawable.fluid_filemanager_recbg,
                        R.drawable.fluid_filemanager_recfg);
            case "com.coloros.gallery3d":
            case "com.android.gallery3d":
            case "com.google.android.apps.photos":
            case "org.lineageos.glimpse":
                return layers(context, R.drawable.fluid_gallery3d_recbg,
                        R.drawable.fluid_gallery3d_recfg);
            case "com.coloros.soundrecorder":
            case "com.android.soundrecorder":
            case "org.lineageos.recorder":
            case "com.google.android.apps.recorder":
                return layers(context, R.drawable.fluid_soundrecorder_recbg,
                        R.drawable.fluid_soundrecorder_recfg);
            case "com.coloros.video":
            case "org.lineageos.video":
                return layers(context, R.drawable.fluid_video_recbg,
                        R.drawable.fluid_video_recfg);
            case "com.coloros.note":
            case "com.google.android.keep":
                return layers(context, R.drawable.fluid_note_recbg,
                        R.drawable.fluid_note_recfg);
            case "com.coloros.weather2":
            case "org.omnirom.omnijaws":
            case "com.google.android.apps.weather":
                return layers(context, R.drawable.fluid_weather2_recbg,
                        R.drawable.fluid_weather2_recfg);
            case "com.coloros.digitalwellbeing":
            case "com.google.android.apps.wellbeing":
                return layers(context, R.drawable.fluid_digitalwellbeing_recbg,
                        R.drawable.fluid_digitalwellbeing_recfg);
            case "com.oplus.camera":
            case "com.android.camera":
            case "com.android.camera2":
            case "org.lineageos.aperture":
            case "org.lineageos.snap":
            case "com.google.android.GoogleCamera":
                return layers(context, R.drawable.fluid_camera_recbg,
                        R.drawable.fluid_camera_recfg);
            case "com.oplus.games":
            case "com.android.gamespace":
            case "org.lineageos.gamespace":
            case "io.chaldeaprjkt.gamespace":
                return layers(context, R.drawable.fluid_games_recbg,
                        R.drawable.fluid_games_recfg);
            case "com.heytap.music":
            case "org.lineageos.eleven":
            case "com.android.music":
            case "com.google.android.apps.youtube.music":
                return layers(context, R.drawable.fluid_music_recbg,
                        R.drawable.fluid_music_recfg);
            case "com.heytap.browser":
            case "com.android.browser":
            case "com.android.chrome":
            case "org.lineageos.jelly":
            case "org.chromium.chrome":
                return layers(context, R.drawable.fluid_browser_recbg,
                        R.drawable.fluid_browser_recfg);
            case "com.heytap.market":
            case "com.android.vending":
                return layers(context, R.drawable.fluid_market_recbg,
                        R.drawable.fluid_market_recfg);
            case "com.heytap.themestore":
            case "com.android.wallpaper":
            case "com.google.android.apps.wallpaper":
                return layers(context, R.drawable.fluid_themestore_recbg,
                        R.drawable.fluid_themestore_recfg);
            case "com.coloros.translate":
            case "com.google.android.apps.translate":
                return layers(context, R.drawable.fluid_translate_recbg,
                        R.drawable.fluid_translate_recfg);
            case "com.coloros.backuprestore":
            case "com.stevesoltys.seedvault":
                return layers(context, R.drawable.fluid_backuprestore_recbg,
                        R.drawable.fluid_backuprestore_recfg);
            case "com.coloros.compass2":
                return layers(context, R.drawable.fluid_compass2_recbg,
                        R.drawable.fluid_compass2_recfg);
            case "com.coloros.ocrscanner":
                return layers(context, R.drawable.fluid_ocrscanner_recbg,
                        R.drawable.fluid_ocrscanner_recfg);
            case "com.oplus.safecenter":
                return layers(context, R.drawable.fluid_safecenter_recbg,
                        R.drawable.fluid_safecenter_recfg);
            case "com.android.stk":
                return layers(context, R.drawable.fluid_stk_recbg,
                        R.drawable.fluid_stk_recfg);
            case "com.oplus.consumerIRApp":
                return layers(context, R.drawable.fluid_consumerirapp_recbg,
                        R.drawable.fluid_consumerirapp_recfg);
            case "com.oplus.tips":
                return layers(context, R.drawable.fluid_tips_recbg,
                        R.drawable.fluid_tips_recfg);
            case "com.heytap.book":
            case "com.google.android.apps.books":
                return layers(context, R.drawable.fluid_book_recbg,
                        R.drawable.fluid_book_recfg);
            case "com.heytap.health":
                return layers(context, R.drawable.fluid_health_recbg,
                        R.drawable.fluid_health_recfg);
            case "com.heytap.cloud":
            case "com.google.android.apps.docs":
                return layers(context, R.drawable.fluid_cloud_recbg,
                        R.drawable.fluid_cloud_recfg);
            default:
                return null;
        }
    }

    private static Drawable layers(Context context, int background, int foreground) {
        // AdaptiveIconDrawable expands its layers to 150% of the visible bounds.
        return new AdaptiveIconDrawable(context.getDrawable(background),
                new InsetDrawable(context.getDrawable(foreground), 1f / 6f));
    }
}
