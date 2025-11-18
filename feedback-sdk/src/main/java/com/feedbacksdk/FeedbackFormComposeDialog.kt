package com.feedbacksdk

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.DialogFragment
import com.feedbacksdk.compose.FeedbackFormDialog
import com.feedbacksdk.theme.FeedbackThemeConfig

/**
 * Dialog fragment that displays the Compose-based feedback form
 */
class FeedbackFormComposeDialog : DialogFragment() {

    private var feedbackListener: FeedbackListener? = null
    private var triggerSource: String = "unknown"
    private var themeConfig: FeedbackThemeConfig = FeedbackThemeConfig.Default

    companion object {
        private const val ARG_TRIGGER_SOURCE = "trigger_source"

        fun newInstance(
            triggerSource: String,
            themeConfig: FeedbackThemeConfig = FeedbackThemeConfig.Default
        ): FeedbackFormComposeDialog {
            return FeedbackFormComposeDialog().apply {
                arguments = Bundle().apply {
                    putString(ARG_TRIGGER_SOURCE, triggerSource)
                }
                this.themeConfig = themeConfig
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        triggerSource = arguments?.getString(ARG_TRIGGER_SOURCE) ?: "unknown"
        setStyle(STYLE_NORMAL, android.R.style.Theme_Translucent_NoTitleBar)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            // Dispose composition when the view's LifecycleOwner is destroyed
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)

            setContent {
                FeedbackFormDialog(
                    triggerSource = triggerSource,
                    themeConfig = themeConfig,
                    onDismiss = { dismiss() },
                    onFeedbackSubmitted = { feedback ->
                        feedbackListener?.onFeedbackSubmitted(feedback)
                    },
                    onFeedbackCancelled = {
                        feedbackListener?.onFeedbackCancelled()
                    }
                )
            }
        }
    }

    fun setFeedbackListener(listener: FeedbackListener) {
        this.feedbackListener = listener
    }
}
