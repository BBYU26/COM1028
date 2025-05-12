# COM1008 - Software Engineering

# Assignment 1 - Report

**Student Name: Liubo (Bobby) Yu**

**Student ID: 6902722**

## 1.1 Proto Personas

### Persona 1

**Alfred, a nuclear power plant manager**

Alfred is a 46-year-old nuclear power plant manager. His day-to-day schedule is busy with limited free time, just an hour or two every evening. As he works in a technical field, he is well-educated,
holding bachelor's and master's degrees, with significant experience in the nuclear power industry.

He is only moderately familiar with technology, primarily due to his work rather than familiarity with online or social media tools. Thus, he prefers a product that is straightforward to use, with
clear visuals and an interactive interface requiring little learning on first use.

Alfred is a casual movie fan, interested in using FlickFinder to quickly find something to watch in the evening while having dinner or before bed. He wants it to be convenient to find something
quickly, or look up basic information like ratings, years, or the main actors (or his favourites).

### Persona 2

**Sylvia, a professional actor**

Sylvia is a 23-year-old professional actor, working on small-scale movie productions. She is extremely passionate about her career, having studied acting in college before going straight into work at
a film studio.

Since she is regularly online and uses technology frequently, she is very familiar with all the platforms and especially with the tools relevant to the film world.

Sylvia's interest in FlickFinder is largely professional. She uses it as a tool to help research films for reference, learn from director and actor histories, or find specific movie details to
support her career.

## 1.2 Scenario

**Friday night movie search**

After a week of hard work, Alfred is looking for a movie to enjoy on a Friday evening to relax and unwind. He does not have the time to slowly browse all of IMDB, so he uses FlickFinder to quickly
find a recommendation according to his specifications. 

He decides that he wants to watch a movie starring Tom Hanks, so he navigates to the "People" section in the FlickFinder app and enters "Tom Hanks." This brings up the profile page of Tom Hanks and
all the movies he has starred in. Alfred scrolls through the list and recognises a lot of movies that he has already seen, but is still looking for one which he might have missed.

Since Alfred knows that he has watched all the movies starring Tom Hanks before 2010, he puts in 2010 and looks for only movies released after then. Interested in the best movies first, he sorts by
highest rated movies as well to get all the movies starring Tom Hanks, released after 2010, in descending rated order.

Within a few minutes, Alfred has quickly found the movie he wants to watch for the night and settle in to relax.

## 1.3 User Stories

### User Story 1

**Normal user with personal account**

As a normal user with a personal account, I want to get information on a specific movie so that I can see its release year and rating.

### User Story 2

**Guest user**

As a guest user, I want to see a list of all the movies available with their titles and ratings, so that I can quickly get a sense of what movies FlickFinder has available to search through before
making an account.

### User Story 3

**Student user with academic account**

As a student user with an academic account, I need to see a list of movies from a specific year, ordered by ratings, so I can quickly get a list of all the influential and popular films for my
research.

### User Story 4

**Professional user with a company account**

As a professional user with a company account (such as a film journalist), I need to see the full profile of a specific person (actor or a director), so that I can gather the information I need on a
specific person before an interview with them, or to write an article.

### User Story 5

**Guest user**

As a guest user who is new to FlickFinder, I want to see a list of all the people avaliable on FlickFinder, so that I can see the range of people avaliable on the platform, such as if FlickFinder only
focuses on Hollywood actors.

### User Story 6

**Normal user with personal account**

As a normal user looking for a film to watch, I want to see a list of actors starring in a specific movie I've selected, so that I can see if there are any stars I like in the movie.

## 2 Critical Analysis and Reflection

### 2.1 Reflection

This project's main focus was developing FlickFinder's back-end API using Java and Javalin. While I have used MySQL before, writing SQLite queries for this project expanded my experience with
additional database management systems. I used IntelliJ IDEA on Windows as my main IDE and initially encountered some issues with installing Maven dependencies. Debugging these setup issues and
learning to configure my IDE for the project properly was important to enable smoother setup processes for future projects. [1]

The separation of responsibilities between Controllers and Data Access Objects (DAOs) went particularly well, making the code more manageable, with the DAOs handling all SQL logic, and allowing the
controllers to focus solely on request and response handling. In particular, I learned a lot from implementing try-with-resources for efficient database connection and statement management. I learned
how this was important for ensuring resources were properly closed, and for maintaining resource efficiency.[2] This was also my first time using Mockito, which taught me how to isolate unit tests and
separate the test processes from the actual database. [3]

The C.2 requirement was the hardest part of the project for me. Adding support for more complex SQL queries meant I needed to change a significant amount of previous code, including joining the movies
and ratings tables, applying multiple filters, correctly ordering the results by rating, and implementing limits on how many results to show at once. However, C.2 also gave me the opportunity to
practise inheritance with the MovieRating model.

If I were to redo this project, I would aim to approach it with all requirements in mind from the start, rather than addressing them incrementally. That way, I could account for the C.2 requirements
earlier in the development process and potentially prevent having to rewrite such a significant portion of code later on.

### 2.2 Professional Aspects

For maintainability and scalability, by using the Model-DAO-Controller set, it made the project modular. Models like Movie and Person define data structures, DAOs encapsulate all SQLite database
interactions, and Controllers manage HTTP request/response logic. Doing it this way isolates changes, for example when modifying a SQL query in a DAO, controller logic does not need modifying which
means for future updates, features can be focused in a particular class without need for consideration of cross logic with other classes. With the implemented limits for displaying results, for larger
datasets, scalability will not be a issue and the limit sizes can be adjusted according to need.

Legally and ethically, the finished program will need to handle user accounts and would need to abide by GDPR regulations for the countries the program will be available in.[5] The program will also need
consent from users to store data on the users when creating the account as well as information stored on any searches and preference of the users.

On sustainability, this project had a focus on efficient resource management, such as using try-with-resources for the database connections in DAOs to prevent unnecessary resource usage, and limits on
output results to reduce data transfer. [4]

## 3. References

[1] JetBrains. "Maven." JetBrains. https://www.jetbrains.com/help/idea/maven-support.html [accessed May 9, 2025]

[2] Oracle. "The try-with-resources Statement." Oracle. https://docs.oracle.com/javase/tutorial/essential/exceptions/tryResourceClose.html [accessed May 9, 2025]

[3] Mirko Rischke. "How to write good tests." GitHub. https://github.com/mockito/mockito/wiki/How-to-write-good-tests [accessed May 10, 2025]

[4] Adam Newman & Oliver Winks. "Green software." Green Software Foundation. https://surreylearn.surrey.ac.uk/content/enforced/267649-COM1028_2024-5_SEMR2_2/week_10/lecture_10.pdf?isCourseFile=true&ou=267649 [accessed May 12, 2025]

[5] GDPR. "General Data Protection Regulation GDPR." GDPR. https://gdpr-info.eu/ [accessed May 12, 2025]
