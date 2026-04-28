package com.omkar.internship.service;

import com.omkar.internship.entity.Internship;
import com.omkar.internship.entity.Company;
import com.omkar.internship.repository.ApplicationRepository;
import com.omkar.internship.repository.InternshipRepository;
import com.omkar.internship.repository.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class SampleDataService {

    @Autowired
    private InternshipRepository internshipRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private SkillResolverService skillResolverService;

    @Autowired
    private TulipDataService tulipDataService;

    // ── Seed data pools ────────────────────────────────────────────────────

    private static final List<String[]> COMPANIES = List.of(
        new String[]{"Swiggy", "https://swiggy.com/careers"},
        new String[]{"Zomato", "https://zomato.com/careers"},
        new String[]{"Razorpay", "https://razorpay.com/careers"},
        new String[]{"PhonePe", "https://phonepe.com/en/careers"},
        new String[]{"CRED", "https://careers.cred.club"},
        new String[]{"Meesho", "https://meesho.io/careers"},
        new String[]{"Flipkart", "https://careers.flipkart.com"},
        new String[]{"Urban Company", "https://urbancompany.com/careers"},
        new String[]{"ShareChat", "https://sharechat.com/careers"},
        new String[]{"Ola", "https://ola.com/careers"},
        new String[]{"Paytm", "https://paytm.com/careers"},
        new String[]{"BrowserStack", "https://browserstack.com/careers"},
        new String[]{"Freshworks", "https://freshworks.com/careers"},
        new String[]{"Zoho", "https://zoho.com/careers"},
        new String[]{"InMobi", "https://inmobi.com/careers"},
        new String[]{"Groww", "https://careers.groww.in"},
        new String[]{"Zepto", "https://zepto.com/careers"},
        new String[]{"Slice", "https://sliceit.com/careers"},
        new String[]{"Postman", "https://postman.com/careers"},
        new String[]{"Browserstack", "https://browserstack.com/careers"},
        new String[]{"Atlassian", "https://atlassian.com/company/careers"},
        new String[]{"Microsoft India", "https://careers.microsoft.com/india"},
        new String[]{"Google India", "https://careers.google.com/locations/india"},
        new String[]{"Amazon India", "https://amazon.jobs/en/locations/india"},
        new String[]{"Adobe India", "https://adobe.com/careers/india"},
        new String[]{"Salesforce India", "https://salesforce.com/careers/india"},
        new String[]{"Walmart Labs India", "https://careers.walmart.com/india"},
        new String[]{"Nutanix India", "https://jobs.nutanix.com/india"},
        new String[]{"Rubrik India", "https://rubrik.com/company/careers"},
        new String[]{"Druva India", "https://druva.com/careers"},
        new String[]{"Chargebee", "https://chargebee.com/careers"},
        new String[]{"CleverTap", "https://clevertap.com/careers"},
        new String[]{"MoEngage", "https://moengage.com/careers"},
        new String[]{"Lenskart", "https://lenskart.com/careers"},
        new String[]{"Cars24", "https://cars24.com/careers"},
        new String[]{"UpGrad", "https://upgrad.com/careers"},
        new String[]{"BYJU's", "https://byjus.com/careers"},
        new String[]{"Unacademy", "https://unacademy.com/careers"},
        new String[]{"Vedantu", "https://vedantu.com/careers"},
        new String[]{"Navi Technologies", "https://navi.com/careers"},
        new String[]{"Jupiter Money", "https://jupiter.money/careers"},
        new String[]{"Fi Money", "https://fi.money/careers"},
        new String[]{"Smallcase", "https://smallcase.com/careers"},
        new String[]{"Zerodha", "https://zerodha.com/careers"},
        new String[]{"CoinDCX", "https://coindcx.com/careers"},
        new String[]{"BharatPe", "https://bharatpe.com/careers"},
        new String[]{"PolicyBazaar", "https://policybazaar.com/careers"},
        new String[]{"NoBroker", "https://nobroker.in/careers"},
        new String[]{"Housing.com", "https://housing.com/careers"},
        new String[]{"Dunzo", "https://dunzo.com/careers"}
    );

    private static final List<String[]> ROLES = List.of(
        // role title, skill bucket name, description template
        new String[]{"Product Manager Intern", "PM",
            "Drive product strategy and roadmap. Collaborate with design, engineering, and data teams to define features and ship products that users love."},
        new String[]{"Associate Product Manager Intern", "PM",
            "Work alongside senior PMs to define user stories, prioritise the backlog, and coordinate cross-functional sprints."},
        new String[]{"Product Analyst Intern", "Analytics",
            "Analyse user behaviour, funnel metrics, and A/B test results to help the product team make data-driven decisions."},
        new String[]{"Software Engineer Intern – Backend", "Backend",
            "Design and build scalable APIs, microservices, and data pipelines using Java/Python/Go to power millions of transactions."},
        new String[]{"Software Engineer Intern – Frontend", "Frontend",
            "Build responsive, accessible, and performant user interfaces using React/Next.js and collaborate with designers."},
        new String[]{"Full Stack Developer Intern", "Fullstack",
            "Own features end-to-end from database schema and REST API to the React frontend. Deploy on cloud infrastructure."},
        new String[]{"Data Science Intern", "DataScience",
            "Build ML models, run experiments, and turn raw data into business insights that directly impact product decisions."},
        new String[]{"Machine Learning Intern", "ML",
            "Research and implement ML algorithms for recommendation, ranking, search, and personalisation features."},
        new String[]{"Data Analyst Intern", "Analytics",
            "Query large datasets, build dashboards, and present insights to leadership to improve key business metrics."},
        new String[]{"Business Analyst Intern", "Business",
            "Work on market research, financial modelling, and strategic analysis projects across growth and operations."},
        new String[]{"Growth Marketing Intern", "Marketing",
            "Run experiments across paid, SEO, email, and content channels to drive user acquisition and retention."},
        new String[]{"Operations Intern", "Operations",
            "Optimise supply-chain, delivery, or customer-success workflows using data, process design, and tooling."},
        new String[]{"UX Research Intern", "Design",
            "Conduct user interviews, usability tests, and surveys to inform product direction and validate design decisions."},
        new String[]{"UI/UX Design Intern", "Design",
            "Create wireframes, prototypes, and high-fidelity designs for mobile and web products used by millions of people."},
        new String[]{"DevOps Intern", "DevOps",
            "Manage CI/CD pipelines, containerised deployments, and cloud infrastructure to ensure 99.9% uptime."},
        new String[]{"Cloud Engineer Intern", "DevOps",
            "Build and optimise AWS/GCP/Azure infrastructure, automate provisioning with Terraform, and monitor system health."},
        new String[]{"Android Developer Intern", "Mobile",
            "Develop and maintain the Android app, implement new features in Kotlin, and optimise for performance and battery life."},
        new String[]{"iOS Developer Intern", "Mobile",
            "Build and ship new features in the iOS app using Swift, SwiftUI, and integrate with backend REST APIs."},
        new String[]{"Cybersecurity Intern", "Security",
            "Conduct penetration testing, vulnerability assessments, and help the security team harden production systems."},
        new String[]{"Quality Assurance Intern", "QA",
            "Write automated test suites, perform regression testing, and ensure quality gates before every production release."},
        new String[]{"Blockchain Developer Intern", "Blockchain",
            "Research and develop smart contracts, implement decentralised protocols, and explore Web3 technologies."},
        new String[]{"Embedded Systems Intern", "Hardware",
            "Work on firmware development, hardware-software integration, and low-level C/C++ programming for IoT devices."},
        new String[]{"Technical Writer Intern", "Writing",
            "Create clear, concise documentation for APIs, SDKs, and developer portals to improve product adoptability."},
        new String[]{"HR Analyst Intern", "HR",
            "Apply data-driven insights to recruitment, employee engagement, and talent management processes."},
        new String[]{"Sales Development Intern", "Sales",
            "Identify potential customers, conduct outreach, and help build the sales pipeline for B2B solutions."},
        new String[]{"Content Strategy Intern", "Marketing",
            "Plan and execute content roadmaps, manage social media presence, and drive brand narrative across channels."}
    );

    private static final Map<String, List<String>> SKILL_BUCKETS = Map.ofEntries(
        Map.entry("PM",          List.of("Product Management", "Roadmapping", "User Research", "Analytics", "Communication", "SQL", "Figma", "Agile")),
        Map.entry("Analytics",   List.of("SQL", "Python", "Data Analysis", "Excel", "Tableau", "Power BI", "Statistics", "A/B Testing")),
        Map.entry("Backend",     List.of("Java", "Spring Boot", "Python", "REST API", "MySQL", "PostgreSQL", "Redis", "Microservices", "AWS")),
        Map.entry("Frontend",    List.of("React", "JavaScript", "TypeScript", "HTML", "CSS", "Next.js", "Tailwind CSS", "Redux")),
        Map.entry("Fullstack",   List.of("React", "Node.js", "Java", "Spring Boot", "MySQL", "Docker", "REST API", "JavaScript")),
        Map.entry("DataScience", List.of("Python", "Machine Learning", "Pandas", "NumPy", "Scikit-learn", "SQL", "Jupyter", "TensorFlow")),
        Map.entry("ML",          List.of("Python", "TensorFlow", "PyTorch", "Machine Learning", "Deep Learning", "NLP", "Scikit-learn")),
        Map.entry("Business",    List.of("Business Analysis", "Excel", "SQL", "Communication", "Presentation", "Market Research")),
        Map.entry("Marketing",   List.of("Digital Marketing", "SEO", "Google Analytics", "Content Writing", "Email Marketing", "Social Media")),
        Map.entry("Operations",  List.of("Operations Management", "Excel", "SQL", "Process Improvement", "Communication", "Logistics")),
        Map.entry("Design",      List.of("Figma", "Adobe XD", "UI/UX Design", "Wireframing", "Prototyping", "User Research")),
        Map.entry("DevOps",      List.of("Docker", "Kubernetes", "AWS", "CI/CD", "Linux", "Terraform", "Jenkins", "Monitoring")),
        Map.entry("Mobile",      List.of("Android", "Kotlin", "iOS", "Swift", "React Native", "Mobile Development", "REST API")),
        Map.entry("Security",    List.of("Cybersecurity", "Penetration Testing", "Network Security", "Linux", "Python", "OWASP")),
        Map.entry("QA",          List.of("Testing", "Selenium", "Automation", "Java", "Python", "JUnit", "Postman", "JIRA")),
        Map.entry("Blockchain",  List.of("Solidity", "Ethereum", "Web3.js", "Cryptography", "Smart Contracts", "Rust")),
        Map.entry("Hardware",    List.of("C", "C++", "Embedded C", "Microcontrollers", "RTOS", "Verilog")),
        Map.entry("Writing",     List.of("Technical Writing", "Documentation", "Markdown", "API Documentation", "Git")),
        Map.entry("HR",          List.of("HR Management", "Data Analysis", "Communication", "Employee Relations", "Excel")),
        Map.entry("Sales",       List.of("Sales", "Lead Generation", "Communication", "CRM", "Negotiation"))
    );

    private static final List<String> CITIES = List.of(
        "Bangalore", "Mumbai", "Delhi", "Hyderabad", "Pune", "Chennai",
        "Gurgaon", "Noida", "Kolkata", "Ahmedabad", "Jaipur", "Chandigarh",
        "Indore", "Surat", "Lucknow", "Nagpur", "Kochi", "Bhopal",
        "Visakhapatnam", "Patna", "Vadodara", "Coimbatore"
    );
    private static final List<String> MODES = List.of("Remote", "Hybrid", "Onsite");
    private static final List<String> APPROVAL_AUTHORITIES = List.of("AICTE", "UGC", "NASSCOM");
    private static final List<String> BRANCHES = List.of("CSE", "IT", "ECE", "EE", "ME", "MBA");

    // ── Public API ─────────────────────────────────────────────────────────

    @Transactional
    public void createSampleInternships() {
        createSampleInternships(4500);
    }

    @Transactional
    public void createSampleInternships(Integer totalCount) {
        // Must delete applications first (FK references internships)
        applicationRepository.deleteAll();
        internshipRepository.deleteAll();
        companyRepository.deleteAll();

        // Pre-create company entities
        Map<String, Company> companyMap = new LinkedHashMap<>();
        for (String[] c : COMPANIES) {
            Company entity = new Company();
            entity.setCompanyName(c[0]);
            entity = companyRepository.save(entity);
            companyMap.put(c[0], entity);
        }
        List<String[]> companiesList = new ArrayList<>(COMPANIES);
        List<String[]> rolesList = new ArrayList<>(ROLES);

        Random rnd = new Random(42);
        int count = totalCount == null ? 4500 : totalCount;

        for (int i = 1; i <= count; i++) {
            String[] companyDef = companiesList.get(rnd.nextInt(companiesList.size()));
            String[] roleDef = rolesList.get(rnd.nextInt(rolesList.size()));

            String companyName = companyDef[0];
            String applyUrl = companyDef[1];
            String skillBucket = roleDef[1];
            String description = roleDef[2];

            List<String> teams = List.of("Growth Team", "Core Engineering", "Platform", "Data Platform", "Cloud Infrastructure", "B2B Ops", "Consumer App", "Security", "AI Labs", "Payments", "Internal Tools", "Research");
            String team = teams.get(rnd.nextInt(teams.size()));
            String roleTitle = roleDef[0] + " (" + team + ")";

            String city = CITIES.get(rnd.nextInt(CITIES.size()));
            String mode = MODES.get(rnd.nextInt(MODES.size()));
            int stipend = 8000 + (rnd.nextInt(43) * 1000); // 8k-50k in 1k steps
            double minCgpa = Math.round((5.5 + rnd.nextDouble() * 3.0) * 10.0) / 10.0;
            boolean govApproved = rnd.nextDouble() < 0.3;
            String approvalAuth = govApproved
                ? APPROVAL_AUTHORITIES.get(rnd.nextInt(APPROVAL_AUTHORITIES.size()))
                : null;
            LocalDate deadline = LocalDate.now().plusDays(15 + rnd.nextInt(150));

            // Pick 3-5 skills from the bucket
            List<String> bucketSkills = new ArrayList<>(SKILL_BUCKETS.getOrDefault(skillBucket, List.of("Communication", "Excel")));
            Collections.shuffle(bucketSkills, rnd);
            List<String> chosen = new ArrayList<>(bucketSkills.subList(0, Math.min(bucketSkills.size(), 3 + rnd.nextInt(3))));

            // Pick 2-3 eligible branches
            List<String> allBranches = new ArrayList<>(BRANCHES);
            Collections.shuffle(allBranches, rnd);
            List<String> eligibleBranches = new ArrayList<>(allBranches.subList(0, 2 + rnd.nextInt(2)));

            Internship internship = new Internship();
            internship.setTitle(roleTitle);
            internship.setDescription(description);
            internship.setStipend(stipend);
            internship.setLocation(city);
            internship.setState("India");
            internship.setCity(city);
            internship.setOrganizationName(companyName);
            internship.setSourceName("Official Careers");
            internship.setSourceUrl(applyUrl);
            internship.setGovernmentApproved(govApproved);
            internship.setApprovalAuthority(approvalAuth);
            internship.setDeadline(deadline);
            internship.setMode(mode);
            internship.setMinCgpa(minCgpa);
            internship.setEligibleBranches(eligibleBranches);
            internship.setRequiredSkills(skillResolverService.resolveSkills(chosen));
            internship.setCompany(companyMap.get(companyName));

            internshipRepository.save(internship);
        }

        tulipDataService.createTulipDatasetInternships();
    }
}
