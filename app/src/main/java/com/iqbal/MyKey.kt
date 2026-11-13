package com.iqbal.gurmukhikeyboard50

import android.content.res.Resources
import android.inputmethodservice.Keyboard
import android.content.res.XmlResourceParser // Use the specific type

class MyKey(
    res: Resources,
    parent: Keyboard.Row,
    x: Int,
    y: Int,
    parser: XmlResourceParser // This is the type expected by Keyboard.Key constructor
) : Keyboard.Key(res, parent, x, y, parser) {

    private val density = res.displayMetrics.density
    var shiftedCode: Int = 0
    var originalCode: Int = 0
    var originalLabel: CharSequence? = null
    var forPackage: String? = null

    val originalX: Int = x
    val originalY: Int = y
    val originalWidth: Int = width
    val originalHeight: Int = height
    val originalGap: Int = gap

    init {
        // Store the original code and label that were parsed by the superclass
        if (codes.isNotEmpty()) {
            originalCode = codes[0] // Assuming the first code is the primary/unshifted one
        }
        originalLabel = label

        // The 'shiftedCodes' attribute will be read and set onto this MyKey instance
        // by our custom MyKeyboard class's createKeyFromXml method.
    }

    override fun isInside(x: Int, y: Int): Boolean {
        val code = codes.firstOrNull() ?: 0
        // For Space key (32), apply strict horizontal bounds to avoid overlapping adjacent keys
        if (code == 32) {
            val hMargin = (2 * density).toInt()
            val vMargin = (12 * density).toInt()
            return x >= this.x - hMargin && x < this.x + width + hMargin && 
                   y >= this.y - vMargin && y < this.y + height + vMargin
        }

        // For Backspace / Delete key (-5), do NOT expand left boundary into adjacent letter key ('ਮ' / 'm')
        if (code == Keyboard.KEYCODE_DELETE || code == -5) {
            val vMargin = (height * 0.15).toInt()
            val left = this.x // Strict left boundary - no overlap onto 'ਮ' / 'm'
            val right = this.x + width + (width * 0.3).toInt() // Expand right to screen edge
            val top = this.y - vMargin
            val bottom = this.y + height + vMargin
            return x >= left && x < right && y >= top && y < bottom
        }
        
        // Expand hit area slightly for regular keys to handle gaps
        val hMargin = (width * 0.10).toInt() // 10% of key width as extra horizontal hit area
        val vMargin = (height * 0.15).toInt() // 15% of key height as extra vertical hit area
        
        var left = this.x - hMargin
        var right = this.x + width // Do not expand right into adjacent right key
        val top = this.y - vMargin
        val bottom = this.y + height + vMargin

        // If it's a left-edge key, extend hit area to screen left edge
        if ((edgeFlags and Keyboard.EDGE_LEFT) != 0) {
            left = 0
        }
        
        // For right-edge keys (except Backspace which is handled above), expand right
        if ((edgeFlags and Keyboard.EDGE_RIGHT) != 0) {
            right = this.x + width + (width * 0.3).toInt()
        }

        return x >= left && x < right && y >= top && y < bottom
    }
}
