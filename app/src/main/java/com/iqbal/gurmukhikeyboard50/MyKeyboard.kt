package com.iqbal.gurmukhikeyboard50

import android.content.Context
import android.content.res.Resources
import android.content.res.XmlResourceParser
import android.graphics.drawable.Drawable
import android.inputmethodservice.Keyboard
import androidx.core.content.ContextCompat
import androidx.preference.PreferenceManager

@Suppress("DEPRECATION")
class MyKeyboard : Keyboard {

    private val mContext: Context
    var mShiftIconOn: Drawable? = null
    var mShiftIconOff: Drawable? = null
    var mShiftIconCapsLock: Drawable? = null
    private var mShiftKey: Key? = null

    private var isCapsLockOn: Boolean = false
    private var mRecalculatedHeight: Int = 0
    var hideFirstRow: Boolean = false

    override fun getHeight(): Int {
        return if (mRecalculatedHeight > 0) mRecalculatedHeight else super.getHeight()
    }

    private fun init() {
        mShiftIconOn = ContextCompat.getDrawable(mContext, R.drawable.ic_shift_on)
        mShiftIconOff = ContextCompat.getDrawable(mContext, R.drawable.ic_shift_off)
        mShiftIconCapsLock = ContextCompat.getDrawable(mContext, R.drawable.ic_caps_lock_on)
        initKeyboardProperties()
        applyCustomLayout()
    }

