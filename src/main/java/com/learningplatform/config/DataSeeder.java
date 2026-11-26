package com.learningplatform.config;

import com.learningplatform.model.*;
import com.learningplatform.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private LessonProgressRepository lessonProgressRepository;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private BadgeRepository badgeRepository;

    @Autowired
    private UserBadgeRepository userBadgeRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() > 0) {
            return; // Already seeded
        }

        System.out.println(">>> Seeding database with initial data, users, courses, and badges...");

        // 1. Seed Badges
        Badge b1 = badgeRepository.save(new Badge("FIRST_ENROLLMENT", "First Step", "Enrolled in your first course on the platform", "Compass"));
        Badge b2 = badgeRepository.save(new Badge("FIRST_LESSON", "Curious Learner", "Completed your very first lesson", "BookOpen"));
        Badge b3 = badgeRepository.save(new Badge("HALF_WAY", "Steady Pacer", "Reached 50% milestone in a course", "Flame"));
        Badge b4 = badgeRepository.save(new Badge("COURSE_COMPLETED", "Course Graduate", "Successfully completed 100% of a course", "Award"));
        Badge b5 = badgeRepository.save(new Badge("QUIZ_PASSED", "Knowledge Verified", "Passed a course assessment quiz", "CheckCircle"));
        Badge b6 = badgeRepository.save(new Badge("QUIZ_MASTER", "Quiz Ace", "Scored a perfect 100% on a quiz", "Zap"));

        // 2. Seed Users
        String defaultPw = passwordEncoder.encode("password123");

        User admin = userRepository.save(new User("Platform Admin", "admin@demo.com", defaultPw, Role.ROLE_ADMIN, "Head Administrator overseeing course quality and platform operations."));
        User instructor = userRepository.save(new User("Prof. Sarah Connor", "instructor@demo.com", defaultPw, Role.ROLE_INSTRUCTOR, "Senior Software Architect with 12+ years in Java, Spring Boot, and Cloud Native distributed systems."));
        User instructor2 = userRepository.save(new User("Dr. Alan Turing", "instructor2@demo.com", defaultPw, Role.ROLE_INSTRUCTOR, "Computer Scientist and author passionate about modern algorithms and web architecture."));
        User student = userRepository.save(new User("Alex Mercer", "student@demo.com", defaultPw, Role.ROLE_STUDENT, "Aspiring full-stack developer eager to master Java 21, Spring Boot, and React."));

        // 3. Seed Course 1: Java 21 Course with 10 Lessons (matching user prompt example)
        Course javaCourse = new Course(
                "Modern Java 21 Masterclass: From Fundamentals to Virtual Threads",
                "Master modern Java 21 features from foundational OOP concepts, pattern matching, records, and streams to virtual threads and high-concurrency architectures.",
                "Java & Backend",
                "Beginner to Advanced",
                "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?auto=format&fit=crop&w=1200&q=80",
                instructor
        );
        javaCourse = courseRepository.save(javaCourse);

        List<Lesson> javaLessons = Arrays.asList(
                new Lesson(javaCourse, "1. Welcome & Java 21 Ecosystem Overview",
                        "Setting up JDK 21, comparing LTS releases, and understanding the Java Virtual Machine ecosystem.",
                        "VIDEO", "https://www.youtube.com/embed/grEKMHGYyns",
                        "## Welcome to Java 21 Masterclass!\n\nIn this lesson, you will install OpenJDK 21, configure your `JAVA_HOME`, and run your first JShell session.\n\n### Key Highlights\n- Java 21 is a Long-Term Support (LTS) release\n- Pattern Matching for switch\n- Virtual Threads (Project Loom)\n- Record Patterns and Sequenced Collections",
                        15, 1),

                new Lesson(javaCourse, "2. Primitive Types, Operators & Control Flow",
                        "Understanding primitive memory storage, branching statements, and pattern-matching switch expressions.",
                        "TEXT", null,
                        "## Control Flow and Switch Expressions\n\nTraditional switch statements vs modern pattern matching:\n\n```java\nString formatted = switch (obj) {\n    case Integer i -> String.format(\"int %d\", i);\n    case Long l    -> String.format(\"long %d\", l);\n    case Double d  -> String.format(\"double %f\", d);\n    case String s  -> String.format(\"String %s\", s);\n    default        -> obj.toString();\n};\n```",
                        20, 2),

                new Lesson(javaCourse, "3. Object-Oriented Programming & Class Design",
                        "Encapsulation, inheritance, polymorphism, abstract classes, and clean interface contracts.",
                        "VIDEO", "https://www.youtube.com/embed/eIrMbAQSU34",
                        "## OOP Fundamentals in Modern Java\n\n- Encapsulation with private fields and clean accessor methods\n- Interface default and private methods\n- Composition over inheritance guidelines",
                        25, 3),

                new Lesson(javaCourse, "4. Records and Sealed Classes",
                        "Immutable data carriers with Record classes and restricting class hierarchies with sealed types.",
                        "TEXT", null,
                        "## Records: The Modern DTO Pattern\n\nRecords eliminate boilerplate constructors, getters, equals, hashCode, and toString:\n\n```java\npublic record StudentDto(Long id, String name, String email) {}\n```\n\nSealed interfaces ensure exhaustive pattern matching:\n\n```java\npublic sealed interface Shape permits Circle, Rectangle {}\n```",
                        20, 4),

                new Lesson(javaCourse, "5. Modern Collections & Sequenced Collections",
                        "Lists, Sets, Maps, and the new SequencedCollection API introduced in Java 21.",
                        "VIDEO", "https://www.youtube.com/embed/A74TOX803D0",
                        "## Java 21 Sequenced Collections\n\nPreviously, getting the first or last element varied between List, Deque, and LinkedHashSet. Now uniform methods exist:\n\n- `getFirst()` / `getLast()`\n- `addFirst()` / `addLast()`\n- `reversed()` view",
                        20, 5),

                new Lesson(javaCourse, "6. Lambda Expressions and Functional Interfaces",
                        "Writing declarative code using Predicate, Function, Consumer, Supplier, and method references.",
                        "TEXT", null,
                        "## Functional Programming in Java\n\nMaster the standard functional interfaces in `java.util.function`:\n\n```java\nFunction<String, Integer> stringLength = String::length;\nPredicate<Integer> isEven = n -> n % 2 == 0;\n```",
                        25, 6),

                new Lesson(javaCourse, "7. The Stream API: Filtering, Mapping & Collectors",
                        "Transforming data pipelines declaratively with intermediate and terminal stream operations.",
                        "VIDEO", "https://www.youtube.com/embed/t1-YZ6bF-g0",
                        "## Stream Pipelines\n\nFilter, transform, and aggregate collections efficiently with parallel and sequential streams.",
                        30, 7),

                new Lesson(javaCourse, "8. Exception Handling & Custom Checked vs Unchecked",
                        "Robust error handling practices, try-with-resources, and designing informative domain exceptions.",
                        "TEXT", null,
                        "## Try-With-Resources & AutoCloseable\n\nEnsure automatic resource cleanup without messy finally blocks.",
                        15, 8),

                new Lesson(javaCourse, "9. Concurrency & Virtual Threads (Project Loom)",
                        "Lightweight user-mode threads that revolutionize high-throughput I/O-bound server applications.",
                        "VIDEO", "https://www.youtube.com/embed/2JpG1rR6lYI",
                        "## Virtual Threads in Java 21\n\nSpawn millions of concurrent tasks with minimal memory overhead:\n\n```java\ntry (var executor = Executors.newVirtualThreadPerTaskExecutor()) {\n    IntStream.range(0, 10_000).forEach(i -> executor.submit(() -> {\n        Thread.sleep(Duration.ofSeconds(1));\n        return i;\n    }));\n}\n```",
                        35, 9),

                new Lesson(javaCourse, "10. Building a Production RESTful Service",
                        "Putting it all together: Building a layered Spring Boot service with JPA repositories and validation.",
                        "VIDEO", "https://www.youtube.com/embed/9SGDpanrc8U",
                        "## Capstone Project\n\nArchitecting clean enterprise applications with Spring Boot, Spring Data JPA, and secure REST endpoints.",
                        40, 10)
        );

        for (int i = 0; i < javaLessons.size(); i++) {
            Lesson l = javaLessons.get(i);
            l.setFreePreview(i == 0);
            lessonRepository.save(l);
        }

        // 4. Seed Quiz for Java Course
        Quiz javaQuiz = new Quiz(javaCourse, "Java 21 Core Knowledge Assessment", "Test your understanding of modern Java fundamentals, records, and virtual threads.", 75);
        javaQuiz = quizRepository.save(javaQuiz);

        QuizQuestion q1 = new QuizQuestion(javaQuiz, "Which Java 21 feature provides immutable data carriers with concise syntax?", 1, "Java Records provide a compact syntax for declaring classes that are transparent carriers for shallowly immutable data.");
        q1.getOptions().add(new QuizOption(q1, "Java Records", true));
        q1.getOptions().add(new QuizOption(q1, "Java JavaBeans", false));
        q1.getOptions().add(new QuizOption(q1, "Java Abstract Classes", false));
        q1.getOptions().add(new QuizOption(q1, "Java Enums", false));

        QuizQuestion q2 = new QuizQuestion(javaQuiz, "What problem do Java 21 Virtual Threads primarily solve?", 2, "Virtual threads are lightweight threads that drastically reduce the cost of writing, maintaining, and observing high-throughput concurrent applications, especially I/O-bound workloads.");
        q2.getOptions().add(new QuizOption(q2, "High-throughput I/O-bound concurrency with minimal OS thread overhead", true));
        q2.getOptions().add(new QuizOption(q2, "Faster GPU rendering", false));
        q2.getOptions().add(new QuizOption(q2, "Compiling Java to WebAssembly", false));
        q2.getOptions().add(new QuizOption(q2, "Garbage collection for C++ libraries", false));

        QuizQuestion q3 = new QuizQuestion(javaQuiz, "Which interface is the new common superinterface for collections with a defined encounter order in Java 21?", 3, "SequencedCollection introduces uniform methods like getFirst(), getLast(), addFirst(), and reversed().");
        q3.getOptions().add(new QuizOption(q3, "SequencedCollection", true));
        q3.getOptions().add(new QuizOption(q3, "OrderedList", false));
        q3.getOptions().add(new QuizOption(q3, "SortedCollection", false));
        q3.getOptions().add(new QuizOption(q3, "StreamCollection", false));

        QuizQuestion q4 = new QuizQuestion(javaQuiz, "In the example from the course, completing 4 out of 10 lessons corresponds to what completion percentage?", 4, "4 completed lessons divided by 10 total lessons equals exactly 40%.");
        q4.getOptions().add(new QuizOption(q4, "40%", true));
        q4.getOptions().add(new QuizOption(q4, "25%", false));
        q4.getOptions().add(new QuizOption(q4, "50%", false));
        q4.getOptions().add(new QuizOption(q4, "10%", false));

        javaQuiz.getQuestions().addAll(Arrays.asList(q1, q2, q3, q4));
        quizRepository.save(javaQuiz);

        // 5. Seed Course 2: React & Spring Boot Full Stack
        Course fullStackCourse = new Course(
                "Full-Stack Web Development with React 19 and Spring Boot 3",
                "Learn to build and deploy robust full-stack applications with modern React, Tailwind CSS, Spring Security JWT, and MySQL database persistence.",
                "Full-Stack Web",
                "Intermediate",
                "https://images.unsplash.com/photo-1633356122544-f134324a6cee?auto=format&fit=crop&w=1200&q=80",
                instructor2
        );
        fullStackCourse = courseRepository.save(fullStackCourse);

        List<Lesson> fsLessons = Arrays.asList(
                new Lesson(fullStackCourse, "1. Architecture Blueprint & Tech Stack Setup", "Designing REST APIs, database schemas, and modern frontend architectures.", "VIDEO", "https://www.youtube.com/embed/5r3EItn5i2M", "Architectural overview of client-server systems.", 20, 1),
                new Lesson(fullStackCourse, "2. Spring Security 6 with Stateless JWT", "Implementing secure bearer token authorization, password hashing, and role checks.", "TEXT", null, "Step-by-step JWT filter configuration.", 30, 2),
                new Lesson(fullStackCourse, "3. Spring Data JPA Repositories & Relational Mapping", "Entities, relationships, lazy loading, and transactional service boundaries.", "VIDEO", "https://www.youtube.com/embed/8SGI_XS5OPw", "Deep dive into JPA entity lifecycle.", 25, 3),
                new Lesson(fullStackCourse, "4. React Component State, Hooks & Context", "Mastering useState, useEffect, custom hooks, and authentication context.", "TEXT", null, "React state management best practices.", 30, 4),
                new Lesson(fullStackCourse, "5. Modern UI Design with Tailwind CSS", "Building responsive, accessible, and polished dashboard user interfaces.", "VIDEO", "https://www.youtube.com/embed/mNMj_J4r4T8", "Styling rapid modern UI components.", 25, 5)
        );
        lessonRepository.saveAll(fsLessons);

        // 6. Pre-seed the demo student with the EXACT scenario from the user prompt:
        // "A student enrolls in a Java course containing ten lessons. After completing four lessons, the application displays 40% course completion."
        Enrollment enrollment = new Enrollment(student, javaCourse);
        enrollment.setProgressPercentage(40);
        enrollment.setCompleted(false);
        enrollment.setEnrolledAt(LocalDateTime.now().minusDays(3));
        enrollment.setLastAccessedAt(LocalDateTime.now().minusHours(2));
        enrollmentRepository.save(enrollment);

        // Mark the first 4 lessons as completed for student
        List<Lesson> savedJavaLessons = lessonRepository.findByCourseOrderByOrderIndexAsc(javaCourse);
        for (int i = 0; i < 4 && i < savedJavaLessons.size(); i++) {
            Lesson l = savedJavaLessons.get(i);
            LessonProgress progress = new LessonProgress(student, l, javaCourse);
            progress.setCompletedAt(LocalDateTime.now().minusHours(4 - i));
            lessonProgressRepository.save(progress);
        }

        // Award Alex Mercer initial badges
        userBadgeRepository.save(new UserBadge(student, b1)); // First enrollment
        userBadgeRepository.save(new UserBadge(student, b2)); // First lesson

        System.out.println(">>> Demo data seeded successfully! 10 lessons created, Alex Mercer enrolled in Java course with 4 lessons completed (40% progress).");
    }
}
