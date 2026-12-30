package com.pacsonmusicschool.backend.scheduling.review;

import com.pacsonmusicschool.backend.common.exception.NotFoundException;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;
import com.pacsonmusicschool.backend.enrollment.Enrollment;
import com.pacsonmusicschool.backend.scheduling.review.DTOs.ReviewRequestDTO;
import com.pacsonmusicschool.backend.scheduling.review.DTOs.ReviewResponseDTO;
import com.pacsonmusicschool.backend.user.teacher.Teacher;
import com.pacsonmusicschool.backend.user.teacher.TeacherRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    private final ReviewRepository repo;
    private final TeacherRepository tRepo;
    // TODO create EnrollementRepository.
    /* private final EnrollementRepository teacherRepo; */

    private final ReviewMapper mapper;

    // TODO add EnrollementRepository.
    public ReviewService(ReviewRepository repo, TeacherRepository tRepo, ReviewMapper mapper) {
        this.repo = repo;
        this.tRepo = tRepo;
        this.mapper = mapper;
    }

    // GET ALL REVIEWS
    public List<ReviewResponseDTO> findAllReviews() {
        List<Review> reviews = repo.findAll();
        return reviews.stream().map(mapper::toResponseDTO).collect(Collectors.toList());
    }

    // GET REVIEW BY ID
    public ReviewResponseDTO findReviewById(Long id) {
        Review review = repo.findById(id).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Review not found: " + id));
        return mapper.toResponseDTO(review);
    }

    // CREATE REVIEW
    //  Review(Teacher teacher, Enrollment enrollment, String body)
   /*
    public ReviewResponseDTO createReview(ReviewRequestDTO dto){

        Long teacherId = dto.getTeacherId();
        Long enrollmentId = dto.getEnrollmentId();
        String body = dto.getBody();
        // Null parameters
        if(teacherId == null  || enrollmentId == null || body.isBlank()){
            throw new IllegalArgumentException(
                    "All params must be fulfilled:"
                            + "\n teacher id: " + teacherId
                            + "\n enrollment id: " + enrollmentId
                            + "\n body: " + body
            );
        }
        // Teacher does not exists
        Teacher teacher = tRepo.findById(teacherId).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Teacher not found: " + teacherId));
        // Enrollment does not exists or is not complete.
        // TODO check if Enrollment exists
        // Enrollment enrollment = eRepo.findById(enrollmentId).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Enrollment not found: " + teacherId));

        Review newReview = new Review(teacher, enrollment, body);
        Review createdReview = repo.save(newReview);
        return mapper.toResponseDTO(createdReview);

    }
    */
    // UPDATE REVIEW TEXT
    public ReviewResponseDTO setReviewBody(Long id, String reviewText) {
        Review review = repo.findById(id).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Review not found: " + id));
        if (reviewText.isBlank()) {
            throw new IllegalArgumentException(
                    "Body is blank:" + "\n body: " + reviewText
            );
        }
        review.setBody(reviewText);
        Review updatedReview = repo.save(review);
        return mapper.toResponseDTO(updatedReview);
    }

    // DELETE REVIEW
    public void deleteReview(Long id) {
        Review review = repo.findById(id).orElseThrow(() -> new NotFoundException(ErrorCode.ENTITY_NOT_FOUND, "Review not found: " + id));
        // TODO add condition (Enrollment must be cancelled or account inactive)
        repo.delete(review);
    }
}
