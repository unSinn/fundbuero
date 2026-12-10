# Architektur Fundbüro (arc42)

Status: Entwurf. Punkte mit **(Vorschlag)** sind empfohlen, aber noch nicht vom Team bestätigt (Fragen A1–A8 offen). Fachliche Entscheidungen: siehe `entscheidungen.md`.

## 1. Einführung und Ziele

Das Fundbüro ist ein Register für Fundstücke. Die Öffentlichkeit meldet Funde und kann suchen, Mitarbeitende verwalten Funde und Anfragen.

| Ziel | Beschreibung |
|------|--------------|
| Fund melden | Öffentlich, anonym möglich, ohne Review. Der Fund gilt sofort als «Gefunden». |
| Fund suchen | Öffentliche Suche über Fundstücke. |
| Funde verwalten | Mitarbeitende sehen Übersicht und Detail, ordnen Anfragen zu und schliessen Fälle ab. |
| Evolvierbar | Prototyp mit In-Memory-Persistenz, später PostgreSQL ohne Änderung der Domäne. |

Das Fundbüro führt nur ein Register. Die Meldenden behalten das Fundstück physisch.

## 2. Randbedingungen

- Java 21, Quarkus, Gradle, Paketbasis `ch.ma3.fundbuero`.
- Serverseitiges Frontend mit Qute und Web Bundler.
- Keine Authentifizierung im Prototyp, Trennung nur über die Pfade `/intern` und `/melden`.
- Keine Fotos im MVP.
- Visuelles Design: Palette «Wald & Sand» (primär `#2f5d50`, Sand `#f4f1ea`/`#ece6d6`, Akzent `#e0a030`).

## 3. Kontextabgrenzung

| Akteur / System | Interaktion |
|-----------------|-------------|
| Öffentlichkeit | Meldet Funde (`/melden`), sucht Fundstücke, stellt Anfragen. |
| Mitarbeitende | Verwalten Funde und Anfragen (`/intern`). |
| Mail-System | Später, als eigener Bounded Context (Benachrichtigung). Nicht im MVP. |

Fachlich bildet das Fundbüro einen einzigen Bounded Context **«Fundwesen»** (Modell- und Sprachgrenze, inkl. Adapter).

## 4. Lösungsstrategie

- Domain-Driven Design mit einem Bounded Context «Fundwesen» **(Vorschlag A1)**.
- Hexagonale Architektur (Onion): Abhängigkeiten zeigen immer nach innen.
- Persistenz hinter Ports. Jetzt In-Memory, später PostgreSQL mit Panache und Flyway.
- Öffentliches Read Model ohne Fundort-Details, internes Modell mit allen Details **(Vorschlag A7)**.
- Fristen laufen als Aggregat-Logik mit `Clock`-Port, ausgelöst durch einen Scheduler **(Vorschlag A6)**.

## 5. Bausteinsicht

### 5.1 Schichten und Pakete

| Ring | Paket | Inhalt |
|------|-------|--------|
| Domäne | `ch.ma3.fundbuero.domain` | Aggregate, Value Objects, Domain Events, Domain Service, `Clock`-Port. Kein Framework. |
| Application | `ch.ma3.fundbuero.application` | Use Cases (primäre Ports), Repository-Ports (sekundäre Ports), Event-Publisher-Port. |
| Adapter | `ch.ma3.fundbuero.adapter.in` / `adapter.out` | Web (Qute, REST), In-Memory-/JPA-Repositories, Scheduler. |
| Infrastruktur | Quarkus, CDI, Datenbank | Konfiguration, Laufzeit, PostgreSQL. |

Regel: `adapter` → `application` → `domain`. Nie umgekehrt. Prüfbar per ArchUnit-Test **(Vorschlag)**.

### 5.2 Domänenmodell

| Element | Typ | Beschreibung |
|---------|-----|--------------|
| Fundstück | Aggregate Root | Beschreibung, Kategorie, Fundort, Funddatum, Status, optionale Meldende. |
| Anfrage | Aggregate Root | Suchende Person fragt nach einem Fundstück. Verweis nur über `FundstückId`. |
| Zuordnung | Domain Service | Ordnet eine Anfrage einem Fundstück zu. Berührt beide Aggregate. |
| FundstückId, AnfrageId | Value Object | Identitäten. |
| Kategorie, Fundort, Kontakt | Value Object | Unveränderlich, ohne eigene Identität. |
| FundGemeldet, FundZugeordnet, FundAbgeschlossen | Domain Event | Fachliche Ereignisse, per CDI publiziert. |

Aggregate verweisen nur per Id aufeinander. Eine Transaktion verändert genau ein Aggregate.

### 5.3 Lebenszyklus Fundstück

