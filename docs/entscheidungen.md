# Entscheidungen Fundbüro

Gesammelt im Grill-me-Gespräch. Offene Punkte sind markiert.

## Runde 1

| Nr | Thema | Entscheid |
|----|-------|-----------|
| Q1 | Nutzergruppe | Mitarbeitende und Öffentlichkeit. Die Öffentlichkeit meldet Fundstücke, die sie gefunden hat (nicht primär Suche nach Verlorenem). |
| Q2 | Fundstück | Beschreibung, Kategorie, Fundort, Datum, Foto, Status. |
| Q3 | Lebenszyklus | Gefunden → Aufbewahrt → Herausgegeben. |
| Q4 | Persistenz | In-Memory (Prototyp). |
| Q5 | Frontend | Quarkus Qute / Web Bundler (serverseitig). |
| Q6 | Foto-Speicher | Kein Foto im MVP. |

## Runde 2

| Nr | Thema | Entscheid |
|----|-------|-----------|
| R1 | Foto | Komplett raus aus dem MVP-Modell (löst Widerspruch Q2/Q6). |
| R2 | Öffentliche Fundmeldung | Gilt sofort als „Gefunden“, kein Review. |
| R3 | Meldende Person | Anonym möglich. |
| R4 | Physischer Ort | Meldende behalten das Fundstück, das Fundbüro führt nur ein Register. |
| R5 | Öffentliche Suche | Volle Suche für die Öffentlichkeit. |
| R6 | Auth Mitarbeitende | Keine Auth im Prototyp, nur Trennung `/intern` und `/melden`. |

## Offene Widersprüche (Runde 3)

- R3 anonym + R4 Meldende behalten das Stück: Besitzer:in kann niemanden kontaktieren.
- R2 ohne Review + R5 volle Suche + R6 ohne Auth: jede:r kann Funde erfinden und alles lesen.
- Q3 „Aufbewahrt/Herausgegeben“ passt nicht zu R4: das Fundbüro hat das Stück nie.

## UI und Architektur

| Thema | Entscheid |
|-------|-----------|
| Design | Palette «Wald & Sand», fest. |
| Architektur | Siehe `architektur.md` (arc42). A1–A8 sind Vorschläge, noch nicht bestätigt. |
