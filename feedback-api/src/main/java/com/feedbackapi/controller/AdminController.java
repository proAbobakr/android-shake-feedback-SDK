package com.feedbackapi.controller;

import com.feedbackapi.model.Feedback;
import com.feedbackapi.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

/**
 * Admin controller for managing feedback through web UI
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final FeedbackService feedbackService;

    /**
     * Admin dashboard homepage
     */
    @GetMapping
    public String dashboard(Model model) {
        return "redirect:/admin/feedback";
    }

    /**
     * View all feedback
     */
    @GetMapping("/feedback")
    public String viewAllFeedback(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String triggerSource,
            Model model
    ) {
        List<Feedback> feedbacks;

        if (type != null && !type.isEmpty()) {
            feedbacks = feedbackService.getFeedbackByType(type);
            model.addAttribute("filterType", type);
        } else if (triggerSource != null && !triggerSource.isEmpty()) {
            feedbacks = feedbackService.getFeedbackByTriggerSource(triggerSource);
            model.addAttribute("filterTriggerSource", triggerSource);
        } else {
            feedbacks = feedbackService.getAllFeedback();
        }

        Map<String, Object> stats = feedbackService.getFeedbackStats();

        model.addAttribute("feedbacks", feedbacks);
        model.addAttribute("stats", stats);
        model.addAttribute("totalCount", feedbacks.size());

        return "feedback-list";
    }

    /**
     * View single feedback details
     */
    @GetMapping("/feedback/{id}")
    public String viewFeedback(@PathVariable Long id, Model model) {
        return feedbackService.getFeedbackById(id)
                .map(feedback -> {
                    model.addAttribute("feedback", feedback);
                    return "feedback-detail";
                })
                .orElse("redirect:/admin/feedback?error=notfound");
    }

    /**
     * Delete feedback
     */
    @PostMapping("/feedback/{id}/delete")
    public String deleteFeedback(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (feedbackService.deleteFeedback(id)) {
            redirectAttributes.addFlashAttribute("message", "Feedback deleted successfully");
            redirectAttributes.addFlashAttribute("alertType", "success");
        } else {
            redirectAttributes.addFlashAttribute("message", "Feedback not found");
            redirectAttributes.addFlashAttribute("alertType", "error");
        }
        return "redirect:/admin/feedback";
    }

    /**
     * Statistics page
     */
    @GetMapping("/stats")
    public String viewStats(Model model) {
        Map<String, Object> stats = feedbackService.getFeedbackStats();
        List<Feedback> recentFeedback = feedbackService.getRecentFeedback();

        model.addAttribute("stats", stats);
        model.addAttribute("recentFeedback", recentFeedback);

        return "stats";
    }
}
