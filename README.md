Mobilna aplikacija za igru riječi – Wordle (Završni rad)

Ovaj repozitorij sadrži izvorni kod mobilne aplikacije izrađene kao završni rad na Fakultetu elektrotehnike, računarstva i informacijskih tehnologija Osijek.
Aplikacija predstavlja edukativnu varijantu igre Wordle, namijenjenu učenju i provjeri vokabulara engleskog jezika kroz tematske lekcije i različite načine igranja.

🎮 Opis aplikacije

Aplikacija koristi mehaniku popularne igre Wordle, uz proširenja koja omogućuju:

učenje engleskog vokabulara

tri načina igranja (Natjecateljski, Opušteni, Vježbanje)

prikaz i spremanje rezultata u Firebase Firestore

pregled ljestvice najboljih igrača

moderan UI izrađen u Jetpack Composeu

Cilj aplikacije je pružiti interaktivno, motivirajuće i fleksibilno iskustvo učenja jezika.

🔥 Funkcionalnosti
✔ Tri načina igranja

Natjecateljski način

vremensko ograničenje

bodovanje za svaku pogođenu riječ

hint i skip opcije uz penalizaciju

spremanje rezultata na leaderboard

Opušteni način

bez vremenskog ograničenja

bodovanje prema pokušajima i korištenim pomoćima

Način igre za vježbanje

bez bodovanja

idealno za slobodnu vježbu vokabulara

✔ Odabir lekcije i težine

Aplikacija nudi tematske lekcije (npr. Cloud Computing, Robots and AI, Cybersecurity).
Dostupne razine težine:

Beginner – riječi do 6 slova

Intermediate – riječi dulje od 6 slova

✔ Vizualna povratna informacija (Wordle stil)

🟩 točno slovo na točnom mjestu

🟨 ispravno slovo, pogrešno mjesto

⬛ slovo nije dio riječi

✔ Dodatne mogućnosti

Hint – otkrivanje slova uz smanjenje bodova

Skip – preskakanje trenutne riječi

Finish – prijevremeni završetak igre

Leaderboard – globalna ljestvica najboljih rezultata

Settings – osnovne postavke aplikacije

🛠 Korištene tehnologije

Kotlin (1.9.24)
Primarni programski jezik za Android razvoj.

Jetpack Compose (BoM 2025.01.00)
Deklarativni framework za izradu korisničkog sučelja.

Firebase Cloud Firestore (24.10.3)

pohrana lekcija i riječi

spremanje rezultata

dohvat podataka u stvarnom vremenu

skalabilna NoSQL baza

Firebase Authentication
Povezivanje rezultata s korisničkim računima.


Wordle-Based Mobile Application – Final Thesis Project

This repository contains the source code of an Android mobile application developed as a final thesis project at the Faculty of Electrical Engineering, Computer Science and Information Technology Osijek.
The application is an educational adaptation of Wordle, designed to support learning and practicing English vocabulary through themed lessons and multiple game modes.

🎮 Application Overview

The app uses the mechanics of the popular game Wordle, extended with features such as:

vocabulary learning through themed lessons

three game modes (Competitive, Relaxed, Practice)

saving and displaying results using Firebase Firestore

global leaderboard

modern, responsive UI built with Jetpack Compose

Its goal is to provide an interactive, motivating, and flexible learning experience.

🔥 Features
✔ Three Game Modes

Competitive Mode

limited time

scoring based on correctly guessed words

hint and skip options with score penalties

ability to save results to the leaderboard

Relaxed Mode

no time limit

scoring based on attempts and hint usage

Practice Mode

no scoring

ideal for unrestricted vocabulary practice

✔ Lesson and Difficulty Selection

The app offers multiple themed lessons (e.g., Cloud Computing, Robots and AI, Cybersecurity).
Available difficulty levels:

Beginner – words up to 6 letters

Intermediate – words longer than 6 letters

✔ Wordle-Style Visual Feedback

🟩 correct letter in the correct position

🟨 correct letter in the wrong position

⬛ letter not present in the word

✔ Additional Features

Hint — reveals a letter with a score penalty

Skip — skips the current word

Finish — manually end the game

Leaderboard — view the best scores

Settings — basic application settings

🛠 Technologies Used

Kotlin (1.9.24)
Primary programming language for Android app development.

Jetpack Compose (BoM 2025.01.00)
Declarative UI framework for building modern Android interfaces.

Firebase Cloud Firestore (24.10.3)

stores lessons and vocabulary

handles saving and retrieving game results

real-time updates

scalable NoSQL database

Firebase Authentication
Used for identifying users and associating results with accounts.
