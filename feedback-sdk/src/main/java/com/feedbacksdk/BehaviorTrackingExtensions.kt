package com.feedbacksdk

import android.app.Activity
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

/**
 * Extension functions to simplify behavior tracking integration
 */

/**
 * Automatically track screen time for an Activity
 * Call this in onCreate() to enable automatic screen time tracking
 */
fun Activity.enableBehaviorTracking() {
    val sdk = FeedbackSDK.getInstance()
    val behaviorDetector = sdk.getBehaviorDetector()
    val screenName = this::class.java.simpleName

    if (this is LifecycleOwner) {
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onResume(owner: LifecycleOwner) {
                behaviorDetector?.startTrackingScreen(screenName)
            }

            override fun onPause(owner: LifecycleOwner) {
                behaviorDetector?.stopTrackingScreen()
            }
        })
    }
}

/**
 * Automatically track screen time for a Fragment
 * Call this in onCreate() or onCreateView() to enable automatic screen time tracking
 */
fun Fragment.enableBehaviorTracking() {
    val sdk = FeedbackSDK.getInstance()
    val behaviorDetector = sdk.getBehaviorDetector()
    val screenName = "${requireActivity()::class.java.simpleName}/${this::class.java.simpleName}"

    lifecycle.addObserver(object : DefaultLifecycleObserver {
        override fun onResume(owner: LifecycleOwner) {
            behaviorDetector?.startTrackingScreen(screenName)
        }

        override fun onPause(owner: LifecycleOwner) {
            behaviorDetector?.stopTrackingScreen()
        }
    })
}

/**
 * Track input validation failures on an EditText
 *
 * @param fieldId Unique identifier for this input field
 * @param validator Function that validates input and returns error message if invalid
 */
fun EditText.trackValidation(
    fieldId: String,
    validator: (String) -> String?
) {
    val behaviorDetector = FeedbackSDK.getInstance().getBehaviorDetector()

    this.addTextChangedListener(object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

        override fun afterTextChanged(s: Editable?) {
            val input = s?.toString() ?: ""
            val errorMessage = validator(input)

            if (errorMessage != null) {
                error = errorMessage
                behaviorDetector?.trackInputFailure(fieldId, errorMessage)
            } else {
                error = null
                // Track success to reset failure counter
                if (input.isNotEmpty()) {
                    behaviorDetector?.trackInputSuccess(fieldId)
                }
            }
        }
    })
}

/**
 * Track input validation on focus lost
 *
 * @param fieldId Unique identifier for this input field
 * @param validator Function that validates input and returns error message if invalid
 */
fun EditText.trackValidationOnFocusLost(
    fieldId: String,
    validator: (String) -> String?
) {
    val behaviorDetector = FeedbackSDK.getInstance().getBehaviorDetector()

    this.setOnFocusChangeListener { _, hasFocus ->
        if (!hasFocus) {
            val input = text?.toString() ?: ""
            val errorMessage = validator(input)

            if (errorMessage != null) {
                error = errorMessage
                behaviorDetector?.trackInputFailure(fieldId, errorMessage)
            } else {
                error = null
                if (input.isNotEmpty()) {
                    behaviorDetector?.trackInputSuccess(fieldId)
                }
            }
        }
    }
}

/**
 * Common validators for easy use
 */
object Validators {
    fun email(): (String) -> String? = { input ->
        if (input.isNotEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(input).matches()) {
            "Invalid email address"
        } else {
            null
        }
    }

    fun minLength(length: Int, fieldName: String = "This field"): (String) -> String? = { input ->
        if (input.isNotEmpty() && input.length < length) {
            "$fieldName must be at least $length characters"
        } else {
            null
        }
    }

    fun maxLength(length: Int, fieldName: String = "This field"): (String) -> String? = { input ->
        if (input.length > length) {
            "$fieldName must be less than $length characters"
        } else {
            null
        }
    }

    fun required(fieldName: String = "This field"): (String) -> String? = { input ->
        if (input.isEmpty()) {
            "$fieldName is required"
        } else {
            null
        }
    }

    fun numeric(fieldName: String = "This field"): (String) -> String? = { input ->
        if (input.isNotEmpty() && input.toIntOrNull() == null) {
            "$fieldName must be a number"
        } else {
            null
        }
    }

    fun phoneNumber(): (String) -> String? = { input ->
        if (input.isNotEmpty() && !android.util.Patterns.PHONE.matcher(input).matches()) {
            "Invalid phone number"
        } else {
            null
        }
    }

    fun url(): (String) -> String? = { input ->
        if (input.isNotEmpty() && !android.util.Patterns.WEB_URL.matcher(input).matches()) {
            "Invalid URL"
        } else {
            null
        }
    }

    fun custom(errorMessage: String, condition: (String) -> Boolean): (String) -> String? = { input ->
        if (!condition(input)) {
            errorMessage
        } else {
            null
        }
    }
}
