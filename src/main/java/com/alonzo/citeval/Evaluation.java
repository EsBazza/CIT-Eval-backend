package com.alonzo.citeval;

import jakarta.persistence.*;

@Entity
@Table(name = "evaluations")
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String facultyEmail;
    private String section;
    private double rating;

    // --- Student Info (Admin View Only) ---
    // Pwedeng plaintext kung internal admin tool lang,
    // pero mas okay kung encrypted din ito sa database.
    private String studentNumber;

    // --- Diffie-Hellman Encryption Fields ---
    @Column(columnDefinition = "TEXT")
    private String ciphertext;

    @Column(columnDefinition = "TEXT")
    private String studentPublicKey;

    private String iv;

    // =========================================
    //         GETTERS AND SETTERS
    // =========================================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFacultyEmail() { return facultyEmail; }
    public void setFacultyEmail(String facultyEmail) { this.facultyEmail = facultyEmail; }

    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    // Admin Access Logic: Pwede mong lagyan ng restriction sa Service Layer
    public String getStudentNumber() { return studentNumber; }
    public void setStudentNumber(String studentNumber) { this.studentNumber = studentNumber; }

    public String getCiphertext() { return ciphertext; }
    public void setCiphertext(String ciphertext) { this.ciphertext = ciphertext; }

    public String getStudentPublicKey() { return studentPublicKey; }
    public void setStudentPublicKey(String studentPublicKey) { this.studentPublicKey = studentPublicKey; }

    public String getIv() { return iv; }
    public void setIv(String iv) { this.iv = iv; }
}