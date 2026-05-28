package com.pharmacy.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.pharmacy.dto.ReviewResponseDTO;
import com.pharmacy.entity.Patient;
import com.pharmacy.entity.Product;
import com.pharmacy.entity.RatingAndReviews;
import com.pharmacy.exception.InvalidReviewException;
import com.pharmacy.exception.ResourceNotFoundException;
import com.pharmacy.file_Upload.FileUploadUtilityClass;
import com.pharmacy.repository.PatientRepository;
import com.pharmacy.repository.ProductRepository;
import com.pharmacy.repository.RatingAndReviewsRepository;

@Service
public class RatingAndReviewsService {

    @Autowired 
    private RatingAndReviewsRepository reviewRepository;
    @Autowired 
    private ProductRepository          productRepository;
    @Autowired
    private PatientRepository          patientRepository;
    @Autowired 
    private FileUploadUtilityClass         FileUploadUtilityClass;

    // ── POST: Add Review ─────────────────────────────────────────────────────
    public ReviewResponseDTO addReview(
            Long productId, Long patientId,
            String title,   String text,
            Integer rating,
            MultipartFile imageFile,
            MultipartFile videoFile) {

        // Validate rating if provided
        if (rating != null && (rating < 1 || rating > 5)) {
            throw new InvalidReviewException("Rating must be between 1 and 5");
        }

        // At least one meaningful content field required
        boolean hasContent = rating != null
                || (text  != null && !text.isBlank())
                || (title != null && !title.isBlank())
                || (imageFile != null && !imageFile.isEmpty())
                || (videoFile != null && !videoFile.isEmpty());

        if (!hasContent) {
            throw new InvalidReviewException(
                "Review must contain at least one of: rating, title, text, image, or video");
        }

        RatingAndReviews review = new RatingAndReviews();

        // Resolve Product (optional)
        if (productId != null) {
            Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Product not found with id: " + productId));
            review.setProduct(product);
        }

        // Resolve Patient (optional)
        if (patientId != null) {
            Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Patient not found with id: " + patientId));
            review.setPatient(patient);
        }

        // Store files (optional)
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
				review.setReviewImagePath(FileUploadUtilityClass.uploadImage(imageFile));
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
        }
        if (videoFile != null && !videoFile.isEmpty()) {
            try {
				review.setReviewVideoPath(FileUploadUtilityClass.uploadImage(videoFile));
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
        }

        review.setTitle(title);
        review.setText(text);
        review.setRating(rating != null ? rating : 0);
        review.setReviewTime(LocalDateTime.now());

        return mapToResponse(reviewRepository.save(review));
    }

    // ── GET: All Reviews ─────────────────────────────────────────────────────
    public List<ReviewResponseDTO> getAllReviews() {
        return reviewRepository.findAll()
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // ── GET: Review by ID ────────────────────────────────────────────────────
    public ReviewResponseDTO getReviewById(Long reviewId) {
        RatingAndReviews review = reviewRepository.findById(reviewId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Review not found with id: " + reviewId));
        return mapToResponse(review);
    }

    // ── GET: Reviews by Product ───────────────────────────────────────────────
    public List<ReviewResponseDTO> getReviewsByProduct(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found with id: " + productId);
        }
        return reviewRepository.findByProduct_ProductId(productId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // ── GET: Reviews by Patient ───────────────────────────────────────────────
    public List<ReviewResponseDTO> getReviewsByPatient(Long patientId) {

        List<RatingAndReviews> reviews =
                reviewRepository.findByPatient_Id(patientId);

        if (reviews.isEmpty()) {
            throw new ResourceNotFoundException("No reviews found for patient id: " + patientId);
        }

        return reviews.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ── Mapper ────────────────────────────────────────────────────────────────
    private ReviewResponseDTO mapToResponse(RatingAndReviews r) {
        ReviewResponseDTO dto = new ReviewResponseDTO();
        dto.setReviewId(r.getReviewId());
        dto.setTitle(r.getTitle());
        dto.setText(r.getText());
        dto.setRating(r.getRating());
        dto.setReviewImagePath(r.getReviewImagePath());
        dto.setReviewVideoPath(r.getReviewVideoPath());
        dto.setReviewTime(r.getReviewTime());

        if (r.getProduct() != null) {
            dto.setProductId(r.getProduct().getProductId());
            dto.setProductName(r.getProduct().getProductName());
        }
        if (r.getPatient() != null) {
            dto.setPatientId(r.getPatient().getId());
            dto.setPatientName(r.getPatient().getFirstName()+" "+r.getPatient().getLastName());
        }
        return dto;
    }
    public void deleteReviewById(Long reviewId) {

        RatingAndReviews review = reviewRepository.findById(reviewId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Review not found with id: " + reviewId));

        reviewRepository.delete(review);
    }
}