package megalodonte.android.bridge;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Insets;
import android.media.AudioAttributes;
import android.os.Build;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.view.HapticFeedbackConstants;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.FrameLayout;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import megalodonte.application.Context;
import megalodonte.application.MegalodonteApp;
import megalodonte.base.Haptics;

/**
 * Android host: the client only connects its usual Main entry point.
 * <p>Subclasses implement {@link #main()} exactly as in a desktop application; this Activity
 * creates the root view, starts the Megalodonte runtime on the {@link AndroidNativeBridge},
 * keeps the content inside the system bars, saves and restores the screen state across
 * configuration changes and routes the system Back action to the application router.</p>
 */
public abstract class MegalodonteActivity extends Activity {
    /** Key of the Bundle that holds the screen state saved by the runtime. */
    private static final String SCREEN_STATE = "megalodonte.screen";
    /** Running application context; created in {@link #onCreate} and closed in {@link #onDestroy}. */
    private Context application;
    /**
     * Vibrates through the window, which stays attached when a tap leaves the current screen.
     */
    private final Consumer<Haptics.Type> haptics = type -> {
        switch (type) {
            case LONG_PRESS -> vibrate(LONG_PRESS_PATTERN);
            case REJECT -> vibrate(REJECT_PATTERN);
            case TAP -> getWindow().getDecorView().performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            // CONFIRM exists from API 30 on; below it the closest older one is used.
            case CONFIRM -> getWindow().getDecorView().performHapticFeedback(
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                            ? HapticFeedbackConstants.CONFIRM : HapticFeedbackConstants.VIRTUAL_KEY);
        }
    };
    /**
     * Milliseconds off and on, alternately. One pulse long enough to feel stronger than a tap on
     * devices that cannot change the amplitude.
     */
    private static final long[] LONG_PRESS_PATTERN = {0, 60};
    /** Two quick pulses, so a failure is not mistaken for a tap or a long press. */
    private static final long[] REJECT_PATTERN = {0, 50, 80, 50};
    /**
     * Application entry point, run by {@code MegalodonteApp.launch} during {@link #onCreate}
     * (so again on every recreation, such as after rotation). It must select the first screen
     * with {@code context.useView}; otherwise the launch fails with an IllegalStateException.
     */
    protected abstract void main();
    /**
     * Creates the host view and launches the application. The scale detector is fixed at 1.0
     * because Android already scales dp and sp by the display density; a second scale would
     * enlarge everything twice. The host is padded by the system bar, display cutout and keyboard
     * insets so content does not slide under them: with the keyboard open the screen gets shorter,
     * and a {@code Scroll} brings the focused field back into view (the API 30+ insets API, or the deprecated per-side
     * getters below it). Values saved by {@link #onSaveInstanceState} are passed back to the
     * runtime so screens can restore their state.
     *
     * @param savedInstanceState state saved before the Activity was recreated, or {@code null}
     */
    @Override public final void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        megalodonte.base.scale.ScaleProvider.setDetector(() -> 1.0);
        resizeForKeyboard();
        FrameLayout host = new FrameLayout(this);
        host.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Insets safe = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()
                        | WindowInsets.Type.ime());
                view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            } else {
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        setContentView(host);
        host.requestApplyInsets();
        Map<String, String> restored = new HashMap<>();
        Bundle screenState = savedInstanceState == null ? null : savedInstanceState.getBundle(SCREEN_STATE);
        if (screenState != null) for (String key : screenState.keySet()) {
            String value = screenState.getString(key);
            if (value != null) restored.put(key, value);
        }
        Haptics.attach(haptics);
        application = MegalodonteApp.launch(new AndroidNativeBridge(host), restored, this::main);
        application.onBackAvailabilityChanged(this::setRouterBackEnabled);
    }

    /**
     * Asks for the keyboard insets, unless the application chose another mode in its manifest.
     * Without this, Android may slide the whole window instead of reporting the keyboard.
     */
    @SuppressWarnings("deprecation")
    private void resizeForKeyboard() {
        int mode = getWindow().getAttributes().softInputMode;
        if ((mode & WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST) == WindowManager.LayoutParams.SOFT_INPUT_ADJUST_UNSPECIFIED)
            getWindow().setSoftInputMode(mode | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
    }

    /**
     * Vibrates at full strength. Some devices play Android's own patterns as weakly as a tap, so
     * this drives the vibrator directly, still following the system touch vibration setting.
     *
     * @param pattern milliseconds off and on, alternately, starting with off
     */
    @SuppressWarnings("deprecation")
    private void vibrate(long[] pattern) {
        Vibrator vibrator = getSystemService(Vibrator.class);
        if (vibrator == null || !vibrator.hasVibrator()) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // The system checks the user's setting from the touch usage.
            vibrator.vibrate(fullStrength(pattern),
                    VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH));
            return;
        }
        if (Settings.System.getInt(getContentResolver(), Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) == 0) return;
        AudioAttributes touch = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).build();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) vibrator.vibrate(fullStrength(pattern), touch);
        else vibrator.vibrate(pattern, -1, touch);
    }

    /**
     * Turns a pattern into an effect played once.
     *
     * @param pattern milliseconds off and on, alternately, starting with off
     * @return effect with every pulse at the maximum amplitude
     */
    @android.annotation.TargetApi(Build.VERSION_CODES.O)
    private static VibrationEffect fullStrength(long[] pattern) {
        int[] amplitudes = new int[pattern.length];
        for (int i = 1; i < amplitudes.length; i += 2) amplitudes[i] = 255;
        return VibrationEffect.createWaveform(pattern, amplitudes, -1);
    }

    // Back do sistema: com targetSdk <= 35 (sem opt-in de predictive back) o
    // Android chama onBackPressed; com opt-in ou targetSdk 36+ usa o callback,
    // registrado só enquanto o router tem para onde voltar, para que na
    // primeira tela o sistema aplique o comportamento padrão (sair).
    private android.window.OnBackInvokedCallback routerBack;

    /**
     * Registers the predictive-back callback (API 33+) while the router can go back and removes it
     * otherwise, so on the first screen the system performs its default Back (leaving the app).
     * Below API 33 nothing is registered and {@link #onBackPressed} handles Back.
     *
     * @param enabled whether the router currently has a previous screen
     */
    private void setRouterBackEnabled(boolean enabled) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        if (enabled && routerBack == null) {
            routerBack = () -> application.handleBack();
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, routerBack);
        } else if (!enabled && routerBack != null) {
            getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(routerBack);
            routerBack = null;
        }
    }

    /**
     * Legacy Back path (no predictive-back opt-in, or older Android): lets the router go back first
     * and falls back to the system behavior when it cannot, or before the app is launched.
     */
    @SuppressWarnings("deprecation")
    @Override public void onBackPressed() {
        if (application == null || !application.handleBack()) super.onBackPressed();
    }
    /**
     * Stores the runtime's screen state (string pairs) in a nested Bundle, so it survives rotation
     * and process recreation.
     *
     * @param outState Bundle that Android persists for this Activity
     */
    @Override protected final void onSaveInstanceState(Bundle outState) {
        Bundle screenState = new Bundle();
        application.saveState().forEach(screenState::putString);
        outState.putBundle(SCREEN_STATE, screenState);
        super.onSaveInstanceState(outState);
    }
    /**
     * Closes the application, telling the runtime whether the Activity is finishing for good
     * ({@code true}) or only being recreated, for example after rotation ({@code false}).
     */
    @Override protected final void onDestroy() {
        if (application != null) application.close(isFinishing());
        Haptics.detach(haptics);
        super.onDestroy();
    }
}
