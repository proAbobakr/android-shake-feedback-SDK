package com.feedbacksdk

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import androidx.fragment.app.DialogFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * Dialog fragment that displays the feedback form
 */
class FeedbackFormDialog : DialogFragment() {

    private var feedbackListener: FeedbackListener? = null
    private var triggerSource: String = "unknown"
    private var promptMessage: String? = null

    companion object {
        private const val ARG_TRIGGER_SOURCE = "trigger_source"
        private const val ARG_PROMPT_MESSAGE = "prompt_message"

        fun newInstance(triggerSource: String, promptMessage: String? = null): FeedbackFormDialog {
            return FeedbackFormDialog().apply {
                arguments = Bundle().apply {
                    putString(ARG_TRIGGER_SOURCE, triggerSource)
                    putString(ARG_PROMPT_MESSAGE, promptMessage)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        triggerSource = arguments?.getString(ARG_TRIGGER_SOURCE) ?: "unknown"
        promptMessage = arguments?.getString(ARG_PROMPT_MESSAGE)
        setStyle(STYLE_NORMAL, android.R.style.Theme_Material_Light_Dialog_NoActionBar_MinWidth)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_feedback_form, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val actvFeedbackType = view.findViewById<AutoCompleteTextView>(R.id.actvFeedbackType)
        val etFeedback = view.findViewById<TextInputEditText>(R.id.etFeedback)
        val etEmail = view.findViewById<TextInputEditText>(R.id.etEmail)
        val btnSubmit = view.findViewById<MaterialButton>(R.id.btnSubmit)
        val btnCancel = view.findViewById<MaterialButton>(R.id.btnCancel)

        // Setup feedback type dropdown
        val feedbackTypes = resources.getStringArray(R.array.feedback_types)
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, feedbackTypes)
        actvFeedbackType.setAdapter(adapter)

        // Pre-fill or show prompt message if provided
        promptMessage?.let { message ->
            etFeedback.hint = message
        }

        btnSubmit.setOnClickListener {
            val feedbackType = actvFeedbackType.text.toString()
            val feedbackText = etFeedback.text.toString()
            val email = etEmail.text.toString()

            if (feedbackText.isBlank()) {
                etFeedback.error = "Please enter your feedback"
                return@setOnClickListener
            }

            val feedback = FeedbackData(
                type = feedbackType,
                message = feedbackText,
                email = email.ifBlank { null },
                triggerSource = triggerSource,
                timestamp = System.currentTimeMillis()
            )

            feedbackListener?.onFeedbackSubmitted(feedback)
            dismiss()
        }

        btnCancel.setOnClickListener {
            feedbackListener?.onFeedbackCancelled()
            dismiss()
        }
    }

    fun setFeedbackListener(listener: FeedbackListener) {
        this.feedbackListener = listener
    }
}

/**
 * Data class representing submitted feedback
 */
data class FeedbackData(
    val type: String,
    val message: String,
    val email: String?,
    val triggerSource: String,
    val timestamp: Long
)

/**
 * Interface for handling feedback submission events
 */
interface FeedbackListener {
    fun onFeedbackSubmitted(feedback: FeedbackData)
    fun onFeedbackCancelled()
}
