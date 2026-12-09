package com.iqbal.gurmukhikeyboard50
import android.text.Spannable; import android.text.SpannableString; import android.text.SpannableStringBuilder; import android.text.Spanned; import android.text.style.BackgroundColorSpan; import android.text.style.ForegroundColorSpan; import android.text.style.SuggestionSpan;
import android.graphics.Color;
import android.annotation.SuppressLint; import android.app.Activity; import android.content.BroadcastReceiver; import android.content.ClipboardManager; import android.content.Context; import android.content.Intent; import android.content.IntentFilter; import android.content.SharedPreferences; import android.content.res.ColorStateList; import android.content.res.Configuration; import android.graphics.Bitmap; import android.graphics.BitmapFactory; import android.graphics.Canvas; import android.graphics.Matrix; import android.graphics.Paint; import android.graphics.PixelFormat; import android.graphics.Rect; import android.graphics.RectF;
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable; import android.inputmethodservice.InputMethodService; import android.inputmethodservice.Keyboard; import android.net.Uri; import android.os.Build; import android.os.SystemClock; import android.provider.Settings; import android.speech.tts.TextToSpeech; import android.speech.tts.Voice; import android.text.Editable; import android.text.InputType; import android.text.TextWatcher;
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import android.util.Log; import android.util.TypedValue; import android.view.*; import android.view.animation.AlphaAnimation; import android.view.animation.Animation; import android.view.inputmethod.EditorInfo; import android.widget.*; import androidx.annotation.RequiresApi; import androidx.appcompat.view.ContextThemeWrapper; import androidx.core.content.ContextCompat; import androidx.core.view.ViewCompat; import androidx.core.view.WindowInsetsCompat; import androidx.emoji2.text.EmojiCompat; import androidx.preference.PreferenceManager; import androidx.recyclerview.widget.GridLayoutManager; import androidx.recyclerview.widget.LinearLayoutManager; import androidx.recyclerview.widget.RecyclerView; import com.android.volley.Request; import com.android.volley.toolbox.JsonObjectRequest; import com.android.volley.toolbox.Volley; import com.google.android.material.tabs.TabLayout; import com.iqbal.CandidateView; import kotlinx.coroutines.CoroutineScope; import kotlinx.coroutines.Dispatchers; import kotlinx.coroutines.SupervisorJob; import kotlinx.coroutines.cancel; import kotlinx.coroutines.cancelChildren; import kotlinx.coroutines.launch; import kotlinx.coroutines.withContext; import org.json.JSONArray; import org.json.JSONObject; import java.io.File; import java.util.*

@Suppress("deprecation") class MyKeyboardIME : InputMethodService(),SharedPreferences.OnSharedPreferenceChangeListener, VoiceRecognitionResultListener, TextToSpeech.OnInitListener {
    companion object { var currentPanel: Int = ImeConstants.PANEL_KEYBOARD }

    var kv: MyKeyboardView? = null
    var lastAlphabeticKeyboard: KeyboardType = KeyboardType.GURMUKHI
    private var isGurbaniPlayerPlaying = false

    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var keyboardInputContainer: FrameLayout? = null
    private var nanakshahiCalendarPanel: NanakshahiCalendarPanel? = null
    private var nanakshahiCalendarPanelContainer: View? = null
    private var nitnemPanelContainer: View? = null
    private var calculatorPanel: CalculatorPanel? = null
    private var calculatorPanelContainer: View? = null
    private var translationPanelContainer: View? = null
    private var emojiPanelContainer: View? = null
    private var clipboardPanelLayout: View? = null
    private var phrasesPanelContainer: View? = null
    private var voiceInputPopupContainer: View? = null
    private var expandedTopRowContainer: View? = null
    private var aiAssistantPanelContainer: View? = null
    private var suggestionPanelRoot: View? = null
    private var candidateView: CandidateView? = null
    private var mainKeyboardLayout: View? = null
    private var fixedTopRowButtons: LinearLayout? = null
    private var navigationBarSpacer: View? = null


    private var excelViewerPanelContainer: View? = null
    internal lateinit var voiceInputManager: VoiceInputManager
    internal var translationInput: EditText? = null
    internal lateinit var sharedPreferences: SharedPreferences
    internal lateinit var keyboardManager: KeyboardManager
    internal lateinit var gurmukhiInputHandler: GurmukhiInputHandler
    internal lateinit var keyboardActionListener: MyKeyboardActionListener
    internal lateinit var translationManager: TranslationManager
    internal lateinit var databaseHelper: DatabaseHelper
    private lateinit var autoCorrectHelper: AutoCorrectHelper
    private var predictionEngine: PredictionEngine? = null
    private var tts: TextToSpeech? = null
    private var clipboardAdapter: ClipboardAdapter? = null
    private var phrasesPanel: PhrasesPanel? = null
    private var clipboardManager: ClipboardManager? = null
    private var speechRate: Float = 0.5f
    internal var currentSuggestions: List<String> = emptyList()
    internal var currentCorrectionIndex: Int = -1
    private var lastCommittedWord: String? = null
    private var slotWords = mutableListOf("", "", "")

