package com.xingxi.passwordbook;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ComponentName;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.hardware.biometrics.BiometricPrompt;
import android.icu.text.Transliterator;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.os.SystemClock;
import android.provider.Settings;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyPermanentlyInvalidatedException;
import android.security.keystore.KeyProperties;
import android.text.Editable;
import android.text.GetChars;
import android.text.InputType;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.method.PasswordTransformationMethod;
import android.text.style.ClickableSpan;
import android.text.util.Linkify;
import android.util.Base64;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.UnrecoverableKeyException;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public class MainActivity extends Activity {
    private static final int SCREEN_SETUP = 0;
    private static final int SCREEN_UNLOCK = 1;
    private static final int SCREEN_LIST = 2;
    private static final int SCREEN_EDIT = 3;
    private static final int SCREEN_CHANGE = 4;
    private static final int SCREEN_DETAIL = 5;
    private static final int SCREEN_HELP = 6;
    private static final String APP_AUTHOR = "xingxi by DSH Go";
    private static final String FEEDBACK_EMAIL = "xingxiws@gmail.com";
    private static final String APP_BUILD_DATE = "2026-12-23";
    private static final String VAULT_NAME = "vault.json";
    private static final String VAULT_TMP_NAME = "vault.tmp";
    private static final String VAULT_BAK_NAME = "vault.bak";
    private static final int LEGACY_ITERATIONS = 100000;
    private static final int KDF_ITERATIONS = 600000;
    private static final int MIN_MASTER_LENGTH = 4;
    private static final long IDLE_LOCK_TIMEOUT_MS = 5L * 60L * 1000L;
    private static final int MIN_KDF_ITERATIONS = 1000;
    private static final int MAX_KDF_ITERATIONS = 1000000;
    private static final int MAX_SALT_BYTES = 64;
    private static final int MAX_BACKUP_BYTES = 2 * 1024 * 1024;
    private static final int MAX_CIPHERTEXT_BYTES = 2 * 1024 * 1024;
    private static final String CATEGORY_ALL = "all";
    private static final String CATEGORY_APP = "app";
    private static final String CATEGORY_WEBSITE = "website";
    private static final String CATEGORY_GAME = "game";
    private static final String CATEGORY_EMAIL = "email";
    private static final String CATEGORY_CLOUD = "cloud";
    private static final String CATEGORY_FINANCE = "finance";
    private static final String CATEGORY_OTHER = "other";
    private static final String[] CATEGORY_CODES = {
            CATEGORY_APP, CATEGORY_WEBSITE, CATEGORY_GAME,
            CATEGORY_EMAIL, CATEGORY_CLOUD, CATEGORY_FINANCE, CATEGORY_OTHER
    };
    private static final String SORT_OLDEST_FIRST = "oldest_first";
    private static final String SORT_NEWEST_FIRST = "newest_first";
    private static final String SORT_NAME_ASC = "name_asc";
    private static final String SORT_NAME_DESC = "name_desc";
    private static Transliterator pinyinTransliterator;
    private static boolean pinyinTransliteratorTried;
    private static final int REQ_EXPORT = 1001;
    private static final int REQ_IMPORT = 1002;
    private static int COLOR_BG = 0xFFF5F7FB;
    private static int COLOR_CARD = 0xFFFFFFFF;
    private static int COLOR_TEXT = 0xFF111827;
    private static int COLOR_MUTED = 0xFF6B7280;
    private static int COLOR_FAINT = 0xFF9CA3AF;
    private static int COLOR_ACCENT = 0xFF2563EB;
    private static int COLOR_ACCENT_DARK = 0xFF1D4ED8;
    private static int COLOR_ACCENT_TEXT = 0xFFFFFFFF;
    private static int COLOR_ACCENT_SOFT = 0xFFEFF6FF;
    private static int COLOR_BORDER = 0xFFE2E7EF;
    private static int COLOR_CARD_BORDER = 0xFFE9EDF4;
    private static int COLOR_CONTROL = 0xFFF3F5F9;
    private static int COLOR_CONTROL_TEXT = 0xFF374151;
    private static int COLOR_CHIP = 0xFFECF1F8;
    private static int COLOR_CHIP_TEXT = 0xFF3F4B5F;
    private static int COLOR_DIVIDER = 0xFFEEF0F4;
    private static int COLOR_FIELD = 0xFFFFFFFF;
    private static final int BIO_MODE_UNLOCK = 1;
    private static final int BIO_MODE_ENABLE = 2;
    private static final String PREFS_NAME = "passwordbook_auth";
    private static final String PREF_FP_IV = "fp_iv";
    private static final String PREF_FP_CT = "fp_ct";
    private static final String PREF_FP_AUTO_OFFERED = "fp_auto_offered";
    private static final String PREF_THEME = "ui_theme";
    private static final String PREF_LAUNCHER_PROFILE = "launcher_profile";
    private static final String PREF_LAUNCHER_PENDING = "launcher_pending";
    private static final String PREF_KEYPAD_MODE = "keypad_mode";
    private static final String PREF_UNLOCK_FAILS = "unlock_fails";
    private static final String PREF_UNLOCK_BLOCKED_UNTIL = "unlock_blocked_until";
    private static final String PREF_UNLOCK_BLOCK_ELAPSED_START = "unlock_block_elapsed_start";
    private static final String PREF_UNLOCK_BLOCK_ELAPSED_UNTIL = "unlock_block_elapsed_until";
    private static final String PREF_UNLOCK_BLOCK_DELAY_MS = "unlock_block_delay_ms";
    private static final String PREF_UNLOCK_BLOCK_WALL_OFFSET = "unlock_block_wall_offset";
    private static final String PREF_UNLOCK_BLOCK_BOOT_COUNT = "unlock_block_boot_count";
    private static final String PREF_VAULT_ENTRY_COUNT = "vault_entry_count";
    private static final String PREF_LANGUAGE = "ui_language";
    private static final String PREF_SORT_ORDER = "entry_sort_order";
    private static final String FP_KEY_ALIAS = "passwordbook_fp_wrap";
    private static final String[] THEME_NAMES = BuildEdition.SPECIAL
            ? new String[]{"蓝白卡片", "暗夜蓝", "暖纸", "清新绿", "紫罗兰", "只为你"}
            : new String[]{"蓝白卡片", "暗夜蓝", "暖纸", "清新绿", "紫罗兰"};
    private static final int[] AVATAR_BG_BLUE = {0xFFDBEAFE, 0xFFFFEDD5, 0xFFDCFCE7};
    private static final int[] AVATAR_FG_BLUE = {0xFF1D4ED8, 0xFFC2410C, 0xFF15803D};
    private static final int[] AVATAR_BG_NIGHT = {0xFF1E3A8A, 0xFF7C2D12, 0xFF14532D};
    private static final int[] AVATAR_FG_NIGHT = {0xFFBFDBFE, 0xFFFED7AA, 0xFFBBF7D0};
    private static final int[] AVATAR_BG_LAVENDER = {0xFFE0E7FF, 0xFFFCE7F3, 0xFFDCFCE7};
    private static final int[] AVATAR_FG_LAVENDER = {0xFF4338CA, 0xFFBE185D, 0xFF15803D};
    private static final int[] AVATAR_BG_ROSE = {0xFFFBE4EA, 0xFFFFEDD5, 0xFFFCE7F3};
    private static final int[] AVATAR_FG_ROSE = {0xFFA64861, 0xFFB4532A, 0xFFBE185D};
    private static final int[] BASE_LAUNCHER_PROFILE_LABELS = {
            R.string.app_name,
            R.string.alias_safe_lock,
            R.string.alias_key_manager,
            R.string.alias_vault,
            R.string.alias_car,
            R.string.alias_gallery,
            R.string.alias_files,
            R.string.alias_weather,
            R.string.alias_notes,
            R.string.alias_calendar,
            R.string.alias_calculator,
            R.string.alias_camera,
            R.string.alias_music,
            R.string.alias_video,
            R.string.alias_map,
            R.string.alias_mail,
            R.string.alias_news,
            R.string.alias_shopping,
            R.string.alias_health,
            R.string.alias_tools
    };
    private static final int[] BASE_LAUNCHER_PROFILE_ICONS = {
            R.drawable.ic_launcher,
            R.drawable.ic_alias_safe_lock,
            R.drawable.ic_alias_key_manager,
            R.drawable.ic_alias_vault,
            R.drawable.ic_alias_car,
            R.drawable.ic_alias_gallery,
            R.drawable.ic_alias_files,
            R.drawable.ic_alias_weather,
            R.drawable.ic_alias_notes,
            R.drawable.ic_alias_calendar,
            R.drawable.ic_alias_calculator,
            R.drawable.ic_alias_camera,
            R.drawable.ic_alias_music,
            R.drawable.ic_alias_video,
            R.drawable.ic_alias_map,
            R.drawable.ic_alias_mail,
            R.drawable.ic_alias_news,
            R.drawable.ic_alias_shopping,
            R.drawable.ic_alias_health,
            R.drawable.ic_alias_tools
    };
    private static final String[] BASE_LAUNCHER_PROFILE_ALIASES = {
            "LauncherPasswordBook",
            "LauncherSafeLock",
            "LauncherKeyManager",
            "LauncherVault",
            "LauncherCarApp",
            "LauncherGallery",
            "LauncherFiles",
            "LauncherWeather",
            "LauncherNotes",
            "LauncherCalendar",
            "LauncherCalculator",
            "LauncherCamera",
            "LauncherMusic",
            "LauncherVideo",
            "LauncherMap",
            "LauncherMail",
            "LauncherNews",
            "LauncherShopping",
            "LauncherHealth",
            "LauncherTools"
    };
    private static final int[] LAUNCHER_PROFILE_LABELS = BuildEdition.SPECIAL
            ? appendProfile(BASE_LAUNCHER_PROFILE_LABELS, R.string.alias_original_name)
            : BASE_LAUNCHER_PROFILE_LABELS;
    private static final int[] LAUNCHER_PROFILE_ICONS = BuildEdition.SPECIAL
            ? appendProfile(BASE_LAUNCHER_PROFILE_ICONS, R.drawable.ic_alias_original_name)
            : BASE_LAUNCHER_PROFILE_ICONS;
    private static final String[] LAUNCHER_PROFILE_ALIASES = BuildEdition.SPECIAL
            ? appendProfile(BASE_LAUNCHER_PROFILE_ALIASES, "LauncherOriginalName")
            : BASE_LAUNCHER_PROFILE_ALIASES;

    private static int[] appendProfile(int[] base, int extra) {
        int[] result = Arrays.copyOf(base, base.length + 1);
        result[base.length] = extra;
        return result;
    }

    private static String[] appendProfile(String[] base, String extra) {
        String[] result = Arrays.copyOf(base, base.length + 1);
        result[base.length] = extra;
        return result;
    }

    private int screen;
    private LinearLayout root;
    private LinearLayout listContainer;
    private TextView listCountView;
    private EditText searchField;
    private Button categoryFilterButton;
    private Button sortOrderButton;
    private Button editCategoryButton;
    private String listCategoryFilter = CATEGORY_ALL;
    private String listSortOrder = SORT_OLDEST_FIRST;
    private String editCategory = CATEGORY_OTHER;
    private EditText setupPw1;
    private EditText setupPw2;
    private EditText changeCurrentPw;
    private EditText changeNewPw;
    private EditText changeConfirmPw;
    private EditText unlockPw;
    private EditText siteField;
    private EditText userField;
    private EditText passField;
    private EditText noteField;
    private int editingIndex = -1;
    private int detailIndex = -1;
    private boolean detailRevealPassword;
    private boolean editFromDetail;
    private int themeId = 1;
    private int launcherProfile;
    private boolean darkTheme;
    private boolean serifTheme;
    private Entry revealedEntry;
    private SecretKeySpec masterKey;
    private byte[] kdfSalt;
    private int kdfIterations = KDF_ITERATIONS;
    private final List<Entry> entries = new ArrayList<>();
    private final List<ThemedDialog> activeDialogs = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private static final Handler CLIPBOARD_CLEANUP_HANDLER = new Handler(Looper.getMainLooper());
    private static Runnable clipboardClearRunnable;
    private static String clipboardLastValue;
    private static boolean clipboardAppInForeground;
    private final Runnable idleLockRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isUnlockedScreen() || masterKey == null
                    || !clipboardAppInForeground || isFinishing()) {
                return;
            }
            toast(tr("长时间未操作，密码本已锁定"));
            lockVault();
            pendingFingerprintPrompt = true;
            recreate();
        }
    };
    private byte[] pendingImportBytes;
    private byte[] pendingExportBytes;
    private final SecureRandom secureRandom = new SecureRandom();
    private SharedPreferences prefs;
    private BiometricPrompt biometricPrompt;
    private boolean biometricPromptRunning;
    private int biometricMode;
    private boolean pendingFingerprintPrompt;
    private boolean launcherAliasSwitchPending;

    private static class Entry {
        String site;
        String user;
        String pass;
        String note;
        String category;

        Entry() {
            this("", "", "", "", CATEGORY_OTHER);
        }

        Entry(String site, String user, String pass, String note) {
            this(site, user, pass, note, CATEGORY_OTHER);
        }

        Entry(String site, String user, String pass, String note, String category) {
            this.site = site;
            this.user = user;
            this.pass = pass;
            this.note = note;
            this.category = normalizeCategory(category);
        }
    }

    private static String normalizeCategory(String category) {
        if (category == null) {
            return CATEGORY_OTHER;
        }
        for (String value : CATEGORY_CODES) {
            if (value.equals(category)) {
                return value;
            }
        }
        return CATEGORY_OTHER;
    }

    private static String categoryLabel(String category) {
        String value = normalizeCategory(category);
        if (CATEGORY_APP.equals(value)) {
            return "APPs";
        }
        if (CATEGORY_WEBSITE.equals(value)) {
            return tr("网站", "Website");
        }
        if (CATEGORY_GAME.equals(value)) {
            return tr("游戏", "Games");
        }
        if (CATEGORY_EMAIL.equals(value)) {
            return tr("邮箱", "Email");
        }
        if (CATEGORY_CLOUD.equals(value)) {
            return tr("网盘", "Cloud drive");
        }
        if (CATEGORY_FINANCE.equals(value)) {
            return tr("金融", "Finance");
        }
        return tr("其他", "Other");
    }

    private String categoryFilterLabel() {
        return CATEGORY_ALL.equals(listCategoryFilter)
                ? tr("全部分类", "All categories")
                : categoryLabel(listCategoryFilter);
    }

    private void updateCategoryFilterButton() {
        if (categoryFilterButton != null) {
            categoryFilterButton.setText(categoryFilterLabel());
        }
    }

    private void updateEditCategoryButton() {
        if (editCategoryButton != null) {
            editCategoryButton.setText(categoryLabel(editCategory));
        }
    }

    private static String normalizeSortOrder(String order) {
        if (SORT_NEWEST_FIRST.equals(order) || SORT_NAME_ASC.equals(order)
                || SORT_NAME_DESC.equals(order)) {
            return order;
        }
        return SORT_OLDEST_FIRST;
    }

    private String sortOrderLabel() {
        if (SORT_NEWEST_FIRST.equals(listSortOrder)) {
            return tr("时间 ↓（新的在前）", "Time ↓ (newest first)");
        }
        if (SORT_NAME_ASC.equals(listSortOrder)) {
            return tr("名称 ↑（A→Z/拼音升序）", "Name ↑ (A→Z / Pinyin ascending)");
        }
        if (SORT_NAME_DESC.equals(listSortOrder)) {
            return tr("名称 ↓（Z→A/拼音降序）", "Name ↓ (Z→A / Pinyin descending)");
        }
        return tr("时间 ↑（旧的在前）", "Time ↑ (oldest first)");
    }

    private void updateSortOrderButton() {
        if (sortOrderButton != null) {
            sortOrderButton.setText(tr("排序：", "Sort: ") + sortOrderLabel());
        }
    }

    private static String nameSortKey(String name) {
        String value = name == null ? "" : name;
        if (!pinyinTransliteratorTried) {
            pinyinTransliteratorTried = true;
            try {
                pinyinTransliterator = Transliterator.getInstance("Han-Latin");
            } catch (RuntimeException ignored) {
                pinyinTransliterator = null;
            }
        }
        if (pinyinTransliterator != null) {
            try {
                String converted = pinyinTransliterator.transliterate(value);
                if (converted != null) {
                    value = converted;
                }
            } catch (RuntimeException ignored) {
            }
        }
        value = Normalizer.normalize(value, Normalizer.Form.NFD);
        StringBuilder builder = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); ) {
            int codePoint = value.codePointAt(i);
            i += Character.charCount(codePoint);
            if (Character.getType(codePoint) == Character.NON_SPACING_MARK) {
                continue;
            }
            if (Character.isLetterOrDigit(codePoint)) {
                builder.appendCodePoint(Character.toLowerCase(codePoint));
            }
        }
        return builder.toString();
    }

    private List<Integer> sortedEntryOrder() {
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            order.add(i);
        }
        if (SORT_NAME_ASC.equals(listSortOrder) || SORT_NAME_DESC.equals(listSortOrder)) {
            final String[] keys = new String[entries.size()];
            for (int i = 0; i < entries.size(); i++) {
                keys[i] = nameSortKey(entries.get(i).site);
            }
            Collections.sort(order, new Comparator<Integer>() {
                @Override
                public int compare(Integer a, Integer b) {
                    int result = keys[a].compareTo(keys[b]);
                    return result != 0 ? result : Integer.compare(a, b);
                }
            });
            if (SORT_NAME_DESC.equals(listSortOrder)) {
                Collections.reverse(order);
            }
        } else if (SORT_NEWEST_FIRST.equals(listSortOrder)) {
            Collections.reverse(order);
        }
        return order;
    }

    private void showSortOrderPicker() {
        final String[] orders = {
                SORT_OLDEST_FIRST, SORT_NEWEST_FIRST,
                SORT_NAME_ASC, SORT_NAME_DESC
        };
        CharSequence[] labels = new CharSequence[]{
                tr("时间 ↑（旧的在前）", "Time ↑ (oldest first)"),
                tr("时间 ↓（新的在前）", "Time ↓ (newest first)"),
                tr("名称 ↑（A→Z/拼音升序）", "Name ↑ (A→Z / Pinyin ascending)"),
                tr("名称 ↓（Z→A/拼音降序）", "Name ↓ (Z→A / Pinyin descending)")
        };
        dialogBuilder()
                .setTitle(tr("排序方式", "Sort order"))
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        listSortOrder = orders[which];
                        if (prefs != null) {
                            prefs.edit().putString(PREF_SORT_ORDER, listSortOrder).apply();
                        }
                        updateSortOrderButton();
                        refreshList();
                    }
                })
                .show();
    }

    private CharSequence[] categoryOptions(boolean includeAll) {
        int offset = includeAll ? 1 : 0;
        CharSequence[] labels = new CharSequence[CATEGORY_CODES.length + offset];
        if (includeAll) {
            labels[0] = tr("全部分类", "All categories");
        }
        for (int i = 0; i < CATEGORY_CODES.length; i++) {
            labels[i + offset] = categoryLabel(CATEGORY_CODES[i]);
        }
        return labels;
    }

    private void showCategoryFilterPicker() {
        final String[] codes = new String[CATEGORY_CODES.length + 1];
        codes[0] = CATEGORY_ALL;
        System.arraycopy(CATEGORY_CODES, 0, codes, 1, CATEGORY_CODES.length);
        dialogBuilder()
                .setTitle(tr("选择分类", "Choose category"))
                .setItems(categoryOptions(true), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        listCategoryFilter = codes[which];
                        updateCategoryFilterButton();
                        if (!CATEGORY_ALL.equals(listCategoryFilter)
                                && searchField != null
                                && searchField.getText().length() > 0) {
                            searchField.setText("");
                        } else {
                            refreshList();
                        }
                    }
                })
                .show();
    }

    private void showEditCategoryPicker() {
        dialogBuilder()
                .setTitle(tr("选择分类", "Choose category"))
                .setItems(categoryOptions(false), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        editCategory = CATEGORY_CODES[which];
                        updateEditCategoryButton();
                    }
                })
                .show();
    }

    private static class ParsedVault {
        byte[] salt;
        int iterations;
        SecretKeySpec key;
        List<Entry> entries;
    }

    private static class StarPasswordTransformation extends PasswordTransformationMethod {
        @Override
        public CharSequence getTransformation(CharSequence source, View view) {
            return new StarPasswordSequence(source == null ? "" : source);
        }
    }

    private static class StarPasswordSequence implements CharSequence, GetChars {
        private final CharSequence source;

        StarPasswordSequence(CharSequence source) {
            this.source = source;
        }

        @Override
        public int length() {
            return source.length();
        }

        @Override
        public char charAt(int index) {
            return '*';
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return new StarPasswordSequence(source.subSequence(start, end));
        }

        @Override
        public void getChars(int start, int end, char[] dest, int destoff) {
            Arrays.fill(dest, destoff, destoff + (end - start), '*');
        }

        @Override
        public String toString() {
            char[] masked = new char[source.length()];
            Arrays.fill(masked, '*');
            return new String(masked);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 默认拦截系统截屏、录屏和最近任务预览；特别版第 6 主题由 applyScreenshotPolicy 放开。
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String savedLanguage = prefs.getString(PREF_LANGUAGE, null);
        if (savedLanguage == null) {
            String systemLanguage = Locale.getDefault().getLanguage();
            savedLanguage = systemLanguage != null
                    && systemLanguage.toLowerCase(Locale.ROOT).startsWith("zh") ? "zh" : "en";
        }
        L10n.setEnglish("en".equals(savedLanguage));
        themeId = prefs.getInt(PREF_THEME, 1);
        if (themeId < 1 || themeId > THEME_NAMES.length) {
            themeId = 1;
        }
        applyTheme(themeId);
        listSortOrder = normalizeSortOrder(prefs.getString(PREF_SORT_ORDER, SORT_OLDEST_FIRST));
        resolveLauncherProfile();

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(14), dp(18), dp(14));
        root.setBackgroundColor(COLOR_BG);
        setContentView(root);

        boolean vaultRecovered = recoverVaultIfNeeded();
        screen = vaultFile().exists() ? SCREEN_UNLOCK : SCREEN_SETUP;
        pendingFingerprintPrompt = vaultFile().exists();
        render();
        if (vaultRecovered) {
            toast(tr("已从本地备份恢复密码本"));
        }
    }

    private void applyTheme(int id) {
        themeId = Math.max(1, Math.min(THEME_NAMES.length, id));
        applyScreenshotPolicy();
        darkTheme = false;
        serifTheme = false;
        switch (themeId) {
            case 2:
                COLOR_BG = 0xFF0B1120;
                COLOR_CARD = 0xFF121C2E;
                COLOR_TEXT = 0xFFF1F5F9;
                COLOR_MUTED = 0xFF8FA3BF;
                COLOR_FAINT = 0xFF6F839B;
                COLOR_ACCENT = 0xFF3B82F6;
                COLOR_ACCENT_DARK = 0xFF2563EB;
                COLOR_ACCENT_TEXT = 0xFFFFFFFF;
                COLOR_ACCENT_SOFT = 0xFF17315A;
                COLOR_BORDER = 0xFF26364D;
                COLOR_CARD_BORDER = 0xFF1E2C43;
                COLOR_CONTROL = 0xFF1B283B;
                COLOR_CONTROL_TEXT = 0xFFC7D2E3;
                COLOR_CHIP = 0xFF162235;
                COLOR_CHIP_TEXT = 0xFFC5D3E8;
                COLOR_DIVIDER = 0xFF1F2C41;
                COLOR_FIELD = 0xFF101A2C;
                darkTheme = true;
                break;
            case 3:
                COLOR_BG = 0xFFF7F1E7;
                COLOR_CARD = 0xFFFFFDF7;
                COLOR_TEXT = 0xFF2B2118;
                COLOR_MUTED = 0xFF8C7A66;
                COLOR_FAINT = 0xFFA99988;
                COLOR_ACCENT = 0xFFB4532A;
                COLOR_ACCENT_DARK = 0xFFA14924;
                COLOR_ACCENT_TEXT = 0xFFFFFBF4;
                COLOR_ACCENT_SOFT = 0xFFF4E4D7;
                COLOR_BORDER = 0xFFE6DAC7;
                COLOR_CARD_BORDER = 0xFFE6DAC7;
                COLOR_CONTROL = 0xFFFFFDF7;
                COLOR_CONTROL_TEXT = 0xFF5C4A36;
                COLOR_CHIP = 0xFFFFFDF7;
                COLOR_CHIP_TEXT = 0xFF6B5845;
                COLOR_DIVIDER = 0xFFEADFCF;
                COLOR_FIELD = 0xFFFFFDF7;
                serifTheme = true;
                break;
            case 4:
                COLOR_BG = 0xFFF3F8F4;
                COLOR_CARD = 0xFFFFFFFF;
                COLOR_TEXT = 0xFF123B31;
                COLOR_MUTED = 0xFF6A877C;
                COLOR_FAINT = 0xFF94ACA2;
                COLOR_ACCENT = 0xFF0F766E;
                COLOR_ACCENT_DARK = 0xFF0B5F58;
                COLOR_ACCENT_TEXT = 0xFFFFFFFF;
                COLOR_ACCENT_SOFT = 0xFFE6F2EC;
                COLOR_BORDER = 0xFFD7E8DF;
                COLOR_CARD_BORDER = 0xFFDDEBE3;
                COLOR_CONTROL = 0xFFE6F2EC;
                COLOR_CONTROL_TEXT = 0xFF1F5B4E;
                COLOR_CHIP = 0xFFE2F1EA;
                COLOR_CHIP_TEXT = 0xFF1F5B4E;
                COLOR_DIVIDER = 0xFFDCEBE3;
                COLOR_FIELD = 0xFFFFFFFF;
                break;
            case 5:
                COLOR_BG = 0xFFF6F2FF;
                COLOR_CARD = 0xFFFFFFFF;
                COLOR_TEXT = 0xFF231A35;
                COLOR_MUTED = 0xFF7C6E90;
                COLOR_FAINT = 0xFFA99DBB;
                COLOR_ACCENT = 0xFF7C3AED;
                COLOR_ACCENT_DARK = 0xFF6D28D9;
                COLOR_ACCENT_TEXT = 0xFFFFFFFF;
                COLOR_ACCENT_SOFT = 0xFFF1EAFF;
                COLOR_BORDER = 0xFFE3D9F3;
                COLOR_CARD_BORDER = 0xFFEEE8FA;
                COLOR_CONTROL = 0xFFF5F2FA;
                COLOR_CONTROL_TEXT = 0xFF5B4A78;
                COLOR_CHIP = 0xFFEEE7FB;
                COLOR_CHIP_TEXT = 0xFF5B4A78;
                COLOR_DIVIDER = 0xFFEEE7F7;
                COLOR_FIELD = 0xFFFFFFFF;
                break;
            case 6:
                COLOR_BG = 0xFFFFF6F2;
                COLOR_CARD = 0xFFFFFCFB;
                COLOR_TEXT = 0xFF3D2A2F;
                COLOR_MUTED = 0xFF8E737A;
                COLOR_FAINT = 0xFFB9A2A8;
                COLOR_ACCENT = 0xFFC25B76;
                COLOR_ACCENT_DARK = 0xFFA64660;
                COLOR_ACCENT_TEXT = 0xFFFFFFFF;
                COLOR_ACCENT_SOFT = 0xFFFBE7EC;
                COLOR_BORDER = 0xFFF0D9DE;
                COLOR_CARD_BORDER = 0xFFF4E1E5;
                COLOR_CONTROL = 0xFFFFF9F8;
                COLOR_CONTROL_TEXT = 0xFF7C4C59;
                COLOR_CHIP = 0xFFFBEDF0;
                COLOR_CHIP_TEXT = 0xFF8B4B5E;
                COLOR_DIVIDER = 0xFFF5E4E8;
                COLOR_FIELD = 0xFFFFFCFB;
                serifTheme = true;
                break;
            default:
                COLOR_BG = 0xFFF5F7FB;
                COLOR_CARD = 0xFFFFFFFF;
                COLOR_TEXT = 0xFF111827;
                COLOR_MUTED = 0xFF6B7280;
                COLOR_FAINT = 0xFF9CA3AF;
                COLOR_ACCENT = 0xFF2563EB;
                COLOR_ACCENT_DARK = 0xFF1D4ED8;
                COLOR_ACCENT_TEXT = 0xFFFFFFFF;
                COLOR_ACCENT_SOFT = 0xFFEFF6FF;
                COLOR_BORDER = 0xFFE2E7EF;
                COLOR_CARD_BORDER = 0xFFE9EDF4;
                COLOR_CONTROL = 0xFFF3F5F9;
                COLOR_CONTROL_TEXT = 0xFF374151;
                COLOR_CHIP = 0xFFECF1F8;
                COLOR_CHIP_TEXT = 0xFF3F4B5F;
                COLOR_DIVIDER = 0xFFEEF0F4;
                COLOR_FIELD = 0xFFFFFFFF;
                break;
        }
        int flags = getWindow().getDecorView().getSystemUiVisibility();
        flags &= ~(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        if (!darkTheme) {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        getWindow().getDecorView().setSystemUiVisibility(flags);
        getWindow().setStatusBarColor(COLOR_BG);
        getWindow().setNavigationBarColor(COLOR_BG);
        if (root != null) {
            root.setBackgroundColor(COLOR_BG);
        }
    }

    private boolean specialThemeActive() {
        return BuildEdition.SPECIAL && themeId == 6;
    }

    private String specialNameText() {
        return L10n.isEnglish() ? BuildEdition.SPECIAL_NAME_EN : BuildEdition.SPECIAL_NAME;
    }

    private String specialLabelText() {
        return L10n.isEnglish() ? BuildEdition.SPECIAL_LABEL_EN : BuildEdition.SPECIAL_LABEL;
    }

    private String specialLabelVersionSuffix() {
        return L10n.isEnglish() ? " " + specialLabelText() : specialLabelText();
    }

    private void applyScreenshotPolicy() {
        boolean allowScreenshots = BuildEdition.SPECIAL && themeId == 6;
        if (allowScreenshots) {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
        if (Build.VERSION.SDK_INT >= 33) {
            setRecentsScreenshotEnabled(!allowScreenshots);
        }
        for (ThemedDialog dialog : new ArrayList<>(activeDialogs)) {
            dialog.syncScreenshotPolicy();
        }
    }

    private void applyBrandTypeface(TextView view) {
        if (specialThemeActive() && launcherProfile == 0 && !L10n.isEnglish()) {
            try {
                view.setTypeface(getResources().getFont(R.font.special_brand));
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        clipboardAppInForeground = true;
        if (pendingFingerprintPrompt) {
            pendingFingerprintPrompt = false;
            if (screen == SCREEN_UNLOCK && isFingerprintEnabled() && !biometricPromptRunning) {
                startFingerprintUnlock();
            }
        }
        scheduleIdleLock();
    }

    @Override
    protected void onStop() {
        super.onStop();
        clipboardAppInForeground = false;
        cancelIdleLock();
        if (isUnlockedScreen()) {
            lockVault(false);
            pendingFingerprintPrompt = true;
            render();
        }
        switchLauncherAliasesAfterLeave();
    }

    @Override
    public void onBackPressed() {
        if (screen == SCREEN_EDIT) {
            editingIndex = -1;
            if (editFromDetail && detailIndex >= 0) {
                screen = SCREEN_DETAIL;
            } else {
                screen = SCREEN_LIST;
            }
            editFromDetail = false;
            render();
            return;
        }
        if (screen == SCREEN_DETAIL) {
            detailIndex = -1;
            detailRevealPassword = false;
            editFromDetail = false;
            screen = SCREEN_LIST;
            render();
            return;
        }
        if (screen == SCREEN_CHANGE) {
            screen = SCREEN_LIST;
            render();
            return;
        }
        if (screen == SCREEN_HELP) {
            screen = SCREEN_LIST;
            render();
            return;
        }
        if (screen == SCREEN_LIST) {
            showExitChoiceDialog();
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        cancelIdleLock();
        clearCopiedClipboardNow();
        super.onDestroy();
    }

    @Override
    public void onUserInteraction() {
        super.onUserInteraction();
        scheduleIdleLock();
    }

    private boolean isUnlockedScreen() {
        return screen == SCREEN_LIST || screen == SCREEN_EDIT
                || screen == SCREEN_CHANGE || screen == SCREEN_DETAIL
                || screen == SCREEN_HELP;
    }

    private void scheduleIdleLock() {
        handler.removeCallbacks(idleLockRunnable);
        if (masterKey == null || !clipboardAppInForeground || !isUnlockedScreen()) {
            return;
        }
        handler.postDelayed(idleLockRunnable, IDLE_LOCK_TIMEOUT_MS);
    }

    private void cancelIdleLock() {
        handler.removeCallbacks(idleLockRunnable);
    }

    private File vaultFile() {
        return new File(getFilesDir(), VAULT_NAME);
    }

    private File vaultTempFile() {
        return new File(getFilesDir(), VAULT_TMP_NAME);
    }

    private File vaultBackupFile() {
        return new File(getFilesDir(), VAULT_BAK_NAME);
    }

    private int dp(int value) {
        return Math.round(getResources().getDisplayMetrics().density * value);
    }

    private void render() {
        root.removeAllViews();
        root.setBackgroundColor(COLOR_BG);
        listContainer = null;
        listCountView = null;
        searchField = null;
        categoryFilterButton = null;
        sortOrderButton = null;
        editCategoryButton = null;
        setupPw1 = null;
        setupPw2 = null;
        changeCurrentPw = null;
        changeNewPw = null;
        changeConfirmPw = null;
        unlockPw = null;
        siteField = null;
        userField = null;
        passField = null;
        noteField = null;

        if (screen == SCREEN_SETUP) {
            renderSetup();
        } else if (screen == SCREEN_UNLOCK) {
            renderUnlock();
        } else if (screen == SCREEN_LIST) {
            renderList();
        } else if (screen == SCREEN_EDIT) {
            renderEdit();
        } else if (screen == SCREEN_CHANGE) {
            renderChangePassword();
        } else if (screen == SCREEN_DETAIL) {
            renderDetail();
        } else if (screen == SCREEN_HELP) {
            renderHelp();
        }
        scheduleIdleLock();
    }

    private void renderSetup() {
        TextView setupTitle = title(appDisplayName());
        applyBrandTypeface(setupTitle);
        addTo(root, setupTitle, 0);
        if (specialThemeActive()) {
            TextView tagline = textView(tr("这一版，只为你。"), 14, true);
            tagline.setTextColor(COLOR_ACCENT);
            addTo(root, tagline, 4);
        }
        addTo(root, desc(tr("第一次使用需要设置一个主密码。主密码至少 4 位，可使用字母、数字和常见符号，输入时使用应用内键盘并显示强度提示；建议使用至少 12 位的强密码。主密码不会上传，也不会保存在任何服务器。忘记后无法找回。")), 10);
        addTo(root, label(tr("主密码（至少 4 位）")), 18);
        setupPw1 = masterField(tr("主密码"));
        setupPw1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                promptMasterPasswordField(setupPw1, tr("设置主密码"), true);
            }
        });
        addTo(root, setupPw1, 2);
        addTo(root, label(tr("再次输入主密码")), 12);
        setupPw2 = masterField(tr("确认主密码"));
        setupPw2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                promptMasterPasswordField(setupPw2, tr("设置主密码"), true);
            }
        });
        addTo(root, setupPw2, 2);

        Button create = primaryButton(tr("创建密码本"));
        create.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createVault();
            }
        });
        Button importButton = button(tr("导入备份"));
        importButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                launchImport();
            }
        });
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams a = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        a.rightMargin = dp(6);
        row.addView(create, a);
        row.addView(importButton, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        addTo(root, row, 20);

        addTo(root, desc(tr("数据只保存在这台手机的应用私有目录中。应用不申请网络权限。")), 16);
    }

    private void renderUnlock() {
        root.setFocusableInTouchMode(true);
        root.requestFocus();
        hideKeyboard();

        if (specialThemeActive()) {
            TextView brand = textView(appDisplayName(), 24, true);
            applyBrandTypeface(brand);
            brand.setGravity(Gravity.CENTER);
            addTo(root, brand, 10);
            TextView love = textView(tr("♡ 只为你打开"), 13, false);
            love.setGravity(Gravity.CENTER);
            love.setTextColor(COLOR_ACCENT);
            addTo(root, love, 3);
        }

        View topSpacer = new View(this);
        root.addView(topSpacer, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        unlockPw = field("", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        unlockPw.setTextSize(28);
        unlockPw.setGravity(Gravity.CENTER);
        unlockPw.setBackground(unlockFieldBackground());
        unlockPw.setPadding(dp(18), dp(16), dp(18), dp(16));
        unlockPw.setFocusable(false);
        unlockPw.setFocusableInTouchMode(false);
        unlockPw.setClickable(false);
        unlockPw.setCursorVisible(false);
        unlockPw.setLongClickable(false);
        unlockPw.setShowSoftInputOnFocus(false);
        LinearLayout.LayoutParams fieldParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        fieldParams.leftMargin = dp(28);
        fieldParams.rightMargin = dp(28);
        root.addView(unlockPw, fieldParams);
        if (isFingerprintEnabled() && vaultNeedsKdfUpgrade()) {
            TextView migrationHint = desc(tr("请先用主密码解锁一次，以升级加密参数；升级后需要重新启用指纹。"));
            migrationHint.setGravity(Gravity.CENTER);
            addTo(root, migrationHint, 8);
        }

        View middleSpacer = new View(this);
        root.addView(middleSpacer, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        BuiltinKeypad keypad = new BuiltinKeypad(unlockPw, 54);
        LinearLayout.LayoutParams keypadParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        keypadParams.topMargin = dp(2);
        root.addView(keypad, keypadParams);

        Button unlock = primaryButton(tr("解锁"));
        unlock.setTextSize(18);
        unlock.setPadding(dp(16), dp(14), dp(16), dp(14));
        unlock.setElevation(dp(2));
        unlock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                unlockVault();
            }
        });
        addTo(root, unlock, 10);
        LinearLayout bottomRow = new LinearLayout(this);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        Button restore = button(tr("从备份恢复"));
        restore.setTextSize(14);
        restore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideKeyboard();
                launchImport();
            }
        });
        Button exit = button(tr("退出应用"));
        exit.setTextSize(14);
        exit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                exitPasswordBook();
            }
        });
        LinearLayout.LayoutParams restoreParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        LinearLayout.LayoutParams exitParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        exitParams.leftMargin = dp(6);
        bottomRow.addView(restore, restoreParams);
        bottomRow.addView(exit, exitParams);
        LinearLayout.LayoutParams bottomRowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        bottomRowParams.topMargin = dp(6);
        root.addView(bottomRow, bottomRowParams);
    }

    private void renderList() {
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout titleBlock = new LinearLayout(this);
        titleBlock.setOrientation(LinearLayout.VERTICAL);
        int headingSize = (themeId == 3 || themeId == 6) ? 24 : 22;
        if (BuildEdition.SPECIAL && L10n.isEnglish()) {
            headingSize = 20;
        }
        TextView heading = textView(appDisplayName(), headingSize, true);
        applyBrandTypeface(heading);
        titleBlock.addView(heading);
        listCountView = textView("", 12, false);
        listCountView.setTextColor(COLOR_MUTED);
        LinearLayout.LayoutParams countParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        countParams.topMargin = dp(2);
        titleBlock.addView(listCountView, countParams);
        if (specialThemeActive()) {
            TextView tagline = textView(tr("♡ 为你特别制作的版本"), 11, false);
            tagline.setTextColor(COLOR_ACCENT);
            LinearLayout.LayoutParams tagParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            tagParams.topMargin = dp(1);
            titleBlock.addView(tagline, tagParams);
        }
        top.addView(titleBlock, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        if (themeId == 4) {
            ImageButton lockButton = listIconButton(R.drawable.ic_lock, tr("锁定"));
            lockButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    manualLock();
                }
            });
            ImageButton settingsButton = listIconButton(R.drawable.ic_more, tr("设置"));
            settingsButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showSettingsMenu();
                }
            });
            LinearLayout.LayoutParams lockParams = new LinearLayout.LayoutParams(dp(36), dp(36));
            lockParams.leftMargin = dp(6);
            LinearLayout.LayoutParams settingsParams = new LinearLayout.LayoutParams(dp(36), dp(36));
            settingsParams.leftMargin = dp(8);
            top.addView(lockButton, lockParams);
            top.addView(settingsButton, settingsParams);
        } else {
            Button lock = listChipButton(tr("锁定"));
            lock.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    manualLock();
                }
            });
            Button settings = listChipButton(tr("设置"));
            settings.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showSettingsMenu();
                }
            });
            LinearLayout.LayoutParams lockParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lockParams.leftMargin = dp(6);
            LinearLayout.LayoutParams settingsParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            settingsParams.leftMargin = dp(6);
            top.addView(lock, lockParams);
            top.addView(settings, settingsParams);
        }
        addTo(root, top, 0);

        searchField = field(tr("搜索名称", "Search names"), InputType.TYPE_CLASS_TEXT);
        searchField.setTextSize(13);
        int searchRadius = themeId == 3 ? 12 : ((themeId == 5 || themeId == 6) ? 16 : 14);
        searchField.setBackground(roundedBackground(COLOR_FIELD, searchRadius, COLOR_BORDER, 1));
        searchField.setPadding(dp(12), dp(11), dp(12), dp(11));
        searchField.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_search, 0, 0, 0);
        searchField.setCompoundDrawablePadding(dp(8));
        searchField.setCompoundDrawableTintList(ColorStateList.valueOf(COLOR_FAINT));
        searchField.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        searchField.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, android.view.KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                    hideKeyboard();
                    return true;
                }
                return false;
            }
        });
        searchField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() > 0 && !CATEGORY_ALL.equals(listCategoryFilter)) {
                    listCategoryFilter = CATEGORY_ALL;
                    updateCategoryFilterButton();
                }
                refreshList();
            }
        });

        if (themeId == 4) {
            searchField.setMinHeight(dp(44));
            addTo(root, searchField, 12);
        } else {
            LinearLayout searchRow = new LinearLayout(this);
            searchRow.setOrientation(LinearLayout.HORIZONTAL);
            searchRow.setGravity(Gravity.CENTER_VERTICAL);
            searchRow.addView(searchField, new LinearLayout.LayoutParams(0, dp(44), 1f));
            Button add = primaryButton(tr("＋ 添加"));
            add.setTextSize(14);
            add.setPadding(0, 0, 0, 0);
            add.setMinHeight(0);
            add.setMinimumHeight(0);
            add.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openAddEntry();
                }
            });
            LinearLayout.LayoutParams addParams = new LinearLayout.LayoutParams(dp(74), dp(44));
            addParams.leftMargin = dp(8);
            searchRow.addView(add, addParams);
            addTo(root, searchRow, 12);
        }

        categoryFilterButton = categorySelectorButton(categoryFilterLabel());
        categoryFilterButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCategoryFilterPicker();
            }
        });
        addTo(root, categoryFilterButton, 10);

        sortOrderButton = categorySelectorButton(tr("排序：", "Sort: ") + sortOrderLabel());
        sortOrderButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSortOrderPicker();
            }
        });
        addTo(root, sortOrderButton, 8);

        if (themeId == 4) {
            FrameLayout listArea = new FrameLayout(this);
            ScrollView scroll = new ScrollView(this);
            scroll.setClipToPadding(false);
            scroll.setPadding(0, 0, 0, dp(84));
            listContainer = new LinearLayout(this);
            listContainer.setOrientation(LinearLayout.VERTICAL);
            scroll.addView(listContainer);
            listArea.addView(scroll, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            ImageButton fab = new ImageButton(this);
            fab.setImageResource(R.drawable.ic_plus);
            fab.setImageTintList(ColorStateList.valueOf(COLOR_ACCENT_TEXT));
            fab.setBackground(roundedBackground(COLOR_ACCENT, 28, 0, 0));
            fab.setPadding(dp(15), dp(15), dp(15), dp(15));
            fab.setContentDescription(tr("添加"));
            fab.setElevation(dp(4));
            fab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openAddEntry();
                }
            });
            FrameLayout.LayoutParams fabParams = new FrameLayout.LayoutParams(dp(56), dp(56),
                    Gravity.BOTTOM | Gravity.END);
            fabParams.bottomMargin = dp(22);
            fabParams.rightMargin = dp(18);
            listArea.addView(fab, fabParams);
            root.addView(listArea, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        } else {
            ScrollView scroll = new ScrollView(this);
            listContainer = new LinearLayout(this);
            listContainer.setOrientation(LinearLayout.VERTICAL);
            scroll.addView(listContainer);
            root.addView(scroll, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        }
        refreshList();
    }

    private void openAddEntry() {
        editingIndex = -1;
        editFromDetail = false;
        editCategory = CATEGORY_ALL.equals(listCategoryFilter)
                ? CATEGORY_OTHER : listCategoryFilter;
        screen = SCREEN_EDIT;
        render();
    }

    private void openDetail(int index) {
        if (index < 0 || index >= entries.size()) {
            return;
        }
        hideKeyboard();
        editingIndex = -1;
        editFromDetail = false;
        detailIndex = index;
        detailRevealPassword = false;
        revealedEntry = null;
        screen = SCREEN_DETAIL;
        render();
    }

    private void renderDetail() {
        if (detailIndex < 0 || detailIndex >= entries.size()) {
            screen = SCREEN_LIST;
            detailIndex = -1;
            detailRevealPassword = false;
            render();
            return;
        }
        final Entry entry = entries.get(detailIndex);

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        Button back = topButton(tr("返回"));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                detailIndex = -1;
                detailRevealPassword = false;
                editFromDetail = false;
                screen = SCREEN_LIST;
                render();
            }
        });
        top.addView(back);
        top.addView(title(tr("详情")), new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Button edit = topButton(tr("编辑"));
        edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editingIndex = detailIndex;
                editFromDetail = true;
                editCategory = normalizeCategory(entry.category);
                detailRevealPassword = false;
                hideKeyboard();
                screen = SCREEN_EDIT;
                render();
            }
        });
        top.addView(edit);
        addTo(root, top, 0);

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        addTo(content, label(tr("分类", "Category")), 12);
        addTo(content, textView(categoryLabel(entry.category), 16, true), 4);

        addTo(content, label(tr("名称", "Name")), 12);
        addTo(content, title(entry.site.isEmpty() ? tr("（未填写名称）", "(No name)") : entry.site), 4);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(16));
        int cardRadius = themeId == 5 ? 22 : (themeId == 6 ? 20
                : (themeId == 3 ? 13 : (themeId == 4 ? 16 : 18)));
        card.setBackground(roundedBackground(COLOR_CARD, cardRadius,
                themeId == 1 ? 0 : COLOR_CARD_BORDER, themeId == 1 ? 0 : 1));
        addTo(content, card, 14);

        addTo(card, label(tr("账号", "Account")), 0);
        TextView accountView = textView(
                entry.user.isEmpty() ? tr("（未填写）") : entry.user, 16, false);
        accountView.setTextColor(entry.user.isEmpty() ? COLOR_MUTED : COLOR_TEXT);
        accountView.setTextIsSelectable(true);
        addTo(card, accountView, 4);

        addTo(card, label(tr("密码")), 16);
        LinearLayout passRow = new LinearLayout(this);
        passRow.setOrientation(LinearLayout.HORIZONTAL);
        passRow.setGravity(Gravity.CENTER_VERTICAL);
        boolean revealed = detailRevealPassword && !entry.pass.isEmpty();
        String shownPassword = entry.pass.isEmpty() ? tr("（空）")
                : (revealed ? entry.pass : "••••••••");
        TextView passView = textView(shownPassword, 16, false);
        passView.setTextColor(entry.pass.isEmpty() ? COLOR_MUTED : COLOR_TEXT);
        if (revealed) {
            passView.setTypeface(Typeface.MONOSPACE);
            passView.setTextIsSelectable(true);
        }
        passRow.addView(passView, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Button view = entryActionButton(revealed ? tr("隐藏") : tr("查看"), 2, true);
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                detailRevealPassword = !detailRevealPassword;
                render();
            }
        });
        passRow.addView(view, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(28)));
        addTo(card, passRow, 4);

        addTo(card, label(tr("备注")), 16);
        boolean noNote = entry.note.isEmpty();
        TextView noteView = textView("", 16, false);
        noteView.setTextColor(noNote ? COLOR_MUTED : COLOR_TEXT);
        noteView.setLineSpacing(0, 1.15f);
        noteView.setText(noNote ? tr("（无备注）") : entry.note);
        if (!noNote) {
            Linkify.addLinks(noteView, Linkify.WEB_URLS);
            noteView.setLinksClickable(true);
            noteView.setMovementMethod(LinkMovementMethod.getInstance());
            noteView.setLinkTextColor(COLOR_ACCENT);
        }
        addTo(card, noteView, 4);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        Button copyUser = entryActionButton(tr("复制账号"), 0, false);
        copyUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyToClipboard(tr("账号"), entry.user);
            }
        });
        Button copyPass = entryActionButton(tr("复制密码"), 0, false);
        copyPass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyToClipboard(tr("密码"), entry.pass);
            }
        });
        Button copyNote = entryActionButton(tr("复制备注"), 0, false);
        copyNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyToClipboard(tr("备注"), entry.note);
            }
        });
        LinearLayout.LayoutParams first = new LinearLayout.LayoutParams(0, dp(38), 1f);
        LinearLayout.LayoutParams second = new LinearLayout.LayoutParams(0, dp(38), 1f);
        second.leftMargin = dp(6);
        LinearLayout.LayoutParams third = new LinearLayout.LayoutParams(0, dp(38), 1f);
        third.leftMargin = dp(6);
        actions.addView(copyUser, first);
        actions.addView(copyPass, second);
        actions.addView(copyNote, third);
        addTo(content, actions, 12);
    }

    private void renderChangePassword() {
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        Button back = topButton(tr("返回"));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                screen = SCREEN_LIST;
                render();
            }
        });
        top.addView(back);
        top.addView(title(tr("更改主密码")), new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        addTo(root, top, 0);

        addTo(root, desc(tr("更改主密码需要先验证当前主密码。新主密码至少 4 位，可使用字母、数字和常见符号，输入时使用应用内键盘并显示强度提示，并输入两次；建议使用至少 12 位的强密码。")), 10);
        addTo(root, label(tr("当前主密码")), 18);
        changeCurrentPw = masterField(tr("当前主密码"));
        changeCurrentPw.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                promptMasterPasswordField(changeCurrentPw, tr("输入当前主密码"), false);
            }
        });
        addTo(root, changeCurrentPw, 2);

        addTo(root, label(tr("新主密码（至少 4 位）")), 14);
        changeNewPw = masterField(tr("新主密码"));
        changeNewPw.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                promptMasterPasswordField(changeNewPw, tr("设置新主密码"), true);
            }
        });
        addTo(root, changeNewPw, 2);

        addTo(root, label(tr("再次输入新主密码")), 14);
        changeConfirmPw = masterField(tr("确认新主密码"));
        changeConfirmPw.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                promptMasterPasswordField(changeConfirmPw, tr("再次输入新主密码"), true);
            }
        });
        addTo(root, changeConfirmPw, 2);

        Button save = primaryButton(tr("保存新密码"));
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeMasterPassword();
            }
        });
        Button cancel = button(tr("取消"));
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                screen = SCREEN_LIST;
                render();
            }
        });
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams left = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        left.rightMargin = dp(6);
        row.addView(save, left);
        row.addView(cancel, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        addTo(root, row, 18);

        if (isFingerprintEnabled()) {
            addTo(root, desc(tr("保存后需要重新验证一次指纹，用于更新指纹解锁绑定。")), 12);
        } else {
            addTo(root, desc(tr("已有加密备份仍然使用旧主密码，请单独保管。")), 12);
        }
    }

    private void changeMasterPassword() {
        if (changeCurrentPw == null || changeNewPw == null || changeConfirmPw == null) {
            return;
        }
        String currentPassword = changeCurrentPw.getText().toString();
        if (currentPassword.isEmpty()) {
            promptMasterPasswordField(changeCurrentPw, tr("输入当前主密码"), false);
            return;
        }
        String newPassword = changeNewPw.getText().toString();
        if (newPassword.isEmpty()) {
            promptMasterPasswordField(changeNewPw, tr("设置新主密码"), true);
            return;
        }
        String confirmPassword = changeConfirmPw.getText().toString();
        if (confirmPassword.isEmpty()) {
            promptMasterPasswordField(changeConfirmPw, tr("再次输入新主密码"), true);
            return;
        }
        int minLength = MIN_MASTER_LENGTH;
        if (newPassword.length() < minLength) {
            toast(tr("新主密码至少 4 位"));
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            toast(tr("两次输入的新主密码不一致"));
            return;
        }
        if (newPassword.equals(currentPassword)) {
            toast(tr("新主密码不能和当前主密码相同"));
            return;
        }
        try {
            byte[] oldBytes = readFile(vaultFile());
            if (decryptVault(oldBytes, currentPassword) == null) {
                toast(tr("当前主密码不正确"));
                return;
            }
        } catch (Exception e) {
            toast(tr("无法读取密码本：") + e.getMessage());
            return;
        }

        SecretKeySpec oldKey = masterKey;
        byte[] oldSalt = kdfSalt;
        int oldIterations = kdfIterations;
        boolean hadFingerprint = isFingerprintEnabled();
        try {
            byte[] newSalt = randomBytes(16);
            SecretKeySpec newKey = deriveKey(newPassword, newSalt, KDF_ITERATIONS);
            masterKey = newKey;
            kdfSalt = newSalt;
            kdfIterations = KDF_ITERATIONS;
            saveVault();
        } catch (Exception e) {
            masterKey = oldKey;
            kdfSalt = oldSalt;
            kdfIterations = oldIterations;
            toast(tr("更改主密码失败：") + e.getMessage());
            return;
        }

        if (hadFingerprint) {
            clearFingerprintEnrollment();
        }
        hideKeyboard();
        screen = SCREEN_LIST;
        editingIndex = -1;
        render();
        toast(hadFingerprint ? tr("主密码已更改，请重新验证指纹") : tr("主密码已更改"));
        if (hadFingerprint) {
            root.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (screen == SCREEN_LIST && masterKey != null && !biometricPromptRunning) {
                        enableFingerprint();
                    }
                }
            }, 450);
        }
    }

    private void showLanguagePicker() {
        final String[] options = {
                tr("简体中文", "Simplified Chinese"),
                "English"
        };
        dialogBuilder()
                .setTitle(tr("选择语言", "Choose language"))
                .setItems(options, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        applyLanguage(which == 0 ? "zh" : "en");
                    }
                })
                .show();
    }

    private void applyLanguage(String code) {
        if (prefs != null) {
            prefs.edit().putString(PREF_LANGUAGE, code).apply();
        }
        L10n.setEnglish("en".equals(code));
        render();
        toast(tr("语言已切换", "Language changed"));
    }

    private void showSettingsMenu() {
        final List<String> options = new ArrayList<>();
        options.add(tr("更改主密码"));
        options.add(tr("切换主题"));
        options.add(tr("语言 / Language", "Language / 语言"));
        options.add(tr("图标和名称"));
        if (isFingerprintSupported()) {
            options.add(isFingerprintEnabled() ? tr("关闭指纹解锁") : tr("启用指纹解锁"));
        }
        options.add(tr("导出本应用备份"));
        options.add(tr("导入本应用备份"));
        options.add(tr("使用说明与安全"));
        options.add(tr("关于"));
        options.add(tr("退出应用"));
        final String[] labels = options.toArray(new String[0]);
        dialogBuilder()
                .setTitle(tr("设置"))
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String action = labels[which];
                        if (tr("更改主密码").equals(action)) {
                            screen = SCREEN_CHANGE;
                            render();
                        } else if (tr("切换主题").equals(action)) {
                            dialog.dismiss();
                            showThemePicker();
                        } else if (tr("语言 / Language", "Language / 语言").equals(action)) {
                            dialog.dismiss();
                            showLanguagePicker();
                        } else if (tr("图标和名称").equals(action)) {
                            dialog.dismiss();
                            showLauncherProfilePicker();
                        } else if (tr("启用指纹解锁").equals(action)) {
                            enableFingerprint();
                        } else if (tr("关闭指纹解锁").equals(action)) {
                            confirmDisableFingerprint();
                        } else if (tr("导出本应用备份").equals(action)) {
                            launchExport();
                        } else if (tr("导入本应用备份").equals(action)) {
                            launchImport();
                        } else if (tr("使用说明与安全").equals(action)) {
                            dialog.dismiss();
                            openHelpScreen();
                        } else if (tr("关于").equals(action)) {
                            dialog.dismiss();
                            showAboutDialog();
                        } else if (tr("退出应用").equals(action)) {
                            dialog.dismiss();
                            exitPasswordBook();
                        }
                    }
                })
                .show();
    }

    private ThemedDialogBuilder dialogBuilder() {
        return new ThemedDialogBuilder();
    }

    private int maxDialogBodyHeight() {
        int screenHeight = getResources().getDisplayMetrics().heightPixels;
        return Math.max(dp(160), Math.min(screenHeight - dp(250),
                (int) (screenHeight * 0.55f)));
    }

    private int blendColor(int from, int to, float ratio) {
        float amount = Math.max(0f, Math.min(1f, ratio));
        float inverse = 1f - amount;
        int r = Math.round(((from >> 16) & 0xFF) * inverse + ((to >> 16) & 0xFF) * amount);
        int g = Math.round(((from >> 8) & 0xFF) * inverse + ((to >> 8) & 0xFF) * amount);
        int b = Math.round((from & 0xFF) * inverse + (to & 0xFF) * amount);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private View dialogHandleView() {
        View handle = new View(this);
        handle.setBackground(roundedBackground(
                blendColor(COLOR_CARD, COLOR_MUTED, 0.35f), 2, 0, 0));
        return handle;
    }

    private class MaxHeightScrollView extends ScrollView {
        private int maxHeightPx;

        MaxHeightScrollView() {
            super(MainActivity.this);
        }

        void setMaxHeightPx(int value) {
            maxHeightPx = value;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int mode = View.MeasureSpec.getMode(heightMeasureSpec);
            if (maxHeightPx > 0 && mode != View.MeasureSpec.EXACTLY) {
                int size = View.MeasureSpec.getSize(heightMeasureSpec);
                int cap = mode == View.MeasureSpec.UNSPECIFIED
                        ? maxHeightPx
                        : Math.min(size, maxHeightPx);
                heightMeasureSpec = View.MeasureSpec.makeMeasureSpec(cap, View.MeasureSpec.AT_MOST);
            }
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        }
    }

    private class ThemedDialog extends Dialog {
        private Button positiveButton;
        private Button negativeButton;
        private Button neutralButton;
        private View sheetCardView;

        ThemedDialog() {
            super(MainActivity.this, android.R.style.Theme_Translucent_NoTitleBar);
            requestWindowFeature(Window.FEATURE_NO_TITLE);
        }

        void configureWindow() {
            Window window = getWindow();
            if (window == null) {
                return;
            }
            window.setBackgroundDrawable(new ColorDrawable(0));
            WindowManager.LayoutParams params = window.getAttributes();
            params.width = WindowManager.LayoutParams.MATCH_PARENT;
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.CENTER;
            params.dimAmount = 0.42f;
            params.windowAnimations = 0;
            params.flags |= WindowManager.LayoutParams.FLAG_DIM_BEHIND;
            window.setAttributes(params);
            window.setWindowAnimations(0);
            syncScreenshotPolicy();
        }

        @Override
        public void show() {
            if (sheetCardView != null) {
                sheetCardView.setAlpha(0f);
                sheetCardView.setTranslationY(dp(64));
            }
            super.show();
            if (isShowing() && !activeDialogs.contains(this)) {
                activeDialogs.add(this);
            }
            syncScreenshotPolicy();
            if (sheetCardView != null) {
                sheetCardView.animate()
                        .alpha(1f)
                        .translationY(0f)
                        .setDuration(220)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
            }
        }

        @Override
        public void dismiss() {
            activeDialogs.remove(this);
            super.dismiss();
        }

        void syncScreenshotPolicy() {
            Window window = getWindow();
            if (window == null) {
                return;
            }
            boolean allowScreenshots = BuildEdition.SPECIAL && themeId == 6;
            if (allowScreenshots) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            } else {
                window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        }

        Button getButton(int which) {
            if (which == AlertDialog.BUTTON_POSITIVE) {
                return positiveButton;
            }
            if (which == AlertDialog.BUTTON_NEGATIVE) {
                return negativeButton;
            }
            if (which == AlertDialog.BUTTON_NEUTRAL) {
                return neutralButton;
            }
            return null;
        }
    }

    private class ThemedDialogBuilder {
        private CharSequence title;
        private int titleIconRes;
        private CharSequence message;
        private View headerView;
        private View contentView;
        private CharSequence[] items;
        private DialogInterface.OnClickListener itemsListener;
        private CharSequence positiveText;
        private CharSequence negativeText;
        private CharSequence neutralText;
        private DialogInterface.OnClickListener positiveListener;
        private DialogInterface.OnClickListener negativeListener;
        private DialogInterface.OnClickListener neutralListener;
        private DialogInterface.OnCancelListener cancelListener;
        private DialogInterface.OnShowListener onShowListener;
        private boolean cancelable = true;

        ThemedDialogBuilder setTitle(CharSequence value) {
            title = value;
            return this;
        }

        ThemedDialogBuilder setTitle(int titleRes) {
            title = MainActivity.this.getText(titleRes);
            return this;
        }

        ThemedDialogBuilder setTitleIcon(int iconRes) {
            titleIconRes = iconRes;
            return this;
        }

        ThemedDialogBuilder setMessage(CharSequence value) {
            message = value;
            return this;
        }

        ThemedDialogBuilder setMessage(int messageRes) {
            message = MainActivity.this.getText(messageRes);
            return this;
        }

        ThemedDialogBuilder setView(View view) {
            contentView = view;
            return this;
        }

        ThemedDialogBuilder setHeaderView(View view) {
            headerView = view;
            return this;
        }

        ThemedDialogBuilder setItems(CharSequence[] values, DialogInterface.OnClickListener listener) {
            items = values;
            itemsListener = listener;
            return this;
        }

        ThemedDialogBuilder setPositiveButton(CharSequence text, DialogInterface.OnClickListener listener) {
            positiveText = text;
            positiveListener = listener;
            return this;
        }

        ThemedDialogBuilder setPositiveButton(int textRes, DialogInterface.OnClickListener listener) {
            return setPositiveButton(MainActivity.this.getText(textRes), listener);
        }

        ThemedDialogBuilder setNegativeButton(CharSequence text, DialogInterface.OnClickListener listener) {
            negativeText = text;
            negativeListener = listener;
            return this;
        }

        ThemedDialogBuilder setNegativeButton(int textRes, DialogInterface.OnClickListener listener) {
            return setNegativeButton(MainActivity.this.getText(textRes), listener);
        }

        ThemedDialogBuilder setNeutralButton(CharSequence text, DialogInterface.OnClickListener listener) {
            neutralText = text;
            neutralListener = listener;
            return this;
        }

        ThemedDialogBuilder setNeutralButton(int textRes, DialogInterface.OnClickListener listener) {
            return setNeutralButton(MainActivity.this.getText(textRes), listener);
        }

        ThemedDialogBuilder setOnCancelListener(DialogInterface.OnCancelListener listener) {
            cancelListener = listener;
            return this;
        }

        ThemedDialogBuilder setOnShowListener(DialogInterface.OnShowListener listener) {
            onShowListener = listener;
            return this;
        }

        ThemedDialogBuilder setCancelable(boolean value) {
            cancelable = value;
            return this;
        }

        ThemedDialog create() {
            final ThemedDialog dialog = new ThemedDialog();
            dialog.setContentView(buildContentView(dialog),
                    new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT));
            dialog.setCancelable(cancelable);
            dialog.setCanceledOnTouchOutside(cancelable);
            if (cancelListener != null) {
                dialog.setOnCancelListener(cancelListener);
            }
            if (onShowListener != null) {
                dialog.setOnShowListener(onShowListener);
            }
            dialog.configureWindow();
            return dialog;
        }

        ThemedDialog show() {
            ThemedDialog dialog = create();
            dialog.show();
            return dialog;
        }

        private int buttonCount() {
            int count = 0;
            if (neutralText != null) {
                count++;
            }
            if (negativeText != null) {
                count++;
            }
            if (positiveText != null) {
                count++;
            }
            return count;
        }

        private View buildContentView(final ThemedDialog dialog) {
            FrameLayout root = new FrameLayout(MainActivity.this);
            root.setPadding(dp(12), dp(16), dp(12), dp(16));

            LinearLayout card = new LinearLayout(MainActivity.this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(18), dp(10), dp(18), dp(16));
            card.setBackground(roundedBackground(COLOR_CARD, 26,
                    blendColor(COLOR_CARD, COLOR_ACCENT, darkTheme ? 0.28f : 0.18f), 1));
            card.setElevation(dp(18));
            dialog.sheetCardView = card;

            View handle = dialogHandleView();
            LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(dp(36), dp(4));
            handleParams.gravity = Gravity.CENTER_HORIZONTAL;
            card.addView(handle, handleParams);

            boolean hasTitle = title != null && title.length() > 0;
            if (hasTitle) {
                LinearLayout titleRow = new LinearLayout(MainActivity.this);
                titleRow.setOrientation(LinearLayout.HORIZONTAL);
                titleRow.setGravity(Gravity.CENTER_VERTICAL);
                TextView titleView = textView("", 21, true);
                titleView.setText(title);
                titleView.setTextColor(COLOR_TEXT);
                titleView.setLineSpacing(0, 1.15f);
                titleRow.addView(titleView, new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                if (titleIconRes != 0) {
                    ImageView titleIcon = new ImageView(MainActivity.this);
                    titleIcon.setImageResource(titleIconRes);
                    titleIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    titleIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                    LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                            dp(28), dp(28));
                    iconParams.leftMargin = dp(8);
                    titleRow.addView(titleIcon, iconParams);
                }
                LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                titleParams.topMargin = dp(14);
                card.addView(titleRow, titleParams);
            }

            boolean hasItems = items != null && items.length > 0;
            boolean hasBody = message != null || hasItems || contentView != null || headerView != null;
            if (hasBody) {
                MaxHeightScrollView scroll = new MaxHeightScrollView();
                scroll.setFillViewport(false);
                scroll.setMaxHeightPx(maxDialogBodyHeight());
                LinearLayout body = new LinearLayout(MainActivity.this);
                body.setOrientation(LinearLayout.VERTICAL);

                if (headerView != null) {
                    LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT);
                    headerParams.topMargin = hasTitle ? dp(10) : 0;
                    body.addView(headerView, headerParams);
                }

                if (message != null) {
                    TextView messageView = new TextView(MainActivity.this);
                    messageView.setId(android.R.id.message);
                    messageView.setText(message);
                    messageView.setTextSize(14);
                    messageView.setTextColor(COLOR_TEXT);
                    messageView.setLineSpacing(0, 1.32f);
                    LinearLayout.LayoutParams messageParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT);
                    messageParams.topMargin = headerView != null
                            ? dp(8) : (hasTitle ? dp(10) : 0);
                    body.addView(messageView, messageParams);
                }

                if (hasItems) {
                    LinearLayout options = new LinearLayout(MainActivity.this);
                    options.setOrientation(LinearLayout.VERTICAL);
                    for (int i = 0; i < items.length; i++) {
                        final int which = i;
                        CharSequence label = items[i] == null ? "" : items[i];
                        LinearLayout option = dialogItemRow(label, dialog, which);
                        LinearLayout.LayoutParams optionParams = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT);
                        optionParams.topMargin = i == 0
                                ? (hasTitle ? dp(12) : 0) : dp(8);
                        options.addView(option, optionParams);
                    }
                    LinearLayout.LayoutParams optionsParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT);
                    if (message != null) {
                        optionsParams.topMargin = dp(8);
                    }
                    body.addView(options, optionsParams);
                }

                if (contentView != null) {
                    LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT);
                    if (message != null || hasItems) {
                        contentParams.topMargin = dp(8);
                    } else if (hasTitle) {
                        contentParams.topMargin = dp(12);
                    }
                    body.addView(contentView, contentParams);
                }

                scroll.addView(body, new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT));
                card.addView(scroll, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
            }

            int count = buttonCount();
            boolean autoCancel = hasItems && count == 0;
            if (autoCancel) {
                count = 1;
            }
            if (count > 0) {
                LinearLayout buttonRow = new LinearLayout(MainActivity.this);
                buttonRow.setOrientation(LinearLayout.HORIZONTAL);
                buttonRow.setGravity(Gravity.CENTER_VERTICAL);
                if (neutralText != null) {
                    addDialogButton(buttonRow, dialog, neutralText, neutralListener,
                            AlertDialog.BUTTON_NEUTRAL, false);
                }
                if (negativeText != null) {
                    addDialogButton(buttonRow, dialog, negativeText, negativeListener,
                            AlertDialog.BUTTON_NEGATIVE, false);
                }
                if (positiveText != null) {
                    addDialogButton(buttonRow, dialog, positiveText, positiveListener,
                            AlertDialog.BUTTON_POSITIVE, true);
                }
                if (autoCancel) {
                    addDialogButton(buttonRow, dialog, tr("取消"), null,
                            AlertDialog.BUTTON_NEGATIVE, false);
                }
                LinearLayout.LayoutParams buttonsParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                buttonsParams.topMargin = dp(14);
                card.addView(buttonRow, buttonsParams);
            }
            root.addView(card, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT));
            return root;
        }

        private void addDialogButton(LinearLayout row, final ThemedDialog dialog,
                                     CharSequence text, final DialogInterface.OnClickListener listener,
                                     final int which, boolean primary) {
            final Button button = dialogPillButton(text, primary);
            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onClick(dialog, which);
                    }
                    dialog.dismiss();
                }
            });
            if (which == AlertDialog.BUTTON_POSITIVE) {
                dialog.positiveButton = button;
            } else if (which == AlertDialog.BUTTON_NEGATIVE) {
                dialog.negativeButton = button;
            } else if (which == AlertDialog.BUTTON_NEUTRAL) {
                dialog.neutralButton = button;
            }
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (row.getChildCount() > 0) {
                params.leftMargin = dp(10);
            }
            row.addView(button, params);
        }

        private LinearLayout dialogItemRow(CharSequence label,
                                           final ThemedDialog dialog, final int which) {
            LinearLayout row = new LinearLayout(MainActivity.this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(14), dp(16), dp(14));
            row.setClickable(true);
            int fill = themeId == 3 ? COLOR_BG : COLOR_CHIP;
            Drawable base = roundedBackground(fill, 16, 0, 0);
            row.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(darkTheme ? 0x33FFFFFF : 0x22000000),
                    base, null));

            TextView labelView = textView(label.toString(), 16, false);
            labelView.setTextColor(COLOR_TEXT);
            row.addView(labelView, new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            TextView arrow = textView("›", 20, false);
            arrow.setGravity(Gravity.CENTER);
            arrow.setTextColor(COLOR_MUTED);
            row.addView(arrow, new LinearLayout.LayoutParams(
                    dp(24), LinearLayout.LayoutParams.WRAP_CONTENT));
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (itemsListener != null) {
                        itemsListener.onClick(dialog, which);
                    }
                    dialog.dismiss();
                }
            });
            return row;
        }

        private Button dialogPillButton(CharSequence text, boolean primary) {
            Button button = new Button(MainActivity.this);
            button.setText(text);
            button.setAllCaps(false);
            button.setTextSize(15);
            button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            button.setTextColor(primary ? COLOR_ACCENT_TEXT : COLOR_MUTED);
            Drawable base;
            if (primary) {
                if (themeId == 5 || themeId == 6) {
                    GradientDrawable gradient = new GradientDrawable(
                            GradientDrawable.Orientation.LEFT_RIGHT,
                            new int[]{COLOR_ACCENT, COLOR_ACCENT_DARK});
                    gradient.setCornerRadius(dp(18));
                    base = gradient;
                } else {
                    base = roundedBackground(COLOR_ACCENT, 18, 0, 0);
                }
            } else {
                base = roundedBackground(themeId == 3 ? COLOR_BG : COLOR_CHIP, 18, 0, 0);
            }
            button.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(darkTheme ? 0x33FFFFFF : 0x22000000),
                    base, null));
            button.setMinWidth(0);
            button.setMinimumWidth(0);
            button.setMinHeight(dp(48));
            button.setMinimumHeight(dp(48));
            button.setPadding(dp(16), dp(13), dp(16), dp(13));
            button.setStateListAnimator(null);
            button.setElevation(0f);
            return button;
        }
    }

    private void showThemePicker() {
        final ImageView preview = new ImageView(this);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setImageResource(themePreviewResource(themeId));

        final TextView[] dots = new TextView[THEME_NAMES.length];
        LinearLayout dotBar = new LinearLayout(this);
        dotBar.setOrientation(LinearLayout.HORIZONTAL);
        dotBar.setGravity(Gravity.CENTER);
        dotBar.setBackground(roundedBackground(0xB3000000, 18, 0, 0));
        dotBar.setPadding(dp(5), dp(4), dp(5), dp(4));
        for (int i = 0; i < dots.length; i++) {
            final TextView dot = textView(String.valueOf(i + 1), 12, true);
            dot.setGravity(Gravity.CENTER);
            dot.setClickable(true);
            dot.setContentDescription(tr("主题 ") + (i + 1) + " " + tr(THEME_NAMES[i]));
            LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dp(26), dp(26));
            dotParams.leftMargin = dp(2);
            dotParams.rightMargin = dp(2);
            dots[i] = dot;
            dotBar.addView(dot, dotParams);
        }
        styleThemeDots(dots, themeId);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(12), dp(4), dp(12), dp(4));

        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(dp(180), dp(400));
        imageParams.gravity = Gravity.CENTER_HORIZONTAL;
        content.addView(preview, imageParams);

        LinearLayout.LayoutParams dotBarParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dotBarParams.gravity = Gravity.CENTER_HORIZONTAL;
        dotBarParams.topMargin = dp(10);
        content.addView(dotBar, dotBarParams);

        ThemedDialogBuilder builder = dialogBuilder();
        builder.setTitle(tr("切换主题"));
        builder.setView(content);
        builder.setPositiveButton(tr("完成"), null);
        final ThemedDialog dialog = builder.create();
        for (int i = 0; i < dots.length; i++) {
            final int id = i + 1;
            dots[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    preview.setImageResource(themePreviewResource(id));
                    styleThemeDots(dots, id);
                    applyThemeFromPicker(id);
                }
            });
        }

        preview.setClickable(true);
        preview.setOnTouchListener(new View.OnTouchListener() {
            private float downX;
            private float downY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    downX = event.getX();
                    downY = event.getY();
                } else if (action == MotionEvent.ACTION_UP) {
                    float dx = event.getX() - downX;
                    float dy = event.getY() - downY;
                    if (Math.abs(dx) >= dp(36) && Math.abs(dx) > Math.abs(dy) * 1.3f) {
                        int next;
                        if (dx < 0) {
                            next = themeId % THEME_NAMES.length + 1;
                        } else {
                            next = themeId == 1 ? THEME_NAMES.length : themeId - 1;
                        }
                        preview.setImageResource(themePreviewResource(next));
                        styleThemeDots(dots, next);
                        applyThemeFromPicker(next);
                    }
                }
                return true;
            }
        });
        dialog.show();
    }

    private void applyThemeFromPicker(int id) {
        applyTheme(id);
        prefs.edit().putInt(PREF_THEME, themeId).apply();
        render();
    }

    private ComponentName launcherComponent(int index) {
        return new ComponentName(this, getPackageName() + "." + LAUNCHER_PROFILE_ALIASES[index]);
    }

    private void resolveLauncherProfile() {
        PackageManager pm = getPackageManager();
        int count = LAUNCHER_PROFILE_ALIASES.length;
        int stored = prefs.getInt(PREF_LAUNCHER_PROFILE, 0);
        if (stored < 0 || stored >= count) {
            stored = 0;
        }
        boolean pending = prefs.getBoolean(PREF_LAUNCHER_PENDING, false);
        if (pending) {
            launcherProfile = stored;
            launcherAliasSwitchPending = !isLauncherProfileApplied(stored);
            if (!launcherAliasSwitchPending) {
                prefs.edit().putBoolean(PREF_LAUNCHER_PENDING, false).apply();
            }
            return;
        }
        int firstEnabled = -1;
        int chosen = -1;
        for (int i = 0; i < count; i++) {
            int state = pm.getComponentEnabledSetting(launcherComponent(i));
            boolean enabled = state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    || (state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && i == 0);
            if (enabled) {
                if (firstEnabled < 0) {
                    firstEnabled = i;
                }
                if (i == stored) {
                    chosen = i;
                }
            }
        }
        if (chosen < 0) {
            chosen = firstEnabled >= 0 ? firstEnabled : 0;
        }
        launcherProfile = chosen;
        prefs.edit().putInt(PREF_LAUNCHER_PROFILE, chosen).apply();
        launcherAliasSwitchPending = !isLauncherProfileApplied(chosen);
        if (launcherAliasSwitchPending) {
            prefs.edit().putBoolean(PREF_LAUNCHER_PENDING, true).apply();
        }
    }

    private boolean isLauncherProfileApplied(int target) {
        PackageManager pm = getPackageManager();
        int count = LAUNCHER_PROFILE_ALIASES.length;
        if (target < 0 || target >= count) {
            return false;
        }
        for (int i = 0; i < count; i++) {
            int state = pm.getComponentEnabledSetting(launcherComponent(i));
            boolean enabled = state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    || (state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && i == 0);
            if (enabled != (i == target)) {
                return false;
            }
        }
        return true;
    }

    private void applyLauncherProfile(int index) {
        if (index < 0 || index >= LAUNCHER_PROFILE_ALIASES.length) {
            return;
        }
        prefs.edit()
                .putInt(PREF_LAUNCHER_PROFILE, index)
                .putBoolean(PREF_LAUNCHER_PENDING, true)
                .apply();
        launcherProfile = index;
        launcherAliasSwitchPending = true;
        toast(tr("已选择：") + localizedString(LAUNCHER_PROFILE_LABELS[index]) + tr("，回到桌面后生效"));
        render();
    }

    private void switchLauncherAliasesAfterLeave() {
        if (!launcherAliasSwitchPending) {
            return;
        }
        launcherAliasSwitchPending = false;
        PackageManager pm = getPackageManager();
        int count = LAUNCHER_PROFILE_ALIASES.length;
        if (isLauncherProfileApplied(launcherProfile)) {
            prefs.edit().putBoolean(PREF_LAUNCHER_PENDING, false).apply();
            return;
        }
        boolean switched = false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                List<PackageManager.ComponentEnabledSetting> settings = new ArrayList<>();
                for (int i = 0; i < count; i++) {
                    settings.add(new PackageManager.ComponentEnabledSetting(
                            launcherComponent(i),
                            i == launcherProfile
                                    ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                                    : PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                            PackageManager.DONT_KILL_APP));
                }
                pm.setComponentEnabledSettings(settings);
                switched = true;
            } catch (RuntimeException ignored) {
                switched = false;
            }
        }
        if (!switched) {
            try {
                pm.setComponentEnabledSetting(launcherComponent(launcherProfile),
                        PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
                for (int i = 0; i < count; i++) {
                    if (i == launcherProfile) {
                        continue;
                    }
                    int state = pm.getComponentEnabledSetting(launcherComponent(i));
                    if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                            || (state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && i == 0)) {
                        pm.setComponentEnabledSetting(launcherComponent(i),
                                PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
                    }
                }
                switched = true;
            } catch (RuntimeException ignored) {
                switched = false;
            }
        }
        prefs.edit().putBoolean(PREF_LAUNCHER_PENDING, !switched).apply();
    }

    private static String tr(String zh) {
        return L10n.tr(zh);
    }

    private static String tr(String zh, String en) {
        return L10n.tr(zh, en);
    }

    private String localizedString(int resId) {
        Configuration config = new Configuration(getResources().getConfiguration());
        config.setLocale(new Locale(L10n.isEnglish() ? "en" : "zh"));
        return createConfigurationContext(config).getString(resId);
    }

    private String appDisplayName() {
        int index = launcherProfile;
        if (index < 0 || index >= LAUNCHER_PROFILE_LABELS.length) {
            index = 0;
        }
        return localizedString(LAUNCHER_PROFILE_LABELS[index]);
    }

    private void showLauncherProfilePicker() {
        final ThemedDialog[] dialogHolder = new ThemedDialog[1];
        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(8), dp(6), dp(8), dp(4));
        content.addView(desc(tr("点一下立即更换桌面图标和名称，以便伪装此程序。")));
        int columns = 4;
        int count = LAUNCHER_PROFILE_ALIASES.length;
        for (int start = 0; start < count; start += columns) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.TOP);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rowParams.topMargin = dp(6);
            content.addView(row, rowParams);
            for (int col = 0; col < columns; col++) {
                int index = start + col;
                if (index >= count) {
                    View spacer = new View(this);
                    row.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));
                    continue;
                }
                final int profileIndex = index;
                boolean selected = profileIndex == launcherProfile;
                LinearLayout tile = new LinearLayout(this);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setGravity(Gravity.CENTER_HORIZONTAL);
                tile.setPadding(dp(3), dp(6), dp(3), dp(5));
                tile.setMinimumHeight(dp(82));
                tile.setBackground(roundedBackground(
                        selected ? COLOR_ACCENT_SOFT : COLOR_CARD, 14,
                        selected ? COLOR_ACCENT : COLOR_CARD_BORDER, 1));
                tile.setContentDescription(localizedString(LAUNCHER_PROFILE_LABELS[profileIndex]));
                ImageView icon = new ImageView(this);
                icon.setImageResource(LAUNCHER_PROFILE_ICONS[profileIndex]);
                icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
                tile.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));
                TextView name = textView(localizedString(LAUNCHER_PROFILE_LABELS[profileIndex]), 12, selected);
                name.setGravity(Gravity.CENTER);
                name.setMaxLines(2);
                name.setTextColor(selected ? COLOR_ACCENT : COLOR_TEXT);
                LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                nameParams.topMargin = dp(3);
                tile.addView(name, nameParams);
                LinearLayout.LayoutParams tileParams = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                tileParams.leftMargin = dp(2);
                tileParams.rightMargin = dp(2);
                row.addView(tile, tileParams);
                tile.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        applyLauncherProfile(profileIndex);
                        if (dialogHolder[0] != null) {
                            dialogHolder[0].dismiss();
                        }
                    }
                });
            }
        }
        scroll.addView(content);
        ThemedDialogBuilder builder = dialogBuilder();
        builder.setTitle(tr("图标和名称"));
        builder.setView(scroll);
        builder.setNegativeButton(tr("取消"), null);
        ThemedDialog dialog = builder.create();
        dialogHolder[0] = dialog;
        dialog.show();
    }

    private int themePreviewResource(int id) {
        if (L10n.isEnglish()) {
            switch (id) {
                case 2:
                    return R.drawable.theme_preview_2_en;
                case 3:
                    return R.drawable.theme_preview_3_en;
                case 4:
                    return R.drawable.theme_preview_4_en;
                case 5:
                    return R.drawable.theme_preview_5_en;
                case 6: {
                    int specialEn = getResources().getIdentifier(
                            "theme_preview_6_en", "drawable", getPackageName());
                    if (specialEn != 0) {
                        return specialEn;
                    }
                    int specialPreview = getResources().getIdentifier(
                            "theme_preview_6", "drawable", getPackageName());
                    return specialPreview != 0 ? specialPreview : R.drawable.theme_preview_3_en;
                }
                default:
                    return R.drawable.theme_preview_1_en;
            }
        }
        switch (id) {
            case 2:
                return R.drawable.theme_preview_2;
            case 3:
                return R.drawable.theme_preview_3;
            case 4:
                return R.drawable.theme_preview_4;
            case 5:
                return R.drawable.theme_preview_5;
            case 6: {
                int specialPreview = getResources().getIdentifier(
                        "theme_preview_6", "drawable", getPackageName());
                return specialPreview != 0 ? specialPreview : R.drawable.theme_preview_3;
            }
            default:
                return R.drawable.theme_preview_1;
        }
    }

    private void styleThemeDots(TextView[] dots, int selectedId) {
        for (int i = 0; i < dots.length; i++) {
            boolean selected = i + 1 == selectedId;
            dots[i].setBackground(roundedBackground(
                    selected ? 0xFFFFFFFF : 0x33FFFFFF, 14, 0, 0));
            dots[i].setTextColor(selected ? 0xFF111827 : 0xFFFFFFFF);
            dots[i].setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        }
    }

    private long daysSinceMet() {
        try {
            LocalDate start = LocalDate.parse(BuildEdition.MEET_DATE);
            long days = ChronoUnit.DAYS.between(start, LocalDate.now()) + 1;
            return Math.max(days, 1);
        } catch (Exception ignored) {
            return 0;
        }
    }

    private String meetDateText() {
        try {
            LocalDate start = LocalDate.parse(BuildEdition.MEET_DATE);
            return start.getYear() + tr("年") + start.getMonthValue() + tr("月") + start.getDayOfMonth() + tr("日");
        } catch (Exception ignored) {
            return BuildEdition.MEET_DATE;
        }
    }

    private void openHelpScreen() {
        if (masterKey == null) {
            return;
        }
        hideKeyboard();
        screen = SCREEN_HELP;
        render();
    }

    private void renderHelp() {
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        Button back = topButton(tr("返回"));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                screen = SCREEN_LIST;
                render();
            }
        });
        top.addView(back);
        top.addView(title(tr("使用说明与安全")), new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        addTo(root, top, 0);

        LinearLayout languageRow = new LinearLayout(this);
        languageRow.setGravity(Gravity.END);
        Button languageButton = topButton(tr("语言 / Language", "Language / 语言"));
        languageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLanguagePicker();
            }
        });
        languageRow.addView(languageButton, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        addTo(root, languageRow, 6);

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, dp(2), 0, dp(24));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        addTo(content, desc(tr("这是一个只在本机保存数据的密码本。记录保存在应用私有目录，不申请网络权限，权限只有指纹认证所需的 USE_BIOMETRIC；没有账号、云同步、广告或统计分析。",
                "This password book stores its data only on this phone. Entries are kept in the app's private storage. The app does not request network access and its only permission is USE_BIOMETRIC for fingerprint authentication; there is no account, cloud sync, ads, or analytics.")), 6);

        addHelpSection(content, tr("安全优势"),
                tr("· 完全离线：不申请网络权限，没有账号、云同步、广告或统计分析。\n")
                + tr("· 强加密：主密码经 PBKDF2-HMAC-SHA256 600,000 次迭代和 16 字节随机盐派生密钥，记录用 AES-256-GCM 加密；每次保存生成新的 12 字节随机 IV。\n")
                + tr("· 保存可靠：保存时先写临时文件并强制写入磁盘，再原子替换；保留 vault.bak，启动时可从完整的 vault.tmp 或 vault.bak 恢复。\n")
                + tr("· 可选指纹：开启后由 Android Keystore 保护主密钥；改主密码、导入备份或升级加密参数后需要重新启用。\n")
                + (BuildEdition.SPECIAL
                ? tr("· 截屏拦截：第 1-5 个主题会拦截系统截屏、录屏和最近任务预览；第 6 个“只为你”专属主题允许截屏，Android 13 及以上仍会隐藏最近任务预览。\n",
                        "· Screenshot blocking: themes 1-5 block system screenshots, screen recordings, and recent-app previews; the 6th “Just for You” theme allows screenshots while recent-app previews stay hidden on Android 13 and above.\n")
                : tr("· 截屏拦截：系统截屏、录屏和最近任务预览不会显示本应用页面内容。\n"))
                + tr("· 前台空闲锁定：在前台连续 5 分钟没有操作会自动锁定，离开应用会立即锁定。\n")
                + tr("· 剪贴板自动清空：复制后 30 秒清空；Android 13 及以上会标记为敏感内容。\n")
                + tr("· 输错等待：连续输错 5 次后开始等待，等待时间递增，状态保存在本机。\n")
                + tr("· 导入保护：导入前显示备份条数和当前条数，二次确认后才覆盖；覆盖前保留 vault.bak。"));

        addHelpSection(content, tr("首页、分类和搜索"),
                tr("打开应用或重新解锁后，首页默认显示“全部分类”。\n",
                        "On opening the app or unlocking again, the home screen defaults to All categories.\n")
                + tr("“分类”下拉框包含：全部分类、APPs、网站、游戏、邮箱、网盘、金融、其他；切换分类不会改变排序。没有分类的旧记录和导入的旧备份归入“其他”。\n",
                        "The Category dropdown contains All categories, APPs, Website, Games, Email, Cloud drive, Finance, and Other. Changing the category does not change the sort order. Entries without a category and older backups without a category field go into Other.\n")
                + tr("搜索只匹配名称，不搜索账号、备注或密码；名称开头匹配优先。开始输入搜索词时，分类自动切回“全部分类”，搜索全部记录；点搜索框本身不会切换分类。清空搜索后仍留在“全部分类”，不恢复搜索前的分类。\n",
                        "Search matches names only; it does not search accounts, notes, or passwords. Name-prefix matches come first. When you start typing a search term, the category switches to All categories and the search covers every entry; tapping the search box itself does not change it. Clearing the query leaves All categories selected and does not restore the previous category.\n")
                + tr("“排序”下拉框包含：时间 ↑（旧的在前）、时间 ↓（新的在前）、名称 ↑（A→Z/拼音升序）、名称 ↓（Z→A/拼音降序）。名称按中文拼音与英文混合排序，忽略大小写、声调和标点。默认时间 ↑，选择会记住。搜索时名称开头匹配仍优先，同一匹配组内按当前排序。",
                        "The Sort dropdown contains Time ↑ (older first), Time ↓ (newer first), Name ↑ (A→Z / Pinyin ascending), and Name ↓ (Z→A / Pinyin descending). Name sorting converts Chinese to Pinyin and compares it with English, ignoring case, tone marks, and punctuation. The default is Time ↑, and the choice is remembered. During search, name-prefix matches still come first, with entries in each match group using the selected sort order."));

        addHelpSection(content, tr("添加、编辑和查看"),
                tr("在主界面点“＋ 添加”，填写分类、名称、账号、密码、备注；名称不能为空，记录密码可以留空。\n",
                        "On the home screen, tap “+ Add” to enter Category, Name, Account, Password, and Note. Name is required; the record password may be empty.\n")
                + tr("新建时分类默认跟随当前筛选；在“全部分类”下新建时默认“其他”。旧记录可在编辑页补设分类。\n",
                        "A new entry defaults to the current category filter; under All categories it defaults to Other. Older entries can be given a category while editing.\n")
                + tr("新建记录的密码框和密码输入面板遮挡密码；编辑已有记录时，密码框和密码输入面板显示明文；主密码和备份口令始终遮挡。\n",
                        "New entries mask the password in the field and password input panel; when editing an existing entry, both show plain text. The master password and backup password remain masked.\n")
                + tr("编辑已有记录时，点按密码框打开应用内键盘；在弹窗里点按密码文字可移动光标，并按光标位置插入或删除字符。\n",
                        "When editing an existing entry, tap the password field to open the in-app keyboard; tap within the password text in the popup to move the cursor and insert or delete characters at the cursor.\n")
                + tr("点一条记录进入详情，可切换显示/隐藏密码，并分别复制账号、密码和备注。",
                        "Tap an entry to open its details. You can show or hide the password and copy the account, password, and note separately."));

        addHelpSection(content, tr("主密码与加密"),
                tr("主密码不会保存在手机里，也不会上传。应用保存的是加密后的记录、随机盐和迭代次数，记录只能在本机用主密码（或已开启的指纹解锁）打开。\n")
                + tr("建议使用至少 12 位、不与其他网站相同的密码。应用允许 4 位及以上；4、5 位等短密码只显示强度提示，容易被猜中。\n")
                + tr("修改主密码需要先验证旧主密码。修改主密码、导入备份或升级加密参数后，之前启用的指纹解锁会自动失效，需要重新启用。"));

        addHelpSection(content, tr("保存、备份和恢复"),
                tr("每次修改记录后，整个密码本会重新加密保存。保存时先写临时文件并强制写入磁盘，再原子替换 vault.json；上一份保存为 vault.bak。启动时如果 vault.json 丢失或损坏，会尝试恢复完整的 vault.tmp 或 vault.bak。\n")
                + tr("设置 → 导出本应用备份：可以用当前主密码导出，也可以另设独立备份口令（至少 4 位，建议 12 位以上）。用独立备份口令导出的文件，在导入后会以该口令作为新的主密码。\n")
                + tr("设置 → 导入本应用备份：验证备份密码后会显示“备份 N 条 / 当前或上次 M 条”，再次确认才覆盖；覆盖前保留 vault.bak。导入文件最大 2MB。\n")
                + tr("导入时如果备份密码与当前主密码相同，会继续使用当前密码本的加密密钥，主密码和指纹解锁都保留；只有备份密码不同时，才会改用备份密码并需要重新启用指纹解锁。\n")
                + tr("锁屏页的“从备份恢复”用于密码本损坏或打不开时。备份文件本身也是加密的，请把备份和密码分开保管。"));

        addHelpSection(content, tr("剪贴板和输错等待"),
                tr("详情页的复制按钮会把内容放入剪贴板，并在 30 秒后自动清空；Android 13 及以上会标记为敏感内容，系统预览不显示具体文字。\n")
                + tr("点“锁定”、点“退出应用”或关闭应用时会立即清空本应用复制的剪贴板。最小化或切到其他 App 时保留 30 秒粘贴窗口，到期后即使应用在后台也会清空。\n")
                + tr("主密码连续输错 5 次后开始等待，等待时间逐步增加到 30、60、120、240、300 秒；解锁成功后清零。等待状态保存在本机，修改系统时间不能缩短同一次开机内的等待。\n")
                + tr("注意：这 30 秒内若又在其他 App 复制了内容，后台定时清空也会一并清掉。"));

        addHelpSection(content, tr("语言、主题和设置"),
                tr("设置菜单包括：更改主密码、切换主题、语言 / Language、图标和名称、启用或关闭指纹解锁、导出本应用备份、导入本应用备份、使用说明与安全、关于、退出应用。\n",
                        "The Settings menu contains Change master password, Change theme, Language / 语言, Icon & name, Enable or disable fingerprint unlock, Export backup, Import backup, Help & Security, About, and Exit app.\n")
                + (BuildEdition.SPECIAL
                ? tr("特别版提供 6 个主题（第 6 个是“只为你”）和 21 组图标名称预设。\n",
                        "The Special Edition provides 6 themes (the 6th is “Just for You”) and 21 launcher icon/name presets.\n")
                : tr("普通版提供 5 个主题和 20 组图标名称预设。\n",
                        "The Standard Edition provides 5 themes and 20 launcher icon/name presets.\n"))
                + tr("“语言 / Language”可以切换简体中文和 English；本页顶部的按钮也能打开语言选择。切换后应用内页面立即刷新并记住选择；桌面图标名称由手机系统语言决定。\n",
                        "Language / 语言 switches between Simplified Chinese and English; the button at the top of this page opens the same chooser. The app refreshes immediately and remembers the choice; launcher labels follow the phone's system language.\n")
                + tr("“关于”页显示版本、作者、日期、当前主题、问题反馈和完整版本记录；逐版更新记录保存在那里。\n",
                        "The About page shows the version, author, date, current theme, feedback email, and the full version history; per-version changes are kept there.\n")
                + tr("关于页版本号、作者两行的右侧居中有一枚放大的小圆猫头像。\n",
                        "On the About page, a larger round cat avatar is vertically centered to the right of the version and author lines.\n")
                + tr("主界面按返回键可以选择退出应用或最小化。",
                        "Press Back on the main screen to choose Exit app or Minimize."));

        addHelpSection(content, tr("注意事项"),
                tr("忘记主密码无法找回或重置，只能使用之前导出的备份；备份密码也需要记住。\n")
                + tr("应用能保护的范围有限。别人拿到已解锁的手机、系统被完全控制或主密码泄露时，加密不能阻止对方查看已解锁的记录。\n")
                + tr("建议给手机设置锁屏，并定期把备份复制到另一台设备。"));
    }

    private void addHelpSection(LinearLayout parent, String heading, String body) {
        TextView headingView = textView(heading, 16, true);
        headingView.setTextColor(COLOR_ACCENT);
        addTo(parent, headingView, 18);
        TextView bodyView = textView(body, 14, false);
        bodyView.setLineSpacing(dp(2), 1.12f);
        addTo(parent, bodyView, 6);
    }

    private String baseVersionHistory(boolean includeLatest) {
        String history = includeLatest
                ? tr("1.6.02：关于页的小圆猫头像改为放在版本号、作者两行的右侧并垂直居中，保持 1.6.01 的放大尺寸；本版先更新普通版，SE 版待同步\n",
                        "1.6.02: The round cat avatar on the About page now sits to the right of the version and author lines, vertically centered, keeping the enlarged size from 1.6.01; this build updates the standard edition first, with the Special Edition to be synced later\n")
                + tr("1.6.01：关于页的小圆猫头像从标题右侧移到作者名字下方居中并放大；本版先更新普通版，SE 版待同步\n",
                        "1.6.01: The round cat avatar on the About page moved from the right of the title to a larger, centered position below the author name; this build updates the standard edition first, with the Special Edition to be synced later\n")
                + tr("1.5.03：修复覆盖导入时备份密码与当前主密码相同也会清除指纹解锁的问题；备份密码相同则保留当前加密密钥和指纹解锁，只有备份密码不同时才需要重新启用指纹；本版先更新普通版，SE 版待同步\n",
                        "1.5.03: Fixed backup import clearing fingerprint unlock even when the backup password matches the current master password; a matching password now keeps the current encryption key and fingerprint unlock, and only a different backup password requires re-enabling fingerprint; this build updates the standard edition first, with the Special Edition to be synced later\n")
                + tr("1.5.02：关于页标题右侧新增一枚小圆猫头像\n",
                        "1.5.02: Added a tiny round cat avatar beside the About title\n")
                + tr("1.5.01：修复编辑已有记录时，密码输入弹窗内无法点按定位光标、无法按光标插入或删除字符的问题；现在在弹窗内点按密码文字可移动光标；本版先更新普通版，SE 版待同步\n",
                        "1.5.01: Fixed the password input dialog when editing an existing entry so the cursor can be placed by tapping and characters can be inserted or deleted at the cursor; this build updates the standard edition first, with the Special Edition to be synced later\n")
                + tr("1.4.11：排序当前显示和下拉选项补充括号说明：时间 ↑（旧的在前）、时间 ↓（新的在前）、名称 ↑（A→Z/拼音升序）、名称 ↓（Z→A/拼音降序）\n",
                        "1.4.11: The current sort display and dropdown options now include parenthetical explanations: Time ↑ (oldest first), Time ↓ (newest first), Name ↑ (A→Z / Pinyin ascending), and Name ↓ (Z→A / Pinyin descending)\n")
                + tr("1.4.10：重写应用内“使用说明与安全”，补充分类、全局搜索、时间/名称排序、编辑已有记录密码显示、设置入口、主题和版本记录说明；本版先更新普通版，SE 版待同步\n",
                        "1.4.10: Rewrote the in-app Help & Security page with categories, global search, time/name sorting, password visibility while editing, settings, themes, and version history details; this build updates the standard edition first, with the Special Edition to be synced later\n")
                + tr("1.4.09：分类名“APPS”改为“APPs”（APP 大写、s 小写）；本版先更新普通版，SE 版待同步\n",
                        "1.4.09: The category label changed from “APPS” to “APPs” (uppercase APP with lowercase s); this build updates the standard edition first, with the Special Edition to be synced later\n")
                + tr("1.4.08：排序新增“名称 ↑ / 名称 ↓”，名称按中文拼音与英文混合排序；本版先更新普通版，SE 版待同步\n",
                        "1.4.08: Added “Name ↑ / Name ↓” sorting; names use mixed Chinese Pinyin and English collation; this build updates the standard edition first, with the Special Edition to be synced later\n")
                + tr("1.4.07：排序名称改为“时间 ↑ / 时间 ↓”，按钮、下拉选项和说明同步；本版先更新普通版，SE 版待同步\n",
                        "1.4.07: Sort labels now use “Time ↑ / Time ↓” consistently in the button, picker, and help text; this build updates the standard edition first, with the Special Edition to be synced later\n")
                + tr("1.4.06：分类“手机 App”改名“APPS”；首页增加排序下拉，可选择新添加在最上或最后；本版先更新普通版，SE 版待同步\n",
                        "1.4.06: Renamed the Mobile app category to APPS; added a home-screen sort dropdown for newest-first or oldest-first order; this build updates the standard edition first, with the Special Edition to be synced later\n")
                + tr("1.4.05：编辑已有记录时，密码框和密码输入面板改为明文显示；新建记录仍遮挡；本版先更新普通版，SE 版待同步\n",
                        "1.4.05: When editing an existing entry, the password field and password input panel now show plain text; new entries stay masked; this build updates the standard edition first, with the Special Edition to be synced later\n")
                + tr("1.4.04：新建、编辑和详情页的“账号 / 邮箱”标签改为“账号”；本版先更新普通版，SE 版待同步\n",
                        "1.4.04: The “Account / email” label in add, edit, and detail screens is now “Account”; this build updates the standard edition first, with the Special Edition to be synced later\n")
                + tr("1.4.03：新增“金融”分类；本版先更新普通版，SE 版待同步\n",
                        "1.4.03: Added the Finance category; this build updates the standard edition first, with the Special Edition to be synced later\n")
                + tr("1.4.02：新建、编辑和详情页的名称字段标签统一改为“名称”，列表空名称和搜索提示同步；本版先更新普通版\n",
                        "1.4.02: The name field label is now “Name” in add, edit, and detail screens; the empty-name and search hints were updated; this build updates the standard edition first\n")
                + tr("1.4.01：新增密码分类（手机 App、网站、游戏、邮箱、网盘、其他）；首页可按分类筛选，新建和编辑密码时可选择分类，旧记录归入“其他”\n",
                        "1.4.01: Added password categories (Mobile app, Website, Games, Email, Cloud drive, Other); filter by category on the home screen and choose a category when adding or editing; older entries are sorted into Other\n")
                + tr("1.3.05：版本号显示改为 1.3.x 规则：中间位只在当天实际发版时加 1，没更新不占号；当天小版本从 .01 起；功能与上一版相同\n",
                        "1.3.05: Version numbering switched to the 1.3.x scheme: the middle number advances only on days with an actual release, and daily builds start at .01; no functional changes\n")
                + tr("1.03.05：普通版应用名改为“密码本”；特别版“图标和名称”里的原名称入口同步改为“密码本”\n",
                        "1.03.05: Standard edition renamed to Password Book; the Special Edition's original-name launcher entry is now also Password Book\n")
                + tr("1.03.04：按随手记的风格重做应用内弹窗：顶部拖动条、主题色圆角卡片、带箭头的圆角列表项、胶囊形按钮和展开动画\n",
                        "1.03.04: Redesigned in-app dialogs in the style of Shou Sui Ji: drag handle, theme-colored rounded card, arrow list rows, pill buttons, and an open animation\n")
                + tr("1.03.03：全部应用内弹窗改为跟随当前主题的自定义弹窗；退出、设置、主题、关于、输入密码等弹窗统一风格\n",
                        "1.03.03: All in-app dialogs now use custom dialogs that follow the current theme; exit, settings, theme, about, password input, and other dialogs now share one style\n")
                + tr("1.03.02：关于页去掉与使用说明重复的安全摘要和“使用说明与安全”按钮，保留版本、日期、主题、反馈和版本记录；特别版补上普通版更新记录\n",
                        "1.03.02: About no longer duplicates the Help page; it keeps the version, date, theme, feedback, and update history; the Special Edition now also shows base version history\n")
                : "";
        return history
                + tr("1.03.01：更换应用图标\n",
                        "1.03.01: Updated app icon\n")
                + tr("1.02.13：支持中文 / English 界面切换；设置和使用说明页都可以切换语言；应用名称、主题预览和说明同步支持英文\n",
                        "1.02.13: Chinese / English UI switch; Settings and Help both provide a language entry; English app name, theme previews, and documentation\n")
                + tr("1.02.12：启用截屏/录屏拦截；前台连续 5 分钟无操作自动锁定；使用说明同步更新\n")
                + tr("1.02.11：新增“使用说明与安全”页面，设置和关于里都有入口；补充使用指南与加密说明\n")
                + tr("1.02.10：按独立审查修复：vault 原子写入并保留 .bak/启动恢复；剪贴板退出/销毁同步清空；退避改用单调时钟；锁屏页可恢复备份；导入前显示条数并二次确认、限制备份文件大小；删除失败回滚；主界面不再导出、移除普通版未用别名\n")
                + tr("1.02.09：搜索只匹配标题（网站/应用名），不再搜索账号、邮箱、备注或密码；标题开头匹配优先显示\n")
                + tr("1.02.08：搜索时站点/账号前缀匹配优先排序，单个字母也能把对应记录排到前面；搜索时显示匹配数量；搜索键盘增加搜索键\n")
                + tr("1.02.07：关于页增加问题反馈邮箱链接\n")
                + tr("1.02.06：主密码和独立备份口令改为至少 4 位，4 位及以上任意长度可设；4 位、5 位等弱密码只提示强度弱，不足 4 位提示太短并拒绝\n")
                + tr("1.02.05：导出备份可选择独立备份口令（至少 12 位，导入后成为主密码）；主密码连续输错 5 次开始退避；设置主密码和备份口令时显示强度提示；内置键盘记住上次模式\n")
                + tr("1.02.04：主界面返回键改为弹出退出/最小化/取消选择；最小化会锁定密码本并保留在后台；设置和锁屏页的退出按钮仍直接退出\n")
                + tr("1.02.03：主界面返回键和设置菜单可直接退出应用；锁屏页增加退出按钮；Android 13+ 剪贴板敏感标记；移除旧 .bk/表格导入和诊断死代码\n")
                + tr("1.02.02：PBKDF2 迭代提升到 600,000 次，旧密码本和旧备份识别原迭代次数并在主密码解锁后自动迁移；升级会清除旧指纹绑定，需要重新启用指纹解锁\n")
                + tr("1.02.01：版本号改为 1.02.01 格式（1.02 + 当天第 01 个版本）；主密码支持字母、数字和常见符号，最少 12 位；主密码、导入备份密码和记录密码改用应用内键盘\n")
                + tr("1.02 Build 7：主题入口统一为“切换主题”；特别版默认主题改为第一个\n")
                + tr("1.02 Build 6：恢复普通版外观\n")
                + tr("1.02 Build 5：补回旧版本功能记录\n")
                + tr("1.02 Build 4：移除两个遗留导入入口\n")
                + tr("1.02 Build 3：作者改为 xingxi by DSH Go\n")
                + tr("1.02 Build 2：关于页增加作者 xingxi 和日期\n")
                + tr("1.02 Build 1：改为每日版本号规则；当天 Build 号递增，次日主版本递增；清理旧版 APK 和调试日志\n")
                + tr("\n旧版本记录：\n")
                + tr("1.07 Build 27：备注中的网址可点击并用浏览器打开；详情新增复制备注\n")
                + tr("1.07 Build 26：点记录卡片进入只读详情，备注完整显示；编辑改在详情页内\n")
                + tr("1.07 Build 24：图标和名称在离开应用后才切换；加入本地诊断日志\n")
                + tr("1.07 Build 23：移除快捷方式入口，图标名称只保留 20 组预设\n")
                + tr("1.07 Build 22：切换伪装图标不再打断当前界面\n")
                + tr("1.07 Build 21：支持更换桌面图标和名称（20 组预设）\n")
                + tr("1.07 Build 20：主题选择支持点数字或左右滑动切换\n")
                + tr("1.07 Build 19：主题选择标题居中缩短，数字点移到预览下方，整体更紧凑\n")
                + tr("1.07 Build 15：主题选择增加预览图和 1-5 数字切换\n")
                + tr("1.07 Build 13：五种主题与切换\n")
                + tr("1.07 Build 12：关于、更改主密码、界面整理\n")
                + tr("1.07 Build 11：修复输入密码时崩溃\n")
                + tr("1.07 Build 10：修正星号遮挡\n")
                + tr("1.07 Build 9：首次星号遮挡\n")
                + tr("1.06：修复指纹开关\n")
                + tr("1.05：空白锁屏、大数字键盘、自动指纹\n")
                + tr("1.04：应用改名\n")
                + tr("1.03：指纹解锁、数字键盘\n")
                + tr("1.02：查看/隐藏密码\n")
                + tr("1.01：移除自动生成密码\n")
                + tr("1.00：初始版");
    }

    private void showAboutDialog() {
        String versionName = "1.6.02";
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            if (info.versionName != null) {
                versionName = info.versionName;
            }
        } catch (Exception ignored) {
        }
        String versionLine = BuildEdition.SPECIAL
                ? tr("版本：") + versionName + specialLabelVersionSuffix()
                : tr("版本：") + versionName;
        String specialIntro = "";
        if (specialThemeActive()) {
            specialIntro = tr("送给：") + specialNameText() + "\n"
                    + tr("认识于：") + meetDateText() + "\n"
                    + tr("今天是认识你的第 ") + daysSinceMet() + tr(" 天\n")
                    + tr("这一版，只为你。\n");
        }
        String specialRecord = BuildEdition.SPECIAL
                ? tr("1.6.02（专属主题可截屏版）：同步普通版 1.6.02 的头像排版：64dp 专属黑猫头像放在版本号、作者两行右侧并垂直居中；与普通版同步\n",
                        "1.6.02 (Exclusive Theme Screenshot Version): synced with Standard Edition 1.6.02's avatar layout: the 64dp exclusive black-cat avatar sits to the right of the version and author lines, vertically centered; synced with the standard edition\n")
                + tr("1.5.03（专属主题可截屏版）：同步普通版 1.5.03 的指纹修复：备份密码与当前主密码相同时，导入后保留当前加密密钥和指纹解锁；本版保留专属黑猫头像与 SE 专属内容，与普通版同步\n",
                        "1.5.03 (Exclusive Theme Screenshot Version): synced with Standard Edition 1.5.03's fingerprint fix: when the backup password matches the current master password, import keeps the current encryption key and fingerprint unlock; this edition keeps its exclusive black-cat avatar and SE-exclusive content, synced with the standard edition\n")
                + tr("1.5.02（专属主题可截屏版）：同步普通版 1.5.02，在关于页标题右侧加入小圆猫头像；本版使用专属黑猫头像\n",
                        "1.5.02 (Exclusive Theme Screenshot Version): synced with Standard Edition 1.5.02 and added a tiny round cat avatar beside the About title; this edition uses its own black-cat avatar\n")
                + tr("1.5.01（专属主题可截屏版）：同步普通版 1.5.01 的密码编辑修复：编辑已有记录时，可在密码弹窗内点按密码文字定位光标，应用内键盘按光标位置插入或删除字符；与普通版同步\n",
                        "1.5.01 (Exclusive Theme Screenshot Version): synced with Standard Edition 1.5.01's password-editing fix: when editing an existing entry, tap within the password text in the popup to place the cursor, and the in-app keyboard inserts or deletes characters at the cursor; synced with the standard edition\n")
                + tr("1.4.11（专属主题可截屏版）：排序当前显示和下拉选项补充括号说明：时间 ↑（旧的在前）、时间 ↓（新的在前）、名称 ↑（A→Z/拼音升序）、名称 ↓（Z→A/拼音降序）；与普通版同步\n",
                        "1.4.11 (Exclusive Theme Screenshot Version): the current sort display and dropdown options now include parenthetical explanations: Time ↑ (oldest first), Time ↓ (newest first), Name ↑ (A→Z / Pinyin ascending), and Name ↓ (Z→A / Pinyin descending); synced with the standard edition\n")
                + tr("1.4.10（专属主题可截屏版）：同步普通版 1.4.01–1.4.10：新增分类和分类筛选（APPs、网站、游戏、邮箱、网盘、金融、其他）；搜索改为全局并自动切回全部分类；字段改为“名称”“账号”；编辑已有记录时密码显示明文；增加“时间 ↑/时间 ↓、名称 ↑/名称 ↓”排序；应用内使用说明和版本记录同步；保留第 6 个“只为你”主题、专属截屏规则和专属版内容\n",
                        "1.4.10 (Exclusive Theme Screenshot Version): synced with Standard Edition 1.4.01–1.4.10: added categories and category filtering (APPs, Website, Games, Email, Cloud drive, Finance, Other); search is global and switches back to All categories; fields are now Name and Account; existing-entry passwords show in plain text while editing; added Time ↑/↓ and Name ↑/↓ sorting; updated the in-app Help and version history; the 6th “Just for You” theme, exclusive screenshot rule, and Special content remain\n")
                + tr("1.4.01（专属主题可截屏版）：新增密码分类（手机 App、网站、游戏、邮箱、网盘、其他）；首页筛选、新建和编辑时选分类；与普通版同步\n",
                        "1.4.01 (Exclusive Theme Screenshot Version): added password categories (Mobile app, Website, Games, Email, Cloud drive, Other); filter on the home screen and choose a category when adding or editing; synced with the standard edition\n")
                + tr("1.3.05（专属主题可截屏版）：版本号显示改为 1.3.x 规则：中间位按实际更新日递增，没更新不占号；功能与上一版相同\n",
                        "1.3.05 (Exclusive Theme Screenshot Version): version numbering switched to the 1.3.x scheme: the middle number advances on actual update days only; no functional changes\n")
                + tr("1.03.05（专属主题可截屏版）：图标和名称里的原名称入口改为“密码本”；与普通版改名同步\n",
                        "1.03.05 (Exclusive Theme Screenshot Version): the original-name entry in icon and name now also reads Password Book; synced with the standard edition rename\n")
                + tr("1.03.04（专属主题可截屏版）：应用内弹窗按随手记风格改成圆角面板、拖动条、箭头列表项、胶囊按钮和展开动画；与普通版同步\n",
                        "1.03.04 (Exclusive Theme Screenshot Version): in-app dialogs redesigned in the Shou Sui Ji style with a rounded card, drag handle, arrow list rows, pill buttons, and an open animation; synced with the standard edition\n")
                + tr("1.03.03（专属主题可截屏版）：全部应用内弹窗改用跟随当前主题的自定义圆角弹窗；与普通版同步\n",
                        "1.03.03 (Exclusive Theme Screenshot Version): all in-app dialogs now use custom rounded dialogs that follow the current theme; synced with the standard edition\n")
                + tr("1.03.02（专属主题可截屏版）：关于页去掉与使用说明重复的安全摘要和“使用说明与安全”按钮，保留版本、日期、主题、反馈和更新记录，并补上普通版更新记录\n",
                        "1.03.02 (Exclusive Theme Screenshot Version): About no longer repeats the Help content; it keeps the version, date, theme, feedback, and update history, and now also shows base version history\n")
                + tr("1.03.01（专属主题可截屏版）：更名为“密码本 SE”，启用新专属图标；第 6 个“只为你”专属主题允许截屏，Android 13 及以上仍隐藏最近任务预览；第 1-5 个主题继续拦截截屏；功能与安全机制沿用普通版 1.03.01；支持中英文；保留专属版专属主题、纪念日等专属内容\n",
                        "1.03.01 (Exclusive Theme Screenshot Version): renamed to “Password Book SE” and switched to the new exclusive icon; the 6th “Just for You” theme allows screenshots while recent-app previews stay hidden on Android 13 and above; themes 1-5 still block screenshots; features and security follow 1.03.01; Chinese and English UI; Special-exclusive theme, anniversary, and other exclusive content retained\n")
                + tr("1.02.13 特别版 6：升级到与普通版 1.02.13 相同的功能和安全级别，支持中英文；保留专属版专属主题、名称和纪念日\n",
                        "1.02.13 Special Edition 6: same features and security level as 1.02.13; Chinese and English UI; Special-exclusive theme, name, and anniversary retained\n")
                + tr("1.02 特别版 5：专属版专属主题、名称和纪念日\n",
                        "1.02 Special Edition 5: Special-exclusive theme, name, and anniversary\n")
                : "";
        String message = tr("日期：") + APP_BUILD_DATE + "\n"
                + specialIntro + "\n"
                + tr("当前主题：") + tr(THEME_NAMES[themeId - 1]) + "\n"
                + tr("问题反馈：") + FEEDBACK_EMAIL + "\n\n"
                + tr("版本记录：\n")
                + specialRecord
                + (BuildEdition.SPECIAL
                ? tr("基础版本更新记录：\n", "Base version history:\n")
                : "")
                + baseVersionHistory(!BuildEdition.SPECIAL);
        SpannableStringBuilder messageSpan = new SpannableStringBuilder(message);
        int feedbackStart = message.indexOf(FEEDBACK_EMAIL);
        if (feedbackStart >= 0) {
            messageSpan.setSpan(new ClickableSpan() {
                @Override
                public void onClick(View widget) {
                    openFeedbackEmail();
                }

                @Override
                public void updateDrawState(TextPaint ds) {
                    super.updateDrawState(ds);
                    ds.setColor(COLOR_ACCENT);
                    ds.setUnderlineText(true);
                }
            }, feedbackStart, feedbackStart + FEEDBACK_EMAIL.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        LinearLayout aboutHeader = new LinearLayout(this);
        aboutHeader.setOrientation(LinearLayout.HORIZONTAL);
        aboutHeader.setGravity(Gravity.CENTER_VERTICAL);
        TextView aboutMeta = new TextView(this);
        aboutMeta.setText(versionLine + "\n" + tr("作者：") + APP_AUTHOR);
        aboutMeta.setTextSize(14);
        aboutMeta.setTextColor(COLOR_TEXT);
        aboutMeta.setLineSpacing(0, 1.32f);
        aboutHeader.addView(aboutMeta, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        ImageView aboutCat = new ImageView(this);
        aboutCat.setImageResource(BuildEdition.SPECIAL
                ? R.drawable.cat_about_se : R.drawable.cat_about);
        aboutCat.setScaleType(ImageView.ScaleType.FIT_CENTER);
        aboutCat.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams aboutCatParams = new LinearLayout.LayoutParams(dp(64), dp(64));
        aboutCatParams.leftMargin = dp(12);
        aboutHeader.addView(aboutCat, aboutCatParams);
        ThemedDialogBuilder aboutBuilder = dialogBuilder()
                .setTitle(appDisplayName())
                .setHeaderView(aboutHeader)
                .setMessage(messageSpan)
                .setPositiveButton(tr("知道了"), null);
        ThemedDialog dialog = aboutBuilder.create();
        dialog.show();
        TextView messageView = dialog.findViewById(android.R.id.message);
        if (messageView != null) {
            messageView.setMovementMethod(LinkMovementMethod.getInstance());
        }
    }

    private void openFeedbackEmail() {
        try {
            startActivity(new Intent(Intent.ACTION_SENDTO,
                    Uri.parse("mailto:" + FEEDBACK_EMAIL)));
        } catch (Exception e) {
            toast(tr("没有可用的邮件应用"));
        }
    }

    private void refreshList() {
        if (listContainer == null) {
            return;
        }
        listContainer.removeAllViews();
        String query = searchField == null
                ? ""
                : searchField.getText().toString().trim().toLowerCase(Locale.ROOT);
        boolean allCategories = CATEGORY_ALL.equals(listCategoryFilter);
        boolean filtering = !allCategories || !query.isEmpty();
        int[] scores = new int[entries.size()];
        for (int i = 0; i < entries.size(); i++) {
            if (!allCategories
                    && !listCategoryFilter.equals(entries.get(i).category)) {
                scores[i] = -1;
            } else {
                scores[i] = searchScore(entries.get(i), query);
            }
        }
        int shown = 0;
        List<Integer> orderedEntries = sortedEntryOrder();
        for (int pass = 0; pass < 2; pass++) {
            for (int i : orderedEntries) {
                if (scores[i] != pass) {
                    continue;
                }
                addEntryView(i);
                shown++;
            }
        }
        if (shown == 0) {
            String emptyText;
            if (entries.isEmpty()) {
                emptyText = tr("还没有记录");
            } else if (query.isEmpty() && !allCategories) {
                emptyText = tr("这个分类还没有记录", "No entries in this category yet");
            } else {
                emptyText = tr("没有匹配的记录");
            }
            if (specialThemeActive()) {
                if (entries.isEmpty()) {
                    emptyText = tr("这里还空着，慢慢来。");
                } else if (query.isEmpty() && !allCategories) {
                    emptyText = tr("这个分类还空着。", "This category is still empty.");
                } else {
                    emptyText = tr("没找到，换个词再试试。");
                }
            }
            TextView empty = desc(emptyText);
            empty.setGravity(Gravity.CENTER);
            addTo(listContainer, empty, 50);
        }
        if (listCountView != null) {
            if (specialThemeActive()) {
                String countText = (L10n.isEnglish()
                        ? "Day " + daysSinceMet() + " of knowing you · "
                        : tr("认识你的第 ") + daysSinceMet() + tr(" 天 · "))
                        + entryCountText(entries.size());
                if (filtering) {
                    countText = (L10n.isEnglish() ? "Found " : tr("找到 "))
                            + foundEntryCountText(shown) + " · " + countText;
                }
                listCountView.setText(countText);
            } else if (!filtering) {
                listCountView.setText(entryCountText(entries.size()));
            } else {
                listCountView.setText(foundCountText(shown, entries.size()));
            }
        }
    }

    private int searchScore(Entry entry, String query) {
        if (query == null || query.isEmpty()) {
            return 0;
        }
        String site = entry.site == null ? "" : entry.site.toLowerCase(Locale.ROOT);
        if (!site.contains(query)) {
            return -1;
        }
        return site.startsWith(query) ? 0 : 1;
    }

    private String entryCountText(int count) {
        if (L10n.isEnglish()) {
            return count + (count == 1 ? " entry" : " entries");
        }
        return count + tr(" 条记录");
    }

    private String foundEntryCountText(int count) {
        if (L10n.isEnglish()) {
            return count + (count == 1 ? " entry" : " entries");
        }
        return count + tr(" 条", " entries");
    }

    private String foundCountText(int shown, int total) {
        if (L10n.isEnglish()) {
            return "Found " + foundEntryCountText(shown) + " (of " + total + " total)";
        }
        return tr("找到 ") + shown + tr(" 条（共 ") + total + tr(" 条）");
    }

    private void addEntryView(final int index) {
        final Entry entry = entries.get(index);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        int cardRadius = themeId == 5 ? 22 : (themeId == 6 ? 20
                : (themeId == 3 ? 13 : (themeId == 4 ? 16 : 18)));
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackground(roundedBackground(COLOR_CARD, cardRadius,
                themeId == 1 ? 0 : COLOR_CARD_BORDER, themeId == 1 ? 0 : 1));
        card.setElevation(themeId == 3 || themeId == 4 ? 0 : dp(1));
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDetail(index);
            }
        });
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = dp(themeId == 3 ? 12 : 10);
        listContainer.addView(card, cardParams);

        String displaySite = entry.site.isEmpty()
                ? tr("（未填写名称）", "(No name)") : entry.site;
        LinearLayout titleBlock = new LinearLayout(this);
        titleBlock.setOrientation(LinearLayout.VERTICAL);
        TextView siteView = textView(displaySite, themeId == 3 || themeId == 4 ? 18 : 17, true);
        addTo(titleBlock, siteView, 0);
        if (!entry.user.isEmpty()) {
            TextView user = textView(entry.user, 13, false);
            user.setTextColor(COLOR_MUTED);
            addTo(titleBlock, user, 2);
        }
        if (!entry.note.isEmpty()) {
            TextView note = textView(entry.note, 11, false);
            note.setTextColor(COLOR_FAINT);
            note.setSingleLine(true);
            note.setEllipsize(android.text.TextUtils.TruncateAt.END);
            addTo(titleBlock, note, 1);
        }

        if (themeId == 4) {
            card.addView(titleBlock);
        } else {
            LinearLayout header = new LinearLayout(this);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.TOP);
            if (themeId == 3) {
                TextView indexView = textView(String.format(Locale.ROOT, "%02d", index + 1), 15, true);
                indexView.setTextColor(COLOR_ACCENT);
                LinearLayout.LayoutParams indexParams = new LinearLayout.LayoutParams(
                        dp(32), LinearLayout.LayoutParams.WRAP_CONTENT);
                indexParams.rightMargin = dp(6);
                header.addView(indexView, indexParams);
            } else {
                String initial = "?";
                String trimmed = entry.site.trim();
                if (!trimmed.isEmpty()) {
                    initial = new String(Character.toChars(trimmed.codePointAt(0))).toUpperCase(Locale.ROOT);
                }
                TextView avatar = textView(initial, 18, true);
                avatar.setGravity(Gravity.CENTER);
                avatar.setTextColor(avatarForeground(index));
                avatar.setBackground(roundedBackground(
                        avatarBackground(index), themeId == 5 ? 14 : 21, 0, 0));
                LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(dp(42), dp(42));
                avatarParams.rightMargin = dp(12);
                header.addView(avatar, avatarParams);
            }
            header.addView(titleBlock, new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            card.addView(header);
        }

        View divider = new View(this);
        divider.setBackgroundColor(COLOR_DIVIDER);
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        dividerParams.topMargin = dp(10);
        card.addView(divider, dividerParams);

        final boolean revealed = revealedEntry == entry;
        LinearLayout passRow = new LinearLayout(this);
        passRow.setOrientation(LinearLayout.HORIZONTAL);
        passRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView passLabel = textView(tr("密码"), 11, false);
        passLabel.setTextColor(COLOR_MUTED);
        passRow.addView(passLabel);
        String shownPassword = entry.pass.isEmpty() ? tr("（空）") : (revealed ? entry.pass : "••••••••");
        TextView passText = textView(shownPassword, 14, false);
        passText.setTextColor(entry.pass.isEmpty() ? COLOR_MUTED : COLOR_TEXT);
        if (revealed) {
            passText.setTypeface(Typeface.MONOSPACE);
            passText.setTextIsSelectable(true);
        }
        LinearLayout.LayoutParams passParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        passParams.leftMargin = dp(10);
        passRow.addView(passText, passParams);
        Button view = entryActionButton(revealed ? tr("隐藏") : tr("查看"), 2, true);
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                revealedEntry = (revealedEntry == entry) ? null : entry;
                refreshList();
            }
        });
        passRow.addView(view, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(26)));
        LinearLayout.LayoutParams passRowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        passRowParams.topMargin = dp(10);
        card.addView(passRow, passRowParams);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        Button copyUser = entryActionButton(tr("复制账号"), 0, false);
        copyUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyToClipboard(tr("账号"), entries.get(index).user);
            }
        });
        Button copyPass = entryActionButton(tr("复制密码"), 1, false);
        copyPass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyToClipboard(tr("密码"), entries.get(index).pass);
            }
        });
        Button detail = entryActionButton(tr("详情"), 0, false);
        detail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDetail(index);
            }
        });
        LinearLayout.LayoutParams first = new LinearLayout.LayoutParams(0, dp(34), 1f);
        LinearLayout.LayoutParams second = new LinearLayout.LayoutParams(0, dp(34), 1f);
        second.leftMargin = dp(6);
        LinearLayout.LayoutParams third = new LinearLayout.LayoutParams(0, dp(34), 1f);
        third.leftMargin = dp(6);
        row.addView(copyUser, first);
        row.addView(copyPass, second);
        row.addView(detail, third);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = dp(8);
        card.addView(row, rowParams);
    }

    private ImageButton listIconButton(int drawableRes, String description) {
        ImageButton button = new ImageButton(this);
        button.setImageResource(drawableRes);
        button.setImageTintList(ColorStateList.valueOf(COLOR_CONTROL_TEXT));
        button.setBackground(roundedBackground(COLOR_ACCENT_SOFT, 18, 0, 0));
        button.setPadding(dp(6), dp(6), dp(6), dp(6));
        button.setContentDescription(description);
        return button;
    }

    private Button listChipButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(12);
        button.setTextColor(COLOR_CHIP_TEXT);
        if (themeId == 3) {
            button.setBackground(roundedBackground(COLOR_CARD, 15, COLOR_BORDER, 1));
        } else {
            button.setBackground(roundedBackground(COLOR_CHIP, 15, 0, 0));
        }
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setMinHeight(dp(30));
        button.setMinimumHeight(dp(30));
        button.setPadding(dp(11), dp(5), dp(11), dp(5));
        return button;
    }

    private Button categorySelectorButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(14);
        button.setTextColor(COLOR_TEXT);
        button.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        int radius = themeId == 3 ? 10 : ((themeId == 5 || themeId == 6) ? 14 : 12);
        Drawable base = roundedBackground(COLOR_FIELD, radius, COLOR_BORDER, 1);
        button.setBackground(new RippleDrawable(
                ColorStateList.valueOf(darkTheme ? 0x33FFFFFF : 0x22000000), base, null));
        button.setMinHeight(dp(44));
        button.setMinimumHeight(dp(44));
        button.setPadding(dp(14), 0, dp(14), 0);
        button.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_chevron_down, 0);
        button.setCompoundDrawablePadding(dp(8));
        button.setCompoundDrawableTintList(ColorStateList.valueOf(COLOR_MUTED));
        button.setStateListAnimator(null);
        button.setElevation(0f);
        return button;
    }

    private Button entryActionButton(String text, int mode, boolean compact) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(compact ? 11 : 12);
        button.setGravity(Gravity.CENTER);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        int radius = compact ? 9 : (themeId == 3 ? 17 : 11);
        if (compact) {
            button.setPadding(dp(10), 0, dp(10), 0);
        } else {
            button.setPadding(0, 0, 0, 0);
        }
        if (themeId == 4) {
            button.setBackgroundColor(0x00000000);
            button.setTextColor(mode == 0 ? COLOR_CONTROL_TEXT : COLOR_ACCENT);
            if (mode == 1) {
                button.setTypeface(Typeface.DEFAULT_BOLD);
            }
        } else if (themeId == 3) {
            button.setTextColor(mode == 0 ? COLOR_CONTROL_TEXT : COLOR_ACCENT_DARK);
            button.setBackground(roundedBackground(COLOR_CARD, radius, COLOR_BORDER, 1));
        } else if (mode == 1 && themeId == 5) {
            button.setTextColor(COLOR_ACCENT_TEXT);
            button.setBackground(roundedBackground(COLOR_ACCENT, radius, 0, 0));
        } else if (mode == 1 || mode == 2) {
            button.setTextColor(COLOR_ACCENT);
            button.setBackground(roundedBackground(COLOR_ACCENT_SOFT, radius, 0, 0));
        } else {
            button.setTextColor(COLOR_CONTROL_TEXT);
            button.setBackground(roundedBackground(COLOR_CONTROL, radius, 0, 0));
        }
        return button;
    }

    private int avatarBackground(int index) {
        if (themeId == 6) {
            return AVATAR_BG_ROSE[index % AVATAR_BG_ROSE.length];
        }
        if (themeId == 2) {
            return AVATAR_BG_NIGHT[index % AVATAR_BG_NIGHT.length];
        }
        if (themeId == 5) {
            return AVATAR_BG_LAVENDER[index % AVATAR_BG_LAVENDER.length];
        }
        return AVATAR_BG_BLUE[index % AVATAR_BG_BLUE.length];
    }

    private int avatarForeground(int index) {
        if (themeId == 6) {
            return AVATAR_FG_ROSE[index % AVATAR_FG_ROSE.length];
        }
        if (themeId == 2) {
            return AVATAR_FG_NIGHT[index % AVATAR_FG_NIGHT.length];
        }
        if (themeId == 5) {
            return AVATAR_FG_LAVENDER[index % AVATAR_FG_LAVENDER.length];
        }
        return AVATAR_FG_BLUE[index % AVATAR_FG_BLUE.length];
    }

    private void renderEdit() {
        final Entry current = editingIndex >= 0 ? entries.get(editingIndex) : new Entry();

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        Button back = button(tr("返回"));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editingIndex = -1;
                if (editFromDetail && detailIndex >= 0) {
                    screen = SCREEN_DETAIL;
                } else {
                    screen = SCREEN_LIST;
                }
                editFromDetail = false;
                render();
            }
        });
        top.addView(back);
        top.addView(title(editingIndex >= 0 ? tr("编辑密码") : tr("添加密码")),
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        addTo(root, top, 0);

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        addTo(content, label(tr("分类", "Category")), 10);
        editCategoryButton = categorySelectorButton(categoryLabel(editCategory));
        editCategoryButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditCategoryPicker();
            }
        });
        addTo(content, editCategoryButton, 2);

        addTo(content, label(tr("名称", "Name")), 12);
        siteField = field(tr("例如：Gmail、淘宝"), InputType.TYPE_CLASS_TEXT);
        siteField.setText(current.site);
        addTo(content, siteField, 2);

        addTo(content, label(tr("账号", "Account")), 12);
        userField = field(tr("例如：name@example.com"), InputType.TYPE_CLASS_TEXT);
        userField.setText(current.user);
        addTo(content, userField, 2);

        addTo(content, label(tr("密码")), 12);
        passField = secretField(tr("密码"), editingIndex < 0);
        passField.setText(current.pass);
        addTo(content, passField, 2);
        addTo(content, desc(tr("点按密码框使用应用内键盘输入；编辑已有记录时，在弹窗内点按密码文字可移动光标。",
                "Tap the password field to use the in-app keyboard; when editing an existing entry, tap within the password text in the popup to move the cursor.")), 4);
        passField.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                promptEntryPasswordField();
            }
        });

        addTo(content, label(tr("备注（可选）")), 12);
        noteField = field(tr("例如：密码提示、安全问题"), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        noteField.setSingleLine(false);
        noteField.setMinLines(3);
        noteField.setGravity(Gravity.TOP | Gravity.START);
        noteField.setText(current.note);
        addTo(content, noteField, 2);

        Button save = primaryButton(tr("保存"));
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveEntry();
            }
        });
        addTo(content, save, 18);

        if (editingIndex >= 0) {
            Button delete = button(tr("删除这条记录"));
            delete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    confirmDelete();
                }
            });
            addTo(content, delete, 8);
        }
    }

    private void createVault() {
        if (setupPw1 == null || setupPw2 == null) {
            return;
        }
        String p1 = setupPw1.getText().toString();
        if (p1.isEmpty()) {
            promptMasterPasswordField(setupPw1, tr("设置主密码"), true);
            return;
        }
        String p2 = setupPw2.getText().toString();
        if (p2.isEmpty()) {
            promptMasterPasswordField(setupPw2, tr("设置主密码"), true);
            return;
        }
        int minLength = MIN_MASTER_LENGTH;
        if (p1.length() < minLength) {
            toast(tr("主密码至少 4 位"));
            return;
        }
        if (!p1.equals(p2)) {
            toast(tr("两次输入的主密码不一致"));
            return;
        }
        try {
            byte[] salt = randomBytes(16);
            SecretKeySpec key = deriveKey(p1, salt, KDF_ITERATIONS);
            entries.clear();
            masterKey = key;
            kdfSalt = salt;
            kdfIterations = KDF_ITERATIONS;
            saveVault();
            resetUnlockFailures();
            screen = SCREEN_LIST;
            hideKeyboard();
            render();
            maybeOfferFingerprintEnrollment();
        } catch (Exception e) {
            masterKey = null;
            kdfSalt = null;
            toast(tr("创建失败：") + e.getMessage());
        }
    }

    private void unlockVault() {
        if (unlockPw == null) {
            return;
        }
        String password = unlockPw.getText().toString();
        if (password.isEmpty()) {
            toast(tr("请输入主密码"));
            return;
        }
        attemptUnlock(password);
    }

    private boolean attemptUnlock(String password) {
        long remainingBlockMs = unlockBlockRemainingMs();
        if (remainingBlockMs > 0L) {
            long seconds = (remainingBlockMs + 999L) / 1000L;
            toast(tr("尝试次数过多，请 ") + seconds + tr(" 秒后再试"));
            return false;
        }
        try {
            byte[] bytes = readFile(vaultFile());
            ParsedVault parsed = decryptVault(bytes, password);
            if (parsed == null) {
                int delaySeconds = registerUnlockFailure();
                if (delaySeconds > 0) {
                    toast(tr("主密码错误，请 ") + delaySeconds + tr(" 秒后再试"));
                } else {
                    toast(tr("主密码错误或密码本损坏"));
                }
                return false;
            }
            applyVault(parsed);
            boolean needsMigration = kdfIterations < KDF_ITERATIONS;
            boolean hadFingerprint = isFingerprintEnabled();
            boolean migrated = migrateVaultToCurrentKdf(password);
            screen = SCREEN_LIST;
            hideKeyboard();
            render();
            if (migrated) {
                toast(hadFingerprint ? tr("加密参数已升级，请重新启用指纹解锁") : tr("加密参数已升级"));
            } else if (needsMigration) {
                toast(tr("已解锁，但加密参数升级失败，下次解锁时会重试"));
            }
            maybeOfferFingerprintEnrollment();
            return true;
        } catch (Exception e) {
            toast(tr("打开失败：") + e.getMessage());
            return false;
        }
    }

    private void saveEntry() {
        if (siteField == null || userField == null || passField == null || noteField == null) {
            return;
        }
        String site = siteField.getText().toString().trim();
        if (site.isEmpty()) {
            toast(tr("名称不能为空", "Name cannot be empty"));
            return;
        }
        Entry updated = new Entry(
                site,
                userField.getText().toString().trim(),
                passField.getText().toString(),
                noteField.getText().toString().trim(),
                editCategory);
        Entry old = editingIndex >= 0 ? entries.get(editingIndex) : null;
        if (editingIndex >= 0) {
            entries.set(editingIndex, updated);
        } else {
            entries.add(updated);
        }
        try {
            saveVault();
            if (!CATEGORY_ALL.equals(listCategoryFilter)
                    && !listCategoryFilter.equals(normalizeCategory(editCategory))) {
                listCategoryFilter = CATEGORY_ALL;
            }
            editingIndex = -1;
            if (editFromDetail && detailIndex >= 0) {
                screen = SCREEN_DETAIL;
            } else {
                screen = SCREEN_LIST;
            }
            editFromDetail = false;
            render();
        } catch (Exception e) {
            if (old != null) {
                entries.set(editingIndex, old);
            } else if (!entries.isEmpty()) {
                entries.remove(entries.size() - 1);
            }
            toast(tr("保存失败：") + e.getMessage());
        }
    }

    private void confirmDelete() {
        if (editingIndex < 0) {
            return;
        }
        final Entry target = entries.get(editingIndex);
        dialogBuilder()
                .setTitle(tr("删除这条记录"))
                .setMessage(tr("确定删除“") + target.site + tr("”吗？"))
                .setNegativeButton(tr("取消"), null)
                .setPositiveButton(tr("删除"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        int index = editingIndex;
                        if (index >= 0 && index < entries.size()) {
                            entries.remove(index);
                            try {
                                saveVault();
                                editingIndex = -1;
                                detailIndex = -1;
                                detailRevealPassword = false;
                                editFromDetail = false;
                                screen = SCREEN_LIST;
                                render();
                            } catch (Exception e) {
                                entries.add(index, target);
                                editingIndex = index;
                                render();
                                toast(tr("删除失败：") + e.getMessage());
                            }
                        }
                    }
                })
                .show();
    }

    private void lockVault() {
        lockVault(true);
    }

    private void lockVault(boolean clearCopiedClipboard) {
        cancelIdleLock();
        if (clearCopiedClipboard) {
            clearCopiedClipboardNow();
        }
        masterKey = null;
        kdfSalt = null;
        entries.clear();
        editingIndex = -1;
        listCategoryFilter = CATEGORY_ALL;
        editCategory = CATEGORY_OTHER;
        detailIndex = -1;
        detailRevealPassword = false;
        editFromDetail = false;
        revealedEntry = null;
        pendingImportBytes = null;
        screen = SCREEN_UNLOCK;
    }

    private void manualLock() {
        pendingFingerprintPrompt = false;
        lockVault();
        render();
        if (isFingerprintEnabled()) {
            root.post(new Runnable() {
                @Override
                public void run() {
                    if (screen == SCREEN_UNLOCK) {
                        startFingerprintUnlock();
                    }
                }
            });
        }
    }

    private void exitPasswordBook() {
        hideKeyboard();
        lockVault();
        pendingFingerprintPrompt = false;
        finishAndRemoveTask();
    }

    private void minimizePasswordBook() {
        hideKeyboard();
        lockVault(false);
        pendingFingerprintPrompt = true;
        render();
        moveTaskToBack(true);
    }

    private void showExitChoiceDialog() {
        dialogBuilder()
                .setTitle(tr("退出密码本"))
                .setMessage(tr("退出会锁定密码本并结束应用任务；最小化会锁定密码本并保留在后台，重新打开时需要解锁。"))
                .setPositiveButton(tr("退出应用"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        exitPasswordBook();
                    }
                })
                .setNeutralButton(tr("最小化"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        minimizePasswordBook();
                    }
                })
                .setNegativeButton(tr("取消"), null)
                .show();
    }

    private void copyToClipboard(String label, String value) {
        if (value == null || value.isEmpty()) {
            toast(tr("内容是空的"));
            return;
        }
        final Context appContext = getApplicationContext();
        final ClipboardManager clipboard = (ClipboardManager) appContext.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null) {
            return;
        }
        cancelScheduledClipboardClear();
        clipboardLastValue = value;
        ClipData clip = ClipData.newPlainText(label, value);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            PersistableBundle extras = new PersistableBundle();
            extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true);
            clip.getDescription().setExtras(extras);
        }
        clipboard.setPrimaryClip(clip);
        clipboardClearRunnable = new Runnable() {
            @Override
            public void run() {
                if (clipboardAppInForeground) {
                    clearClipboardIfMatches(appContext, value);
                } else {
                    // Android 10+ 后台禁止读取剪贴板，但 clearPrimaryClip 是写操作。
                    // 如果切到别的 App 后无法读取核对，就直接清空，避免密码留在后台。
                    clearClipboardAfterTimeout(appContext);
                }
                clipboardClearRunnable = null;
                clipboardLastValue = null;
            }
        };
        CLIPBOARD_CLEANUP_HANDLER.postDelayed(clipboardClearRunnable, 30000);
        toast(tr("已复制，30 秒后自动清空剪贴板"));
    }

    private static void clearClipboardIfMatches(Context context, String value) {
        try {
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard == null) {
                return;
            }
            ClipData current = clipboard.getPrimaryClip();
            if (current != null && current.getItemCount() > 0) {
                CharSequence cs = current.getItemAt(0).getText();
                if (cs != null && value.contentEquals(cs.toString())) {
                    clipboard.clearPrimaryClip();
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static void clearClipboardAfterTimeout(Context context) {
        try {
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                // Android 10+ 后台禁止读取剪贴板，但 clearPrimaryClip 是写操作；
                // 定时清理不能依赖 getPrimaryClip，否则切到别的 App 后可能清不掉。
                clipboard.clearPrimaryClip();
            }
        } catch (Exception ignored) {
        }
    }

    private static void cancelScheduledClipboardClear() {
        if (clipboardClearRunnable != null) {
            CLIPBOARD_CLEANUP_HANDLER.removeCallbacks(clipboardClearRunnable);
            clipboardClearRunnable = null;
        }
    }

    private void clearCopiedClipboardNow() {
        cancelScheduledClipboardClear();
        String value = clipboardLastValue;
        clipboardLastValue = null;
        if (value != null) {
            if (clipboardAppInForeground) {
                clearClipboardIfMatches(getApplicationContext(), value);
            } else {
                // 后台销毁时无法读取剪贴板核对，直接清空，避免密码随 Activity 销毁后留在剪贴板。
                clearClipboardAfterTimeout(getApplicationContext());
            }
        }
    }

    private void saveVault() throws Exception {
        if (masterKey == null || kdfSalt == null) {
            throw new IllegalStateException(tr("密码本未解锁"));
        }
        String plain = entriesToJson();
        byte[] encrypted = encryptVault(plain, masterKey, kdfSalt, kdfIterations);
        atomicWrite(encrypted);
        if (prefs != null) {
            prefs.edit().putInt(PREF_VAULT_ENTRY_COUNT, entries.size()).apply();
        }
    }

    private String entriesToJson() throws Exception {
        return entriesToJson(entries);
    }

    private String entriesToJson(List<Entry> list) throws Exception {
        JSONObject root = new JSONObject();
        JSONArray array = new JSONArray();
        for (Entry entry : list) {
            JSONObject object = new JSONObject();
            object.put("site", entry.site);
            object.put("user", entry.user);
            object.put("pass", entry.pass);
            object.put("note", entry.note);
            object.put("category", normalizeCategory(entry.category));
            array.put(object);
        }
        root.put("entries", array);
        return root.toString();
    }

    private List<Entry> parseEntries(String json) throws Exception {
        List<Entry> result = new ArrayList<>();
        JSONObject root = new JSONObject(json);
        JSONArray array = root.optJSONArray("entries");
        if (array != null) {
            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.optJSONObject(i);
                if (object == null) {
                    continue;
                }
                result.add(new Entry(
                        object.optString("site", ""),
                        object.optString("user", ""),
                        object.optString("pass", ""),
                        object.optString("note", ""),
                        normalizeCategory(object.optString("category", CATEGORY_OTHER))));
            }
        }
        return result;
    }

    private byte[] encryptVault(String plain, SecretKeySpec key, byte[] salt, int iterations) throws Exception {
        byte[] iv = randomBytes(12);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
        byte[] ciphertext = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
        JSONObject envelope = new JSONObject();
        envelope.put("v", 1);
        envelope.put("iter", iterations);
        envelope.put("salt", Base64.encodeToString(salt, Base64.NO_WRAP));
        envelope.put("iv", Base64.encodeToString(iv, Base64.NO_WRAP));
        envelope.put("ct", Base64.encodeToString(ciphertext, Base64.NO_WRAP));
        return envelope.toString().getBytes(StandardCharsets.UTF_8);
    }

    private ParsedVault decryptVault(byte[] bytes, String password) {
        try {
            JSONObject envelope = new JSONObject(new String(bytes, StandardCharsets.UTF_8));
            int iterations = envelope.optInt("iter", LEGACY_ITERATIONS);
            if (iterations < MIN_KDF_ITERATIONS || iterations > MAX_KDF_ITERATIONS) {
                return null;
            }
            byte[] salt = Base64.decode(envelope.getString("salt"), Base64.NO_WRAP);
            byte[] iv = Base64.decode(envelope.getString("iv"), Base64.NO_WRAP);
            byte[] ciphertext = Base64.decode(envelope.getString("ct"), Base64.NO_WRAP);
            if (salt.length < 8 || salt.length > MAX_SALT_BYTES
                    || iv.length != 12
                    || ciphertext.length < 16 || ciphertext.length > MAX_CIPHERTEXT_BYTES) {
                return null;
            }
            SecretKeySpec key = deriveKey(password, salt, iterations);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
            byte[] plain = cipher.doFinal(ciphertext);
            List<Entry> list = parseEntries(new String(plain, StandardCharsets.UTF_8));
            ParsedVault result = new ParsedVault();
            result.salt = salt;
            result.iterations = iterations;
            result.key = key;
            result.entries = list;
            return result;
        } catch (Exception e) {
            return null;
        }
    }

    private boolean isVaultEnvelope(byte[] bytes) {
        try {
            JSONObject envelope = new JSONObject(new String(bytes, StandardCharsets.UTF_8));
            int iterations = envelope.optInt("iter", LEGACY_ITERATIONS);
            if (iterations < MIN_KDF_ITERATIONS || iterations > MAX_KDF_ITERATIONS) {
                return false;
            }
            byte[] salt = Base64.decode(envelope.getString("salt"), Base64.NO_WRAP);
            byte[] iv = Base64.decode(envelope.getString("iv"), Base64.NO_WRAP);
            byte[] ciphertext = Base64.decode(envelope.getString("ct"), Base64.NO_WRAP);
            return salt.length >= 8 && salt.length <= MAX_SALT_BYTES
                    && iv.length == 12
                    && ciphertext.length >= 16 && ciphertext.length <= MAX_CIPHERTEXT_BYTES;
        } catch (Exception e) {
            return false;
        }
    }

    private ParsedVault decryptVaultWithKey(byte[] bytes, SecretKeySpec key) {
        try {
            JSONObject envelope = new JSONObject(new String(bytes, StandardCharsets.UTF_8));
            int iterations = envelope.optInt("iter", LEGACY_ITERATIONS);
            if (iterations < MIN_KDF_ITERATIONS || iterations > MAX_KDF_ITERATIONS) {
                return null;
            }
            byte[] salt = Base64.decode(envelope.getString("salt"), Base64.NO_WRAP);
            byte[] iv = Base64.decode(envelope.getString("iv"), Base64.NO_WRAP);
            byte[] ciphertext = Base64.decode(envelope.getString("ct"), Base64.NO_WRAP);
            if (salt.length < 8 || salt.length > MAX_SALT_BYTES
                    || iv.length != 12
                    || ciphertext.length < 16 || ciphertext.length > MAX_CIPHERTEXT_BYTES) {
                return null;
            }
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
            byte[] plain = cipher.doFinal(ciphertext);
            List<Entry> list = parseEntries(new String(plain, StandardCharsets.UTF_8));
            ParsedVault result = new ParsedVault();
            result.salt = salt;
            result.iterations = iterations;
            result.key = key;
            result.entries = list;
            return result;
        } catch (Exception e) {
            return null;
        }
    }

    private SecretKeySpec deriveKey(String password, byte[] salt, int iterations) throws Exception {
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, 256);
        byte[] encoded = factory.generateSecret(spec).getEncoded();
        return new SecretKeySpec(encoded, "AES");
    }

    private boolean migrateVaultToCurrentKdf(String password) {
        if (masterKey == null || kdfSalt == null || kdfIterations >= KDF_ITERATIONS) {
            return false;
        }
        SecretKeySpec oldKey = masterKey;
        byte[] oldSalt = kdfSalt;
        int oldIterations = kdfIterations;
        boolean hadFingerprint = isFingerprintEnabled();
        try {
            byte[] newSalt = randomBytes(16);
            SecretKeySpec newKey = deriveKey(password, newSalt, KDF_ITERATIONS);
            masterKey = newKey;
            kdfSalt = newSalt;
            kdfIterations = KDF_ITERATIONS;
            saveVault();
            if (hadFingerprint) {
                clearFingerprintEnrollment();
            }
            return true;
        } catch (Exception e) {
            masterKey = oldKey;
            kdfSalt = oldSalt;
            kdfIterations = oldIterations;
            return false;
        }
    }

    private boolean vaultNeedsKdfUpgrade() {
        try {
            JSONObject envelope = new JSONObject(
                    new String(readFile(vaultFile()), StandardCharsets.UTF_8));
            int iterations = envelope.optInt("iter", LEGACY_ITERATIONS);
            return iterations < KDF_ITERATIONS;
        } catch (Exception e) {
            return false;
        }
    }

    private int registerUnlockFailure() {
        if (prefs == null) {
            return 0;
        }
        int failures = prefs.getInt(PREF_UNLOCK_FAILS, 0) + 1;
        if (failures < 5) {
            prefs.edit().putInt(PREF_UNLOCK_FAILS, failures).commit();
            return 0;
        }
        long delaySeconds = Math.min(300L, 30L << Math.min(4, failures - 5));
        long delayMs = delaySeconds * 1000L;
        long nowElapsed = SystemClock.elapsedRealtime();
        long nowWall = System.currentTimeMillis();
        prefs.edit()
                .putInt(PREF_UNLOCK_FAILS, failures)
                .putLong(PREF_UNLOCK_BLOCK_ELAPSED_START, nowElapsed)
                .putLong(PREF_UNLOCK_BLOCK_ELAPSED_UNTIL, nowElapsed + delayMs)
                .putLong(PREF_UNLOCK_BLOCKED_UNTIL, nowWall + delayMs)
                .putLong(PREF_UNLOCK_BLOCK_DELAY_MS, delayMs)
                .putLong(PREF_UNLOCK_BLOCK_WALL_OFFSET, nowWall - nowElapsed)
                .putInt(PREF_UNLOCK_BLOCK_BOOT_COUNT, currentBootCount())
                .commit();
        return (int) delaySeconds;
    }

    private int currentBootCount() {
        try {
            return Settings.Global.getInt(getContentResolver(), Settings.Global.BOOT_COUNT, -1);
        } catch (Exception e) {
            return -1;
        }
    }

    private long unlockBlockRemainingMs() {
        if (prefs == null) {
            return 0L;
        }
        long startElapsed = prefs.getLong(PREF_UNLOCK_BLOCK_ELAPSED_START, 0L);
        long untilElapsed = prefs.getLong(PREF_UNLOCK_BLOCK_ELAPSED_UNTIL, 0L);
        long untilWall = prefs.getLong(PREF_UNLOCK_BLOCKED_UNTIL, 0L);
        long delayMs = prefs.getLong(PREF_UNLOCK_BLOCK_DELAY_MS, 0L);
        long nowElapsed = SystemClock.elapsedRealtime();
        long nowWall = System.currentTimeMillis();
        int bootCount = currentBootCount();
        int savedBootCount = prefs.getInt(PREF_UNLOCK_BLOCK_BOOT_COUNT, -1);
        boolean bootCountKnown = bootCount >= 0 && savedBootCount >= 0;
        boolean sameBoot = startElapsed > 0L && nowElapsed >= startElapsed
                && (!bootCountKnown || bootCount == savedBootCount);
        if (sameBoot) {
            long remaining = Math.max(0L, untilElapsed - nowElapsed);
            long savedOffset = prefs.getLong(PREF_UNLOCK_BLOCK_WALL_OFFSET, Long.MIN_VALUE);
            long currentOffset = nowWall - nowElapsed;
            if (savedOffset != Long.MIN_VALUE
                    && Math.abs(currentOffset - savedOffset) > 60000L) {
                // 系统时间被改动时，用单调时钟剩下的时间重新校准墙钟兜底，
                // 避免下一次重启后墙钟时间被人为提前。
                prefs.edit()
                        .putLong(PREF_UNLOCK_BLOCKED_UNTIL, nowWall + remaining)
                        .putLong(PREF_UNLOCK_BLOCK_WALL_OFFSET, currentOffset)
                        .commit();
            }
            return remaining;
        }
        if (untilWall > 0L) {
            long remaining = untilWall - nowWall;
            if (delayMs > 0L) {
                remaining = Math.min(remaining, delayMs);
            }
            return Math.max(0L, remaining);
        }
        return 0L;
    }

    private void resetUnlockFailures() {
        if (prefs != null) {
            prefs.edit()
                    .remove(PREF_UNLOCK_FAILS)
                    .remove(PREF_UNLOCK_BLOCKED_UNTIL)
                    .remove(PREF_UNLOCK_BLOCK_ELAPSED_START)
                    .remove(PREF_UNLOCK_BLOCK_ELAPSED_UNTIL)
                    .remove(PREF_UNLOCK_BLOCK_DELAY_MS)
                    .remove(PREF_UNLOCK_BLOCK_WALL_OFFSET)
                    .remove(PREF_UNLOCK_BLOCK_BOOT_COUNT)
                    .commit();
        }
    }

    private void applyVault(ParsedVault parsed) {
        masterKey = parsed.key;
        kdfSalt = parsed.salt;
        kdfIterations = parsed.iterations;
        entries.clear();
        entries.addAll(parsed.entries);
        editingIndex = -1;
        listCategoryFilter = CATEGORY_ALL;
        editCategory = CATEGORY_OTHER;
        if (prefs != null) {
            prefs.edit().putInt(PREF_VAULT_ENTRY_COUNT, entries.size()).apply();
        }
        resetUnlockFailures();
    }

    private byte[] randomBytes(int length) {
        byte[] bytes = new byte[length];
        secureRandom.nextBytes(bytes);
        return bytes;
    }

    private void writeFileSynced(File file, byte[] bytes) throws IOException {
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(bytes);
            out.flush();
            out.getFD().sync();
        }
    }

    private void moveFileAtomically(File from, File to) throws IOException {
        try {
            Files.move(from.toPath(), to.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private boolean recoverVaultIfNeeded() {
        if (isValidVaultFile(vaultFile())) {
            return false;
        }
        try {
            if (recoverVaultFrom(vaultTempFile())) {
                return true;
            }
        } catch (IOException ignored) {
        }
        try {
            if (recoverVaultFrom(vaultBackupFile())) {
                return true;
            }
        } catch (IOException ignored) {
        }
        return false;
    }

    private boolean recoverVaultFrom(File candidate) throws IOException {
        if (!isValidVaultFile(candidate)) {
            return false;
        }
        if (candidate.equals(vaultTempFile())) {
            moveFileAtomically(candidate, vaultFile());
        } else {
            writeFileSynced(vaultTempFile(), readFile(candidate));
            moveFileAtomically(vaultTempFile(), vaultFile());
        }
        return true;
    }

    private boolean isValidVaultFile(File file) {
        if (file == null || !file.isFile() || file.length() <= 0
                || file.length() > MAX_BACKUP_BYTES) {
            return false;
        }
        try {
            return isVaultEnvelope(readFile(file));
        } catch (IOException e) {
            return false;
        }
    }

    private void atomicWrite(byte[] bytes) throws IOException {
        File tmp = vaultTempFile();
        writeFileSynced(tmp, bytes);
        File vault = vaultFile();
        if (vault.exists()) {
            byte[] oldBytes = readFileLimited(vault, MAX_BACKUP_BYTES);
            if (isVaultEnvelope(oldBytes)) {
                File bakTmp = new File(getFilesDir(), VAULT_BAK_NAME + ".tmp");
                writeFileSynced(bakTmp, oldBytes);
                moveFileAtomically(bakTmp, vaultBackupFile());
            }
        }
        moveFileAtomically(tmp, vault);
    }

    private byte[] readFile(File file) throws IOException {
        try (FileInputStream in = new FileInputStream(file)) {
            return readAll(in);
        }
    }

    private byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int n;
        while ((n = in.read(buffer)) != -1) {
            out.write(buffer, 0, n);
        }
        return out.toByteArray();
    }

    private byte[] readFileLimited(File file, int maxBytes) throws IOException {
        try (FileInputStream in = new FileInputStream(file)) {
            return readAllLimited(in, maxBytes);
        }
    }

    private byte[] readAllLimited(InputStream in, int maxBytes) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int total = 0;
        int n;
        while ((n = in.read(buffer)) != -1) {
            if (total + n > maxBytes) {
                throw new IOException(tr("备份文件太大"));
            }
            out.write(buffer, 0, n);
            total += n;
        }
        return out.toByteArray();
    }

    private void launchExport() {
        final String[] options = {tr("使用当前主密码导出"), tr("设置独立备份口令")};
        dialogBuilder()
                .setTitle(tr("导出本应用备份"))
                .setItems(options, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            pendingExportBytes = null;
                            openExportPicker();
                        } else {
                            promptIndependentBackupPassword();
                        }
                    }
                })
                .show();
    }

    private void openExportPicker() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/octet-stream");
        intent.putExtra(Intent.EXTRA_TITLE, "passwordbook-backup.dat");
        try {
            startActivityForResult(intent, REQ_EXPORT);
        } catch (Exception e) {
            pendingExportBytes = null;
            toast(tr("无法打开文件选择器：") + e.getMessage());
        }
    }

    private void promptIndependentBackupPassword() {
        pendingExportBytes = null;
        final String[] firstPassword = new String[1];
        showBuiltinPasswordDialog(tr("设置独立备份口令"),
                tr("独立备份口令至少 4 位，建议使用至少 12 位；导入这份备份时使用该口令，导入后会作为新的主密码，可在导入后更改。"),
                tr("备份口令"), "", tr("下一步"), MIN_MASTER_LENGTH, false, true,
                new BuiltinPasswordHandler() {
                    @Override
                    public boolean onPassword(String password) {
                        firstPassword[0] = password;
                        root.post(new Runnable() {
                            @Override
                            public void run() {
                                promptIndependentBackupPasswordConfirm(firstPassword);
                            }
                        });
                        return true;
                    }
                }, new Runnable() {
                    @Override
                    public void run() {
                        firstPassword[0] = null;
                    }
                });
    }

    private void promptIndependentBackupPasswordConfirm(final String[] firstPassword) {
        showBuiltinPasswordDialog(tr("再次输入独立备份口令"), null, tr("确认备份口令"), "",
                tr("导出"), MIN_MASTER_LENGTH, false, true,
                new BuiltinPasswordHandler() {
                    @Override
                    public boolean onPassword(String password) {
                        String first = firstPassword[0];
                        if (first == null || !first.equals(password)) {
                            toast(tr("两次输入的备份口令不一致"));
                            return false;
                        }
                        firstPassword[0] = null;
                        if (!prepareIndependentBackup(password)) {
                            return false;
                        }
                        root.post(new Runnable() {
                            @Override
                            public void run() {
                                openExportPicker();
                            }
                        });
                        return true;
                    }
                }, new Runnable() {
                    @Override
                    public void run() {
                        firstPassword[0] = null;
                    }
                });
    }

    private boolean prepareIndependentBackup(String password) {
        if (masterKey == null || kdfSalt == null) {
            toast(tr("密码本已锁定，请重新解锁后再导出"));
            pendingExportBytes = null;
            return false;
        }
        try {
            byte[] salt = randomBytes(16);
            SecretKeySpec key = deriveKey(password, salt, KDF_ITERATIONS);
            pendingExportBytes = encryptVault(entriesToJson(), key, salt, KDF_ITERATIONS);
            return true;
        } catch (Exception e) {
            pendingExportBytes = null;
            toast(tr("无法生成备份：") + e.getMessage());
            return false;
        }
    }

    private void launchImport() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        try {
            startActivityForResult(intent, REQ_IMPORT);
        } catch (Exception e) {
            toast(tr("无法打开文件选择器：") + e.getMessage());
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_EXPORT) {
            if (resultCode != RESULT_OK || data == null || data.getData() == null) {
                pendingExportBytes = null;
                return;
            }
            byte[] bytes = pendingExportBytes;
            pendingExportBytes = null;
            try {
                if (bytes == null) {
                    bytes = readFile(vaultFile());
                }
                OutputStream out = getContentResolver().openOutputStream(data.getData());
                if (out == null) {
                    throw new IOException(tr("无法写入目标文件"));
                }
                try {
                    out.write(bytes);
                    out.flush();
                } finally {
                    out.close();
                }
                toast(tr("加密备份已导出"));
            } catch (Exception e) {
                toast(tr("导出失败：") + e.getMessage());
            }
            return;
        }
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        Uri uri = data.getData();
        if (requestCode == REQ_IMPORT) {
            try {
                pendingFingerprintPrompt = false;
                InputStream in = getContentResolver().openInputStream(uri);
                if (in == null) {
                    throw new IOException(tr("无法读取文件"));
                }
                byte[] bytes;
                try {
                    bytes = readAllLimited(in, MAX_BACKUP_BYTES);
                } finally {
                    in.close();
                }
                if (bytes.length == 0) {
                    toast(tr("文件是空的"));
                    return;
                }
                if (!isVaultEnvelope(bytes)) {
                    toast(tr("文件格式不兼容，未导入"));
                    return;
                }
                pendingImportBytes = bytes;
                promptImportPassword();
            } catch (Exception e) {
                toast(tr("导入失败：") + e.getMessage());
            }
        }
    }

    private void promptImportPassword() {
        String message = vaultFile().exists()
                ? tr("导入会覆盖当前密码本。请输入备份密码（普通备份用主密码，独立备份用备份口令）：")
                : tr("请输入备份密码（普通备份用主密码，独立备份用备份口令）：");
        showBuiltinPasswordDialog(tr("导入本应用备份"), message, tr("备份密码"), "", tr("导入"),
                1, false, false, new BuiltinPasswordHandler() {
                    @Override
                    public boolean onPassword(String password) {
                        ParsedVault parsed = decryptVault(pendingImportBytes, password);
                        if (parsed == null) {
                            toast(tr("主密码错误或备份文件损坏"));
                            return false;
                        }
                        final ParsedVault imported = parsed;
                        final String importPassword = password;
                        root.post(new Runnable() {
                            @Override
                            public void run() {
                                confirmImport(imported, importPassword);
                            }
                        });
                        return true;
                    }
                }, new Runnable() {
                    @Override
                    public void run() {
                        pendingImportBytes = null;
                    }
                });
    }

    private void confirmImport(final ParsedVault parsed, final String backupPassword) {
        int backupCount = parsed.entries == null ? 0 : parsed.entries.size();
        int currentCount = currentVaultEntryCount();
        StringBuilder message = new StringBuilder();
        if (backupCount == 0) {
            message.append(tr("备份里没有任何记录！\n"));
        }
        if (L10n.isEnglish()) {
            message.append("The backup contains ").append(entryCountText(backupCount)).append("; ");
        } else {
            message.append(tr("备份含 ")).append(backupCount).append(tr(" 条记录；"));
        }
        if (masterKey != null && currentCount >= 0) {
            if (L10n.isEnglish()) {
                message.append("the current password book has ")
                        .append(entryCountText(currentCount)).append(".");
            } else {
                message.append(tr("当前密码本有 ")).append(currentCount).append(tr(" 条记录。"));
            }
        } else if (currentCount >= 0) {
            if (L10n.isEnglish()) {
                message.append("the last recorded password book had ")
                        .append(entryCountText(currentCount)).append(".");
            } else {
                message.append(tr("上次记录的密码本有 ")).append(currentCount).append(tr(" 条记录。"));
            }
        } else {
            message.append(tr("当前密码本条数未知。"));
        }
        message.append(tr("\n\n导入会覆盖当前密码本；覆盖前会把当前密码本另存为 vault.bak。"));
        dialogBuilder()
                .setTitle(tr("确认导入"))
                .setMessage(message.toString())
                .setNegativeButton(tr("取消"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        pendingImportBytes = null;
                    }
                })
                .setOnCancelListener(new DialogInterface.OnCancelListener() {
                    @Override
                    public void onCancel(DialogInterface dialog) {
                        pendingImportBytes = null;
                    }
                })
                .setPositiveButton(tr("覆盖导入"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        performImport(parsed, backupPassword);
                    }
                })
                .show();
    }

    private int currentVaultEntryCount() {
        if (masterKey != null) {
            return entries.size();
        }
        if (prefs == null) {
            return -1;
        }
        return prefs.getInt(PREF_VAULT_ENTRY_COUNT, -1);
    }

    private void performImport(final ParsedVault parsed, final String backupPassword) {
        try {
            byte[] vaultBytes = pendingImportBytes;
            if (vaultBytes == null) {
                throw new IOException(tr("没有可导入的备份数据"));
            }
            ParsedVault imported = parsed;
            boolean keepCurrentKey = matchesCurrentMasterPassword(backupPassword);
            if (keepCurrentKey) {
                // The backup password is the current master password. Keep this
                // device's existing vault key so the fingerprint binding and
                // password stay valid instead of adopting the backup's new salt.
                String plain = entriesToJson(imported.entries);
                vaultBytes = encryptVault(plain, masterKey, kdfSalt, kdfIterations);
                ParsedVault kept = new ParsedVault();
                kept.salt = kdfSalt;
                kept.iterations = kdfIterations;
                kept.key = masterKey;
                kept.entries = imported.entries;
                imported = kept;
            } else if (imported.iterations < KDF_ITERATIONS) {
                byte[] newSalt = randomBytes(16);
                SecretKeySpec newKey = deriveKey(backupPassword, newSalt, KDF_ITERATIONS);
                String plain = entriesToJson(imported.entries);
                vaultBytes = encryptVault(plain, newKey, newSalt, KDF_ITERATIONS);
                ParsedVault migrated = new ParsedVault();
                migrated.salt = newSalt;
                migrated.iterations = KDF_ITERATIONS;
                migrated.key = newKey;
                migrated.entries = imported.entries;
                imported = migrated;
            }
            boolean hadFingerprint = isFingerprintEnabled();
            atomicWrite(vaultBytes);
            applyVault(imported);
            if (!keepCurrentKey) {
                clearFingerprintEnrollment();
            }
            pendingImportBytes = null;
            screen = SCREEN_LIST;
            render();
            if (keepCurrentKey && hadFingerprint) {
                toast(tr("导入成功，指纹解锁保留"));
            } else {
                toast(hadFingerprint ? tr("导入成功，请重新启用指纹解锁") : tr("导入成功"));
            }
        } catch (Exception e) {
            pendingImportBytes = null;
            toast(tr("导入失败：") + e.getMessage());
        }
    }

    private boolean matchesCurrentMasterPassword(String password) {
        if (masterKey == null || kdfSalt == null) {
            return false;
        }
        try {
            SecretKeySpec candidate = deriveKey(password, kdfSalt, kdfIterations);
            return MessageDigest.isEqual(candidate.getEncoded(), masterKey.getEncoded());
        } catch (Exception e) {
            return false;
        }
    }

    private EditText masterField(String hint) {
        return secretField(hint, true);
    }

    private EditText secretField(String hint, boolean masked) {
        int type = InputType.TYPE_CLASS_TEXT | (masked
                ? InputType.TYPE_TEXT_VARIATION_PASSWORD
                : InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        EditText edit = field(hint, type);
        edit.setFocusable(false);
        edit.setFocusableInTouchMode(false);
        edit.setClickable(true);
        edit.setCursorVisible(false);
        edit.setLongClickable(false);
        edit.setShowSoftInputOnFocus(false);
        edit.setBackground(unlockFieldBackground());
        edit.setPadding(dp(16), dp(14), dp(16), dp(14));
        return edit;
    }

    private GradientDrawable unlockFieldBackground() {
        return roundedBackground(COLOR_FIELD, 18, COLOR_BORDER, 1);
    }

    private GradientDrawable roundedBackground(int fillColor, int radiusDp,
                                                int strokeColor, int strokeWidthDp) {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setColor(fillColor);
        shape.setCornerRadius(dp(radiusDp));
        if (strokeWidthDp > 0) {
            shape.setStroke(dp(strokeWidthDp), strokeColor);
        }
        return shape;
    }

    private void hideKeyboard() {
        try {
            InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (inputMethodManager != null && root != null) {
                inputMethodManager.hideSoftInputFromWindow(root.getWindowToken(), 0);
            }
        } catch (Exception ignored) {
        }
    }

    private interface BuiltinPasswordHandler {
        boolean onPassword(String password);
    }

    private void promptMasterPasswordField(final EditText target, final String dialogTitle,
                                           final boolean newPassword) {
        showBuiltinPasswordDialog(dialogTitle, null, tr("主密码"), target.getText().toString(), tr("确定"),
                newPassword ? MIN_MASTER_LENGTH : 1, false, newPassword,
                new BuiltinPasswordHandler() {
                    @Override
                    public boolean onPassword(String password) {
                        target.setText(password);
                        return true;
                    }
                }, null);
    }

    private void promptEntryPasswordField() {
        if (passField == null) {
            return;
        }
        showBuiltinPasswordDialog(tr("输入密码"), null, tr("密码"), passField.getText().toString(), tr("确定"),
                0, true, false, new BuiltinPasswordHandler() {
                    @Override
                    public boolean onPassword(String password) {
                        passField.setText(password);
                        return true;
                    }
                }, null, editingIndex < 0);
    }

    private void updatePasswordStrengthLabel(TextView label, String password, int minLength) {
        if (password == null || password.isEmpty()) {
            label.setText(tr("至少 ") + minLength + tr(" 位，建议混合字母、数字和符号"));
            label.setTextColor(COLOR_MUTED);
            return;
        }
        if (password.length() < minLength) {
            label.setText(tr("太短：至少 ") + minLength + tr(" 位"));
            label.setTextColor(0xFFB91C1C);
            return;
        }
        boolean lower = false;
        boolean upper = false;
        boolean digit = false;
        boolean symbol = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isLowerCase(c)) {
                lower = true;
            } else if (Character.isUpperCase(c)) {
                upper = true;
            } else if (Character.isDigit(c)) {
                digit = true;
            } else {
                symbol = true;
            }
        }
        int kinds = (lower ? 1 : 0) + (upper ? 1 : 0) + (digit ? 1 : 0) + (symbol ? 1 : 0);
        int unique = 0;
        for (int i = 0; i < password.length(); i++) {
            boolean seen = false;
            for (int j = 0; j < i; j++) {
                if (password.charAt(i) == password.charAt(j)) {
                    seen = true;
                    break;
                }
            }
            if (!seen) {
                unique++;
            }
        }
        String level;
        int color;
        if (password.length() < 8 || kinds <= 1 || unique <= 3) {
            level = tr("弱");
            color = 0xFFB91C1C;
        } else if (password.length() >= 16 && kinds >= 3) {
            level = tr("强");
            color = COLOR_ACCENT;
        } else {
            level = tr("中");
            color = COLOR_TEXT;
        }
        label.setText(tr("密码强度：") + level + tr("（建议混合大小写字母、数字和符号）"));
        label.setTextColor(color);
    }

    private void showBuiltinPasswordDialog(String title, String message, String hint,
                                           String initial, String positiveLabel, int minLength,
                                           boolean allowEmpty, boolean showStrength,
                                           final BuiltinPasswordHandler handler,
                                           final Runnable onCancel) {
        showBuiltinPasswordDialog(title, message, hint, initial, positiveLabel, minLength,
                allowEmpty, showStrength, handler, onCancel, true);
    }

    private void showBuiltinPasswordDialog(String title, String message, String hint,
                                           String initial, String positiveLabel, int minLength,
                                           boolean allowEmpty, boolean showStrength,
                                           final BuiltinPasswordHandler handler,
                                           final Runnable onCancel, boolean masked) {
        View focused = getCurrentFocus();
        if (focused != null) {
            focused.clearFocus();
        }
        hideKeyboard();

        final EditText input = field(hint, InputType.TYPE_CLASS_TEXT | (masked
                ? InputType.TYPE_TEXT_VARIATION_PASSWORD
                : InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD));
        input.setText(initial == null ? "" : initial);
        input.setTextSize(24);
        input.setGravity(Gravity.CENTER);
        input.setTypeface(Typeface.MONOSPACE);
        input.setMinHeight(dp(52));
        boolean cursorEditing = !masked;
        input.setFocusable(cursorEditing);
        input.setFocusableInTouchMode(cursorEditing);
        input.setClickable(cursorEditing);
        input.setCursorVisible(cursorEditing);
        input.setLongClickable(false);
        input.setShowSoftInputOnFocus(false);
        input.setBackground(unlockFieldBackground());
        input.setPadding(dp(14), dp(10), dp(14), dp(10));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(6), dp(18), dp(4));
        content.setMinimumWidth(dp(280));
        content.addView(input, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        if (showStrength) {
            final TextView strengthLabel = desc("");
            strengthLabel.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams strengthParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            strengthParams.topMargin = dp(4);
            content.addView(strengthLabel, strengthParams);
            updatePasswordStrengthLabel(strengthLabel, input.getText().toString(), minLength);
            input.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    updatePasswordStrengthLabel(strengthLabel,
                            s == null ? "" : s.toString(), minLength);
                }
            });
        }
        BuiltinKeypad keypad = new BuiltinKeypad(input, 44);
        LinearLayout.LayoutParams keypadParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        keypadParams.topMargin = dp(8);
        content.addView(keypad, keypadParams);

        ThemedDialogBuilder builder = dialogBuilder();
        builder.setTitle(title);
        if (message != null && !message.isEmpty()) {
            builder.setMessage(message);
        }
        builder.setView(content);
        builder.setNegativeButton(tr("取消"), null);
        builder.setPositiveButton(positiveLabel, null);
        final ThemedDialog dialog = builder.create();
        final String emptyLabel = (hint == null || hint.isEmpty()) ? tr("密码") : hint;
        dialog.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface d) {
                if (onCancel != null) {
                    onCancel.run();
                }
            }
        });
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface d) {
                if (dialog.getWindow() != null) {
                    dialog.getWindow().setSoftInputMode(
                            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
                }
                if (cursorEditing) {
                    input.setSelection(input.getText().length());
                }
                dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                dialog.cancel();
                            }
                        });
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                String password = input.getText().toString();
                                if (!allowEmpty && password.isEmpty()) {
                                    toast(tr("请输入") + emptyLabel);
                                    return;
                                }
                                if (password.length() < minLength) {
                                    toast(tr("密码太短，至少需要 ") + minLength + tr(" 位"));
                                    return;
                                }
                                if (handler.onPassword(password)) {
                                    dialog.dismiss();
                                }
                            }
                        });
            }
        });
        dialog.show();
    }

    private class BuiltinKeypad extends LinearLayout {
        private static final int MODE_NUMBERS = 0;
        private static final int MODE_LETTERS = 1;
        private static final int MODE_SYMBOLS = 2;
        private final EditText target;
        private final int keyHeightDp;
        private final Button[] modeButtons = new Button[3];
        private final LinearLayout keyArea;
        private int mode = MODE_NUMBERS;
        private boolean upperCase = false;

        BuiltinKeypad(EditText target, int keyHeightDp) {
            super(MainActivity.this);
            this.target = target;
            this.keyHeightDp = keyHeightDp;
            if (prefs != null) {
                int savedMode = prefs.getInt(PREF_KEYPAD_MODE, MODE_NUMBERS);
                mode = Math.max(MODE_NUMBERS, Math.min(MODE_SYMBOLS, savedMode));
            }
            setOrientation(VERTICAL);

            LinearLayout modeRow = new LinearLayout(MainActivity.this);
            modeRow.setOrientation(LinearLayout.HORIZONTAL);
            String[] labels = {tr("数字"), tr("字母"), tr("符号")};
            for (int i = 0; i < labels.length; i++) {
                final int newMode = i;
                Button modeButton = button(labels[i]);
                modeButton.setTextSize(13);
                modeButton.setMinHeight(0);
                modeButton.setMinimumHeight(0);
                modeButton.setPadding(0, 0, 0, 0);
                modeButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        mode = newMode;
                        if (prefs != null) {
                            prefs.edit().putInt(PREF_KEYPAD_MODE, mode).apply();
                        }
                        rebuildKeys();
                    }
                });
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(34), 1f);
                if (i > 0) {
                    params.leftMargin = dp(4);
                }
                modeRow.addView(modeButton, params);
                modeButtons[i] = modeButton;
            }
            Button spaceKey = button(tr("空格"));
            spaceKey.setTextSize(13);
            spaceKey.setMinHeight(0);
            spaceKey.setMinimumHeight(0);
            spaceKey.setPadding(0, 0, 0, 0);
            spaceKey.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    insertText(" ");
                }
            });
            LinearLayout.LayoutParams spaceKeyParams = new LinearLayout.LayoutParams(0, dp(34), 1f);
            spaceKeyParams.leftMargin = dp(4);
            modeRow.addView(spaceKey, spaceKeyParams);
            Button clear = button(tr("清空"));
            clear.setTextSize(13);
            clear.setMinHeight(0);
            clear.setMinimumHeight(0);
            clear.setPadding(0, 0, 0, 0);
            clear.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    target.setText("");
                }
            });
            LinearLayout.LayoutParams clearParams = new LinearLayout.LayoutParams(0, dp(34), 1f);
            clearParams.leftMargin = dp(4);
            modeRow.addView(clear, clearParams);
            addView(modeRow, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            keyArea = new LinearLayout(MainActivity.this);
            keyArea.setOrientation(VERTICAL);
            LinearLayout.LayoutParams areaParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            areaParams.topMargin = dp(4);
            addView(keyArea, areaParams);
            rebuildKeys();
        }

        private void rebuildKeys() {
            for (int i = 0; i < modeButtons.length; i++) {
                boolean selected = i == mode;
                modeButtons[i].setTextColor(selected ? COLOR_ACCENT_TEXT : COLOR_CONTROL_TEXT);
                modeButtons[i].setBackground(selected
                        ? roundedBackground(COLOR_ACCENT, 10, 0, 0)
                        : roundedBackground(COLOR_CONTROL, 10, 0, 0));
            }
            keyArea.removeAllViews();
            if (mode == MODE_NUMBERS) {
                addKeyRow(new String[]{"1", "2", "3"});
                addKeyRow(new String[]{"4", "5", "6"});
                addKeyRow(new String[]{"7", "8", "9"});
                addKeyRow(new String[]{".", "0", "←"});
            } else if (mode == MODE_LETTERS) {
                addKeyRow(splitChars("qwertyu"));
                addKeyRow(splitChars("iopasdf"));
                addKeyRow(splitChars("ghjklzx"));
                addLetterBottomRow();
            } else {
                addKeyRow(new String[]{"!", "@", "#", "$", "%", "^", "&", "*"});
                addKeyRow(new String[]{"(", ")", "-", "_", "=", "+", "[", "]"});
                addKeyRow(new String[]{"{", "}", ";", ":", "'", "\"", "<", ">"});
                addKeyRow(new String[]{",", ".", "?", "/", "\\", "|", "`", "~"});
            }
        }

        private String[] splitChars(String chars) {
            String text = upperCase ? chars.toUpperCase(Locale.ROOT) : chars;
            String[] keys = new String[text.length()];
            for (int i = 0; i < text.length(); i++) {
                keys[i] = String.valueOf(text.charAt(i));
            }
            return keys;
        }

        private void insertText(String text) {
            Editable editable = target.getText();
            if (!target.isFocusable()) {
                editable.append(text);
                return;
            }
            int start = target.getSelectionStart();
            int end = target.getSelectionEnd();
            if (start < 0 || end < 0) {
                editable.append(text);
                return;
            }
            if (start > end) {
                int swap = start;
                start = end;
                end = swap;
            }
            editable.replace(start, end, text);
            target.requestFocus();
            target.setSelection(start + text.length());
        }

        private void addKeyRow(String[] labels) {
            LinearLayout row = new LinearLayout(MainActivity.this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int i = 0; i < labels.length; i++) {
                final String label = labels[i];
                Button key = keyButton(label, "←".equals(label) ? 16 : 18);
                key.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if ("←".equals(label)) {
                            backspace();
                        } else {
                            insertText(label);
                        }
                    }
                });
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        0, dp(keyHeightDp), 1f);
                if (i > 0) {
                    params.leftMargin = dp(4);
                }
                row.addView(key, params);
            }
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rowParams.topMargin = dp(4);
            keyArea.addView(row, rowParams);
        }

        private void addLetterBottomRow() {
            LinearLayout row = new LinearLayout(MainActivity.this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            String bottom = upperCase ? "CVBNM" : "cvbnm";
            for (int i = 0; i < bottom.length(); i++) {
                final String label = String.valueOf(bottom.charAt(i));
                Button key = keyButton(label, 18);
                key.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        insertText(label);
                    }
                });
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        0, dp(keyHeightDp), 1f);
                if (i > 0) {
                    params.leftMargin = dp(4);
                }
                row.addView(key, params);
            }
            Button shift = keyButton(upperCase ? tr("小写") : tr("大写"), 11);
            shift.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    upperCase = !upperCase;
                    rebuildKeys();
                }
            });
            LinearLayout.LayoutParams shiftParams = new LinearLayout.LayoutParams(
                    0, dp(keyHeightDp), 1f);
            shiftParams.leftMargin = dp(4);
            row.addView(shift, shiftParams);
            Button backspaceKey = keyButton("←", 16);
            backspaceKey.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    backspace();
                }
            });
            LinearLayout.LayoutParams backspaceParams = new LinearLayout.LayoutParams(
                    0, dp(keyHeightDp), 1f);
            backspaceParams.leftMargin = dp(4);
            row.addView(backspaceKey, backspaceParams);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rowParams.topMargin = dp(4);
            keyArea.addView(row, rowParams);
        }

        private Button keyButton(String label, int textSizeSp) {
            Button key = button(label);
            key.setTextSize(textSizeSp);
            key.setPadding(0, 0, 0, 0);
            key.setMinWidth(0);
            key.setMinimumWidth(0);
            key.setMinHeight(0);
            key.setMinimumHeight(0);
            key.setAllCaps(false);
            key.setTextColor(COLOR_TEXT);
            key.setBackground(roundedBackground(COLOR_FIELD, 12, COLOR_BORDER, 1));
            return key;
        }

        private void backspace() {
            Editable text = target.getText();
            if (!target.isFocusable()) {
                if (text.length() > 0) {
                    text.delete(text.length() - 1, text.length());
                }
                return;
            }
            int start = target.getSelectionStart();
            int end = target.getSelectionEnd();
            if (start < 0 || end < 0) {
                if (text.length() > 0) {
                    text.delete(text.length() - 1, text.length());
                }
                return;
            }
            if (start > end) {
                int swap = start;
                start = end;
                end = swap;
            }
            if (start != end) {
                text.delete(start, end);
                target.requestFocus();
                target.setSelection(start);
            } else if (start > 0) {
                text.delete(start - 1, start);
                target.requestFocus();
                target.setSelection(start - 1);
            } else {
                target.requestFocus();
                target.setSelection(0);
            }
        }
    }

    private void maybeOfferFingerprintEnrollment() {
        if (!isFingerprintSupported() || isFingerprintEnabled() || masterKey == null
                || prefs == null || biometricPromptRunning) {
            return;
        }
        if (prefs.getBoolean(PREF_FP_AUTO_OFFERED, false)) {
            return;
        }
        prefs.edit().putBoolean(PREF_FP_AUTO_OFFERED, true).apply();
        root.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (screen == SCREEN_LIST && masterKey != null && !isFingerprintEnabled()
                        && !biometricPromptRunning) {
                    enableFingerprint();
                }
            }
        }, 500);
    }

    private void showPinDialog(final EditText target, final boolean isUnlock) {
        showPinDialog(target, isUnlock, isUnlock ? tr("输入主密码") : tr("设置主密码"));
    }

    private void showPinDialog(final EditText target, final boolean isUnlock, final String dialogTitle) {
        final StringBuilder pin = new StringBuilder();
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(8), dp(18), dp(4));
        content.setMinimumWidth(dp(280));

        final TextView display = textView("", 26, true);
        display.setTypeface(Typeface.MONOSPACE);
        display.setGravity(Gravity.CENTER);
        display.setMinHeight(dp(56));
        content.addView(display, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        final Runnable refreshDisplay = new Runnable() {
            @Override
            public void run() {
                if (pin.length() == 0) {
                    display.setText(tr("输入主密码"));
                    display.setTextSize(16);
                    display.setTextColor(COLOR_MUTED);
                } else {
                    StringBuilder dots = new StringBuilder();
                    for (int i = 0; i < pin.length(); i++) {
                        dots.append('*');
                    }
                    display.setText(dots.toString());
                    display.setTextSize(26);
                    display.setTextColor(COLOR_TEXT);
                }
            }
        };
        refreshDisplay.run();

        final String[] keys = {"1", "2", "3", "4", "5", "6", "7", "8", "9", tr("清空"), "0", "←"};
        for (int rowIndex = 0; rowIndex < 4; rowIndex++) {
            LinearLayout keyRow = new LinearLayout(this);
            keyRow.setOrientation(LinearLayout.HORIZONTAL);
            for (int col = 0; col < 3; col++) {
                String label = keys[rowIndex * 3 + col];
                Button key = button(label);
                key.setTextSize(tr("清空").equals(label) || "←".equals(label) ? 16 : 24);
                key.setPadding(0, 0, 0, 0);
                key.setMinWidth(0);
                key.setMinimumWidth(0);
                key.setMinHeight(0);
                key.setMinimumHeight(0);
                key.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (tr("清空").equals(label)) {
                            pin.setLength(0);
                        } else if ("←".equals(label)) {
                            if (pin.length() > 0) {
                                pin.deleteCharAt(pin.length() - 1);
                            }
                        } else {
                            pin.append(label);
                        }
                        refreshDisplay.run();
                    }
                });
                LinearLayout.LayoutParams keyParams = new LinearLayout.LayoutParams(
                        0, dp(56), 1f);
                if (col > 0) {
                    keyParams.leftMargin = dp(6);
                }
                keyRow.addView(key, keyParams);
            }
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rowParams.topMargin = rowIndex == 0 ? dp(6) : dp(4);
            content.addView(keyRow, rowParams);
        }

        ThemedDialogBuilder builder = dialogBuilder();
        builder.setTitle(dialogTitle);
        builder.setView(content);
        builder.setNegativeButton(tr("取消"), null);
        builder.setNeutralButton(tr("系统键盘"), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                showSystemPasswordDialog(target, isUnlock, dialogTitle);
            }
        });
        builder.setPositiveButton(isUnlock ? tr("解锁") : tr("确定"), null);
        final ThemedDialog dialog = builder.create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface d) {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (pin.length() == 0) {
                            toast(tr("请输入主密码"));
                            return;
                        }
                        if (isUnlock) {
                            if (attemptUnlock(pin.toString())) {
                                dialog.dismiss();
                            }
                        } else {
                            target.setText(pin.toString());
                            dialog.dismiss();
                        }
                    }
                });
            }
        });
        dialog.show();
    }

    private void showSystemPasswordDialog(final EditText target, final boolean isUnlock, final String dialogTitle) {
        final EditText input = field(tr("主密码"), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        ThemedDialogBuilder builder = dialogBuilder();
        builder.setTitle(dialogTitle);
        builder.setView(input);
        builder.setNegativeButton(tr("取消"), null);
        builder.setPositiveButton(isUnlock ? tr("解锁") : tr("确定"), null);
        final ThemedDialog dialog = builder.create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface d) {
                dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
                input.requestFocus();
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String password = input.getText().toString();
                        if (password.isEmpty()) {
                            toast(tr("请输入主密码"));
                            return;
                        }
                        if (isUnlock) {
                            if (attemptUnlock(password)) {
                                dialog.dismiss();
                            }
                        } else {
                            target.setText(password);
                            dialog.dismiss();
                        }
                    }
                });
            }
        });
        dialog.show();
    }

    private boolean isFingerprintSupported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                && getPackageManager().hasSystemFeature(PackageManager.FEATURE_FINGERPRINT);
    }

    private boolean isFingerprintEnabled() {
        return isFingerprintSupported() && prefs != null
                && prefs.contains(PREF_FP_IV) && prefs.contains(PREF_FP_CT);
    }

    private KeyStore loadKeyStore() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);
        return keyStore;
    }

    private void clearFingerprintEnrollment() {
        if (prefs != null) {
            prefs.edit().remove(PREF_FP_IV).remove(PREF_FP_CT).apply();
        }
        try {
            KeyStore keyStore = loadKeyStore();
            if (keyStore.containsAlias(FP_KEY_ALIAS)) {
                keyStore.deleteEntry(FP_KEY_ALIAS);
            }
        } catch (Exception ignored) {
        }
    }

    private void createFingerprintKey() throws Exception {
        KeyStore keyStore = loadKeyStore();
        if (keyStore.containsAlias(FP_KEY_ALIAS)) {
            keyStore.deleteEntry(FP_KEY_ALIAS);
        }
        KeyGenParameterSpec.Builder builder = new KeyGenParameterSpec.Builder(
                FP_KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setUserAuthenticationRequired(true)
                .setInvalidatedByBiometricEnrollment(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setUserAuthenticationParameters(0, KeyProperties.AUTH_BIOMETRIC_STRONG);
        }
        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        generator.init(builder.build());
        generator.generateKey();
    }

    private void enableFingerprint() {
        if (masterKey == null) {
            toast(tr("请先解锁密码本"));
            return;
        }
        if (!isFingerprintSupported()) {
            toast(tr("这台手机不支持指纹解锁"));
            return;
        }
        if (biometricPromptRunning) {
            toast(tr("正在验证指纹，请稍候"));
            return;
        }
        try {
            if (prefs != null) {
                prefs.edit().putBoolean(PREF_FP_AUTO_OFFERED, true).apply();
            }
            clearFingerprintEnrollment();
            createFingerprintKey();
            SecretKey key = (SecretKey) loadKeyStore().getKey(FP_KEY_ALIAS, null);
            if (key == null) {
                throw new UnrecoverableKeyException(tr("缺少指纹密钥"));
            }
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            showBiometricPrompt(cipher, BIO_MODE_ENABLE);
        } catch (Exception e) {
            toast(tr("无法启用指纹解锁"));
        }
    }

    private void confirmDisableFingerprint() {
        dialogBuilder()
                .setTitle(tr("关闭指纹解锁"))
                .setMessage(tr("关闭后只能用主密码解锁。"))
                .setNegativeButton(tr("取消"), null)
                .setPositiveButton(tr("关闭"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (prefs != null) {
                            prefs.edit().putBoolean(PREF_FP_AUTO_OFFERED, true).apply();
                        }
                        clearFingerprintEnrollment();
                        toast(tr("指纹解锁已关闭"));
                        render();
                    }
                })
                .show();
    }

    private void startFingerprintUnlock() {
        if (!isFingerprintEnabled() || biometricPromptRunning) {
            return;
        }
        if (vaultNeedsKdfUpgrade()) {
            toast(tr("请先用主密码解锁一次，以升级加密参数"));
            return;
        }
        try {
            SecretKey key = (SecretKey) loadKeyStore().getKey(FP_KEY_ALIAS, null);
            if (key == null) {
                clearFingerprintEnrollment();
                toast(tr("指纹密钥已失效，请用主密码解锁并重新启用指纹"));
                if (screen == SCREEN_UNLOCK) {
                    render();
                }
                return;
            }
            String ivText = prefs.getString(PREF_FP_IV, null);
            if (ivText == null) {
                clearFingerprintEnrollment();
                toast(tr("指纹数据不完整，请用主密码解锁"));
                if (screen == SCREEN_UNLOCK) {
                    render();
                }
                return;
            }
            byte[] iv = Base64.decode(ivText, Base64.NO_WRAP);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
            showBiometricPrompt(cipher, BIO_MODE_UNLOCK);
        } catch (KeyPermanentlyInvalidatedException e) {
            clearFingerprintEnrollment();
            toast(tr("指纹密钥已失效，请用主密码解锁并重新启用指纹"));
            if (screen == SCREEN_UNLOCK) {
                render();
            }
        } catch (UnrecoverableKeyException e) {
            clearFingerprintEnrollment();
            toast(tr("指纹密钥已失效，请用主密码解锁并重新启用指纹"));
            if (screen == SCREEN_UNLOCK) {
                render();
            }
        } catch (Exception e) {
            toast(tr("指纹解锁不可用，请用主密码"));
        }
    }

    private void showBiometricPrompt(final Cipher cipher, int mode) {
        if (biometricPromptRunning) {
            return;
        }
        biometricMode = mode;
        biometricPromptRunning = true;
        try {
            boolean enrolling = mode == BIO_MODE_ENABLE;
            BiometricPrompt.Builder builder = new BiometricPrompt.Builder(this)
                    .setTitle(enrolling ? tr("启用指纹解锁") : tr("指纹解锁"))
                    .setSubtitle(enrolling ? tr("验证指纹以绑定密码本") : tr("验证指纹以解锁"))
                            .setNegativeButton(enrolling ? tr("取消") : tr("使用主密码"), getMainExecutor(),
                            new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    biometricPromptRunning = false;
                                }
                            });
            biometricPrompt = builder.build();
            biometricPrompt.authenticate(
                    new BiometricPrompt.CryptoObject(cipher),
                    new CancellationSignal(),
                    getMainExecutor(),
                    new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationError(int errorCode, CharSequence errString) {
                            biometricPromptRunning = false;
                            if (errorCode == BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                                    || errorCode == BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED) {
                                return;
                            }
                            if (errString != null
                                    && (tr("使用主密码").contentEquals(errString) || tr("取消").contentEquals(errString))) {
                                return;
                            }
                            toast(errString != null ? errString.toString() : tr("指纹验证失败"));
                        }

                        @Override
                        public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                            biometricPromptRunning = false;
                            if (biometricMode == BIO_MODE_ENABLE) {
                                finishFingerprintEnrollment(result);
                            } else if (biometricMode == BIO_MODE_UNLOCK) {
                                finishFingerprintUnlock(result);
                            }
                        }

                        @Override
                        public void onAuthenticationFailed() {
                        }
                    });
        } catch (Exception e) {
            biometricPromptRunning = false;
            toast(tr("无法启动指纹验证"));
        }
    }

    private void finishFingerprintEnrollment(BiometricPrompt.AuthenticationResult result) {
        try {
            BiometricPrompt.CryptoObject cryptoObject = result.getCryptoObject();
            if (cryptoObject == null || cryptoObject.getCipher() == null || masterKey == null) {
                throw new Exception(tr("没有可用的指纹加密结果"));
            }
            Cipher cipher = cryptoObject.getCipher();
            byte[] wrapped = cipher.doFinal(masterKey.getEncoded());
            byte[] iv = cipher.getIV();
            if (iv == null || wrapped == null || prefs == null) {
                throw new Exception(tr("没有可用的指纹数据"));
            }
            prefs.edit()
                    .putString(PREF_FP_IV, Base64.encodeToString(iv, Base64.NO_WRAP))
                    .putString(PREF_FP_CT, Base64.encodeToString(wrapped, Base64.NO_WRAP))
                    .apply();
            toast(tr("已启用指纹解锁"));
            if (screen == SCREEN_LIST) {
                render();
            }
        } catch (Exception e) {
            clearFingerprintEnrollment();
            toast(tr("启用指纹解锁失败"));
        }
    }

    private void finishFingerprintUnlock(BiometricPrompt.AuthenticationResult result) {
        try {
            BiometricPrompt.CryptoObject cryptoObject = result.getCryptoObject();
            if (cryptoObject == null || cryptoObject.getCipher() == null || prefs == null) {
                throw new Exception(tr("没有可用的指纹解密结果"));
            }
            String ctText = prefs.getString(PREF_FP_CT, null);
            if (ctText == null) {
                throw new Exception(tr("缺少指纹数据"));
            }
            byte[] wrapped = Base64.decode(ctText, Base64.NO_WRAP);
            byte[] rawKey = cryptoObject.getCipher().doFinal(wrapped);
            if (rawKey.length != 32) {
                throw new Exception(tr("指纹密钥长度不正确"));
            }
            SecretKeySpec key = new SecretKeySpec(rawKey, "AES");
            byte[] bytes = readFile(vaultFile());
            ParsedVault parsed = decryptVaultWithKey(bytes, key);
            if (parsed == null) {
                throw new Exception(tr("密码本解密失败"));
            }
            applyVault(parsed);
            screen = SCREEN_LIST;
            render();
        } catch (Exception e) {
            clearFingerprintEnrollment();
            toast(tr("指纹解锁失败，请用主密码解锁"));
            if (screen == SCREEN_UNLOCK) {
                render();
            }
        }
    }

    private TextView title(String text) {
        return textView(text, 25, true);
    }

    private TextView textView(String text, float size, boolean bold) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(COLOR_TEXT);
        if (bold) {
            view.setTypeface(serifTheme
                    ? Typeface.create(Typeface.SERIF, Typeface.BOLD)
                    : Typeface.DEFAULT_BOLD);
        }
        return view;
    }

    private TextView label(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(13);
        view.setTextColor(COLOR_MUTED);
        return view;
    }

    private TextView desc(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(14);
        view.setTextColor(COLOR_MUTED);
        return view;
    }

    private Button button(String text) {
        Button button = new Button(this);
        button.setText(text);
        styleButton(button, false);
        return button;
    }

    private Button primaryButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        styleButton(button, true);
        return button;
    }

    private int buttonCorner() {
        if (themeId == 3) {
            return 18;
        }
        if (themeId == 5 || themeId == 6) {
            return 16;
        }
        return 14;
    }

    private GradientDrawable primaryButtonBackground() {
        if (themeId == 5 || themeId == 6) {
            GradientDrawable gradient = new GradientDrawable(
                    GradientDrawable.Orientation.LEFT_RIGHT,
                    new int[]{COLOR_ACCENT, COLOR_ACCENT_DARK});
            gradient.setCornerRadius(dp(buttonCorner()));
            return gradient;
        }
        return roundedBackground(COLOR_ACCENT, buttonCorner(), 0, 0);
    }

    private GradientDrawable neutralButtonBackground() {
        int radius = buttonCorner();
        if (themeId == 3) {
            return roundedBackground(COLOR_CARD, radius, COLOR_BORDER, 1);
        }
        return roundedBackground(COLOR_CONTROL, radius, 0, 0);
    }

    private void styleButton(Button button, boolean primary) {
        button.setAllCaps(false);
        button.setTextSize(14);
        button.setTextColor(primary ? COLOR_ACCENT_TEXT : COLOR_CONTROL_TEXT);
        button.setBackground(primary ? primaryButtonBackground() : neutralButtonBackground());
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setMinHeight(dp(42));
        button.setMinimumHeight(dp(42));
        button.setPadding(dp(14), dp(10), dp(14), dp(10));
    }

    private Button smallButton(String text) {
        Button button = button(text);
        button.setTextSize(12);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setPadding(dp(4), dp(4), dp(4), dp(4));
        return button;
    }

    private Button topButton(String text) {
        Button button = button(text);
        button.setTextSize(13);
        button.setAllCaps(false);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setMinHeight(dp(44));
        button.setMinimumHeight(dp(44));
        button.setPadding(dp(8), dp(4), dp(8), dp(4));
        return button;
    }

    private EditText field(String hint, int inputType) {
        EditText edit = new EditText(this);
        edit.setHint(hint);
        edit.setInputType(inputType);
        edit.setTextSize(16);
        edit.setTextColor(COLOR_TEXT);
        edit.setHintTextColor(COLOR_FAINT);
        edit.setSingleLine((inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) == 0);
        if ((inputType & InputType.TYPE_MASK_VARIATION) == InputType.TYPE_TEXT_VARIATION_PASSWORD) {
            edit.setTransformationMethod(new StarPasswordTransformation());
        }
        int radius = themeId == 3 ? 10 : ((themeId == 5 || themeId == 6) ? 14 : 12);
        edit.setBackground(roundedBackground(COLOR_FIELD, radius, COLOR_BORDER, 1));
        edit.setPadding(dp(14), dp(12), dp(14), dp(12));
        edit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                scheduleIdleLock();
            }
        });
        return edit;
    }

    private void addTo(LinearLayout parent, View view, int topDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(topDp);
        parent.addView(view, params);
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }
}
