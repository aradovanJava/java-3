# Spring MVC primjer (bez Spring Boota)

Praktična Java web aplikacija na **Spring Frameworku 6** (bez Spring Boota) koja objedinjuje sve iz predavanja:

- **Spring MVC + Thymeleaf** — CRUD ekrani (GET/POST/PUT/DELETE)
- **REST API** (`@RestController`) — JSON CRUD pod `/api/korisnici`
- **H2 in-memory baza** + **Spring Data JPA** (Hibernate)
- **Spring Security** — *form login* za web i **JWT (access + refresh)** za REST
- **Eksplicitna konfiguracija za Tomcat** (Java inicijalizatori, bez `web.xml`)

Pokreće se na **Apache Tomcat 10.1+** i unutar **IntelliJ IDEA**.

---

## 1. Priprema okruženja za Javu 25

### 1.1. Instalacija JDK 25

Preuzmi i instaliraj **JDK 25** (LTS). Preporuka: [Eclipse Temurin 25](https://adoptium.net/) ili Oracle JDK 25.

**Windows**
1. Pokreni instalacijski `.msi` i instaliraj u npr. `C:\Java\jdk-25`.
2. Postavi varijable okruženja (Upravljačka ploča → Sustav → Napredne postavke → Varijable okruženja):
   - `JAVA_HOME = C:\Java\jdk-25`
   - u `Path` dodaj `%JAVA_HOME%\bin`
3. Provjera u novom terminalu:
   ```bat
   java -version
   ```
   Treba ispisati `openjdk version "25"` (ili `java version "25"`).

**Linux / macOS**
```bash
# primjer s SDKMAN-om (preporuka)
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"
sdk install java 25-tem        # Temurin 25
sdk use java 25-tem

# ili ručno: raspakiraj JDK pa
export JAVA_HOME=/putanja/do/jdk-25
export PATH="$JAVA_HOME/bin:$PATH"
java -version
```

### 1.2. Maven 3.9+

Aplikacija se gradi Mavenom. Provjeri da Maven koristi **isti** JDK 25:
```bash
mvn -v
```
U ispisu pod "Java version" mora pisati 25. Ako nije, postavi `JAVA_HOME` na JDK 25.

### 1.3. Apache Tomcat 10.1+

- Obavezno **Tomcat 10.1 ili noviji** — Spring 6 koristi `jakarta.*` pakete
  (Tomcat 9 i stariji koriste `javax.*` i **neće raditi**).
- Tomcat mora raditi na JDK 25. Postavi mu okolinu:
  - **Windows:** stvori `bin\setenv.bat` s `set "JAVA_HOME=C:\Java\jdk-25"`
  - **Linux/macOS:** stvori `bin/setenv.sh` s `export JAVA_HOME=/putanja/do/jdk-25`

### 1.4. Napomena o JDK 25 i bibliotekama (važno!)

Hibernate koristi **ByteBuddy** za rad s bytecodeom. Stariji ByteBuddy ne poznaje
format JDK 25, pa pri pokretanju može javiti grešku. Rješenja (bilo koje):

1. **Koristi najnovije patch verzije** (u `pom.xml`, svojstva `spring.version`,
   `hibernate.version`, …) — najnoviji Spring 6.2.x i Hibernate 6.6.x/7.0.x
   uključuju ByteBuddy koji podržava JDK 25.
2. Ili privremeno uključi eksperimentalni način ByteBuddyja dodavanjem
   JVM zastavice Tomcatu (u `setenv`):
   ```
   -Dnet.bytebuddy.experimental=true
   ```

> Verzije ovisnosti namjerno su izdvojene u `<properties>` u `pom.xml` kako bi
> ih bilo lako podići na najnoviji patch.

---

## 2. Otvaranje u IntelliJ IDEA

1. `File` → `Open…` → odaberi mapu `spring-mvc-primjer` (onu s `pom.xml`).
2. IntelliJ povuče Maven ovisnosti (Spring, Hibernate, Thymeleaf, jjwt…).
3. Postavi **Project SDK = 25**: `File` → `Project Structure` → `Project` →
   *SDK = 25*, *Language level = 25*.

### 2.1. Pokretanje na Tomcatu iz IntelliJ-a (Ultimate)

1. `Run` → `Edit Configurations…` → `+` → **Tomcat Server** → **Local**.
2. **Application server:** dodaj svoj Tomcat 10.1+ (Configure → put do Tomcata).
3. Kartica **Deployment:** `+` → **Artifact** → `spring-mvc-primjer:war exploded`.
4. **Application context:** npr. `/app`.
5. Provjeri da je u **JRE** odabran JDK 25.
6. Pokreni (Shift+F10). Otvara se `http://localhost:8080/app/`.

### 2.2. IntelliJ IDEA Community

Community izdanje nema ugrađenu Tomcat integraciju — koristi dodatak
**Smart Tomcat** (`Settings` → `Plugins`) ili ručni postupak (poglavlje 3).

---

## 3. Izgradnja i ručno postavljanje na Tomcat

```bash
mvn clean package
# rezultat: target/spring-mvc-primjer.war
```
1. Kopiraj `target/spring-mvc-primjer.war` u `<TOMCAT>/webapps/`.
2. Pokreni Tomcat (`bin/startup.sh` ili `bin\startup.bat`).
3. Otvori `http://localhost:8080/spring-mvc-primjer/`.

---

## 4. Korištenje aplikacije

### 4.1. Web (Thymeleaf) — prijava obavezna

| URL | Opis |
|---|---|
| `/` → `/korisnici` | popis korisnika (GET) |
| `/korisnici/novi` | obrazac za unos (POST) |
| `/korisnici/{id}/uredi` | uređivanje (PUT preko `_method`) |
| (gumb „Obriši") | brisanje (DELETE preko `_method`) |
| `/login` | login ekran (Spring Security) |

**Demo korisnici:** `ana / tajna` (ADMIN, USER) · `ivo / 123` (USER).

### 4.2. REST API + JWT

Sve rute pod `/api/**`; osim `/api/login` i `/api/refresh` traže
`Authorization: Bearer <access-token>`.

**Prijava — dobivanje tokena:**
```bash
curl -X POST http://localhost:8080/app/api/login \
  -H "Content-Type: application/json" \
  -d '{"username":"ana","password":"tajna"}'
# -> { "accessToken": "...", "refreshToken": "...", "tipTokena": "Bearer" }
```

**Poziv zaštićenog resursa:**
```bash
curl http://localhost:8080/app/api/korisnici \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```

**Stvaranje (POST):**
```bash
curl -X POST http://localhost:8080/app/api/korisnici \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"ime":"Dario Darić","email":"dario@example.com","grad":"Osijek"}'
```

**Obnova access tokena (kad istekne):**
```bash
curl -X POST http://localhost:8080/app/api/refresh \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"<REFRESH_TOKEN>"}'
```

> Access token traje 15 min, refresh 7 dana (podesivo svojstvima
> `app.jwt.access-min`, `app.jwt.refresh-days`, `app.jwt.secret`).

---

## 5. Struktura (koncept → datoteka)

```
src/main/java/hr/radovan/spring/
├── config/
│   ├── WebInitializer.java        registracija DispatcherServleta + HiddenHttpMethodFilter
│   ├── SecurityInitializer.java   registracija Spring Security filtera
│   ├── RootConfig.java            H2 DataSource, JPA EMF, transakcije, repozitoriji
│   ├── WebConfig.java             @EnableWebMvc + Thymeleaf beanovi
│   └── SecurityConfig.java        2 filter lanca (web form login + REST JWT), korisnici
├── model/Korisnik.java            @Entity
├── repo/KorisnikRepo.java         JpaRepository
├── servis/                        poslovni sloj (@Service, @Transactional)
├── web/                           @Controller (Thymeleaf): KorisnikController, LoginController
├── rest/                          @RestController: KorisnikRestController, AuthRestController
├── security/                      JwtService, JwtAuthenticationFilter
└── dto/                           LoginZahtjev, RefreshZahtjev, TokenOdgovor (records)

src/main/resources/
├── schema.sql                     stvaranje tablice
└── data.sql                       demo podaci

src/main/webapp/
├── css/stil.css
└── WEB-INF/views/                 Thymeleaf predlošci: korisnici, dodaj, uredi, login
```

## 6. Ideje za vježbu

1. Spremi korisnike za prijavu u bazu (`UserDetailsService` nad JPA repozitorijem).
2. Dodaj validaciju (`spring-boot-starter-validation` ekvivalent: `hibernate-validator`).
3. Globalna obrada iznimaka `@ControllerAdvice` / `@RestControllerAdvice`.
4. Role-based zaštita ruta (`@PreAuthorize`, `hasRole('ADMIN')`).
5. Refresh token rotacija + opoziv (blacklist) tokena.
6. Zamijeni H2 trajnom bazom (PostgreSQL) — mijenja se samo `DataSource`.

---
doc. dr. sc. Aleksander Radovan, prof. struč. stud.
