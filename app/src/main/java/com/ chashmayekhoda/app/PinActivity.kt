package com.chashmayekhoda.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast

class PinActivity : Activity() {
    private val CORRECT_PIN = "0000"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            hint = "PIN"
            imeOptions = EditorInfo.IME_ACTION_DONE
            setSingleLine()
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(input)
        }
        setContentView(layout)

        input.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                if (input.text.toString() == CORRECT_PIN) {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                } else {
                    input.text.clear()
                    Toast.makeText(this, "اشتباه", Toast.LENGTH_SHORT).show()
                }
                true
            } else false
        }
    }
}
