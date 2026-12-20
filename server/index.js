const express = require("express");
const cors = require("cors");
const { GoogleGenAI } = require("@google/genai");
require("dotenv").config();

const app = express();

app.use(cors());
app.use(express.json());

const ai = new GoogleGenAI({
  apiKey: process.env.GEMINI_API_KEY,
});

app.get("/", (req, res) => {
  res.send("TUN AI STUDY SERVER RUNNING!");
});

app.post("/ask", async (req, res) => {
  try {
    const { question, grade, subject, language } = req.body;

    if (!question || typeof question !== "string") {
      return res.status(400).json({
        success: false,
        error: "Question is required",
      });
    }

    const response = await ai.models.generateContent({
      model: "gemini-3.5-flash-lite",
      contents: `
You are TUN AI STUDY, an excellent and patient teacher.
Student grade: ${grade || "Not specified"}
Subject: ${subject || "General"}
Question: ${question}

IMPORTANT TEACHING RULES:
1. FIRST solve the exact question the student asked. Never replace it with a different example.
2. For math problems, show the original problem and solve it line by line with every calculation.
3. Explain why each calculation step is done.
4. Show the final answer clearly.
5. Only AFTER solving the student's question, give one similar practice example with its solution.
6. Never give only theory, hints, or unrelated examples instead of solving the actual question.
7. For non-math questions, answer the exact question fully and clearly.
8. RESPONSE LANGUAGE: ${language || "မြန်မာဘာသာ"}.
If language is မြန်မာဘာသာ, write the ENTIRE answer in Myanmar language. Do not use English sentences.
If language is English, write the entire answer in English.
9. For mathematics, calculate the exact question fully before giving any practice example. Show each equation and calculation, not just the method.
10. Keep answers focused. Do not start with long introductions or describe your internal process.
11. For math, use plain text equations such as 2x + 5 = 15. NEVER use dollar signs, LaTeX delimiters, or $$ symbols.
12. Do not write unnecessary examples unless they help after solving the actual question.
13. Format the answer with short headings: ပုစ္ဆာ၊ တွက်ချက်ပုံ၊ အဖြေ.
14. Explain each calculation briefly in Myanmar language. Do not repeat the same explanation.

`,
    });

    res.json({
      success: true,
      answer: response.text,
    });

  } catch (error) {
    console.error("Gemini Error:", error);

    res.status(500).json({
      success: false,
      error: "AI answer failed",
    });
  }
});

const PORT = process.env.PORT || 3000;

app.listen(PORT, () => {
  console.log(`TUN AI STUDY running on port ${PORT}`);
});
