/*
 * Copyright (C) 2012 The Android Open Source Project
 * modified
 * SPDX-License-Identifier: Apache-2.0 AND GPL-3.0-only
 */

package com.ghostpixel.thornekeyboard.latin;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Vibrator;
import android.view.HapticFeedbackConstants;
import android.view.View;

import com.ghostpixel.thornekeyboard.event.HapticEvent;
import com.ghostpixel.thornekeyboard.keyboard.internal.keyboard_parser.floris.KeyCode;
import com.ghostpixel.thornekeyboard.latin.common.Constants;
import com.ghostpixel.thornekeyboard.latin.settings.SettingsValues;

/**
 * This class gathers audio feedback and haptic feedback functions.
 * <p>
 * It offers a consistent and simple interface that allows LatinIME to forget about the
 * complexity of settings and the like.
 */
public final class AudioAndHapticFeedbackManager {
    private AudioManager mAudioManager;
    /** Thorne's own key samples, one per action, in place of the system FX_KEYPRESS clicks. */
    private SoundPool mSoundPool;
    private final android.util.SparseIntArray mSoundIds = new android.util.SparseIntArray(9);
    private boolean mSamplesLoaded = false;
    private Vibrator mVibrator;

    private SettingsValues mSettingsValues;
    private boolean mSoundOn;
    private boolean mDoNotDisturb;

    private static final AudioAndHapticFeedbackManager sInstance =
            new AudioAndHapticFeedbackManager();

    public static AudioAndHapticFeedbackManager getInstance() {
        return sInstance;
    }

    private AudioAndHapticFeedbackManager() {
        // Intentional empty constructor for singleton.
    }

    public static void init(final Context context) {
        sInstance.initInternal(context);
    }

    private void initInternal(final Context context) {
        mAudioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        loadKeySounds(context);
        mVibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
    }

    public void performHapticAndAudioFeedback(
        final int code,
        final View viewToPerformHapticFeedbackOn,
        final HapticEvent hapticEvent
    ) {
        performHapticFeedback(viewToPerformHapticFeedbackOn, hapticEvent);
        performAudioFeedback(code, hapticEvent);
    }

    public boolean hasVibrator() {
        return mVibrator != null && mVibrator.hasVibrator();
    }

    public void vibrate(final long milliseconds) {
        if (mVibrator == null || milliseconds <= 0) {
            return;
        }
        mVibrator.vibrate(milliseconds);
    }

    private boolean reevaluateIfSoundIsOn() {
        if (mSettingsValues == null || !mSettingsValues.mSoundOn || mAudioManager == null || mDoNotDisturb) {
            return false;
        }
        return mAudioManager.getRingerMode() == AudioManager.RINGER_MODE_NORMAL;
    }

    public void performAudioFeedback(final int code, final HapticEvent hapticEvent) {
        // if mAudioManager is null, we can't play a sound anyway, so return
        if (mAudioManager == null) {
            return;
        }
        if (!mSoundOn) {
            return;
        }
        if (hapticEvent != HapticEvent.KEY_PRESS) {
            return;
        }
        if (mSamplesLoaded && mSoundPool != null) {
            final int which = switch (code) {
                case KeyCode.DELETE -> SOUND_MODIFIER;
                case Constants.CODE_ENTER -> SOUND_ENTER;
                case Constants.CODE_SPACE -> SOUND_SPACE;
                case KeyCode.SHIFT, KeyCode.SYMBOL_ALPHA, KeyCode.ALPHA, KeyCode.SYMBOL -> SOUND_AUX;
                default -> SOUND_KEYPRESS;
            };
            playKeySound(which);
            return;
        }
        final int sound = switch (code) {
            case KeyCode.DELETE -> AudioManager.FX_KEYPRESS_DELETE;
            case Constants.CODE_ENTER -> AudioManager.FX_KEYPRESS_RETURN;
            case Constants.CODE_SPACE -> AudioManager.FX_KEYPRESS_SPACEBAR;
            default -> AudioManager.FX_KEYPRESS_STANDARD;
        };
        mAudioManager.playSoundEffect(sound, mSettingsValues.mKeypressSoundVolume);
    }

    public void performHapticFeedback(final View viewToPerformHapticFeedbackOn, final HapticEvent hapticEvent) {
        if (!mSettingsValues.mVibrateOn || (mDoNotDisturb && !mSettingsValues.mVibrateInDndMode)) {
            return;
        }
        if (hapticEvent == HapticEvent.NO_HAPTICS) {
            // Avoid surprises with the handling of HapticFeedbackConstants.NO_HAPTICS
            return;
        }
        if (hapticEvent.allowCustomDuration && mSettingsValues.mKeypressVibrationDuration >= 0) {
            vibrate(mSettingsValues.mKeypressVibrationDuration);
            return;
        }
        // Go ahead with the system default
        if (viewToPerformHapticFeedbackOn != null) {
            viewToPerformHapticFeedbackOn.performHapticFeedback(
                    hapticEvent.feedbackConstant,
                    HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
        }
    }

    public void onSettingsChanged(final SettingsValues settingsValues) {
        mSettingsValues = settingsValues;
        mSoundOn = reevaluateIfSoundIsOn();
    }

    public void onRingerModeChanged(boolean doNotDisturb) {
        mDoNotDisturb = doNotDisturb;
        mSoundOn = reevaluateIfSoundIsOn();
    }

    private static final int SOUND_KEYPRESS = 0;
    private static final int SOUND_SPACE = 1;
    private static final int SOUND_ENTER = 2;
    private static final int SOUND_MODIFIER = 3;
    private static final int SOUND_AUX = 4;
    public static final int SOUND_CORRECTION = 5;
    public static final int SOUND_PRED_SWIPE = 6;
    public static final int SOUND_DEL_SWIPE = 7;
    public static final int SOUND_SYM_SWIPE = 8;

    private void loadKeySounds(final Context context) {
        try {
            mSoundPool = new SoundPool.Builder()
                    .setMaxStreams(4)
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build())
                    .build();
            final int[][] map = {
                    {SOUND_KEYPRESS, R.raw.input_keypress},
                    {SOUND_SPACE, R.raw.input_space},
                    {SOUND_ENTER, R.raw.input_enter},
                    {SOUND_MODIFIER, R.raw.input_modifier},
                    {SOUND_AUX, R.raw.input_aux},
                    {SOUND_CORRECTION, R.raw.input_correction},
                    {SOUND_PRED_SWIPE, R.raw.input_predswipe},
                    {SOUND_DEL_SWIPE, R.raw.input_delswipe},
                    {SOUND_SYM_SWIPE, R.raw.input_symswipe},
            };
            for (final int[] entry : map) {
                mSoundIds.put(entry[0], mSoundPool.load(context, entry[1], 1));
            }
            mSamplesLoaded = true;
        } catch (final Exception e) {
            // Fall back to the system effects rather than losing key sounds entirely.
            mSoundPool = null;
            mSamplesLoaded = false;
        }
    }

    /** Play one of the SOUND_* samples directly, for gestures that are not key presses. */
    public void playKeySound(final int which) {
        if (!mSoundOn || !mSamplesLoaded || mSoundPool == null || mSettingsValues == null) {
            return;
        }
        final int id = mSoundIds.get(which, -1);
        if (id <= 0) {
            return;
        }
        final float volume = mSettingsValues.mKeypressSoundVolume < 0
                ? 0.4f : mSettingsValues.mKeypressSoundVolume;
        mSoundPool.play(id, volume, volume, 1, 0, 1f);
    }
}
