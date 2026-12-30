package com.pacsonmusicschool.backend.scheduling.review;

import com.pacsonmusicschool.backend.scheduling.review.DTOs.ReviewRequestDTO;
import com.pacsonmusicschool.backend.scheduling.review.DTOs.ReviewResponseDTO;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/review")
public class ReviewController {

    private final ReviewService service;

    public ReviewController(ReviewService service) {

        this.service = service;
    }

    // GET ALL REVIEWS
    @GetMapping
    public ResponseEntity<List<ReviewResponseDTO>> findAllReviews() {
        List<ReviewResponseDTO> reviews = service.findAllReviews();
        return ResponseEntity.ok().body(reviews);
    }

    // GET REVIEW BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ReviewResponseDTO> findReviewById(@PathVariable Long id) {
        ReviewResponseDTO review = service.findReviewById(id);
        return ResponseEntity.ok().body(review);
    }

    // CREATE REVIEW
    // TODO Build Enrollment Feature.
   /*
       @PostMapping
        public ResponseEntity<ReviewResponseDTO> createReview(@Valid @RequestBody ReviewRequestDTO reviewDTO){
            ReviewResponseDTO newReview = service.createReview(reviewDTO);
            return ResponseEntity.created(URI.create("/api/v1/review/" + newReview.getId())).body(newReview);
        }
    */


    // UPDATE REVIEW TEXT
    @PatchMapping("/{id}")
    public ResponseEntity<ReviewResponseDTO> setReviewBody(@PathVariable Long id, @RequestParam String reviewText) {
        ReviewResponseDTO updatedReview = service.setReviewBody(id, reviewText);
        return ResponseEntity.ok().body(updatedReview);
    }

    // DELETE REVIEW
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteReview(id);
        return ResponseEntity.noContent().build();
    }
}