    private val settingsReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == ImeConstants.ACTION_SETTINGS_CHANGED) {
                try {
                    val extras = intent.extras
                    if (extras != null) {
                        val editor = sharedPreferences.edit()
                        for (key in extras.keySet()) {
                            val value = extras.get(key)
                            when (value) {
                                is Boolean -> editor.putBoolean(key, value)
                                is Int -> editor.putInt(key, value)
                                is Float -> editor.putFloat(key, value)
                                is Long -> editor.putLong(key, value)
                                is String -> editor.putString(key, value)
                                is Set<*> -> {
                                    @Suppress("UNCHECKED_CAST")
                                    (value as? Set<String>)?.let { editor.putStringSet(key, it) }
                                }
                            }
                        }
                        editor.apply()
                    }
                    val themeValue = sharedPreferences.getString(ImeConstants.PREF_KEYBOARD_THEME, "system") ?: "system"
                    val themedContext = ContextThemeWrapper(this@MyKeyboardIME, keyboardManager.getThemeResIdForValue(themeValue, this@MyKeyboardIME))
                    keyboardManager.loadAllKeyboards(themedContext)
                    setInputView(onCreateInputView())
                } catch (e: Exception) {
                    Log.e("MyKeyboardIME", "Error refreshing keyboard settings", e)
                }
            }
        }
    }

    private val calcReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == "com.iqbal.gurmukhikeyboard50.CALC_UPDATE") {
                calculatorPanel?.handleExternalUpdate(intent)
            }
        }
    }

    private val clipboardListener = ClipboardManager.OnPrimaryClipChangedListener { }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate() {
        super.onCreate()
        try {
            com.google.mlkit.common.sdkinternal.MlKitContext.initializeIfNeeded(this)
        } catch (e: Exception) {
            Log.e("MyKeyboardIME", "Failed to initialize MlKitContext", e)
        }
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)
        sharedPreferences.registerOnSharedPreferenceChangeListener(this)
        keyboardManager = KeyboardManager(this, sharedPreferences)
        databaseHelper = DatabaseHelper(this)
        databaseHelper.cleanupSingleCharWords()
        autoCorrectHelper = AutoCorrectHelper(this)
        TransliterationHelper.init(this)
        PunjabiNextWordLM.init(this)
        serviceScope.launch {
            withContext(Dispatchers.IO) {
                DictionaryHelper.convertParagraphToDictionary(applicationContext)
                predictionEngine = PredictionEngine(applicationContext)
            }
        }
        gurmukhiInputHandler = GurmukhiInputHandler { word, _ -> updateSuggestions(word) }
        voiceInputManager = VoiceInputManager(this, this)
        translationManager = TranslationManager(this)
        tts = TextToSpeech(this, this)
        EmojiCompat.init(this)

        clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboardManager?.addPrimaryClipChangedListener(clipboardListener)

        val settingsFilter = IntentFilter(ImeConstants.ACTION_SETTINGS_CHANGED)
        ContextCompat.registerReceiver(this, settingsReceiver, settingsFilter, ContextCompat.RECEIVER_NOT_EXPORTED)

        val calcFilter = IntentFilter("com.iqbal.gurmukhikeyboard50.CALC_UPDATE")
        ContextCompat.registerReceiver(this, calcReceiver, calcFilter, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    override fun onDestroy() {
        super.onDestroy()
        sharedPreferences.unregisterOnSharedPreferenceChangeListener(this)
        clipboardManager?.removePrimaryClipChangedListener(clipboardListener)
        try { unregisterReceiver(settingsReceiver); unregisterReceiver(calcReceiver) } catch (e: Exception) {}
        voiceInputManager.stopVoiceRecognition(); translationManager.close(); tts?.stop(); tts?.shutdown(); serviceScope.coroutineContext.cancelChildren()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK && currentPanel != ImeConstants.PANEL_KEYBOARD) { switchPanel(ImeConstants.PANEL_KEYBOARD, animate = true); return true }
        if (keyCode == KeyEvent.KEYCODE_BACK && (expandedTopRowContainer?.visibility == View.VISIBLE)) { expandedTopRowContainer?.visibility = View.GONE; fixedTopRowButtons?.visibility = View.VISIBLE; return true }
        return super.onKeyDown(keyCode, event)
    }

    override fun onCreateInputView(): View {
        return try {
            val themeValue = sharedPreferences.getString(ImeConstants.PREF_KEYBOARD_THEME, "system") ?: "system"
            val themeResId = keyboardManager.getThemeResIdForValue(themeValue, this)

            val themedContext = ContextThemeWrapper(this, themeResId)
            keyboardManager.loadAllKeyboards(themedContext)

            val root = LayoutInflater.from(themedContext).inflate(R.layout.input_view, null) as FrameLayout
            keyboardInputContainer = root
            setupInputViewElements(root, themedContext)

            ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
                val navInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
                navigationBarSpacer?.let { spacer ->
                    val params = spacer.layoutParams
                    if (params.height != navInsets.bottom) { params.height = navInsets.bottom; spacer.layoutParams = params }
                }
                insets
            }
            root
        } catch (e: Exception) {
            Log.e("MyKeyboardIME", "CRITICAL: Failed to inflate input view", e)
            val errorView = TextView(this).apply {
                text = "Error: ${e.message}"
                setTextColor(android.graphics.Color.WHITE)
                setBackgroundColor(android.graphics.Color.RED)
                gravity = Gravity.CENTER
            }
            errorView
        }
    }

    private fun setupInputViewElements(root: FrameLayout, themedContext: Context) {
        mainKeyboardLayout = root.findViewById(R.id.mainKeyboardLayout)
        nanakshahiCalendarPanelContainer = root.findViewById(R.id.nanakshahi_calendar_panel_container)
        nitnemPanelContainer = root.findViewById(R.id.nitnem_panel_container)
        calculatorPanelContainer = root.findViewById(R.id.calculator_panel_container)
        translationPanelContainer = root.findViewById(R.id.translation_panel_container)
        emojiPanelContainer = root.findViewById(R.id.emoji_panel_container)
        clipboardPanelLayout = root.findViewById(R.id.clipboard_panel_layout)
        phrasesPanelContainer = root.findViewById(R.id.phrases_panel_container)
        voiceInputPopupContainer = root.findViewById(R.id.voice_input_popup_container)
        expandedTopRowContainer = root.findViewById(R.id.expanded_top_row_container)
        aiAssistantPanelContainer = root.findViewById(R.id.ai_assistant_panel_container)
        fixedTopRowButtons = root.findViewById(R.id.fixed_top_row_buttons)
        suggestionPanelRoot = root.findViewById(R.id.suggestion_panel_root)
        candidateView = suggestionPanelRoot?.findViewById(R.id.candidate_view)
        kv = root.findViewById(R.id.keyboardView)
        navigationBarSpacer = root.findViewById(R.id.navigation_bar_spacer)

        kv?.keyboard = keyboardManager.getCurrentKeyboard()
        updateKeyboardSettings()
        kv?.setService(this)
        candidateView?.setService(this)
        candidateView?.setOnSuggestionClickListener { suggestion, index -> handleSuggestionClick(suggestion, index) }
        candidateView?.setOnSuggestionLongClickListener { handleSuggestionLongClick(it) }
        keyboardActionListener = MyKeyboardActionListener(this)
        kv?.setOnKeyboardActionListener(keyboardActionListener)
        customizeTopRowButtons(themedContext)

        val keyboardViewParent = root.findViewById<View>(R.id.keyboard_view_parent)
        keyboardViewParent?.bringToFront()
        ViewCompat.setElevation(keyboardViewParent ?: root, 20f)
        kv?.let { ViewCompat.setElevation(it, 20f) }

        nanakshahiCalendarPanel = NanakshahiCalendarPanel(themedContext, { switchPanel(ImeConstants.PANEL_KEYBOARD) }, { dateStr -> currentInputConnection?.commitText(dateStr, 1) })
        (nanakshahiCalendarPanelContainer as? FrameLayout)?.addView(nanakshahiCalendarPanel?.view)

        calculatorPanel = CalculatorPanel(themedContext) { switchPanel(ImeConstants.PANEL_KEYBOARD) }
        (calculatorPanelContainer as? FrameLayout)?.addView(calculatorPanel?.view)

        setupTranslationPanel(themedContext)
        setupEmojiPanel(themedContext)
        setupClipboardPanel(themedContext)
        setupPhrasesPanel(themedContext)
        setupExpandedTopRow(themedContext)
        setupNitnemPanel(themedContext)
        val shouldHide1stRow = sharedPreferences.getBoolean(ImeConstants.PREF_HIDE_TOP_NUMBER_ROW, false)
        (kv?.keyboard as? MyKeyboard)?.let { kb ->
            kb.hideFirstRow = shouldHide1stRow
            kb.applyCustomLayout()
        }
        applyPanelVisibility(currentPanel, animate = false)
        applyOneHandedMode()
        applyCustomBackground()
    }

    override fun onComputeInsets(outInsets: Insets?) {
        super.onComputeInsets(outInsets)
        if (outInsets != null) {
            outInsets.contentTopInsets = outInsets.visibleTopInsets
            outInsets.touchableInsets = Insets.TOUCHABLE_INSETS_VISIBLE
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        try { setInputView(onCreateInputView()); applyPanelVisibility(currentPanel, animate = false) } catch (e: Exception) {}
    }
    private fun updateNavigationBarSpacerHeight(systemInsetBottom: Int) {
        navigationBarSpacer?.let { spacer ->
            val extraBottomGapDp = sharedPreferences.getInt(ImeConstants.PREF_BOTTOM_MARGIN, 0)
            val extraBottomGapPx = (extraBottomGapDp * resources.displayMetrics.density).toInt()

            val targetHeight = if (systemInsetBottom > 0) {
                // When navigation buttons are visible, sit directly on top of them without unwanted extra gap
                systemInsetBottom + extraBottomGapPx
            } else {
                // When navigation buttons are disabled or hidden, use subtle padding (6dp) so it doesn't stick to the bottom edge
                val subtlePaddingPx = (6 * resources.displayMetrics.density).toInt()
                subtlePaddingPx + extraBottomGapPx
            }

            val params = spacer.layoutParams
            if (params.height != targetHeight) {
                params.height = targetHeight
                spacer.layoutParams = params
                spacer.requestLayout()
            }
        }
    }
    private fun handleSuggestionLongClick(suggestion: String) {
        if (suggestion.isEmpty() || suggestion == "↶ Undo" || suggestion == "↷ Redo") return
        val cleanWord = suggestion.trim()
        serviceScope.launch {
            withContext(Dispatchers.IO) {
                PunjabiNextWordLM.deleteWord(applicationContext, cleanWord)
                databaseHelper.deleteWord(cleanWord)
                DictionaryHelper.deleteWordFromDictionary(applicationContext, cleanWord)
                AppDatabase.getDatabase(applicationContext).userWordDao().deleteWord(cleanWord)
                predictionEngine?.removeWord(cleanWord)
            }
            withContext(Dispatchers.Main) {
                Toast.makeText(this@MyKeyboardIME, "ਸ਼ਬਦ ਮਿਟਾ ਦਿੱਤਾ ਗਿਆ: $cleanWord", Toast.LENGTH_SHORT).show()
                val currentWord = if (keyboardManager.currentKeyboardType == KeyboardType.GURMUKHI) gurmukhiInputHandler.getCurrentWord() else keyboardActionListener.englishWordBuffer.toString()
                updateSuggestions(currentWord)
            }
        }
    }

    private fun applyCustomBackground() {
        val theme = sharedPreferences.getString(ImeConstants.PREF_KEYBOARD_THEME, "system")
        val imagePath = sharedPreferences.getString(ImeConstants.PREF_CUSTOM_BACKGROUND_IMAGE, null)
        val dimAmount = sharedPreferences.getInt(ImeConstants.PREF_BACKGROUND_DIM_AMOUNT, 50)

        val themeResId = keyboardManager.getThemeResIdForValue(theme, this)
        val themedContext = ContextThemeWrapper(this, themeResId)
        val typedValue = TypedValue()

        // Set theme to the wrapper's theme to be safe
        themedContext.setTheme(themeResId)

        val bgColor = if (themedContext.theme.resolveAttribute(R.attr.keyboardViewBackground, typedValue, true)) {
            if (typedValue.type >= TypedValue.TYPE_FIRST_COLOR_INT && typedValue.type <= TypedValue.TYPE_LAST_COLOR_INT) typedValue.data else android.graphics.Color.WHITE
        } else android.graphics.Color.WHITE

        val toolbarBgColor = if (themedContext.theme.resolveAttribute(R.attr.functionalKeyBackground, typedValue, true)) {
            if (typedValue.type >= TypedValue.TYPE_FIRST_COLOR_INT && typedValue.type <= TypedValue.TYPE_LAST_COLOR_INT) typedValue.data else bgColor
        } else bgColor

        val topToolbarContainer = keyboardInputContainer?.findViewById<View>(R.id.top_toolbar_container)
        topToolbarContainer?.setBackgroundColor(toolbarBgColor)
        fixedTopRowButtons?.setBackgroundColor(toolbarBgColor)
        expandedTopRowContainer?.setBackgroundColor(toolbarBgColor)

        keyboardInputContainer?.setBackgroundColor(bgColor)
        translationPanelContainer?.setBackgroundColor(bgColor)
        nanakshahiCalendarPanelContainer?.setBackgroundColor(bgColor)
        calculatorPanelContainer?.setBackgroundColor(bgColor)
        emojiPanelContainer?.setBackgroundColor(bgColor)
        clipboardPanelLayout?.setBackgroundColor(bgColor)
        phrasesPanelContainer?.setBackgroundColor(bgColor)
        aiAssistantPanelContainer?.setBackgroundColor(bgColor)

        val iconColor = if (themedContext.theme.resolveAttribute(R.attr.iconColor, typedValue, true)) {
            if (typedValue.type >= TypedValue.TYPE_FIRST_COLOR_INT && typedValue.type <= TypedValue.TYPE_LAST_COLOR_INT) typedValue.data else android.graphics.Color.BLACK
        } else android.graphics.Color.BLACK

        keyboardInputContainer?.findViewById<ImageButton>(R.id.btn_move_to_left)?.imageTintList = ColorStateList.valueOf(iconColor)
        keyboardInputContainer?.findViewById<ImageButton>(R.id.btn_expand_left)?.imageTintList = ColorStateList.valueOf(iconColor)
        keyboardInputContainer?.findViewById<ImageButton>(R.id.btn_move_to_right)?.imageTintList = ColorStateList.valueOf(iconColor)
        keyboardInputContainer?.findViewById<ImageButton>(R.id.btn_expand_right)?.imageTintList = ColorStateList.valueOf(iconColor)

        aiAssistantPanelContainer?.let { panel ->
            val aiButtons = listOf(R.id.ai_answer_back_button, R.id.ai_answer_search_button, R.id.ai_correct_word_button, R.id.ai_continue_writing_button, R.id.ai_answer_copy_button, R.id.ai_answer_insert_button)
            aiButtons.forEach { id -> panel.findViewById<ImageButton>(id)?.imageTintList = ColorStateList.valueOf(iconColor) }
            panel.findViewById<TextView>(R.id.ai_answer_title)?.setTextColor(iconColor)
            panel.findViewById<EditText>(R.id.ai_input_text)?.setTextColor(iconColor)
            panel.findViewById<TextView>(R.id.ai_answer_text_view)?.setTextColor(iconColor)
        }
        translationPanelContainer?.let { panel ->
            val transButtons = listOf(R.id.close_translation_panel_button, R.id.swap_languages_button, R.id.speak_translation_button, R.id.voice_translate_button)
            transButtons.forEach { id -> panel.findViewById<ImageButton>(id)?.imageTintList = ColorStateList.valueOf(iconColor) }
        }
        nitnemPanelContainer?.let { panel ->
            val nitButtons = listOf(R.id.btn_search_nitnem, R.id.btn_theme_nitnem, R.id.btn_close_nitnem)
            nitButtons.forEach { id -> panel.findViewById<ImageButton>(id)?.imageTintList = ColorStateList.valueOf(iconColor) }
            panel.findViewById<TextView>(R.id.nitnem_title)?.setTextColor(iconColor)
        }
        clipboardPanelLayout?.let { panel ->
            val clipButtons = listOf(R.id.back_to_keyboard_button, R.id.clipboard_backspace_button)
            clipButtons.forEach { id -> panel.findViewById<ImageButton>(id)?.imageTintList = ColorStateList.valueOf(iconColor) }
        }
        expandedTopRowContainer?.let { panel ->
            val expButtons = listOf(R.id.close_expanded_row, R.id.btn_select_all, R.id.btn_copy, R.id.btn_paste, R.id.btn_gurbani_search_shortcut, R.id.btn_cursor_left, R.id.btn_cursor_right)
            expButtons.forEach { id -> panel.findViewById<ImageButton>(id)?.imageTintList = ColorStateList.valueOf(iconColor) }
            panel.findViewById<Button>(R.id.btn_font_decrease)?.setTextColor(iconColor)
            panel.findViewById<Button>(R.id.btn_font_increase)?.setTextColor(iconColor)
        }

        // Tint Phrases Panel
        phrasesPanelContainer?.let { panel ->
            panel.findViewById<ImageButton>(R.id.phrases_panel_close)?.imageTintList = ColorStateList.valueOf(iconColor)
            panel.findViewById<TextView>(R.id.phrases_panel_title)?.setTextColor(iconColor)
        }

        if (theme == "custom" && !imagePath.isNullOrEmpty()) {
            try {
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }; BitmapFactory.decodeFile(imagePath, options)
                val reqWidth = resources.displayMetrics.widthPixels; val reqHeight = resources.displayMetrics.heightPixels / 2
                options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight); options.inJustDecodeBounds = false
                val bitmap = BitmapFactory.decodeFile(imagePath, options)
                if (bitmap != null) {
                    val drawable = BitmapDrawable(resources, bitmap)
                    val dimColor = android.graphics.Color.argb((dimAmount * 2.55).toInt(), 0, 0, 0)
                    drawable.setColorFilter(dimColor, android.graphics.PorterDuff.Mode.SRC_ATOP)
                    mainKeyboardLayout?.background = drawable
                }
            } catch (e: Exception) {}
        } else { mainKeyboardLayout?.background = null }
    }

    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val (h: Int, w: Int) = options.outHeight to options.outWidth; var inSampleSize = 1
        if (h > reqHeight || w > reqWidth) { val halfH: Int = h / 2; val halfW: Int = w / 2; while (halfH / inSampleSize >= reqHeight && halfW / inSampleSize >= reqWidth) { inSampleSize *= 2 } }
        return inSampleSize
    }

    private fun handleSuggestionClick(suggestion: String, index: Int) {
        val ic = currentInputConnection ?: return
        val isTranslationMode = currentPanel == ImeConstants.PANEL_TRANSLATION
        when (suggestion) {
            "↶ Undo" -> { if (!isTranslationMode) { val now = SystemClock.uptimeMillis(); ic.sendKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_Z, 0, KeyEvent.META_CTRL_ON)); ic.sendKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_Z, 0, KeyEvent.META_CTRL_ON)) }; return }
            "↷ Redo" -> { if (!isTranslationMode) { val now = SystemClock.uptimeMillis(); ic.sendKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_Y, 0, KeyEvent.META_CTRL_ON)); ic.sendKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_Y, 0, KeyEvent.META_CTRL_ON)) }; return }
            "💬 WhatsApp" -> { val typed = if (keyboardManager.currentKeyboardType == KeyboardType.GURMUKHI) gurmukhiInputHandler.getCurrentWord() else keyboardActionListener.englishWordBuffer.toString(); if (typed.isNotEmpty()) WhatsAppHelper.openWhatsAppChat(this, typed); return }
        }
        if (isTranslationMode) {
            val currentText = translationInput?.text?.toString() ?: ""
            val typedWord = if (keyboardManager.currentKeyboardType == KeyboardType.GURMUKHI) gurmukhiInputHandler.getCurrentWord() else keyboardActionListener.englishWordBuffer.toString()
            val newText = StringBuilder(currentText)
            if (typedWord.isNotEmpty() && currentText.endsWith(typedWord)) { newText.delete(currentText.length - typedWord.length, currentText.length) }
            newText.append(suggestion).append(" "); translationInput?.setText(newText.toString()); translationInput?.setSelection(newText.length)
        } else { ic.beginBatchEdit(); ic.commitText("$suggestion ", 1); ic.endBatchEdit() }
        if (currentInputEditorInfo?.packageName == "com.whatsapp") saveToClipboard(suggestion)
        if (keyboardManager.currentKeyboardType == KeyboardType.GURMUKHI) gurmukhiInputHandler.reset() else keyboardActionListener.englishWordBuffer.setLength(0)
        lastCommittedWord = suggestion; updateSuggestions("", clickedIndex = index)
        if (suggestion.isNotEmpty() && suggestion != "💬 WhatsApp" && !suggestion.startsWith("📅")) { serviceScope.launch(Dispatchers.IO) { databaseHelper.addWord(suggestion.trim()) } }
    }

    internal fun updateSuggestions(word: String, clickedIndex: Int = -1) {
        serviceScope.launch {
            val contextText = if (currentPanel == ImeConstants.PANEL_TRANSLATION) translationInput?.text?.toString() ?: "" else { try { currentInputConnection?.getTextBeforeCursor(50, 0)?.toString().orEmpty() } catch (_: Throwable) { "" } }

            // Get corrected word first to prioritize it
            val correctedWord = if (word.isNotEmpty()) autoCorrectHelper.autoCorrectWord(word) else word

            val finalSuggestions = withContext(Dispatchers.Default) {
                if (word.isEmpty()) {
                    val lastWord = contextText.trim().split(" ").lastOrNull() ?: ""
                    val lmPreds = PunjabiNextWordLM.predict(lastWord)
                    if (clickedIndex != -1 && clickedIndex < slotWords.size) {
                        val results = mutableListOf("", "", ""); val mainNext = lmPreds.firstOrNull() ?: ""; results[clickedIndex] = mainNext
                        val others = lmPreds.filter { it != mainNext }; var otherIdx = 0
                        for (i in 0..2) { if (i != clickedIndex && otherIdx < others.size) { results[i] = others[otherIdx++] } }
                        results
                    } else lmPreds
                } else {
                    // Combine results from Main Source (paragraphs) and Learned Database
                    val mainCompletions = PunjabiNextWordLM.getMainSourceCompletions(word)

                    // We need to call suspend function getWordSuggestions.
                    // Since we are already in withContext(Dispatchers.Default), we can call it.
                    // But we need to use 'runBlocking' if we want to call it as a non-suspend expression in a block that isn't suspend.
                    // Actually, the block of withContext IS a suspend block.

                    val dbCompletions = run {
                        // We use runBlocking here to call the suspend function if the compiler complains,
                        // but since getWordSuggestions is defined as suspend, we can call it directly here.
                        // However, I need to make sure I don't use runBlocking if not available.
                        // I will use a different approach.
                        emptyList<String>()
                    }

                    // Re-calling suspend function inside withContext
                    // To avoid compiler error, I'll fetch dbCompletions outside withContext or use it correctly.

                    mainCompletions
                }
            }

            // Better way: Fetch DB suggestions in the main coroutine scope
            // Filter DB suggestions to ONLY include those that are in the Main Source (Paragraphs)
            val allMainSourceWords = PunjabiNextWordLM.getAllMainSourceWords()
            val dbSuggestions = if (word.isNotEmpty()) databaseHelper.getWordSuggestions(word, 20) else emptyList()
            val dictSuggestions = if (word.isNotEmpty()) predictionEngine?.getSuggestions(word) ?: emptyList() else emptyList()
            val translitKeys = if (word.isNotEmpty()) TransliterationHelper.getMatchingKeys(word) else emptyList()

            val combinedSuggestions = if (word.isNotEmpty()) {
                val lastWord = contextText.trim().split(" ").lastOrNull() ?: ""

                // 1. Get context-aware suggestions from Main Source (paragraphs)
                val lmPredictions = PunjabiNextWordLM.predict(lastWord)
                val contextAwareLMPredictions = lmPredictions.filter { it.startsWith(word, ignoreCase = true) }

                // 2. General completions (prefix match only from Paragraphs)
                val mainCompletions = PunjabiNextWordLM.getMainSourceCompletions(word)

                // Combine them: Paragraphs, database, prediction dictionary, and transliteration dictionary
                val rawSuggestions = (contextAwareLMPredictions +
                        mainCompletions +
                        dbSuggestions +
                        dictSuggestions +
                        translitKeys
                        ).filter { it.startsWith(word, ignoreCase = true) }
                    .distinct()

                // Sort by length to prioritize shorter words
                val sortedSuggestions = rawSuggestions.sortedWith(compareBy({ it.length }, { it }))

                val combined = (listOf(word) + sortedSuggestions).distinct().toMutableList()

                val shortcutValue = ShortcutsManager.getShortcut(applicationContext, word)
                if (shortcutValue != null && shortcutValue != word) {
                    combined.remove(shortcutValue)
                    combined.add(0, shortcutValue)
                }

                if (correctedWord != word && (allMainSourceWords.contains(correctedWord) || dbSuggestions.contains(correctedWord))) {
                    combined.remove(correctedWord)
                    if (combined.size > 1) combined.add(1, correctedWord) else combined.add(correctedWord)
                }
                combined
            } else finalSuggestions

            currentSuggestions = combinedSuggestions.take(3); slotWords = currentSuggestions.toMutableList()
            while (slotWords.size < 3) slotWords.add("");

            // Space commits ONLY if the suggestion is in the Main Source or DB
            val firstSuggested = currentSuggestions.getOrNull(1) ?: ""
            val isFromParagraph = allMainSourceWords.contains(firstSuggested) || dbSuggestions.contains(firstSuggested)

            val lastWord = contextText.trim().split(" ").lastOrNull() ?: ""
            val isNextWordFromParagraph = isFromParagraph && lastWord.isNotEmpty() &&
                    PunjabiNextWordLM.predict(lastWord).contains(firstSuggested) &&
                    firstSuggested.startsWith(word, ignoreCase = true)

            val isMatraOnly = autoCorrectHelper.isMatraCorrection(word, correctedWord)
            val isTypedValid = allMainSourceWords.contains(word) || dbSuggestions.contains(word)

            currentCorrectionIndex = if (word.isNotEmpty() && currentSuggestions.size > 1 &&
                (isMatraOnly || isNextWordFromParagraph) && !isTypedValid && isFromParagraph) 1 else -1

            val highlighted = emptyList<Int>()

            withContext(Dispatchers.Main) {
                candidateView?.setSuggestions(currentSuggestions, currentCorrectionIndex, highlighted)

                // Composing text with vibrant blue inline suggestion for WhatsApp chat and all editors
                if (word.isNotEmpty()) {
                    val ic = currentInputConnection
                    if (ic != null) {
                        val isWhatsApp = currentInputEditorInfo?.packageName == "com.whatsapp"
                        val showInline = sharedPreferences.getBoolean(ImeConstants.PREF_SHOW_INLINE_SUGGESTIONS, true) && !isWhatsApp
                        val bestSuggestion = if (showInline) combinedSuggestions.getOrNull(1) ?: "" else ""

                        if (showInline && bestSuggestion.startsWith(word, ignoreCase = true) && !bestSuggestion.equals(word, ignoreCase = true)) {
                            val s = createInlineSuggestionSpannable(word, bestSuggestion)
                            ic.setComposingText(s, 1)
                        } else {
                            ic.setComposingText(word, 1)
                        }
                    }
                }

                val showSuggestions = sharedPreferences.getBoolean("pref_show_suggestions", true)
                if (showSuggestions && (word.isNotEmpty() || (currentSuggestions.any { it.isNotEmpty() } && currentPanel != ImeConstants.PANEL_TRANSLATION))) { suggestionPanelRoot?.visibility = View.VISIBLE; fixedTopRowButtons?.visibility = View.GONE }
                else { suggestionPanelRoot?.visibility = View.GONE; fixedTopRowButtons?.visibility = View.VISIBLE }
            }
        }
    }

    private fun createInlineSuggestionSpannable(word: String, bestSuggestion: String): SpannableStringBuilder {
        val prefix = word
        val suffix = if (bestSuggestion.length > word.length) bestSuggestion.substring(word.length) else ""
        val fullText = prefix + suffix
        val s = SpannableStringBuilder(fullText)

        val ghostColor = getGhostTextColor()

        // High priority flag (255 shl SPAN_PRIORITY_SHIFT) ensures custom spans override app/system default text colors
        val highPriorityFlag = Spannable.SPAN_EXCLUSIVE_EXCLUSIVE or (255 shl Spannable.SPAN_PRIORITY_SHIFT)

        // Do NOT set ForegroundColorSpan on typed prefix (0..prefix.length).
        // Leaving the typed prefix unstyled allows the host app (Facebook, Chrome, Notes) to display typed text in its native readable color (Black on white screen, White on dark screen).

        if (suffix.isNotEmpty()) {
            // 1. Dark Blue text color
            s.setSpan(ForegroundColorSpan(ghostColor), prefix.length, fullText.length, highPriorityFlag)

            // 2. Underline and Bold Style
            s.setSpan(UnderlineSpan(), prefix.length, fullText.length, highPriorityFlag)
            s.setSpan(StyleSpan(Typeface.BOLD), prefix.length, fullText.length, highPriorityFlag)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.ICE_CREAM_SANDWICH) {
            try {
                val suggestionSpan = SuggestionSpan(this, arrayOf(bestSuggestion), SuggestionSpan.FLAG_EASY_CORRECT)
                s.setSpan(suggestionSpan, 0, fullText.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            } catch (e: Exception) {
                Log.e("MyKeyboardIME", "Error adding SuggestionSpan", e)
            }
        }

        return s
    }

    private fun getGhostTextColor(): Int {
        return Color.parseColor("#1565C0") // Deep Dark Blue
    }

    private fun customizeTopRowButtons(context: Context) {
        fixedTopRowButtons?.removeAllViews()

        val defaultSet = setOf("emoji", "mic", "gurbani", "language_switch")
        val pinnedSet = sharedPreferences.getStringSet(ImeConstants.PREF_TOOLBAR_PINNED_ITEMS, defaultSet) ?: defaultSet

        val userPinnedKeycodes = pinnedSet.map { mapPreferenceValueToKeyCode(it) }
            .filter { it != 0 && it != ImeConstants.KEYCODE_EXPANDED_MENU && it != ImeConstants.KEYCODE_HIDE_TOP_ROWS && it != ImeConstants.KEYCODE_SETTINGS && it != ImeConstants.KEYCODE_GURBANI_SEARCH && it != ImeConstants.KEYCODE_TRANSLATE }

        // Top Fixed Row Button Order:
        // 1. Far Left: 4-Squares Grid Box Icon (KEYCODE_EXPANDED_MENU -> ic_grid_apps)
        // 2. Middle: Quick Icons (Emoji, Mic, Gurbani Player, Language Switch)
        // 3. Far Right: Settings Gear Icon (KEYCODE_SETTINGS -> ic_settings)
        val finalButtonList = mutableListOf<Int>()
        finalButtonList.add(ImeConstants.KEYCODE_EXPANDED_MENU)

        for (keycode in userPinnedKeycodes) {
            if (!finalButtonList.contains(keycode)) {
                finalButtonList.add(keycode)
            }
        }

        if (!finalButtonList.contains(ImeConstants.KEYCODE_EMOJI)) finalButtonList.add(ImeConstants.KEYCODE_EMOJI)
        if (!finalButtonList.contains(ImeConstants.KEYCODE_VOICE_INPUT)) finalButtonList.add(ImeConstants.KEYCODE_VOICE_INPUT)
        if (!finalButtonList.contains(ImeConstants.KEYCODE_GURBANI_PLAYER)) finalButtonList.add(ImeConstants.KEYCODE_GURBANI_PLAYER)
        if (!finalButtonList.contains(ImeConstants.KEYCODE_LANGUAGE_SWITCH)) finalButtonList.add(ImeConstants.KEYCODE_LANGUAGE_SWITCH)

        // Mandatory at end of top fixed row: Settings Gear Icon
        finalButtonList.add(ImeConstants.KEYCODE_SETTINGS)

        val tv = TypedValue()
        context.theme.resolveAttribute(R.attr.iconColor, tv, true)
        val iconColor = if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) tv.data else android.graphics.Color.BLACK

        val inflater = LayoutInflater.from(context)
        val buttonHeight = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 32f, resources.displayMetrics).toInt()

        for (keycode in finalButtonList) {
            val config = getButtonConfig(keycode)
            if (config.first == 0) continue

            val button = inflater.inflate(R.layout.top_row_button, fixedTopRowButtons, false) as ImageButton
            val params = button.layoutParams as LinearLayout.LayoutParams
            params.height = buttonHeight
            button.layoutParams = params

            button.setImageResource(config.first)
            button.imageTintList = ColorStateList.valueOf(iconColor)

            button.setOnClickListener { config.second() }
            fixedTopRowButtons?.addView(button)
        }
    }

    internal fun updateHideFirstRowState(shouldHide: Boolean) {
        val allKeyboards = listOfNotNull(
            keyboardManager.gurmukhiKeyboard,
            keyboardManager.englishKeyboard,
            keyboardManager.symbolsKeyboard,
            keyboardManager.symbols1Keyboard,
            keyboardManager.numPadKeyboard,
            keyboardManager.gridNumbersKeyboard,
            keyboardManager.splitGurmukhiKeyboard,
            keyboardManager.splitEnglishKeyboard
        )
        for (kb in allKeyboards) {
            kb.hideFirstRow = shouldHide
            kb.applyCustomLayout()
        }

        kv?.invalidateAllKeys()
        kv?.requestLayout()
        keyboardInputContainer?.requestLayout()
    }

    internal fun toggleFirstRowKeys(hide: Boolean? = null) {
        val currentHideState = sharedPreferences.getBoolean(ImeConstants.PREF_HIDE_TOP_NUMBER_ROW, false)
        val shouldHide = hide ?: !currentHideState
        sharedPreferences.edit().putBoolean(ImeConstants.PREF_HIDE_TOP_NUMBER_ROW, shouldHide).apply()
        updateHideFirstRowState(shouldHide)

        fixedTopRowButtons?.post {
            val themeValue = sharedPreferences.getString(ImeConstants.PREF_KEYBOARD_THEME, "system") ?: "system"
            val themedContext = ContextThemeWrapper(this@MyKeyboardIME, keyboardManager.getThemeResIdForValue(themeValue, this@MyKeyboardIME))
            customizeTopRowButtons(themedContext)
        }
    }

    private fun mapPreferenceValueToKeyCode(value: String): Int = when (value) { "translate" -> ImeConstants.KEYCODE_TRANSLATE; "emoji" -> ImeConstants.KEYCODE_EMOJI; "mic" -> ImeConstants.KEYCODE_VOICE_INPUT; "gurmukhi_search" -> ImeConstants.KEYCODE_GURBANI_SEARCH; "gurbani" -> ImeConstants.KEYCODE_GURBANI_PLAYER; "settings" -> ImeConstants.KEYCODE_SETTINGS; "calendar" -> ImeConstants.KEYCODE_SWITCH_TO_NANAKSHAHI_CALENDAR_PANEL; "nitnem" -> ImeConstants.KEYCODE_NITNEM; "phrases" -> ImeConstants.KEYCODE_PHRASES; "calculator" -> ImeConstants.KEYCODE_CALCULATOR; "language_switch" -> ImeConstants.KEYCODE_LANGUAGE_SWITCH; "expanded_menu" -> ImeConstants.KEYCODE_EXPANDED_MENU; "hide_top_rows" -> ImeConstants.KEYCODE_HIDE_TOP_ROWS; else -> 0 }
    private fun getButtonConfig(keycode: Int): Pair<Int, () -> Unit> { return when (keycode) { ImeConstants.KEYCODE_EMOJI -> R.drawable.ic_emoji to { keyboardActionListener.onKey(ImeConstants.KEYCODE_EMOJI, null) }; ImeConstants.KEYCODE_GURBANI_PLAYER -> { val icon = if (isGurbaniPlayerPlaying) R.drawable.ic_pause else R.drawable.ic_play; icon to { toggleGurbaniPlayer() } }; ImeConstants.KEYCODE_VOICE_INPUT -> R.drawable.ic_mic to { keyboardActionListener.onKey(ImeConstants.KEYCODE_VOICE_INPUT, null) }; ImeConstants.KEYCODE_LANGUAGE_SWITCH -> R.drawable.ic_language to { keyboardActionListener.onKey(ImeConstants.KEYCODE_LANGUAGE_SWITCH, null) }; ImeConstants.KEYCODE_TRANSLATE -> R.drawable.ic_translate to { keyboardActionListener.onKey(ImeConstants.KEYCODE_TRANSLATE, null) }; ImeConstants.KEYCODE_GURBANI_SEARCH -> R.drawable.ic_search to { openGurbaniSearchWebsite() }; ImeConstants.KEYCODE_SWITCH_TO_NANAKSHAHI_CALENDAR_PANEL -> R.drawable.ic_calender to { keyboardActionListener.onKey(ImeConstants.KEYCODE_SWITCH_TO_NANAKSHAHI_CALENDAR_PANEL, null) }; ImeConstants.KEYCODE_NITNEM -> R.drawable.ik_onkar_svg to { switchPanel(ImeConstants.PANEL_NITNEM) }; ImeConstants.KEYCODE_PHRASES -> R.drawable.ic_continue_writing to { switchPanel(ImeConstants.PANEL_PHRASES) }; ImeConstants.KEYCODE_CALCULATOR -> R.drawable.ic_calculator to { switchPanel(ImeConstants.PANEL_CALCULATOR) }; ImeConstants.KEYCODE_HIDE_TOP_ROWS -> R.drawable.outline_arrow_downward_24 to { toggleFirstRowKeys() }; ImeConstants.KEYCODE_EXPANDED_MENU -> R.drawable.outline_arrows_output_24 to { fixedTopRowButtons?.visibility = View.GONE; expandedTopRowContainer?.visibility = View.VISIBLE }; ImeConstants.KEYCODE_SETTINGS -> R.drawable.ic_settings to { keyboardActionListener.onKey(ImeConstants.KEYCODE_SETTINGS, null) }; else -> 0 to { } } }
    private fun setupNitnemPanel(context: Context) { nitnemPanelContainer?.let { panel -> if (nanakshahiCalendarPanel == null) { val themeValue = sharedPreferences.getString(ImeConstants.PREF_KEYBOARD_THEME, "system") ?: "system"; val themeResId = keyboardManager.getThemeResIdForValue(themeValue, this); val themedContext: Context = ContextThemeWrapper(this, themeResId); nanakshahiCalendarPanel = NanakshahiCalendarPanel(themedContext, { switchPanel(ImeConstants.PANEL_KEYBOARD) }, { dateStr -> currentInputConnection?.commitText(dateStr, 1) }) }; nanakshahiCalendarPanel?.setupNitnemPanel(panel) } }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int { if (intent?.hasExtra("recognized_text") == true) { val text = intent.getStringExtra("recognized_text") ?: ""; currentInputConnection?.commitText(text, 1) }; return super.onStartCommand(intent, flags, startId) }
    internal fun launchSettings() { val intent = Intent(this, KeyboardSettingsActivity::class.java); intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(intent) }
    private fun launchAppSettings() { val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS); intent.data = Uri.fromParts("package", packageName, null); intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(intent) }
    internal fun learnWord(word: String) {
        if (word.isNotEmpty()) {
            serviceScope.launch(Dispatchers.IO) {
                DictionaryHelper.addWordToDictionary(applicationContext, word)
                databaseHelper.addWord(word)

                lastCommittedWord?.let { prev ->
                    PunjabiNextWordLM.learnSequence(applicationContext, prev, word)
                    databaseHelper.learnWordPair(prev, word)
                }

                val userWordDao = AppDatabase.getDatabase(applicationContext).userWordDao()
                if (userWordDao.insert(UserWord(word)) == -1L) {
                    userWordDao.incrementFrequency(word)
                }

                predictionEngine?.updateDictionary(word)
                lastCommittedWord = word
            }
        }
    }
    internal fun saveToClipboard(text: String) { if (text.isBlank()) return; serviceScope.launch(Dispatchers.IO) { databaseHelper.addClipboardItem(text) } }
    override fun onFinishInput() { if (currentInputEditorInfo?.packageName == "com.whatsapp") { val word = if (keyboardManager.currentKeyboardType == KeyboardType.GURMUKHI) gurmukhiInputHandler.getCurrentWord() else keyboardActionListener.englishWordBuffer.toString(); if (word.isNotEmpty()) saveToClipboard(word) }; lastCommittedWord = null; super.onFinishInput() }
    private fun setupEmojiPanel(context: Context) { val emojiRecyclerView = emojiPanelContainer?.findViewById<RecyclerView>(R.id.emoji_recycler_view); val emojiTabLayout = emojiPanelContainer?.findViewById<TabLayout>(R.id.emoji_category_tabs); val allEmojisWithHeaders = EmojiHelper.getAllEmojisWithHeaders(context); val emojiAdapter = EmojiAdapter(allEmojisWithHeaders, { onEmojiClicked(it) }, { it is String && EmojiData.categories.containsKey(it) }); val layoutManager = GridLayoutManager(context, 8); layoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() { override fun getSpanSize(position: Int): Int = if (emojiAdapter.isHeader(position)) 8 else 1 }; emojiRecyclerView?.layoutManager = layoutManager; emojiRecyclerView?.adapter = emojiAdapter; val categories = EmojiHelper.getEmojiCategories(); for (category in categories) emojiTabLayout?.addTab(emojiTabLayout.newTab().setText(category)); emojiTabLayout?.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener { override fun onTabSelected(tab: TabLayout.Tab?) { val word = EmojiHelper.getPositionForCategory(context, tab?.text.toString()); (emojiRecyclerView?.layoutManager as? GridLayoutManager)?.scrollToPositionWithOffset(word, 0) }; override fun onTabUnselected(tab: TabLayout.Tab?) {}; override fun onTabReselected(tab: TabLayout.Tab?) { } }); emojiRecyclerView?.addOnScrollListener(object : RecyclerView.OnScrollListener() { override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) { super.onScrolled(recyclerView, dx, dy); val pos = (recyclerView.layoutManager as GridLayoutManager).findFirstVisibleItemPosition(); val category = EmojiHelper.getCategoryForPosition(context, pos); val tabIndex = categories.indexOf(category); if (tabIndex != -1 && emojiTabLayout?.selectedTabPosition != tabIndex) emojiTabLayout?.getTabAt(tabIndex)?.select() } }); emojiPanelContainer?.findViewById<ImageButton>(R.id.emoji_panel_return_to_gurmukhi)?.setOnClickListener { switchPanel(ImeConstants.PANEL_KEYBOARD) }; emojiPanelContainer?.findViewById<ImageButton>(R.id.emoji_panel_backspace)?.setOnClickListener { keyboardActionListener.onKey(Keyboard.KEYCODE_DELETE, null) } }
    private fun onEmojiClicked(emoji: String) { if (currentPanel == ImeConstants.PANEL_TRANSLATION) { val text = translationInput?.text?.toString() ?: ""; val newText = text + emoji; translationInput?.setText(newText); translationInput?.setSelection(newText.length) } else { currentInputConnection?.commitText(emoji, 1) }; RecentEmojiManager.addEmoji(this, emoji) }
    private fun setupTranslationPanel(context: Context) { translationInput = translationPanelContainer?.findViewById(R.id.translation_input_text); val translationOutput = translationPanelContainer?.findViewById<TextView>(R.id.translation_output_text); val sourceLanguageSpinner = translationPanelContainer?.findViewById<Spinner>(R.id.source_language_spinner); val targetLanguageSpinner = translationPanelContainer?.findViewById<Spinner>(R.id.target_language_spinner); val swapLanguagesButton = translationPanelContainer?.findViewById<ImageButton>(R.id.swap_languages_button); val speakTranslationButton = translationPanelContainer?.findViewById<ImageButton>(R.id.speak_translation_button); val voiceTranslateButton = translationPanelContainer?.findViewById<ImageButton>(R.id.voice_translate_button); val closeButton = translationPanelContainer?.findViewById<ImageButton>(R.id.close_translation_panel_button); val speedSeekBar = translationPanelContainer?.findViewById<SeekBar>(R.id.voice_speed_seekbar); val languageNames = translationManager.availableLanguages.map { it.name }; val adapter = ArrayAdapter(context, R.layout.spinner_item, languageNames); adapter.setDropDownViewResource(R.layout.spinner_dropdown_item); sourceLanguageSpinner?.adapter = adapter; targetLanguageSpinner?.adapter = adapter; translationInput?.showSoftInputOnFocus = false; translationInput?.setOnFocusChangeListener { _, hasFocus -> if (hasFocus) switchPanel(ImeConstants.PANEL_TRANSLATION, forceRedraw = true) }; translationInput?.setOnClickListener { switchPanel(ImeConstants.PANEL_TRANSLATION, forceRedraw = true) }; val onLanguageSelectedListener = object : AdapterView.OnItemSelectedListener { override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) { when (parent?.id) { R.id.source_language_spinner -> translationManager.sourceLanguage = translationManager.availableLanguages[position]; R.id.target_language_spinner -> translationManager.targetLanguage = translationManager.availableLanguages[position] }; val inputText = translationInput?.text?.toString(); if (!inputText.isNullOrEmpty()) translationManager.translate(inputText, translationOutput) }; override fun onNothingSelected(parent: AdapterView<*>?) {} }; sourceLanguageSpinner?.onItemSelectedListener = onLanguageSelectedListener; targetLanguageSpinner?.onItemSelectedListener = onLanguageSelectedListener; swapLanguagesButton?.setOnClickListener { translationManager.swapLanguages(); updateSpinnerSelections() }; speedSeekBar?.progress = (speechRate * 100).toInt(); speedSeekBar?.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener { override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) { speechRate = (progress / 100.0f).coerceIn(0.1f, 2.0f) }; override fun onStartTrackingTouch(seekBar: SeekBar?) {}; override fun onStopTrackingTouch(seekBar: SeekBar?) {} }); speakTranslationButton?.setOnClickListener { val textToSpeak = translationOutput?.text?.toString(); if (!textToSpeak.isNullOrEmpty() && textToSpeak != "Translating...") speak(textToSpeak, translationManager.targetLanguage.speechCode) else Toast.makeText(this, "ਪਹਿਲਾਂ ਟੈਕਸਟ ਲਿਖੋ", Toast.LENGTH_SHORT).show() }; voiceTranslateButton?.setOnClickListener { voiceInputManager.startVoiceRecognition(translationManager.sourceLanguage.speechCode) }; closeButton?.setOnClickListener { switchPanel(ImeConstants.PANEL_KEYBOARD) }; translationInput?.addTextChangedListener(object : TextWatcher { override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}; override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}; override fun afterTextChanged(s: Editable?) { translationManager.translate(s.toString(), translationOutput); updateSuggestions("") } }); updateSpinnerSelections() }
    private fun updateSpinnerSelections() { val srcS = translationPanelContainer?.findViewById<Spinner>(R.id.source_language_spinner); val tgtS = translationPanelContainer?.findViewById<Spinner>(R.id.target_language_spinner); val srcP = translationManager.availableLanguages.indexOf(translationManager.sourceLanguage); val tgtP = translationManager.availableLanguages.indexOf(translationManager.targetLanguage); if (srcP != -1) srcS?.setSelection(srcP); if (tgtP != -1) tgtS?.setSelection(tgtP) }
    private fun setupClipboardPanel(context: Context) { val recyclerView = clipboardPanelLayout?.findViewById<RecyclerView>(R.id.clipboard_recycler_view); val searchEditText = clipboardPanelLayout?.findViewById<EditText>(R.id.clipboard_search_edit_text); val backButton = clipboardPanelLayout?.findViewById<ImageButton>(R.id.back_to_keyboard_button); val backspaceButton = clipboardPanelLayout?.findViewById<ImageButton>(R.id.clipboard_backspace_button); recyclerView?.layoutManager = LinearLayoutManager(context); clipboardAdapter = ClipboardAdapter(emptyList(), { text -> if (currentPanel == ImeConstants.PANEL_TRANSLATION) { val current = translationInput?.text?.toString() ?: ""; val newText = current + text; translationInput?.setText(newText); translationInput?.setSelection(newText.length) } else { currentInputConnection?.commitText(text, 1) } }, { _ -> }, { id -> serviceScope.launch { databaseHelper.deleteClipboardItems(listOf(id)); refreshClipboardHistory(searchEditText?.text?.toString()) } }, { id, pinned -> serviceScope.launch { databaseHelper.updateClipboardPinned(id, pinned); refreshClipboardHistory(searchEditText?.text?.toString()) } }); recyclerView?.adapter = clipboardAdapter; searchEditText?.addTextChangedListener(object : TextWatcher { override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}; override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}; override fun afterTextChanged(s: Editable?) { refreshClipboardHistory(s.toString()) } }); backButton?.setOnClickListener { switchPanel(ImeConstants.PANEL_KEYBOARD) }; backspaceButton?.setOnClickListener { keyboardActionListener.onKey(Keyboard.KEYCODE_DELETE, null) } }
    private fun setupExpandedTopRow(context: Context) {
        val closeBtn = expandedTopRowContainer?.findViewById<ImageButton>(R.id.close_expanded_row)
        val translateBtn = expandedTopRowContainer?.findViewById<ImageButton>(R.id.btn_translate_shortcut)
        val nitnemBtn = expandedTopRowContainer?.findViewById<ImageButton>(R.id.btn_nitnem_shortcut)
        val calendarBtn = expandedTopRowContainer?.findViewById<ImageButton>(R.id.btn_calendar_shortcut)
        val calculatorBtn = expandedTopRowContainer?.findViewById<ImageButton>(R.id.btn_calculator_shortcut)
        val phrasesBtn = expandedTopRowContainer?.findViewById<ImageButton>(R.id.btn_phrases_shortcut)
        val selectAllBtn = expandedTopRowContainer?.findViewById<ImageButton>(R.id.btn_select_all)
        val copyBtn = expandedTopRowContainer?.findViewById<ImageButton>(R.id.btn_copy)
        val pasteBtn = expandedTopRowContainer?.findViewById<ImageButton>(R.id.btn_paste)
        val leftBtn = expandedTopRowContainer?.findViewById<ImageButton>(R.id.btn_cursor_left)
        val rightBtn = expandedTopRowContainer?.findViewById<ImageButton>(R.id.btn_cursor_right)
        val fontIncreaseBtn = expandedTopRowContainer?.findViewById<Button>(R.id.btn_font_increase)
        val fontDecreaseBtn = expandedTopRowContainer?.findViewById<Button>(R.id.btn_font_decrease)
        val gurbaniSearchBtn = expandedTopRowContainer?.findViewById<ImageButton>(R.id.btn_gurbani_search_shortcut)

        closeBtn?.setOnClickListener {
            expandedTopRowContainer?.visibility = View.GONE
            fixedTopRowButtons?.visibility = View.VISIBLE
        }
        translateBtn?.setOnClickListener { switchPanel(ImeConstants.PANEL_TRANSLATION) }
        nitnemBtn?.setOnClickListener { switchPanel(ImeConstants.PANEL_NITNEM) }
        calendarBtn?.setOnClickListener { switchPanel(ImeConstants.PANEL_NANAKSHAHI_CALENDAR) }
        calculatorBtn?.setOnClickListener { switchPanel(ImeConstants.PANEL_CALCULATOR) }
        phrasesBtn?.setOnClickListener { switchPanel(ImeConstants.PANEL_PHRASES) }
        selectAllBtn?.setOnClickListener { currentInputConnection?.performContextMenuAction(android.R.id.selectAll) }
        copyBtn?.setOnClickListener { currentInputConnection?.performContextMenuAction(android.R.id.copy) }
        pasteBtn?.setOnClickListener { currentInputConnection?.performContextMenuAction(android.R.id.paste) }
        leftBtn?.setOnClickListener { currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_LEFT)) }
        rightBtn?.setOnClickListener { currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_RIGHT)) }
        fontIncreaseBtn?.setOnClickListener { adjustFontSize(5) }
        fontDecreaseBtn?.setOnClickListener { adjustFontSize(-5) }
        gurbaniSearchBtn?.setOnClickListener { openGurbaniSearchWebsite() }
    }
    private fun setupPhrasesPanel(context: Context) { phrasesPanelContainer?.let { container -> phrasesPanel = PhrasesPanel(context, { phrase -> currentInputConnection?.commitText(phrase, 1); updateSuggestions("") }, { switchPanel(ImeConstants.PANEL_KEYBOARD) }); (container as? FrameLayout)?.addView(phrasesPanel?.view) } }
    internal fun handleKeyboardSwitch(newType: KeyboardType) { if (newType == KeyboardType.GURMUKHI || newType == KeyboardType.ENGLISH) { lastAlphabeticKeyboard = newType }; val kb = keyboardManager.switchKeyboard(newType); if (kb != null) { kv?.keyboard = kb; updateKeyboardSettings(); kv?.invalidateAllKeys() }; candidateView?.loadCustomFont() }
    override fun onStartInputView(editorInfo: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(editorInfo, restarting)
        try {
            val themeValue = sharedPreferences.getString(ImeConstants.PREF_KEYBOARD_THEME, "system") ?: "system"
            val themedContext = ContextThemeWrapper(this, keyboardManager.getThemeResIdForValue(themeValue, this))
            keyboardManager.loadAllKeyboards(themedContext)
            kv?.keyboard = keyboardManager.getCurrentKeyboard()
            kv?.setService(this)
        } catch (e: Exception) {
            Log.e("MyKeyboardIME", "Error refreshing keyboard onStartInputView", e)
        }
        updateKeyboardSettings()
        updateEnterKey(editorInfo)
        val inputType = editorInfo?.inputType ?: 0
        val isSearchAction = (editorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: 0).let {
            it == EditorInfo.IME_ACTION_SEARCH || it == EditorInfo.IME_ACTION_GO || it == EditorInfo.IME_ACTION_SEND
        }
        val currentType = keyboardManager.currentKeyboardType
        if (isSearchAction) {
            handleKeyboardSwitch(KeyboardType.ENGLISH)
        } else if ((inputType and InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_NUMBER || (inputType and InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_PHONE) {
            handleKeyboardSwitch(KeyboardType.NUMPAD)
        } else if (!restarting) {
            handleKeyboardSwitch(lastAlphabeticKeyboard)
        } else if (currentType == KeyboardType.NUMPAD || currentType == KeyboardType.SYMBOLS || currentType == KeyboardType.SYMBOLS1) {
            handleKeyboardSwitch(currentType)
        } else {
            handleKeyboardSwitch(lastAlphabeticKeyboard)
        }

        fixedTopRowButtons?.visibility = View.VISIBLE
        suggestionPanelRoot?.visibility = View.GONE
        lastCommittedWord = null
        gurmukhiInputHandler.reset()
        if (::keyboardActionListener.isInitialized) keyboardActionListener.resetBuffers()
        refreshClipboardHistory()
        applyOneHandedMode()
        applyCustomBackground()
        currentPanel = ImeConstants.PANEL_KEYBOARD
        applyPanelVisibility(currentPanel, animate = false)
        keyboardInputContainer?.let { ViewCompat.requestApplyInsets(it) }
        keyboardManager.updateEnglishShiftState(currentInputConnection, editorInfo)
        kv?.invalidateAllKeys()
    }
    override fun onUpdateSelection(oldSelStart: Int, oldSelEnd: Int, newSelStart: Int, newSelEnd: Int, candidatesStart: Int, candidatesEnd: Int) { super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd); if (newSelStart != oldSelStart || newSelEnd != oldSelEnd) { val ic = currentInputConnection; if (ic != null && (newSelStart != candidatesEnd)) { ic.finishComposingText(); if (::keyboardActionListener.isInitialized) keyboardActionListener.resetBuffers(); gurmukhiInputHandler.reset(); updateSuggestions("") } } }
    override fun onWindowHidden() { super.onWindowHidden(); nanakshahiCalendarPanel?.stopMusic() }
    override fun onTextRecognized(text: String, isFinal: Boolean) { if (currentPanel == ImeConstants.PANEL_TRANSLATION) { if (isFinal) translationPanelContainer?.findViewById<EditText>(R.id.translation_input_text)?.setText(text) } else { if (isFinal) { currentInputConnection?.commitText(text + " ", 1); if (currentInputEditorInfo?.packageName == "com.whatsapp") saveToClipboard(text) } else currentInputConnection?.setComposingText(text, 1) } }
    override fun onListeningError(errorMessage: String) { if (errorMessage.contains("Missing RECORD_AUDIO permission")) launchAppSettings(); voiceInputPopupContainer?.visibility = View.GONE }
    override fun onReadyForSpeech() { voiceInputPopupContainer?.visibility = View.VISIBLE }
    override fun onEndOfSpeech() { voiceInputPopupContainer?.visibility = View.GONE }
    override fun onInit(status: Int) { if (status == TextToSpeech.SUCCESS) Log.d("MyKeyboardIME", "TTS Initialized successfully") else Log.e("MyKeyboardIME", "TTS Initialization failed with status: $status") }
    override fun onRmsChanged(rmsdB: Float) { val voiceMicIcon = voiceInputPopupContainer?.findViewById<ImageView>(R.id.voice_popup_mic_icon); val scale = 1.0f + (rmsdB.coerceIn(0f, 10f) / 10f); voiceMicIcon?.scaleX = scale; voiceMicIcon?.scaleY = scale }

    internal fun switchPanel(panel: Int, forceRedraw: Boolean = false, animate: Boolean = true) {
        if (animate && currentPanel == panel && panel != ImeConstants.PANEL_KEYBOARD && !forceRedraw) { switchPanel(ImeConstants.PANEL_KEYBOARD, animate = true); return }
        if (!forceRedraw && currentPanel == panel) { applyPanelVisibility(panel, animate); return }
        if (currentPanel == ImeConstants.PANEL_NITNEM && panel != ImeConstants.PANEL_NITNEM) { nanakshahiCalendarPanel?.stopMusic() }
        currentPanel = panel; applyPanelVisibility(panel, animate)
        if (panel == ImeConstants.PANEL_TRANSLATION) { translationInput?.requestFocus(); translationInput?.setSelection(translationInput?.text?.length ?: 0) }
        if (panel == ImeConstants.PANEL_PHRASES) { phrasesPanel?.refreshShortcuts() }
        keyboardActionListener.resetBuffers(); if (forceRedraw) kv?.invalidateAllKeys()
    }

    private fun applyPanelVisibility(panel: Int, animate: Boolean = true) {
        val isCalendar = panel == ImeConstants.PANEL_NANAKSHAHI_CALENDAR; val isNitnem = panel == ImeConstants.PANEL_NITNEM; val isCalculator = panel == ImeConstants.PANEL_CALCULATOR; val isEmoji = panel == ImeConstants.PANEL_EMOJI; val isClipboard = panel == ImeConstants.PANEL_CLIPBOARD; val isPhrases = panel == ImeConstants.PANEL_PHRASES; val isTranslation = panel == ImeConstants.PANEL_TRANSLATION
        val isAI = panel == ImeConstants.PANEL_AI

        val fadeIn = AlphaAnimation(0f, 1f).apply { duration = 200 }
        val targetKeyboardVisibility = if (isCalendar || isNitnem || isCalculator || isEmoji || isClipboard || isPhrases || isAI) View.INVISIBLE else View.VISIBLE
        if (mainKeyboardLayout?.visibility != targetKeyboardVisibility) { mainKeyboardLayout?.visibility = targetKeyboardVisibility }
        val panels = listOf(nanakshahiCalendarPanelContainer to isCalendar, nitnemPanelContainer to isNitnem, calculatorPanelContainer to isCalculator, translationPanelContainer to isTranslation, emojiPanelContainer to isEmoji, clipboardPanelLayout to isClipboard, phrasesPanelContainer to isPhrases, aiAssistantPanelContainer to isAI)
        panels.forEach { (view, shouldShow) -> if (shouldShow) { if (view?.visibility != View.VISIBLE) { view?.visibility = View.VISIBLE; if (animate) view?.startAnimation(fadeIn) } } else { if (view?.visibility != View.GONE) { view?.clearAnimation(); view?.visibility = View.GONE } } }
    }

    override fun onSharedPreferenceChanged(sp: SharedPreferences?, key: String?) {
        when (key) {
            ImeConstants.PREF_KEYBOARD_THEME,
            ImeConstants.PREF_KEY_HEIGHT,
            ImeConstants.PREF_KEY_GAP,
            ImeConstants.PREF_BOTTOM_MARGIN,
            "pref_one_handed_mode",
            ImeConstants.PREF_TOOLBAR_PINNED_ITEMS,
            ImeConstants.PREF_USE_ROUNDED_KEYS,
            ImeConstants.PREF_KEY_ROUNDNESS,
            ImeConstants.PREF_USE_KEY_TRANSPARENCY,
            ImeConstants.PREF_KEY_OPACITY,
            ImeConstants.PREF_CUSTOM_BACKGROUND_IMAGE,
            ImeConstants.PREF_BACKGROUND_DIM_AMOUNT,
            "pref_keyboard_font",
            "pref_show_suggestions" -> {
                try {
                    val themeValue = sharedPreferences.getString(ImeConstants.PREF_KEYBOARD_THEME, "system") ?: "system"
                    val themedContext = ContextThemeWrapper(this, keyboardManager.getThemeResIdForValue(themeValue, this))
                    keyboardManager.loadAllKeyboards(themedContext)
                    setInputView(onCreateInputView())
                } catch (e: Exception) {
                    Log.e("MyKeyboardIME", "Error re-inflating input view on pref change", e)
                }
            }
            ImeConstants.PREF_HIDE_TOP_NUMBER_ROW -> {
                val shouldHide = sharedPreferences.getBoolean(ImeConstants.PREF_HIDE_TOP_NUMBER_ROW, false)
                updateHideFirstRowState(shouldHide)
            }
            ImeConstants.PREF_FONT_SIZE,
            "popup_on_keypress",
            "popup_size_scale" -> {
                updateKeyboardSettings()
                kv?.invalidateAllKeys()
            }
        }
    }

    private fun updateKeyboardSettings() { val fontSize = sharedPreferences.getInt(ImeConstants.PREF_FONT_SIZE, 18); kv?.setKeyTextSize(fontSize.toFloat() * resources.displayMetrics.scaledDensity) }
    private fun updateEnterKey(editorInfo: EditorInfo?) { val kb = kv?.keyboard as? MyKeyboard ?: return; val enterKey = kb.keys.find { it.codes.contains(Keyboard.KEYCODE_DONE) } as? MyKey ?: return; val action = editorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: 0; val isWhatsApp = editorInfo?.packageName == "com.whatsapp"; if (isWhatsApp) { enterKey.icon = ContextCompat.getDrawable(this, R.drawable.ic_return_arrow); enterKey.label = null } else { when (action) { EditorInfo.IME_ACTION_SEARCH, EditorInfo.IME_ACTION_GO, EditorInfo.IME_ACTION_SEND -> { enterKey.icon = ContextCompat.getDrawable(this, R.drawable.ic_search); enterKey.label = null }; else -> { enterKey.icon = ContextCompat.getDrawable(this, R.drawable.ic_return_arrow); enterKey.label = null } } }; kv?.invalidateAllKeys() }
    private fun refreshClipboardHistory(query: String? = null) = serviceScope.launch { databaseHelper.getClipboardHistory(query, 50).let { items -> withContext(Dispatchers.Main) { clipboardAdapter?.updateItems(items) } } }
    private fun adjustFontSize(delta: Int) { val currentSize = sharedPreferences.getInt(ImeConstants.PREF_FONT_SIZE, 18); val newSize = (currentSize + delta).coerceIn(10, 30); sharedPreferences.edit().putInt(ImeConstants.PREF_FONT_SIZE, newSize).apply(); updateKeyboardSettings() }
    private fun openGurbaniSearchWebsite() { var query = if (keyboardManager.currentKeyboardType == KeyboardType.GURMUKHI) gurmukhiInputHandler.getCurrentWord() else keyboardActionListener.englishWordBuffer.toString(); if (query.isEmpty() && currentInputConnection != null) { val textBefore = currentInputConnection?.getTextBeforeCursor(100, 0); if (!textBefore.isNullOrEmpty()) query = textBefore.toString().trim() }; val baseUrl = "https://gurbaninow.com"; val finalUrl = if (query.isNotEmpty()) { try { baseUrl + java.net.URLEncoder.encode(query, "UTF-8") } catch (e: Exception) { "https://gurbaninow.com/" } } else "https://gurbaninow.com/"; val intent = Intent(Intent.ACTION_VIEW, Uri.parse(finalUrl)); intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(intent) }
    private fun toggleGurbaniPlayer() { isGurbaniPlayerPlaying = !isGurbaniPlayerPlaying; val intent = Intent(this, GurbaniPlayerService::class.java).apply { action = if (isGurbaniPlayerPlaying) GurbaniPlayerService.ACTION_PLAY else GurbaniPlayerService.ACTION_PAUSE }; startService(intent); val theme = sharedPreferences.getString(ImeConstants.PREF_KEYBOARD_THEME, "system") ?: "system"; customizeTopRowButtons(ContextThemeWrapper(this, keyboardManager.getThemeResIdForValue(theme, this))) }
    private fun speak(text: String, language: String) = tts?.run { val locale = if (language.contains("-")) { val parts = language.split("-"); if (parts.size >= 2) Locale(parts[0], parts[1]) else Locale(parts[0]) } else { Locale(language) }; this.language = locale; setSpeechRate(speechRate); if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) { voices?.takeIf { it.isNotEmpty() }?.let { v -> (v.find { it.name.lowercase().let { n -> n.contains("female") || n.contains("woman") } && it.locale.language == locale.language } ?: v.find { it.locale.language == locale.language })?.let { voice = it } } }; speak(text, TextToSpeech.QUEUE_FLUSH, null, "") }
    private fun applyOneHandedMode() { val isLandscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE; val mode = if (isLandscape) "off" else sharedPreferences.getString("pref_one_handed_mode", "off"); val mainKeyboardLayout = mainKeyboardLayout ?: return; val spacerLeft = keyboardInputContainer?.findViewById<View>(R.id.one_handed_spacer_left); val spacerRight = keyboardInputContainer?.findViewById<View>(R.id.one_handed_spacer_right); when (mode) { "left" -> { mainKeyboardLayout.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 85f); spacerLeft?.visibility = View.GONE; spacerRight?.apply { visibility = View.VISIBLE; layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 15f) } }; "right" -> { mainKeyboardLayout.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 85f); spacerRight?.visibility = View.GONE; spacerLeft?.apply { visibility = View.VISIBLE; layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 15f) } }; else -> { mainKeyboardLayout.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 100f); spacerLeft?.visibility = View.GONE; spacerRight?.visibility = View.GONE } }; mainKeyboardLayout.requestLayout() }
}
