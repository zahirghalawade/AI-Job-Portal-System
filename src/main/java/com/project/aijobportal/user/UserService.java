package com.project.aijobportal.user;

import java.io.File;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ================= REGISTER =================
    public User registerUser(User user) {

        // Check if email already exists
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        // Encrypt password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

    // ================= LOGIN =================
    public User loginUser(String email, String password) {

        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        User user = userOpt.get();

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        return user;
    }

    // ================= GET USER =================
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public User save(User user) {
        return userRepository.save(user);
    }

    // ================= AI SKILL EXTRACTION =================
    public String extractSkillsFromResume(File file) {
        try {
            org.apache.tika.Tika tika = new org.apache.tika.Tika();
            String content = tika.parseToString(file).toLowerCase();
            return extractSkillsFromText(content);
        } catch (Exception e) {
            e.printStackTrace();
            return "Error extracting skills";
        }
    }

    /**
     * Extracts a deduplicated, comma-separated list of skills from raw resume text.
     * Covers programming languages, frameworks, databases, cloud, tools, and soft skills.
     * Also infers skills from project descriptions (e.g. "built a REST API" → REST API).
     */
    public String extractSkillsFromText(String content) {

        // ── Programming Languages ──────────────────────────────────────────────
        java.util.LinkedHashMap<String, String[]> skillMap = new java.util.LinkedHashMap<>();
        skillMap.put("Java",           new String[]{"java"});
        skillMap.put("Python",         new String[]{"python"});
        skillMap.put("JavaScript",     new String[]{"javascript", "js"});
        skillMap.put("TypeScript",     new String[]{"typescript", "ts"});
        skillMap.put("C",              new String[]{"\\bc\\b"});
        skillMap.put("C++",            new String[]{"c\\+\\+"});
        skillMap.put("C#",             new String[]{"c#", "csharp"});
        skillMap.put("Go",             new String[]{"\\bgolang\\b", "\\bgo\\b"});
        skillMap.put("Rust",           new String[]{"\\brust\\b"});
        skillMap.put("Kotlin",         new String[]{"kotlin"});
        skillMap.put("Swift",          new String[]{"swift"});
        skillMap.put("PHP",            new String[]{"\\bphp\\b"});
        skillMap.put("Ruby",           new String[]{"\\bruby\\b"});
        skillMap.put("Scala",          new String[]{"scala"});
        skillMap.put("R",              new String[]{"\\br programming\\b", "\\br language\\b"});
        skillMap.put("Dart",           new String[]{"\\bdart\\b"});
        skillMap.put("Shell Scripting",new String[]{"bash", "shell script", "powershell"});

        // ── Web / Frontend ─────────────────────────────────────────────────────
        skillMap.put("HTML",           new String[]{"html"});
        skillMap.put("CSS",            new String[]{"\\bcss\\b"});
        skillMap.put("React",          new String[]{"react"});
        skillMap.put("Angular",        new String[]{"angular"});
        skillMap.put("Vue.js",         new String[]{"vue"});
        skillMap.put("Next.js",        new String[]{"next\\.js", "nextjs"});
        skillMap.put("Nuxt.js",        new String[]{"nuxt"});
        skillMap.put("Redux",          new String[]{"redux"});
        skillMap.put("Tailwind CSS",   new String[]{"tailwind"});
        skillMap.put("Bootstrap",      new String[]{"bootstrap"});
        skillMap.put("SASS/SCSS",      new String[]{"sass", "scss"});
        skillMap.put("jQuery",         new String[]{"jquery"});
        skillMap.put("Webpack",        new String[]{"webpack"});
        skillMap.put("Vite",           new String[]{"\\bvite\\b"});

        // ── Backend / Frameworks ───────────────────────────────────────────────
        skillMap.put("Spring Boot",    new String[]{"spring boot"});
        skillMap.put("Spring",         new String[]{"\\bspring\\b"});
        skillMap.put("Spring MVC",     new String[]{"spring mvc"});
        skillMap.put("Spring Security",new String[]{"spring security"});
        skillMap.put("Hibernate",      new String[]{"hibernate"});
        skillMap.put("JPA",            new String[]{"\\bjpa\\b"});
        skillMap.put("Node.js",        new String[]{"node\\.js", "nodejs"});
        skillMap.put("Express.js",     new String[]{"express"});
        skillMap.put("Django",         new String[]{"django"});
        skillMap.put("Flask",          new String[]{"flask"});
        skillMap.put("FastAPI",        new String[]{"fastapi"});
        skillMap.put(".NET",           new String[]{"\\.net", "dotnet", "asp\\.net"});
        skillMap.put("Laravel",        new String[]{"laravel"});
        skillMap.put("Ruby on Rails",  new String[]{"rails", "ruby on rails"});
        skillMap.put("GraphQL",        new String[]{"graphql"});
        skillMap.put("REST API",       new String[]{"rest api", "restful", "rest service"});
        skillMap.put("gRPC",           new String[]{"grpc"});
        skillMap.put("Microservices",  new String[]{"microservice"});

        // ── Databases ──────────────────────────────────────────────────────────
        skillMap.put("MySQL",          new String[]{"mysql"});
        skillMap.put("PostgreSQL",     new String[]{"postgresql", "postgres"});
        skillMap.put("MongoDB",        new String[]{"mongodb", "mongo"});
        skillMap.put("Redis",          new String[]{"redis"});
        skillMap.put("Cassandra",      new String[]{"cassandra"});
        skillMap.put("Oracle DB",      new String[]{"oracle"});
        skillMap.put("SQL Server",     new String[]{"sql server", "mssql"});
        skillMap.put("SQLite",         new String[]{"sqlite"});
        skillMap.put("Elasticsearch",  new String[]{"elasticsearch"});
        skillMap.put("Firebase",       new String[]{"firebase"});
        skillMap.put("DynamoDB",       new String[]{"dynamodb"});
        skillMap.put("SQL",            new String[]{"\\bsql\\b"});
        skillMap.put("NoSQL",          new String[]{"nosql"});

        // ── Cloud & DevOps ─────────────────────────────────────────────────────
        skillMap.put("AWS",            new String[]{"\\baws\\b", "amazon web services"});
        skillMap.put("Azure",          new String[]{"\\bazure\\b"});
        skillMap.put("GCP",            new String[]{"\\bgcp\\b", "google cloud"});
        skillMap.put("Docker",         new String[]{"docker"});
        skillMap.put("Kubernetes",     new String[]{"kubernetes", "\\bk8s\\b"});
        skillMap.put("Terraform",      new String[]{"terraform"});
        skillMap.put("Ansible",        new String[]{"ansible"});
        skillMap.put("Jenkins",        new String[]{"jenkins"});
        skillMap.put("GitHub Actions", new String[]{"github actions"});
        skillMap.put("CI/CD",          new String[]{"ci/cd", "continuous integration", "continuous deployment"});
        skillMap.put("Linux",          new String[]{"linux", "ubuntu", "centos"});
        skillMap.put("Nginx",          new String[]{"nginx"});
        skillMap.put("Apache",         new String[]{"\\bapache\\b"});

        // ── Mobile ─────────────────────────────────────────────────────────────
        skillMap.put("Android",        new String[]{"android"});
        skillMap.put("iOS",            new String[]{"\\bios\\b"});
        skillMap.put("Flutter",        new String[]{"flutter"});
        skillMap.put("React Native",   new String[]{"react native"});

        // ── Data Science / ML / AI ─────────────────────────────────────────────
        skillMap.put("Machine Learning",   new String[]{"machine learning", "\\bml\\b"});
        skillMap.put("Deep Learning",      new String[]{"deep learning"});
        skillMap.put("TensorFlow",         new String[]{"tensorflow"});
        skillMap.put("PyTorch",            new String[]{"pytorch"});
        skillMap.put("Scikit-learn",       new String[]{"scikit", "sklearn"});
        skillMap.put("Pandas",             new String[]{"pandas"});
        skillMap.put("NumPy",              new String[]{"numpy"});
        skillMap.put("NLP",                new String[]{"\\bnlp\\b", "natural language processing"});
        skillMap.put("Computer Vision",    new String[]{"computer vision"});
        skillMap.put("Data Analysis",      new String[]{"data analysis", "data analytics"});
        skillMap.put("Power BI",           new String[]{"power bi"});
        skillMap.put("Tableau",            new String[]{"tableau"});

        // ── Tools & Practices ──────────────────────────────────────────────────
        skillMap.put("Git",            new String[]{"\\bgit\\b"});
        skillMap.put("GitHub",         new String[]{"github"});
        skillMap.put("GitLab",         new String[]{"gitlab"});
        skillMap.put("Jira",           new String[]{"jira"});
        skillMap.put("Maven",          new String[]{"maven"});
        skillMap.put("Gradle",         new String[]{"gradle"});
        skillMap.put("JUnit",          new String[]{"junit"});
        skillMap.put("Mockito",        new String[]{"mockito"});
        skillMap.put("Postman",        new String[]{"postman"});
        skillMap.put("Swagger",        new String[]{"swagger", "openapi"});
        skillMap.put("Agile",          new String[]{"agile"});
        skillMap.put("Scrum",          new String[]{"scrum"});
        skillMap.put("Kafka",          new String[]{"kafka"});
        skillMap.put("RabbitMQ",       new String[]{"rabbitmq"});
        skillMap.put("JWT",            new String[]{"\\bjwt\\b"});
        skillMap.put("OAuth",          new String[]{"oauth"});
        skillMap.put("Microservices Architecture", new String[]{"microservices architecture"});

        // ── Soft Skills (inferred from resume language) ────────────────────────
        skillMap.put("Problem Solving",    new String[]{"problem.solving", "problem solving"});
        skillMap.put("Team Collaboration", new String[]{"team collaboration", "collaborated", "teamwork"});
        skillMap.put("Communication",      new String[]{"communication skills", "communicated"});
        skillMap.put("Leadership",         new String[]{"leadership", "led a team", "team lead"});
        skillMap.put("Project Management", new String[]{"project management", "managed project"});

        java.util.LinkedHashSet<String> detected = new java.util.LinkedHashSet<>();

        for (java.util.Map.Entry<String, String[]> entry : skillMap.entrySet()) {
            for (String pattern : entry.getValue()) {
                if (java.util.regex.Pattern.compile(pattern)
                        .matcher(content).find()) {
                    detected.add(entry.getKey());
                    break; // matched this skill, move to next
                }
            }
        }

        if (detected.isEmpty()) {
            return "No skills detected";
        }

        return String.join(", ", detected);
    }

    /**
     * Performs a full resume analysis: extracts skills AND generates a human-readable
     * summary covering detected technologies, project areas, and overall profile.
     * Returns a ResumeAnalysisResult containing both the skills string and the summary.
     */
    public com.project.aijobportal.dto.ResumeAnalysisResult analyzeResumeFull(File file) {
        try {
            org.apache.tika.Tika tika = new org.apache.tika.Tika();
            String rawText = tika.parseToString(file).toLowerCase();

            String skills = extractSkillsFromText(rawText);
            String summary = buildResumeSummary(rawText, skills);

            return new com.project.aijobportal.dto.ResumeAnalysisResult(skills, summary);

        } catch (Exception e) {
            e.printStackTrace();
            return new com.project.aijobportal.dto.ResumeAnalysisResult(
                    "Error extracting skills",
                    "Could not analyse resume: " + e.getMessage()
            );
        }
    }

    /**
     * Builds a plain-text summary of the resume based on detected content sections.
     */
    private String buildResumeSummary(String content, String skills) {

        StringBuilder sb = new StringBuilder();

        // ── Skill count overview ───────────────────────────────────────────────
        long skillCount = skills.equals("No skills detected") ? 0
                : skills.split(",").length;
        sb.append("Resume Analysis Summary\n");
        sb.append("=======================\n\n");
        sb.append("Detected Skills (").append(skillCount).append("): ").append(skills).append("\n\n");

        // ── Domain classification ──────────────────────────────────────────────
        java.util.List<String> domains = new java.util.ArrayList<>();

        if (content.contains("react") || content.contains("angular") || content.contains("vue")
                || content.contains("html") || content.contains("css")) {
            domains.add("Frontend Development");
        }
        if (content.contains("spring") || content.contains("node") || content.contains("django")
                || content.contains("flask") || content.contains("rest api")) {
            domains.add("Backend Development");
        }
        if (content.contains("mysql") || content.contains("postgresql") || content.contains("mongodb")
                || content.contains("redis") || content.contains("sql")) {
            domains.add("Database Management");
        }
        if (content.contains("docker") || content.contains("kubernetes") || content.contains("aws")
                || content.contains("azure") || content.contains("gcp") || content.contains("ci/cd")) {
            domains.add("Cloud & DevOps");
        }
        if (content.contains("machine learning") || content.contains("deep learning")
                || content.contains("tensorflow") || content.contains("pytorch")
                || content.contains("data analysis")) {
            domains.add("Data Science / AI / ML");
        }
        if (content.contains("android") || content.contains("flutter")
                || content.contains("react native") || content.contains("ios")) {
            domains.add("Mobile Development");
        }

        if (!domains.isEmpty()) {
            sb.append("Domain Expertise: ").append(String.join(", ", domains)).append("\n\n");
        }

        // ── Project signals ────────────────────────────────────────────────────
        java.util.List<String> projectSignals = new java.util.ArrayList<>();
        if (content.contains("e-commerce") || content.contains("ecommerce") || content.contains("shopping cart")) {
            projectSignals.add("E-Commerce");
        }
        if (content.contains("job portal") || content.contains("recruitment")) {
            projectSignals.add("Job Portal / Recruitment");
        }
        if (content.contains("chat") || content.contains("messaging") || content.contains("websocket")) {
            projectSignals.add("Real-time Chat / Messaging");
        }
        if (content.contains("payment") || content.contains("stripe") || content.contains("paypal")) {
            projectSignals.add("Payment Integration");
        }
        if (content.contains("authentication") || content.contains("oauth") || content.contains("jwt")) {
            projectSignals.add("Authentication & Security");
        }
        if (content.contains("dashboard") || content.contains("analytics") || content.contains("reporting")) {
            projectSignals.add("Dashboard / Analytics");
        }
        if (content.contains("api") || content.contains("microservice")) {
            projectSignals.add("API / Microservices");
        }
        if (content.contains("machine learning") || content.contains("prediction") || content.contains("model")) {
            projectSignals.add("ML / Predictive Modelling");
        }

        if (!projectSignals.isEmpty()) {
            sb.append("Project Areas Identified: ").append(String.join(", ", projectSignals)).append("\n\n");
        }

        // ── Experience level hint ──────────────────────────────────────────────
        boolean hasSeniorSignals = content.contains("senior") || content.contains("lead")
                || content.contains("architect") || content.contains("principal");
        boolean hasJuniorSignals = content.contains("intern") || content.contains("fresher")
                || content.contains("entry level") || content.contains("trainee");

        if (hasSeniorSignals) {
            sb.append("Experience Level Indicator: Senior / Lead\n\n");
        } else if (hasJuniorSignals) {
            sb.append("Experience Level Indicator: Junior / Entry-Level\n\n");
        } else {
            sb.append("Experience Level Indicator: Mid-Level\n\n");
        }

        // ── Education signals ──────────────────────────────────────────────────
        java.util.List<String> edu = new java.util.ArrayList<>();
        if (content.contains("b.tech") || content.contains("b.e") || content.contains("bachelor of technology")
                || content.contains("bachelor of engineering")) {
            edu.add("B.Tech / B.E");
        }
        if (content.contains("m.tech") || content.contains("master of technology")) {
            edu.add("M.Tech");
        }
        if (content.contains("mca") || content.contains("master of computer application")) {
            edu.add("MCA");
        }
        if (content.contains("bca") || content.contains("bachelor of computer application")) {
            edu.add("BCA");
        }
        if (content.contains("mba")) {
            edu.add("MBA");
        }
        if (content.contains("computer science") || content.contains("information technology")) {
            edu.add("CS / IT");
        }
        if (!edu.isEmpty()) {
            sb.append("Education Signals: ").append(String.join(", ", edu)).append("\n\n");
        }

        sb.append("Note: This summary is auto-generated by analysing resume content. " +
                "Skills are matched from a comprehensive technology keyword database.");

        return sb.toString();
    }
}