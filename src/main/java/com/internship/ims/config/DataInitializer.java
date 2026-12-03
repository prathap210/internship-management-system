package com.internship.ims.config;

import com.internship.ims.entity.Job;
import com.internship.ims.entity.User;
import com.internship.ims.repository.JobRepository;
import com.internship.ims.repository.UserRepository;
import com.internship.ims.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(UserRepository userRepository,
                               JobRepository jobRepository,
                               UserService userService,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            // Create default admin
            userService.createDefaultAdminIfNotExists();

            // Ensure sample employer exists
            User savedEmployer = userRepository.findByEmail("employer@techcorp.com")
                    .orElseGet(() -> {
                        User employer = User.builder()
                                .name("TechCorp HR")
                                .email("employer@techcorp.com")
                                .password(passwordEncoder.encode("employer123"))
                                .role(User.Role.EMPLOYER)
                                .companyName("TechCorp Solutions")
                                .companyWebsite("https://techcorp.com")
                                .active(true)
                                .build();
                        return userRepository.save(employer);
                    });

            // Add sample internships if missing for this employer
            if (!jobRepository.existsByEmployerAndTitle(savedEmployer, "Java Backend Developer Intern")) {
                jobRepository.save(Job.builder()
                        .title("Java Backend Developer Intern")
                        .description("Join our engineering team and work on scalable backend systems using Spring Boot and microservices architecture. You will collaborate with senior engineers, participate in code reviews, and contribute to production systems.")
                        .skills("Java, Spring Boot, MySQL, REST APIs")
                        .stipend(15000.0)
                        .duration("3 months")
                        .location("Bangalore")
                        .type(Job.JobType.ONSITE)
                        .employer(savedEmployer)
                        .active(true)
                        .build());
            }

            if (!jobRepository.existsByEmployerAndTitle(savedEmployer, "React Frontend Developer Intern")) {
                jobRepository.save(Job.builder()
                        .title("React Frontend Developer Intern")
                        .description("Work on building beautiful and responsive UI components for our web platform using React.js. You'll learn modern frontend development practices and work with a cross-functional team.")
                        .skills("React.js, JavaScript, HTML5, CSS3, Redux")
                        .stipend(12000.0)
                        .duration("6 months")
                        .location("Remote")
                        .type(Job.JobType.REMOTE)
                        .employer(savedEmployer)
                        .active(true)
                        .build());
            }

            if (!jobRepository.existsByEmployerAndTitle(savedEmployer, "Data Science Intern")) {
                jobRepository.save(Job.builder()
                        .title("Data Science Intern")
                        .description("Apply machine learning and statistical techniques to analyze large datasets and build predictive models. You'll work with Python, pandas, and scikit-learn in a data-driven environment.")
                        .skills("Python, Machine Learning, SQL, Pandas, NumPy")
                        .stipend(18000.0)
                        .duration("4 months")
                        .location("Hyderabad")
                        .type(Job.JobType.HYBRID)
                        .employer(savedEmployer)
                        .active(true)
                        .build());
            }

            if (!jobRepository.existsByEmployerAndTitle(savedEmployer, "DevOps Intern")) {
                jobRepository.save(Job.builder()
                        .title("DevOps Intern")
                        .description("Assist in automating deployments, monitoring infrastructure, and improving CI/CD pipelines. You'll work with cloud tools and containerized applications.")
                        .skills("Docker, Kubernetes, AWS, CI/CD, Linux")
                        .stipend(17000.0)
                        .duration("5 months")
                        .location("Pune")
                        .type(Job.JobType.HYBRID)
                        .employer(savedEmployer)
                        .active(true)
                        .build());
            }

            if (!jobRepository.existsByEmployerAndTitle(savedEmployer, "UI/UX Design Intern")) {
                jobRepository.save(Job.builder()
                        .title("UI/UX Design Intern")
                        .description("Design intuitive user flows, wireframes, and polished interface mockups for our product suite while collaborating with frontend engineers and product managers.")
                        .skills("Figma, User Research, Wireframing, Prototyping")
                        .stipend(14000.0)
                        .duration("3 months")
                        .location("Mumbai")
                        .type(Job.JobType.ONSITE)
                        .employer(savedEmployer)
                        .active(true)
                        .build());
            }

            if (!jobRepository.existsByEmployerAndTitle(savedEmployer, "Android App Development Intern")) {
                jobRepository.save(Job.builder()
                        .title("Android App Development Intern")
                        .description("Build and maintain Android features using modern architecture patterns. You'll contribute to app performance improvements and release cycles.")
                        .skills("Kotlin, Android SDK, MVVM, REST APIs")
                        .stipend(16000.0)
                        .duration("4 months")
                        .location("Remote")
                        .type(Job.JobType.REMOTE)
                        .employer(savedEmployer)
                        .active(true)
                        .build());
            }

            if (!jobRepository.existsByEmployerAndTitle(savedEmployer, "Cybersecurity Analyst Intern")) {
                jobRepository.save(Job.builder()
                        .title("Cybersecurity Analyst Intern")
                        .description("Support security assessments, log analysis, and incident response playbooks. Gain hands-on experience with vulnerability management and secure development practices.")
                        .skills("Network Security, SIEM, OWASP, Risk Assessment")
                        .stipend(19000.0)
                        .duration("6 months")
                        .location("Noida")
                        .type(Job.JobType.ONSITE)
                        .employer(savedEmployer)
                        .active(true)
                        .build());
            }

            if (!jobRepository.existsByEmployerAndTitle(savedEmployer, "AI/ML Engineer Intern")) {
                jobRepository.save(Job.builder()
                        .title("AI/ML Engineer Intern")
                        .description("Build and evaluate machine learning models for recommendation and automation use cases. You will clean datasets, experiment with features, and help deploy models to production workflows.")
                        .skills("Python, TensorFlow, Scikit-learn, NLP, Data Visualization")
                        .stipend(22000.0)
                        .duration("6 months")
                        .location("Bangalore")
                        .type(Job.JobType.HYBRID)
                        .employer(savedEmployer)
                        .active(true)
                        .build());
            }

            if (!jobRepository.existsByEmployerAndTitle(savedEmployer, "Cloud Engineering Intern")) {
                jobRepository.save(Job.builder()
                        .title("Cloud Engineering Intern")
                        .description("Work with the cloud platform team to provision infrastructure, optimize costs, and improve reliability for customer-facing services using infrastructure as code.")
                        .skills("AWS, Terraform, Linux, Docker, Monitoring")
                        .stipend(20000.0)
                        .duration("5 months")
                        .location("Chennai")
                        .type(Job.JobType.HYBRID)
                        .employer(savedEmployer)
                        .active(true)
                        .build());
            }

            if (!jobRepository.existsByEmployerAndTitle(savedEmployer, "Product Management Intern")) {
                jobRepository.save(Job.builder()
                        .title("Product Management Intern")
                        .description("Support product discovery, roadmap planning, and feature definition by collaborating with design, engineering, and business teams on high-impact initiatives.")
                        .skills("Product Roadmapping, Market Research, SQL, Analytics")
                        .stipend(18000.0)
                        .duration("4 months")
                        .location("Gurgaon")
                        .type(Job.JobType.HYBRID)
                        .employer(savedEmployer)
                        .active(true)
                        .build());
            }

            if (!jobRepository.existsByEmployerAndTitle(savedEmployer, "QA Automation Intern")) {
                jobRepository.save(Job.builder()
                        .title("QA Automation Intern")
                        .description("Design and run automated test suites for web and API layers. You will help improve release confidence by expanding regression coverage in CI pipelines.")
                        .skills("Java, Selenium, TestNG, API Testing, Postman")
                        .stipend(15000.0)
                        .duration("3 months")
                        .location("Pune")
                        .type(Job.JobType.ONSITE)
                        .employer(savedEmployer)
                        .active(true)
                        .build());
            }

            if (!jobRepository.existsByEmployerAndTitle(savedEmployer, "Full Stack Intern (Node.js + React)")) {
                jobRepository.save(Job.builder()
                        .title("Full Stack Intern (Node.js + React)")
                        .description("Contribute across frontend and backend modules by building APIs, integrating UI components, and improving application performance for core product journeys.")
                        .skills("Node.js, Express, React.js, MongoDB, REST APIs")
                        .stipend(17000.0)
                        .duration("6 months")
                        .location("Remote")
                        .type(Job.JobType.REMOTE)
                        .employer(savedEmployer)
                        .active(true)
                        .build());
            }

            if (!jobRepository.existsByEmployerAndTitle(savedEmployer, "Business Analyst Intern")) {
                jobRepository.save(Job.builder()
                        .title("Business Analyst Intern")
                        .description("Analyze business processes and reporting metrics to identify optimization opportunities. You will gather requirements and produce dashboards for decision support.")
                        .skills("Excel, SQL, Power BI, Requirement Gathering")
                        .stipend(13000.0)
                        .duration("4 months")
                        .location("Kolkata")
                        .type(Job.JobType.ONSITE)
                        .employer(savedEmployer)
                        .active(true)
                        .build());
            }

            if (!jobRepository.existsByEmployerAndTitle(savedEmployer, "Digital Marketing Intern")) {
                jobRepository.save(Job.builder()
                        .title("Digital Marketing Intern")
                        .description("Support growth campaigns through SEO, paid marketing, and content optimization. Track campaign performance and share weekly insights to improve conversions.")
                        .skills("SEO, SEM, Google Analytics, Content Marketing")
                        .stipend(11000.0)
                        .duration("3 months")
                        .location("Remote")
                        .type(Job.JobType.REMOTE)
                        .employer(savedEmployer)
                        .active(true)
                        .build());
            }

            if (!jobRepository.existsByEmployerAndTitle(savedEmployer, "Finance & Operations Intern")) {
                jobRepository.save(Job.builder()
                        .title("Finance & Operations Intern")
                        .description("Assist with budgeting, cost tracking, and operational reporting. You will support monthly performance reviews and process documentation for finance operations.")
                        .skills("Financial Modeling, Advanced Excel, ERP, Reporting")
                        .stipend(14500.0)
                        .duration("4 months")
                        .location("Ahmedabad")
                        .type(Job.JobType.HYBRID)
                        .employer(savedEmployer)
                        .active(true)
                        .build());
            }

            // Create sample student
            if (!userRepository.existsByEmail("student@example.com")) {
                User student = User.builder()
                        .name("Arjun Sharma")
                        .email("student@example.com")
                        .password(passwordEncoder.encode("student123"))
                        .role(User.Role.STUDENT)
                        .portfolioLink("https://arjunsharma.dev")
                        .phone("9876543210")
                        .active(true)
                        .build();
                userRepository.save(student);
            }
        };
    }
}
