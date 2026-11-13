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

        // Side inset/margin to keep keys comfortably away from phone screen edges
        val sidePaddingPx = (6 * mContext.resources.displayMetrics.density).toInt()
        val usableWidth = (targetWidth - (2 * sidePaddingPx)).coerceAtLeast(0)

        val rows = keys.groupBy { (it as? MyKey)?.originalY ?: it.y }
        val sortedY = rows.keys.sorted()

        var currentY = 0
        var lastOriginalY = sortedY.firstOrNull() ?: 0

        // Standard letter key width derived from a 10-key row
        val totalGaps10 = 9 * customGapPx
        val available10 = (usableWidth - totalGaps10).coerceAtLeast(0)
        val standardKeyWidth = available10 / 10
        val extraPixels10 = available10 % 10

        for ((index, y) in sortedY.withIndex()) {
            val rowKeys = rows[y]?.sortedBy { (it as? MyKey)?.originalX ?: it.x } ?: continue

            val rowSpacing = y - lastOriginalY
            currentY += (rowSpacing * scaleFactor).toInt()
            lastOriginalY = y

            val firstKeyInRow = rowKeys[0]
            val origHeight = (firstKeyInRow as? MyKey)?.originalHeight ?: firstKeyInRow.height
            val newHeight = (origHeight * scaleFactor).toInt()

            val numKeys = rowKeys.size
            val totalGapsWidth = if (numKeys > 1) (numKeys - 1) * customGapPx else 0

            if (numKeys == 10 && index < 2) {
                // Top 2 letter/number rows (10 keys): distribute across usableWidth with side margin
                var currentX = sidePaddingPx
                for ((keyIndex, key) in rowKeys.withIndex()) {
                    key.height = newHeight
                    key.y = currentY
                    key.width = standardKeyWidth + if (keyIndex < extraPixels10) 1 else 0
                    key.gap = if (keyIndex == 0) 0 else customGapPx
                    key.x = currentX
                    currentX += key.width + customGapPx
                }
            } else if (numKeys == 9 && index == 2) {
                // Row 3 (Home row with 9 keys): EVERY key gets standardKeyWidth and is centered!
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
            } else {
                // Other rows (Shift row, Bottom row, Numpad, etc.)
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
