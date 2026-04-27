# LOVELY PROFESSIONAL UNIVERSITY
## School of Computer Science and Engineering
### Phagwara, Punjab – 144411

---

# CAPSTONE PROJECT REPORT
**(Project Term: January – May 2026)**

## AI-POWERED INTERNSHIP RECOMMENDATION & MARKET INTELLIGENCE SYSTEM
**(SkillLink AI)**

**Submitted by:**
| Name | Registration Number |
| :--- | :--- |
| **Omkar Mishra (Leader)** | [Your Reg No] |
| [Teammate Name 2] | [Reg No 2] |
| [Teammate Name 3] | [Reg No 3] |
| [Teammate Name 4] | [Reg No 4] |

**Project Group Number:** [YOUR GROUP NUMBER]  
**Course Code:** CAP819  
**Section:** [Your Section]  

**Under the Guidance of:**  
**[Mentor Name]**  
School of Computer Science and Engineering  
Lovely Professional University, Phagwara, Punjab

---

## PAC FORM — DECLARATION
We hereby declare that the project work entitled **"AI-Powered Internship Recommendation & Market Intelligence System (SkillLink AI)"** is an authentic record of our own work, carried out as a requirement of CAP819 Capstone Project for the award of the B.Tech degree in Computer Science and Engineering from Lovely Professional University, Phagwara, under the guidance of **[Mentor Name]**, during January to May 2026.

**Name of Student 1: Omkar Mishra**  
**Registration Number:** [Your Reg No]

*(Signature of Student 1: Omkar Mishra)*  
**Date:** ____________

---

## ACKNOWLEDGEMENT
We would like to thank our mentor **[Mentor Name]** for his consistent guidance throughout this project. His feedback on the system architecture and the AI matching methodology saved us from several bad decisions early on.

We also thank the Department of Computer Science and Engineering at Lovely Professional University for providing the infrastructure and academic environment that made this work possible.

---

