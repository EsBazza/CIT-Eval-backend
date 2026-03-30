package com.alonzo.citeval;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/evaluations")
@CrossOrigin(origins = "http://localhost:5173", allowedHeaders = "*")
public class EvaluationController {

    private final EvaluationRepository repository;
    private final AdminAuthService authService;
    private final EvaluationService evaluationService;

    // ✅ NEW: We need this to verify that the criteria IDs sent by React actually exist
    private final CriterionRepository criterionRepository;

    public EvaluationController(EvaluationRepository repository,
                                AdminAuthService authService,
                                EvaluationService evaluationService,
                                CriterionRepository criterionRepository) {
        this.repository = repository;
        this.authService = authService;
        this.evaluationService = evaluationService;
        this.criterionRepository = criterionRepository;
    }

    @PostMapping
    @Transactional // ✅ NEW: Ensures that if saving a score fails, the whole evaluation rolls back safely
    @ResponseStatus(HttpStatus.CREATED)
    public Evaluation submit(@RequestBody EvaluationRequest req) {
        Evaluation eval = new Evaluation();
        eval.setStudentNumber(req.studentNumber());
        eval.setFacultyEmail(req.facultyEmail());
        eval.setSection(req.section());
        eval.setRating(req.rating());
        eval.setCiphertext(req.ciphertext());
        eval.setStudentPublicKey(req.studentPublicKey());
        eval.setIv(req.iv());

        // ✅ NEW: Map the incoming objective scores to the Evaluation entity
        if (req.scores() != null) {
            for (ScoreRequest sr : req.scores()) {
                // Find the actual criterion in the database
                Criterion criterion = criterionRepository.findById(sr.criterionId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Criterion ID: " + sr.criterionId()));

                // Create the score entity and link both parent entities
                EvaluationScore scoreEntity = new EvaluationScore();
                scoreEntity.setEvaluation(eval);
                scoreEntity.setCriterion(criterion);
                scoreEntity.setScore(sr.score());

                // Add to the evaluation's list
                eval.getScores().add(scoreEntity);
            }
        }

        // Hibernate will cascade and save the Evaluation AND the EvaluationScores together
        return repository.save(eval);
    }

    @GetMapping
    public List<Evaluation> getAll(@RequestHeader(value = "Authorization", required = false) String auth) {
        validate(auth);
        return repository.findAll();
    }

    @GetMapping("/{id}/decrypt")
    public String decrypt(@PathVariable Long id, @RequestHeader(value = "Authorization", required = false) String auth) {
        validate(auth);
        Evaluation eval = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        try {
            return evaluationService.decryptFeedback(eval.getCiphertext(), eval.getStudentPublicKey(), eval.getIv());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Decryption failed");
        }
    }

    private void validate(String header) {
        if (header == null || !header.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
        String token = header.substring(7);
        if (!authService.isValidSession(token)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid Admin Key");
        }
    }

    // ✅ NEW: DTO for the individual scores inside the request array
    public record ScoreRequest(Long criterionId, Integer score) {}

    // ✅ UPDATED: The request now accepts a List of ScoreRequests
    public record EvaluationRequest(
            String studentNumber,
            String facultyEmail,
            String section,
            double rating,
            String ciphertext,
            String studentPublicKey,
            String iv,
            List<ScoreRequest> scores // <--- This array was added
    ) {}
}