Gefunden → Aufbewahrt → Herausgegeben (Q3).

Offen: Da das Fundbüro das Stück nie physisch hält, passen «Aufbewahrt» und «Herausgegeben» nicht zu R4. Ein Status «Zugeordnet» ist vorgeschlagen (S2).

## 6. Laufzeitsicht

**Fund melden:** Browser → `MeldeResource` → Use Case `FundMelden` → `Fundstück` erzeugen (Status «Gefunden») → `FundstückRepository.speichern` → Event `FundGemeldet`.

**Fund suchen:** Browser → `SucheResource` → Use Case `FundeSuchen` → öffentliches Read Model (ohne Fundort-Details) → Qute-Template.

**Anfrage zuordnen:** Mitarbeitende → `/intern` → Use Case `AnfrageZuordnen` → Domain Service `Zuordnung` → beide Aggregate speichern → Event `FundZugeordnet`.

## 7. Verteilungssicht

| Phase | Persistenz | Betrieb |
|-------|-----------|---------|
| Prototyp | In-Memory-Repositories | Einzelne Quarkus-Instanz, Daten gehen beim Neustart verloren. |
| Zielbild | PostgreSQL, Panache, Flyway | JPA-Entitäten mit Mapper zur Domäne (eigene Entitäten **(Vorschlag A8)**). Dev Services und Testcontainers in Tests. |
| Optional | Outbox-Tabelle für Events | Nur bei externer Zustellung (Mail). |
| Mehrere Instanzen | Scheduler mit DB-Lock | Verhindert doppelte Fristverarbeitung. |

## 8. Querschnittliche Konzepte

- **Ubiquitous Language:** Fundstück, Fund melden, Anfrage, Zuordnung, Herausgabe, Fundort, Frist. Begriffe in Code und UI deutsch.
- **Domain Events:** Synchron über CDI-Events **(Vorschlag A5)**.
- **Fristlogik:** Im Aggregate, Zeit über `Clock`-Port, damit testbar **(Vorschlag A6)**.
- **Zwei Sichten:** Öffentlich (`/melden`, Suche) und intern (`/intern`) mit getrennten Modellen **(Vorschlag A7)**.
- **Testing:** Domäne mit reinen Unit-Tests, Repository-Contract-Tests gegen In-Memory und PostgreSQL.
- **Sicherheit:** Prototyp ohne Auth. Missbrauchsschutz offen (S4).

## 9. Architekturentscheidungen

| Nr | Entscheid | Status |
|----|-----------|--------|
| ADR-1 | Qute/Web Bundler als Frontend | Entschieden (Q5) |
| ADR-2 | In-Memory im Prototyp | Entschieden (Q4) |
| ADR-3 | Palette «Wald & Sand» | Entschieden |
| ADR-4 | Ein Bounded Context «Fundwesen» | Vorschlag (A1) |
| ADR-5 | Aggregate Fundstück und Anfrage, Verweis per Id | Vorschlag (A2) |
| ADR-6 | Hexagonal/Onion, Pakete domain/application/adapter | Vorschlag (A4) |
| ADR-7 | CDI Domain Events | Vorschlag (A5) |
| ADR-8 | Fristlogik im Aggregate mit `Clock`-Port und `@Scheduled` | Vorschlag (A6) |
| ADR-9 | Öffentliches Read Model ohne Fundort-Details | Vorschlag (A7) |
| ADR-10 | Eigene JPA-Entitäten mit Mapper statt annotierter Domäne | Vorschlag (A8) |

## 10. Qualitätsanforderungen

| Qualität | Szenario |
|----------|----------|
| Änderbarkeit | Wechsel von In-Memory auf PostgreSQL ändert nur Adapter. |
| Testbarkeit | Domäne läuft ohne Quarkus in Unit-Tests. |
| Bedienbarkeit | Fund melden in unter einer Minute, ohne Registrierung. |

## 11. Risiken und technische Schulden

- Anonyme Meldung ohne Review mit voller öffentlicher Suche und ohne Auth: Missbrauch möglich (S4).
- Anonym melden und Meldende behalten das Stück: Besitzer:in kann niemanden kontaktieren (S1).
- Status-Modell passt nicht vollständig zu R4 (S2).
- Prototyp verliert Daten beim Neustart.

## 12. Glossar

| Begriff | Bedeutung |
|---------|-----------|
| Fundstück | Gefundener Gegenstand, der im Register geführt wird. |
| Meldende Person | Person, die ein Fundstück meldet. Kann anonym sein. |
| Anfrage | Frage einer suchenden Person nach einem Fundstück. |
| Zuordnung | Fachliche Verbindung von Anfrage und Fundstück. |
| Herausgabe | Abschluss: Fundstück geht an die berechtigte Person. |
