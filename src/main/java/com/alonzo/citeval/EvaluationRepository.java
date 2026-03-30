package com.alonzo.citeval;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;



@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {

    boolean existsByStudentNumberAndFacultyEmail(String studentNumber, String facultyEmail);
    List<Evaluation> findByFacultyEmail(String facultyEmail);
}