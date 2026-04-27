# 🚀 AI-PM Internship Recommendation System

An **AI-driven full-stack web application** that intelligently recommends internships based on student skills, resume analysis, and preferences. The system also evaluates **PM Readiness Score** and provides personalized career insights.

---

## 📌 Project Overview

This project solves the problem of **inefficient internship search** by using:

* 🤖 AI-based recommendation engine
* 📄 Resume analysis
* 📊 Automated readiness scoring
* ⚙️ Large-scale internship dataset

Unlike traditional job portals, this system provides **personalized, intelligent, and data-driven internship suggestions**.

---

## 🎯 Key Features

### 🔹 AI-Based Internship Recommendation

* Personalized internship suggestions
* Skill-based filtering
* AI-enhanced recommendations

### 🔹 🤖 Chatbot Recommendation System

* Real-time interaction with users
* Suggests internships based on queries
* Provides career guidance

### 🔹 📄 Resume Analysis

* Extracts skills from uploaded resumes
* Improves recommendation accuracy

### 🔹 📊 PM Readiness Assessment (Automatic)

* Fully automated scoring system
* No manual input required
* Based on skills, resume, and CGPA

### 🔹 ⚙️ Automated Internship Dataset

* 4500+ internships generated
* Updated using cron jobs
* Real-time availability

### 🔹 🔐 Authentication System

* JWT-based authentication
* Secure login & registration
* Password reset functionality

### 🔹 🧑‍💼 Admin Dashboard

* Manage internships
* Monitor users
* System control panel

---

## 🤖 How AI Chatbot Recommendation Works

### 🔹 Step-by-Step Flow

1. **User Input**

   * User interacts with chatbot
   * Example: *"Suggest internships for Java + Spring Boot"*

2. **Profile & Resume Analysis**

   * Extracts:

     * Skills
     * Interests
     * CGPA
   * Resume parsing improves accuracy

3. **Backend Processing**

   * Uses:

     * `RecommendationService`
     * `RecommendationChatService`
     * `OpenAIService`

4. **Matching Algorithm**

   * Skill matching
   * Domain filtering
   * Experience level matching

5. **AI Enhancement**

   * OpenAI API generates smart responses
   * Provides suggestions & explanations

6. **Final Output**

   * Personalized internship list
   * Skill gap suggestions

---

## 📊 PM Readiness Assessment (Auto-Calculated)

### 🔹 Fully Automatic System

* No sliders / manual input
* Based on:

  * Skills entered
  * Resume analysis
  * CGPA

---

### 🔹 Evaluation Parameters

| Category                      | Weight |
| ----------------------------- | ------ |
| Coding Languages              | 16%    |
| Communication                 | 15%    |
| Analytical Skills             | 16%    |
| Project Development & Scaling | 20%    |
| Testing                       | 10%    |
| Management Skills             | 11%    |
| CGPA                          | 12%    |

---

### 🔹 How It Works

* Skills are categorized into domains:

  * Coding → Java, Python, C++
  * Development → MERN, Spring Boot, Flutter
  * Analytics → SQL, Data Analysis
  * Testing → JUnit, Selenium
  * Management → Leadership, Project Handling

* Resume + profile data is analyzed

* Each category gets a score

* Final score = weighted calculation

---

## ⚙️ Automated Internship Data (4500+ Records)

### 🔹 Cron-Based System

The system automatically maintains a large dataset using scheduled jobs.

### 🔹 Workflow

1. Cron job runs periodically
2. Fetches internship data via APIs
3. Uses `JSearchFetchService`
4. Stores data in database
5. Keeps data updated

---

### 🔹 Benefits

✔ 4500+ internship records
✔ No manual data entry
✔ Real-world job portal simulation
✔ Improved recommendation accuracy

---

## 🧠 Recommendation Engine (Hybrid Logic)

### 🔹 Rule-Based Filtering

* Matches:

  * Skills
  * Domain
  * Role
  * Experience

### 🔹 AI-Based Enhancement

* OpenAI API for:

  * Smart suggestions
  * Natural language understanding

### 🔹 Final Ranking

* Based on:

  * Skill match score
  * Relevance
  * User profile strength

---

## 🛠️ Tech Stack

### 💻 Frontend

* React.js
* Tailwind CSS
* Vite

### ⚙️ Backend

* Spring Boot (Java)
* REST APIs

### 🗄️ Database

* MySQL

### 🤖 AI Integration

* OpenAI API

---

## 🏗️ System Architecture

Frontend (React)
⬇️
Backend (Spring Boot APIs)
⬇️
Database (MySQL)
⬇️
AI Engine (Recommendation Logic)

---

## 📂 Project Structure

```
frontend/                         # React frontend
internship-recommendation-system/ # Spring Boot backend
.gitignore
README.md
```

---

## ⚙️ Installation & Setup

### 🔹 Clone Repository

```
git clone https://github.com/omkarmishra19/ai-pm-internship-recommendation-system-v2.git
cd ai-pm-internship-recommendation-system-v2
```

---

### 🔹 Backend Setup

```
cd internship-recommendation-system
mvn spring-boot:run
```

---

### 🔹 Frontend Setup

```
cd frontend
npm install
npm run dev
```

---

## 🔐 Environment Variables

```
OPENAI_API_KEY=your_api_key
DB_USERNAME=your_username
DB_PASSWORD=your_password
```

---

## 🚀 Future Enhancements

* Real-time internship APIs
* ML-based recommendation model
* Mobile application
* Resume ranking system
* Interview preparation module

---

## 🎓 Learning Outcomes

* Full-stack development
* REST API design
* AI integration
* System design
* Database management
* Git & GitHub workflow

---

## 👨‍💻 Author

**Omkar Mishra**
B.Tech Student | Full Stack Developer | AI Enthusiast

---

## 🌟 Project Highlights

✔ AI-powered recommendation system
✔ Chatbot-based interaction
✔ 4500+ internship dataset
✔ Automated PM readiness scoring
✔ Clean GitHub repository
✔ Industry-level project

---

## 🎓 Viva Explanation (Short)

> This project is an AI-based internship recommendation system that analyzes student profiles and resumes to provide personalized internship suggestions and calculates a readiness score using automated evaluation metrics.

---