    fun applyCustomLayout() {
        val sharedPreferences = PreferenceManager.getDefaultSharedPreferences(mContext)
        val keyHeightPercent = sharedPreferences.getInt(ImeConstants.PREF_KEY_HEIGHT, 100)
        val keyGapDp = sharedPreferences.getInt(ImeConstants.PREF_KEY_GAP, 4)
        val customGapPx = (keyGapDp * mContext.resources.displayMetrics.density).toInt()
        val screenWidth = mContext.resources.displayMetrics.widthPixels
        val targetWidth = if (minWidth > 0) minWidth else screenWidth
        val scaleFactor = keyHeightPercent / 100f
        val isAlphabetic = keys.any { key ->
            val c = key.codes.firstOrNull() ?: 0
            c > 64 && Character.isLetter(c)
        }
        val shouldHideRow0 = isAlphabetic && (hideFirstRow || sharedPreferences.getBoolean(ImeConstants.PREF_HIDE_TOP_NUMBER_ROW, false))

        // Side inset/margin to keep keys comfortably away from phone screen edges
        val sidePaddingPx = (6 * mContext.resources.displayMetrics.density).toInt()
        val usableWidth = (targetWidth - (2 * sidePaddingPx)).coerceAtLeast(0)

        val rows = keys.groupBy { (it as? MyKey)?.originalY ?: it.y }
        val sortedY = rows.keys.sorted()

        var currentY = 0
        var lastOriginalY = sortedY.firstOrNull() ?: 0
        var visibleRowIndex = 0

        // Standard letter key width derived from a 10-key row
        val totalGaps10 = 9 * customGapPx
        val available10 = (usableWidth - totalGaps10).coerceAtLeast(0)
        val standardKeyWidth = available10 / 10
        val extraPixels10 = available10 % 10

        for ((index, y) in sortedY.withIndex()) {
            val rowKeys = rows[y]?.sortedBy { (it as? MyKey)?.originalX ?: it.x } ?: continue

            if (shouldHideRow0 && index == 0) {
                for (key in rowKeys) {
                    key.height = 0
                    key.width = 0
                    key.x = 0
                    key.y = 0
                }
                lastOriginalY = y
                continue
            }

            if (visibleRowIndex > 0) {
                val deltaY = (y - lastOriginalY).coerceAtLeast(0)
                currentY += (deltaY * scaleFactor).toInt()
            }
            lastOriginalY = y
            visibleRowIndex++

            val firstKeyInRow = rowKeys[0]
            val origHeight = (firstKeyInRow as? MyKey)?.originalHeight ?: firstKeyInRow.height
            val newHeight = (origHeight * scaleFactor).toInt()

            val numKeys = rowKeys.size
            val hasShift = rowKeys.any { it.codes.contains(-1) }
            val hasBackspace = rowKeys.any { it.codes.contains(-5) }

            if (numKeys == 5) {
                // 5-Key Rows (Numpad / Number Keyboard rows - 5 keys distributed evenly)
                val totalGaps5 = 4 * customGapPx
                val available5 = (usableWidth - totalGaps5).coerceAtLeast(0)
                val numPadKeyWidth = available5 / 5
                val extraPixels5 = available5 % 5

                var currentX = sidePaddingPx
                for ((keyIndex, key) in rowKeys.withIndex()) {
                    key.height = newHeight
                    key.y = currentY
                    key.width = numPadKeyWidth + if (keyIndex < extraPixels5) 1 else 0
                    key.gap = if (keyIndex == 0) 0 else customGapPx
                    key.x = currentX
                    currentX += key.width + customGapPx
                }
            } else if (numKeys == 10 && !hasShift) {
                // Top 10-key rows (Numbers / Top Letters)
                var currentX = sidePaddingPx
                for ((keyIndex, key) in rowKeys.withIndex()) {
                    key.height = newHeight
                    key.y = currentY
                    key.width = standardKeyWidth + if (keyIndex < extraPixels10) 1 else 0
                    key.gap = if (keyIndex == 0) 0 else customGapPx
                    key.x = currentX
                    currentX += key.width + customGapPx
                }
            } else if (numKeys == 9 && !hasShift && !hasBackspace) {
                // Home row (9 letter keys): Centered
                val totalRowWidth = 9 * standardKeyWidth + 8 * customGapPx
                val startX = sidePaddingPx + ((usableWidth - totalRowWidth) / 2).coerceAtLeast(0)

                var currentX = startX
                for ((keyIndex, key) in rowKeys.withIndex()) {
                    key.height = newHeight
                    key.y = currentY
                    key.width = standardKeyWidth
                    key.gap = if (keyIndex == 0) 0 else customGapPx
                    key.x = currentX
                    currentX += standardKeyWidth + customGapPx
                }
            } else if (hasShift && hasBackspace) {
                // Shift Row (Row 4: Shift, 7 letters, Backspace)
                val remainingWidth = usableWidth - (7 * standardKeyWidth + 8 * customGapPx)
                val shiftWidth = remainingWidth / 2
                val backspaceWidth = remainingWidth - shiftWidth

                var currentX = sidePaddingPx
                for ((keyIndex, key) in rowKeys.withIndex()) {
                    key.height = newHeight
                    key.y = currentY
                    key.width = when {
                        key.codes.contains(-1) -> shiftWidth
                        key.codes.contains(-5) -> backspaceWidth
                        else -> standardKeyWidth
                    }
                    key.gap = if (keyIndex == 0) 0 else customGapPx
                    key.x = currentX
                    currentX += key.width + customGapPx
                }
            } else if (rowKeys.any { it.codes.contains(32) }) {
                // Universal Dynamic Solver for Bottom Row containing Spacebar across all keyboards
                val langSwitchWidth = (standardKeyWidth * 1.35f).toInt()
                val symbolToggleWidth = (standardKeyWidth * 1.25f).toInt()
                val num0Width = (standardKeyWidth * 1.20f).toInt()
                val searchWidth = (standardKeyWidth * 1.60f).toInt()
                val backspaceWidth = (standardKeyWidth * 1.35f).toInt()

                fun getKeyWidth(code: Int): Int = when (code) {
                    -100, -101 -> langSwitchWidth
                    -133, -138, -140, ImeConstants.KEYCODE_NUMPAD_SWITCH -> symbolToggleWidth
                    48 -> num0Width
                    -5 -> backspaceWidth
                    -4 -> searchWidth
                    else -> standardKeyWidth
                }

                val nonSpaceKeysSum = rowKeys.filter { !it.codes.contains(32) }.sumOf { key ->
                    val code = key.codes.firstOrNull() ?: 0
                    getKeyWidth(code)
                }

                val totalGaps = (rowKeys.size - 1) * customGapPx
                val spaceWidth = (usableWidth - (nonSpaceKeysSum + totalGaps)).coerceAtLeast(standardKeyWidth)

                var currentX = sidePaddingPx
                for ((keyIndex, key) in rowKeys.withIndex()) {
                    key.height = newHeight
                    key.y = currentY
                    val code = key.codes.firstOrNull() ?: 0
                    key.width = if (code == 32) spaceWidth else getKeyWidth(code)
                    key.gap = if (keyIndex == 0) 0 else customGapPx
                    key.x = currentX
                    currentX += key.width + customGapPx
                }
            } else {
                // Fallback for symbols/other rows
                val totalGapsWidth = if (numKeys > 1) (numKeys - 1) * customGapPx else 0
                val availableWidth = (usableWidth - totalGapsWidth).coerceAtLeast(0)
                val totalOrigWidth = rowKeys.sumOf { (it as? MyKey)?.originalWidth ?: it.width }
                if (totalOrigWidth > 0) {
                    for (key in rowKeys) {
                        val origW = (key as? MyKey)?.originalWidth ?: key.width
                        val scaledW = (origW.toLong() * availableWidth / totalOrigWidth).toInt()
                        key.width = scaledW.coerceAtLeast(1)
                    }
                }

                val calculatedKeysWidth = rowKeys.sumOf { it.width }
                val totalRowWidth = calculatedKeysWidth + totalGapsWidth
                val startX = sidePaddingPx + ((usableWidth - totalRowWidth) / 2).coerceAtLeast(0)

                var currentX = startX
                for ((keyIndex, key) in rowKeys.withIndex()) {
                    key.height = newHeight
                    key.y = currentY
                    key.gap = if (keyIndex == 0) 0 else customGapPx
                    key.x = currentX
                    currentX += key.width + customGapPx
                }
            }
        }

        val lastRowY = sortedY.lastOrNull() ?: 0
        val lastRowKeys = rows[lastRowY]
        if (!lastRowKeys.isNullOrEmpty()) {
            val firstInLast = lastRowKeys[0]
            val lastHeight = (firstInLast as? MyKey)?.originalHeight ?: firstInLast.height
            mRecalculatedHeight = currentY + (lastHeight * scaleFactor).toInt()
        } else {
            mRecalculatedHeight = currentY
        }
    }

