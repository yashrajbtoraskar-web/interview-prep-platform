package com.interviewprep.controller;

import com.interviewprep.model.Course;
import com.interviewprep.repository.CourseRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseRepository courseRepository;

    public CourseController(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    // Seed a handful of demo courses on first boot so the UI has real data immediately
    @PostConstruct
    public void seed() {
        if (courseRepository.count() == 0) {
            courseRepository.save(new Course(
                    "Arrays & Two Pointers", "Data Structures", "Beginner",
                    "Sliding window, prefix sums, and two-pointer patterns that show up in ~30% of interview rounds.", 8));
            courseRepository.save(new Course(
                    "Trees & Graphs", "Data Structures", "Intermediate",
                    "DFS/BFS traversal, topological sort, union-find — the backbone of most 'hard' interview questions.", 10));
            courseRepository.save(new Course(
                    "Dynamic Programming", "Algorithms", "Advanced",
                    "From 1D DP to knapsack variants, with a framework for spotting DP problems under pressure.", 12));
            courseRepository.save(new Course(
                    "System Design Basics", "System Design", "Intermediate",
                    "Load balancers, caching, database sharding — how to structure a 45-minute design round.", 6));
            courseRepository.save(new Course(
                    "Behavioral & STAR Method", "Behavioral", "Beginner",
                    "Structuring answers to 'tell me about a time...' questions using real project stories.", 5));
        }
    }

    @GetMapping
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    @GetMapping("/{id}")
    public Course getCourse(@PathVariable Long id) {
        return courseRepository.findById(id).orElseThrow(() ->
                new RuntimeException("Course not found: " + id));
    }

    @PostMapping
    public Course createCourse(@RequestBody Course course) {
        return courseRepository.save(course);
    }

    @PutMapping("/{id}/progress")
    public Course updateProgress(@PathVariable Long id, @RequestParam double percent) {
        Course course = courseRepository.findById(id).orElseThrow(() ->
                new RuntimeException("Course not found: " + id));
        course.setProgressPercent(percent);
        return courseRepository.save(course);
    }
}
