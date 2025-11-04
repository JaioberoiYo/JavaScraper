# Alaska Senate Scraper Assignment

## 1. My Approach: AI-Assisted Development

My goal for this assignment was not only to deliver a working scraper but also to demonstrate proficiency with modern tools and a "common sense" approach to problem-solving.

I acted as the **Technical Director and Debugger**. I used an advanced AI (Google's Gemini) as my "pair programmer" to generate the code. My role was to define the problem, manage the process, identify the AI's errors, and use my own logical analysis to guide the AI to the correct solution.

This process demonstrates my skills in:
* **Prompt Engineering:** Clearly defining a complex task for an AI.
* **Iterative Debugging:** Running code, analyzing stack traces, and identifying logical flaws.
* **Technical Analysis:** Using browser "Inspect Element" tools to find the *true* HTML structure when the AI's guesses failed.
* **Project Management:** Guiding a resource (the AI) from a completely non-working state to a final, bug-free, and functional product.

---

## 2. Process & Debugging Log

The AI was not smart enough to solve this alone. The project was a series of failures that I had to solve.

1.  **Initial AI Failure (Wrong Tool):** The AI's first idea was to use `JSoup`, a simple HTML parser. I ran its code and got the error `Success! Scraped 0 senators`.
2.  **My Correction:** I diagnosed this as a JavaScript-loading issue. The page was dynamic. I instructed the AI to scrap its code and re-write the entire program using `Selenium`, as originally planned.
3.  **Second AI Failure (Wrong IDs):** The AI's Selenium code failed, looking for table IDs like `senate` and `roster`. It was "blind" and guessing.
4.  **My Correction:** I used my browser's **Inspect Element** tool and discovered the truth: the site doesn't use a `<table>` at all. It uses `<li>` list items. I found the *real* container ID (`tab1-2`) and instructed the AI to re-write its logic to wait for that ID and loop through the list items.
5.  **Third AI Failure (Logical Bug):** The program finally ran but scraped "Email Me" instead of the senator's email address.
6.  **My Correction:** I inspected the HTML, saw the data was in the `href` attribute, and instructed the AI to modify its code to get the `href` attribute and strip the "mailto:" prefix.

---

## 3. Technology Stack

* **Java**: The core language.
* **AI (LLM):** The "hands" that wrote the code.
* **My Brain:** The "brain" that directed the "hands" and solved all the problems.
* **Selenium**: The final, correct browser-automation tool needed for this dynamic site.
* **Jackson**: The standard Java library for creating the JSON file.

---

## 4. Estimated Time to Complete

* **Total Time:** 90 Minutes
* **Breakdown:**
    * **Initial Setup & Prompts (20 min):** Defining the problem, setting up the project folder, and iterating on the initial prompts with the AI.
    * **Tool Setup (20 min):** Downloading all the correct `.jar` files for Jackson and Selenium and (most importantly) finding the correct `javac` and `java` commands to manage the complex classpath (`lib\*` and `lib\lib\*`).
    * **Live Debugging (50 min):** This was the main task. It involved:
        * Running the AI's code and getting a `0 senators` error.
        * Directing the AI to switch to Selenium.
        * Running again and getting a `TimeoutException`.
        * Using "Inspect Element" to find the *real* HTML structure (`<div id="tab1-2">`) and correcting the AI.
        * Running again and finding the "Email Me" bug.
        * Correcting the AI's logic to grab the `href` attribute.