    fun hasShiftKey(): Boolean {
        return mShiftKey != null
    }

    private fun initKeyboardProperties() {
        mShiftKey = keys.find { it.codes.isNotEmpty() && it.codes[0] == KEYCODE_SHIFT }
    }

    constructor(context: Context, xmlLayoutResId: Int) : super(context, xmlLayoutResId) {
        this.mContext = context
        init()
    }

    constructor(context: Context, xmlLayoutResId: Int, modeId: Int, width: Int, height: Int) : super(context, xmlLayoutResId, modeId, width, height) {
        this.mContext = context
        init()
    }

    constructor(context: Context, xmlLayoutResId: Int, modeId: Int) : super(context, xmlLayoutResId, modeId) {
        this.mContext = context
        init()
    }

    override fun createKeyFromXml(res: Resources, parent: Row, x: Int, y: Int, parser: XmlResourceParser): Key {
        val key = MyKey(res, parent, x, y, parser)
        val attributes = parser.let { res.obtainAttributes(it, R.styleable.MyKey) }
        key.shiftedCode = attributes.getInteger(R.styleable.MyKey_shiftedCode, 0)
        key.forPackage = attributes.getString(R.styleable.MyKey_forPackage)

        // Capture original state again to be absolutely sure
        if (key.codes.isNotEmpty()) {
            key.originalCode = key.codes[0]
        }
        key.originalLabel = key.label

        attributes.recycle()
        return key
    }

    fun setCapsLock(isOn: Boolean) {
        isCapsLockOn = isOn
    }

    override fun setShifted(isShiftedNewState: Boolean): Boolean {
        val changed = super.setShifted(isShiftedNewState)

        mShiftKey?.icon = when {
            isCapsLockOn -> mShiftIconCapsLock
            isShiftedNewState -> mShiftIconOn
            else -> mShiftIconOff
        }

        for (key in keys) {
            val myKey = key as? MyKey ?: continue
            // Relaxed check: as long as it's a MyKey, we attempt to handle it if it has a shiftedCode
            if (myKey.codes.isEmpty()) continue

            // Fix: Ensure originalCode and originalLabel are captured
            if (myKey.originalCode == 0) {
                myKey.originalCode = myKey.codes[0]
            }
            if (myKey.originalLabel == null) {
                myKey.originalLabel = myKey.label
            }

            if (isShiftedNewState) {
                if (myKey.shiftedCode != 0) {
                    myKey.codes = intArrayOf(myKey.shiftedCode)
                    // Priority fix for 'ਥ' (2597) to ensure it doesn't get mislabeled
                    when (myKey.shiftedCode) {
                        2597 -> myKey.label = "ਥ"
                        -2002 -> myKey.label = "ਾਂ"
                        -2003 -> myKey.label = "੍ਰ"
                        -2004 -> myKey.label = "੍ਹ"
                        -2005 -> myKey.label = "੍ਵ"
                        -2006 -> myKey.label = "੍ਯ"
                        else -> myKey.label = myKey.shiftedCode.toChar().toString()
                    }
                } else {
                    val originalLabel = myKey.originalLabel
                    if (originalLabel != null && originalLabel.length == 1 && Character.isLetter(originalLabel[0])) {
                        myKey.label = originalLabel.toString().uppercase()
                        myKey.codes = intArrayOf(myKey.originalCode.toChar().uppercaseChar().code)
                    }
                }
            } else {
                myKey.codes = intArrayOf(myKey.originalCode)
                myKey.label = myKey.originalLabel
            }
        }
        return changed
    }
}
