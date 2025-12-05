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
