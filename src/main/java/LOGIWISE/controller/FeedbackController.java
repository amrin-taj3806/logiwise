
package LOGIWISE.controller;

import LOGIWISE.entity.Feedback;
import LOGIWISE.entity.User;
import LOGIWISE.repository.FeedbackRepository;
import LOGIWISE.repository.UserRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackRepository feedbackRepository;
    private final UserRepository userRepository;

    public FeedbackController(
            FeedbackRepository feedbackRepository,
            UserRepository userRepository) {

        this.feedbackRepository = feedbackRepository;
        this.userRepository = userRepository;
    }

    public record FeedbackRequest(
            @Min(1) @Max(5)
            Integer rating,

            @NotBlank @Size(max = 50)
            String category,

            @NotBlank @Size(min = 5, max = 1000)
            String comments
    ) {}

    @PostMapping
    public ResponseEntity<?> submitFeedback(
            @Valid @RequestBody FeedbackRequest request,
            Authentication authentication) {

        User user = userRepository
                .findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("User account not found."));

        Feedback feedback = new Feedback();

        feedback.setCustomerName(user.getFullName());
        feedback.setEmail(user.getEmail());
        feedback.setRating(request.rating());
        feedback.setCategory(request.category().trim());
        feedback.setComments(request.comments().trim());

        feedbackRepository.save(feedback);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                        "message", "Thank you! Your feedback was submitted successfully.",
                        "feedbackId", feedback.getId()
                ));
    }

    @GetMapping("/my")
    public List<Feedback> getMyFeedback(
            Authentication authentication) {

        return feedbackRepository
                .findByEmailIgnoreCaseOrderBySubmittedAtDesc(
                        authentication.getName()
                );
    }
}
