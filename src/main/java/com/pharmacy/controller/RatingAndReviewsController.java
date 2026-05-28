package com.pharmacy.controller;

import com.pharmacy.dto.ApiResponse;
import com.pharmacy.dto.ReviewResponseDTO;
import com.pharmacy.service.RatingAndReviewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class RatingAndReviewsController {

    @Autowired
    private RatingAndReviewsService reviewService;

    // ── POST /api/reviews  (multipart/form-data, all fields optional) ────────
    @PostMapping(value="/SaveRating",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ReviewResponseDTO>> addReview(
            @RequestParam(required = false) Long      productId,
            @RequestParam(required = false) Long      patientId,
            @RequestParam(required = false) String    title,
            @RequestParam(required = false) String    text,
            @RequestParam(required = false) Integer   rating,
            @RequestParam(required = false) MultipartFile reviewImage,
            @RequestParam(required = false) MultipartFile reviewVideo) {

        ReviewResponseDTO response = reviewService.addReview(
                productId, patientId, title, text, rating, reviewImage, reviewVideo);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>("201", "Review added successfully", response));
    }

    // ── GET /api/reviews  (all reviews) ─────────────────────────────────────
    @GetMapping("/All")
    public ResponseEntity<ApiResponse<List<ReviewResponseDTO>>> getAllReviews() {
        List<ReviewResponseDTO> list = reviewService.getAllReviews();
        return ResponseEntity.ok(
            new ApiResponse<>("200", "Reviews fetched successfully", list));
    }

    // ── GET /api/reviews/{reviewId} ───────────────────────────────────────────
    @GetMapping("/reviewId")
    public ResponseEntity<ApiResponse<ReviewResponseDTO>> getReviewById(
            @RequestParam Long reviewId) {
        return ResponseEntity.ok(
            new ApiResponse<>("200", "Review fetched successfully",
                reviewService.getReviewById(reviewId)));
    }

    // ── GET /api/reviews/product/{productId} ─────────────────────────────────
    @GetMapping("/product/productId")
    public ResponseEntity<ApiResponse<List<ReviewResponseDTO>>> getByProduct(
    		@RequestParam Long productId) {
        return ResponseEntity.ok(
            new ApiResponse<>("200", "Reviews fetched for product",
                reviewService.getReviewsByProduct(productId)));
    }

    // ── GET /api/reviews/patient/{patientId} ─────────────────────────────────
    @GetMapping("/patient")
    public ResponseEntity<ApiResponse<List<ReviewResponseDTO>>> getByPatient(
            @RequestParam Long patientId) {

        return ResponseEntity.ok(
            new ApiResponse<>("200", "Reviews fetched for patient",
                reviewService.getReviewsByPatient(patientId)));
    }
    @DeleteMapping("/DeleteReview")
    public ResponseEntity<ApiResponse<Void>> deleteReview(@RequestParam Long reviewId) {

        reviewService.deleteReviewById(reviewId);

        return ResponseEntity.ok(
                new ApiResponse<>("200", "Review deleted successfully", null)
        );
    }
    
}