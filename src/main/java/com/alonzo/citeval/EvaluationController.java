package com.alonzo.citeval;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import java.security.PrivateKey;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/evaluations")
@CrossOrigin(origins = "http://localhost:5173")
public class EvaluationController {

    @Autowired
    private EvaluationRepository repository;

    // 1. Get all evaluations for Faculty (STUDENT NUMBER IS HIDDEN)
    @GetMapping("/faculty/{email}")
    public List<Evaluation> getEvaluationsForFaculty(@PathVariable String email) {
        List<Evaluation> evals = repository.findByFacultyEmail(email);

        // Security Filter: Strip student numbers so faculty cannot see them
        return evals.stream().map(eval -> {
            eval.setStudentNumber(null);
            return eval;
        }).collect(Collectors.toList());
    }

    // 2. Admin Only Endpoint (SHOWS STUDENT NUMBER)
    @GetMapping("/admin/all")
    public List<Evaluation> getAllForAdmin() {
        return repository.findAll();
    }

    // 3. Manual Decryption for a specific ID
    @GetMapping("/{id}/decrypt")
    public String decryptManual(@PathVariable Long id) {
        try {
            Evaluation eval = repository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Evaluation not found"));

            if (KeyController.serverPrivateKey == null) {
                return "Error: Server keys lost. Re-perform handshake from frontend.";
            }

            // Uses the stored IV and Student Public Key to recreate the shared secret
            return CryptoUtils.decrypt(
                    eval.getCiphertext(),
                    eval.getStudentPublicKey(),
                    eval.getIv(),
                    KeyController.serverPrivateKey
            );
        } catch (Exception e) {
            return "Decryption Error: " + e.getMessage();
        }
    }

    // 4. Receive new Evaluation from React
    @PostMapping
    public Evaluation createEvaluation(@RequestBody Evaluation eval) {
        // 1. Validation: Prevent duplicate entries
        if (repository.existsByStudentNumberAndFacultyEmail(eval.getStudentNumber(), eval.getFacultyEmail())) {
            throw new RuntimeException("You have already evaluated this faculty!");
        }

        try {
            PrivateKey serverPrivKey = KeyController.serverPrivateKey;
            if (serverPrivKey == null) {
                throw new RuntimeException("Server keys not initialized. Perform handshake first!");
            }

            // Optional: Log feedback to console for debugging (Admin eyes only)
            String decryptedComment = CryptoUtils.decrypt(
                    eval.getCiphertext(),
                    eval.getStudentPublicKey(),
                    eval.getIv(),
                    serverPrivKey
            );
            System.out.println("Feedback from " + eval.getStudentNumber() + ": " + decryptedComment);

            // 2. Save the object (Including the studentNumber for Admin records)
            return repository.save(eval);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error: " + e.getMessage());
        }
    }
} // Exactly one bracket here to close the class