## TABLE OF CONTENTS
1. [CHAPTER 1: INTRODUCTION](#chapter-1-introduction)
2. [CHAPTER 2: PROBLEM PROFILE AND RATIONALE](#chapter-2-problem-profile-and-rationale)
3. [CHAPTER 3: EXISTING SYSTEM](#chapter-3-existing-system)
4. [CHAPTER 4: PROBLEM ANALYSIS](#chapter-4-problem-analysis)
5. [CHAPTER 5: SOFTWARE REQUIREMENT ANALYSIS](#chapter-5-software-requirement-analysis)
6. [CHAPTER 6: DESIGN](#chapter-6-design)
7. [CHAPTER 7: TESTING](#chapter-7-testing)
8. [CHAPTER 8: IMPLEMENTATION](#chapter-8-implementation)
9. [CHAPTER 9: PROJECT LEGACY](#chapter-9-project-legacy)
10. [CHAPTER 10: USER MANUAL](#chapter-10-user-manual)
11. [CHAPTER 11: SOURCE CODE SNAPSHOTS](#chapter-11-source-code-snapshots)
12. [CHAPTER 12: BIBLIOGRAPHY](#chapter-12-bibliography)

---

## CHAPTER 1: INTRODUCTION
### 1.1 Background
In the current competitive job market, finding the right internship is a daunting task for students. Traditional platforms like Internshala and Naukri often overwhelm users with thousands of irrelevant listings, leading to "application fatigue." Students frequently apply for roles where they lack critical skills, leading to high rejection rates and wasted time for both students and companies.

### 1.2 Project Overview
**SkillLink AI** is a full-stack MERN (actually Spring Boot + React) web application designed to be an **Intelligent Career Mentor**. It doesn't just list jobs; it uses AI to calculate a **Match Score**, perform **Skill-Gap Analysis**, and provide **Institutional Market Intelligence**.

### 1.3 Objectives
*   To implement an AI-driven matching engine that scores internships based on student profiles.
*   To provide real-time skill-gap feedback to help students improve their industry readiness.
*   To create an Admin Dashboard with "Institutional Readiness Heatmaps" for college administrators.
*   To implement a modern, premium user interface using Glassmorphism and real-time animations.

---

## CHAPTER 2: PROBLEM PROFILE AND RATIONALE
### 2.1 Problem Statement
Existing internship portals act as passive directories. They lack:
1.  **Personalization**: Every student sees the same list regardless of their unique skill set.
2.  **Actionable Feedback**: Students are rejected without knowing *why* or what they need to learn.
3.  **Institutional Insights**: Colleges have no way to track if their curriculum matches current market demands.

### 2.2 Proposed Solution
Our system addresses these gaps by:
*   Using a **Weighted Scoring Algorithm** for personalized recommendations.
*   Providing an **AI Skill-Gap Analysis** section for every opportunity.
*   Introducing a **Market Demand vs. Proficiency Heatmap** for Admins.

---

## CHAPTER 3: EXISTING SYSTEM
### 3.1 Limitations of Existing Systems
| Feature | Internshala / Naukri | SkillLink AI |
| :--- | :--- | :--- |
| **Matching** | Keyword based | AI Weighted Scoring |
| **Feedback** | None | Skill-Gap Analysis |
| **UX** | Standard/Table-based | Premium Glassmorphism |
| **Real-time Data** | Static | Intelligence Ticker |
| **Admin Tools** | Basic | Institutional Heatmap |

---

## CHAPTER 6: DESIGN
### 6.1 System Architecture
The system follows a **3-Tier Architecture**:
1.  **Frontend**: React.js with Tailwind CSS for a responsive, modern UI.
2.  **Backend**: Java Spring Boot providing high-performance RESTful APIs.
3.  **Database**: MongoDB for flexible storage of student profiles and 4,500+ internship records.

### 6.2 Matching Algorithm Logic
The match score $S$ is calculated as:
$$S = (W_s \times M_s) + (W_a \times M_a) + (W_l \times M_l)$$
Where:
*   $W_s$ (Skills Weight) = 50%
*   $W_a$ (Academic Weight) = 30%
*   $W_l$ (Location Weight) = 20%

---

## CHAPTER 8: IMPLEMENTATION
### 8.1 AI Intelligence Ticker
We implemented a real-time marquee at the top of the app that streams mock "Live Match" events. This creates an immersive experience during the demo.

### 8.2 Institutional Readiness Heatmap
A specialized tab in the Admin Dashboard that visualizes the "Gap" between skills required by current internships and the skills possessed by the student population.

### 8.3 Premium Glassmorphism UI
Every component uses high-transparency backgrounds (`bg-white/10`) and background blurs (`backdrop-blur-md`) to achieve a state-of-the-art aesthetic.

---

## CHAPTER 11: SOURCE CODE SNAPSHOTS
### 11.1 Matching Logic (Backend)
```java
// Logic for calculating Match Score
public double calculateScore(Student student, Internship internship) {
    double skillScore = calculateSkillIntersection(student.getSkills(), internship.getRequiredSkills());
    double cgpaScore = student.getCgpa() / 10.0;
    return (skillScore * 0.5) + (cgpaScore * 0.3) + (locationMatch * 0.2);
}
```

### 11.2 Premium Ticker (Frontend)
```jsx
<div className="flex animate-marquee whitespace-nowrap gap-12 items-center">
  {tickerItems.map((text, i) => (
    <span className="text-[10px] font-black uppercase tracking-widest">{text}</span>
  ))}
</div>
```

---

## CHAPTER 12: BIBLIOGRAPHY
1.  **React Documentation** (2026): Modern Frontend Patterns.
2.  **Spring Boot Reference** (2026): High-Performance Java Backend.
3.  **Tailwind CSS** (2026): Utility-First Design Systems.
4.  **LPU Capstone Guidelines** (2026).
