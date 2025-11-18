package com.feedbacksdk

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.google.android.material.button.MaterialButton

/**
 * Dialog that prompts the user for feedback when a timeout is detected
 * Displays when user has been stuck on a screen or field for too long
 */
class TimeoutPromptDialog : DialogFragment() {

    private var timeoutType: String = TYPE_SCREEN
    private var onActionSelectedListener: OnActionSelectedListener? = null

    companion object {
        private const val ARG_TIMEOUT_TYPE = "timeout_type"
        const val TYPE_SCREEN = "screen_timeout"
        const val TYPE_FIELD = "field_timeout"

        fun newInstance(timeoutType: String): TimeoutPromptDialog {
            return TimeoutPromptDialog().apply {
                arguments = Bundle().apply {
                    putString(ARG_TIMEOUT_TYPE, timeoutType)
                }
            }
        }
    }

    /**
     * Interface for handling user action selection
     */
    interface OnActionSelectedListener {
        fun onSendFeedback()
        fun onReportIssue()
        fun onTakeScreenshot()
        fun onDismiss()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        timeoutType = arguments?.getString(ARG_TIMEOUT_TYPE) ?: TYPE_SCREEN
        setStyle(STYLE_NORMAL, android.R.style.Theme_Material_Light_Dialog_NoActionBar_MinWidth)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_timeout_prompt, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvMessage = view.findViewById<TextView>(R.id.tvMessage)
        val btnSendFeedback = view.findViewById<MaterialButton>(R.id.btnSendFeedback)
        val btnReportIssue = view.findViewById<MaterialButton>(R.id.btnReportIssue)
        val btnTakeScreenshot = view.findViewById<MaterialButton>(R.id.btnTakeScreenshot)
        val btnNoThanks = view.findViewById<MaterialButton>(R.id.btnNoThanks)

        // Customize message based on timeout type
        when (timeoutType) {
            TYPE_SCREEN -> {
                tvMessage.text = "We noticed you've been on this screen for a while. Are you experiencing any issues? We're here to help!"
            }
            TYPE_FIELD -> {
                tvMessage.text = "Having trouble with this field? Let us know if you need assistance or have feedback!"
            }
        }

        btnSendFeedback.setOnClickListener {
            onActionSelectedListener?.onSendFeedback()
            dismiss()
        }

        btnReportIssue.setOnClickListener {
            onActionSelectedListener?.onReportIssue()
            dismiss()
        }

        btnTakeScreenshot.setOnClickListener {
            onActionSelectedListener?.onTakeScreenshot()
            dismiss()
        }

        btnNoThanks.setOnClickListener {
            onActionSelectedListener?.onDismiss()
            dismiss()
        }
    }

    fun setOnActionSelectedListener(listener: OnActionSelectedListener) {
        this.onActionSelectedListener = listener
    }

    override fun onDestroyView() {
        onActionSelectedListener = null
        super.onDestroyView()
    }
}
