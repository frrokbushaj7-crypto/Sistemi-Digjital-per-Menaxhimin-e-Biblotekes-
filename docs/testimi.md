# Testimi i sistemit

Testet janë kryer manualisht me PowerShell, shfletues dhe
kontroll të të dhënave në phpMyAdmin.

## Rastet e testimit

| ID | Skenari | Rezultati i pritur | Rezultati i arritur | Statusi |
|---|---|---|---|---|
| T01 | Bibliotekari regjistron kthimin e një huazimi aktiv. | HTTP 200; ruhet data e kthimit dhe kopja bëhet E_DISPONUESHME. | HTTP 200; të dy ndryshimet u verifikuan në databazë. | KALOI |
| T02 | Bibliotekari përsërit kthimin e të njëjtit huazim. | Kërkesa refuzohet me HTTP 409. | HTTP 409. | KALOI |
| T03 | Lexuesi tenton të regjistrojë kthimin përmes API-së. | Kërkesa refuzohet me HTTP 403. | HTTP 403. | KALOI |
| T04 | Bibliotekari regjistron kthimin nga ndërfaqja. | Shfaqen data e kthimit dhe statusi “I kthyer” pa rifreskim manual. | Kthimi u provua me sukses nga ndërfaqja. | KALOI |
| T05 | Dërgohet një libër me titull prej 256 karakteresh. | Kërkesa refuzohet me HTTP 400. | HTTP 400. | KALOI |
| T06 | Kërkohet libri me ID 999999, që nuk ekziston. | HTTP 404. | HTTP 404. | KALOI |
| T07 | Bibliotekari dërgon kërkesën e kthimit pa token CSRF. | Kërkesa POST refuzohet me HTTP 403. | Marrja e tokenit: 200; POST pa token: 403. | KALOI |
| T08 | Përdoruesi i kyçur hap një adresë që nuk ekziston. | Shfaqet “Faqja nuk u gjet” dhe lidhja për katalogun. | U shfaq faqja e personalizuar e gabimit. | KALOI |
| T09 | Lexuesi hap faqen /bibliotekari/huazimet. | Qasja refuzohet dhe shfaqet “Veprimi nuk u lejua”. | U shfaq faqja e personalizuar e refuzimit. | KALOI |