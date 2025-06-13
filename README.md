Programowanie zespołowe laboratorium _**1**_ grupa _**3**_

# Dokumentacja projetu: **System do zarządzania przychodnią medyczną **

## Zespoł projetowy:
imie i nazwisko z oznaczeniem lidera, pełniona rola, zakres czynności/odpowiedzialność 
- Adrian Kowalczuk
- Łukasz Kufel 
- Karol Gawlikowski 
- Piotr Fuhrman 
- Kacper Fluda
## Opis programu / systemu
MediCare to nowoczesny system informatyczny przeznaczony do kompleksowego zarządzania przychodnią medyczną. Jego głównym celem jest usprawnienie procesów administracyjnych i medycznych w placówkach ochrony zdrowia, co pozwala na efektywną obsługę pacjentów oraz ułatwia pracę personelu medycznego. System zapewnia łatwy dostęp do danych pacjentów, umożliwia sprawne umawianie wizyt, prowadzenie dokumentacji medycznej oraz zarządzanie użytkownikami
Główne funkcjonalności:
-	Logowanie i autoryzacja użytkowników - system wymaga uwierzytelnienia użytkowników, przydzielając im odpowiednie role (lekarz, recepcjonista, administrator).
-	Zarządzanie pacjentami - dodawanie nowych pacjentów, edycja ich danych oraz przeglądanie historii leczenia.
-	Obsługa wizyt - umawianie, edytowanie i zarządzanie harmonogramem wizyt pacjentów.
-	Dokumentacja medyczna - przeglądanie skierowań, recept, dodawanie notatek medycznych oraz zaleceń lekarskich.
-	Wystawianie dokumentów - generowanie recept oraz skierowań do specjalistów.
-	Zarządzanie użytkownikami - administrator może dodawać, edytować i usuwać użytkowników systemu.
System MediCare został zaprojektowany z myślą o intuicyjnej obsłudze co czyni go niezastąpionym narzędziem w nowoczesnej przychodni.


## Cel projektu 
Głównym celem systemu jest usprawnienie procesów administracyjnych i medycznych w placówkach ochrony zdrowia, co pozwala na efektywną obsługę pacjentów oraz ułatwia pracę personelu medycznego. System zapewnia łatwy dostęp do danych pacjentów, umożliwia sprawne umawianie wizyt, prowadzenie dokumentacji medycznej oraz zarządzanie użytkownikami

## Zakres projektu 
Zakres projektu obejmuje:
- Projektowanie i implementacja systemu – stworzenie aplikacji obsługującej zarządzanie pacjentami, wizytami i dokumentacją medyczną.
- Moduł logowania i autoryzacji – zabezpieczenie dostępu do systemu i przypisanie ról użytkownikom (administrator, lekarz, recepcjonista).
- Baza danych – zaprojektowanie i wdrożenie relacyjnej bazy danych do przechowywania informacji o pacjentach, wizytach, użytkownikach oraz dokumentacji medycznej.
- Moduł zarządzania wizytami – umawianie, edytowanie i anulowanie wizyt pacjentów.
- Zarządzanie dokumentacją medyczną – elektroniczna dokumentacja historii leczenia pacjentów, w tym recepty i skierowania.
- Panel administratora – zarządzanie użytkownikami systemu, przydzielanie ról i monitorowanie działania systemu.
- Bezpieczeństwo i ochrona danych – wdrożenie mechanizmów zabezpieczających system.
- Projekt obejmuje pełny cykl tworzenia oprogramowania: analiza wymagań, projektowanie architektury systemu, implementacja, testowanie oraz wdrożenie.

## Wymagania stawiane aplikacji / systemowi 
System powinien mieć kilka modułów:
- Moduł administracji użytkownikami (role)
- Moduł raportów
- Moduł konfiguracji
- Moduł zarządzania pacjentami
- Moduł zarządzania wizytami
- Moduł dokumentacji medycznej
- System powinien umożliwiać generowanie raportów PDF.
- System powinien współpracować z bazą danych.
- System powinien działać w środowisku wielodostępnym.

## Panele / zakładki systemu, które będą oferowały potrzebne funkcjonalności 
Panel administratora

Główne narzędzie administratorów systemu umożliwiające wykonanie wszystkich czynności związanych z zarządzaniem systemem, takich jak dodawanie, edycja i usuwanie użytkowników, modyfikowanie harmonogramów, zarządzanie innymi administratorami oraz konfiguracja ustawień systemowych.

Panel lekarza
- Dostęp do kart pacjentów i ich historii chorób
- Zarządzanie harmonogramem
- Możliwość dodawania notatek medycznych i zaleceń
- Wystawianie recept i skierowań

Panel recepcjonisty
- Rejestracja nowych pacjentów
- Umawianie wizyt pacjentów
- Przeglądanie harmonogramu lekarzy
- Powiadamianie pacjentów o wizytach
## Typy wymaganych dokumentów w projekcie oraz dostęp do nich 
Raporty PDF
- Recepty – generowane i dostępne w systemie dla lekarzy (PDF)
- Skierowania do specjalistów – wystawiane przez lekarzy, dostępne w formacie PDF
## Przepływ informacji w środowisku systemu 
System MediCare opiera się na scentralizowanym modelu przetwarzania danych, wykorzystującym bazę danych do przechowywania i zarządzania wszystkimi informacjami.
1. Model przepływu danych
- Baza danych – centralne repozytorium, w którym przechowywane są wszystkie informacje o użytkownikach, pacjentach, wizytach, dokumentach medycznych i raportach.
- Aplikacja serwerowa – pośrednik między bazą danych a użytkownikami systemu, obsługujący żądania i zapewniający kontrolę dostępu.
- Interfejs użytkownika – aplikacja kliencka, z której korzystają użytkownicy (lekarze, recepcjoniści, administratorzy), wysyłająca zapytania do serwera i pobierająca dane z bazy.
2. Kierunki przepływu informacji
- Administrator → System – zarządzanie użytkownikami, konfiguracja systemu i dostępów.
- Lekarz → System → Baza danych – dodawanie diagnoz, historii chorób, wystawianie recept i skierowań.
- Recepcjonista → System → Baza danych – rejestracja pacjentów, umawianie wizyt, zarządzanie harmonogramem.
- System → Użytkownik – wyświetlanie danych zgodnie z uprawnieniami (lekarze widzą dokumentację pacjentów, recepcja widzi harmonogramy, administratorzy mają dostęp do zarządzania użytkownikami).
- Raporty → System → PDF – generowanie raportów i ich eksport w formacie PDF.
3. Bezpieczeństwo i kontrola dostępu
- Autoryzacja i uwierzytelnianie użytkowników – każdy użytkownik loguje się do systemu i otrzymuje dostęp zgodny z przydzieloną rolą.
- Szyfrowanie danych – ochrona danych pacjentów zgodnie z przepisami o ochronie danych medycznych.
- Rejestrowanie aktywności – logowanie operacji w systemie w celu zapewnienia audytowalności.

System oparty na takim przepływie informacji zapewnia bezpieczeństwo, efektywność oraz łatwy dostęp do danych dla uprawnionych użytkowników.

## Użytkownicy aplikacji i ich uprawnienia 
Administrator
- Zarządzanie użytkownikami
- Dodawanie użytkowników
- Usuwanie użytkowników
- Zarządzanie pacjentami

Lekarz
- Przeglądanie historii pacjenta
- Wystawianie recept
- Zarządzanie Harmonogramem pracy
- Dodawanie notatek medycznych
- Wystawianie skierowań

Recepcjonista
- Przeglądanie listy pacjentów
- Zarządzanie harmonogramem wizyt
- Dodawanie pacjentów
- Umawianie wizyt dla pacjentów
- Edycja danych pacjenta
Gość
- Logowanie

## Interesariusze 
 Interesariusze wewnętrzni 
  - Administratorzy – zarządzają użytkownikami, konfigurują system, monitorują jego działanie.
  - Lekarze – korzystają z aplikacji do przeglądania historii pacjentów, wystawiania recept i skierowań, zarządzania harmonogramem wizyt.
  - Recepcjoniści – rejestrują pacjentów, umawiają wizyty, przeglądają harmonogramy lekarzy.
  - Pacjenci - inni użytkownicy systemu mogą ustalać dla nich wizyty i generować recepty/skierowania

 Interesariusze zewnętrzni 
  - Placówki medyczne – korzystające z aplikacji do poprawy jakości zarządzania i obsługi pacjentów.
  - Dostawcy technologii – zapewniają infrastrukturę, serwery, wsparcie techniczne.


## Diagramy UML
- ###### [Diagram przypadków użycia]
![image](https://github.com/user-attachments/assets/4f0960b9-291c-485b-8ae9-28f6246f6f6b)


- ###### [Diagram aktywności]

- Diagram aktywności dla przypadku użyca 1

![1](https://github.com/user-attachments/assets/781f234a-5989-426b-87f4-7b988dd26078)

- Diagram aktywności dla przypadku użyca 2

![2](https://github.com/user-attachments/assets/a22a0de9-4d23-4a16-97fd-6d5f38384ce2)

- Diagram aktywności dla przypadku użyca 3

![3](https://github.com/user-attachments/assets/ee7d7961-b0d1-49b6-ae34-757d81bb3e35)

- Diagram aktywności dla przypadku użyca 4

![4 (2)](https://github.com/user-attachments/assets/ae9c8d99-c3f5-4eab-bb3f-9bcf780aca13)

- Diagram aktywności dla przypadku użyca 5

![5](https://github.com/user-attachments/assets/10a128b7-a7fe-4085-b853-d0660c835878)

- Diagram aktywności dla przypadku użyca 6

![6](https://github.com/user-attachments/assets/cc54abe9-d1dd-4fee-a393-e54df633ef08)

- Diagram aktywności dla przypadku użyca 7

![7](https://github.com/user-attachments/assets/0d14402d-423c-4473-a33e-dfb2ce73d454)






- ###### [Diagram sekwencji]

- Diagram sekwencji dla administratora

![image](https://github.com/user-attachments/assets/22914b05-6a1f-4e02-a231-efb9125d2f87)

- Diagram sekwencji dla lekarza

![lekarz](https://github.com/user-attachments/assets/82e6d25e-afd1-4ea3-8062-4a43f813f1f1)


- Diagram sekwencji dla recepcjonistki

![sekRecepcjonistka](https://github.com/user-attachments/assets/df9f0817-7a9d-41e3-bac7-6afd82509aef)


- ###### [Diagram klas]
  ![Zrzut ekranu 2025-05-29 172346](https://github.com/user-attachments/assets/bb61e4cb-65d2-4021-8241-5901f8b2442f)


## Baza danych
###### Diagram ERD
![image](https://github.com/user-attachments/assets/0d41ac16-4efd-472d-962c-4377325667ef)




###### Skrypt do utworzenia struktury bazy danych

###### Opis bazy danych

Baza danych składa się z 8 powiązanych ze sobą tabel, które wspólnie umożliwiają zarządzanie informacjami o lekarzach, pacjentach, wizytach oraz dokumentacji medycznej.

1. uzytkownik
Reprezentuje dane logowania i podstawowe informacje użytkowników systemu (lekarze, recepcjoniści, administratorzy).

Pola: id_uzytkownika, imie, nazwisko, email, haslo, rola (Administrator, Recepcjonista, Lekarz)

Relacje: jeden użytkownik może być przypisany do lekarza (tabela lekarz).

3. lekarz
Zawiera informacje o lekarzach.

Pola: id_lekarza, id_uzytkownika, specjalizacja

Relacje:
1:n z uzytkownik (każdy lekarz to użytkownik).
1:n z wizyta, harmonogram, raport.

4. pacjent
Przechowuje dane pacjentów.

Pola: id_pacjenta, imie, nazwisko, pesel, data_urodzenia, adres, telefon

Relacje:
1:n z wizyta (jeden pacjent może mieć wiele wizyt).

5. wizyta
Rejestruje informacje o wizytach lekarskich.

Pola: id_wizyty, id_pacjenta, id_lekarza, data_wizyty, notatki

Relacje:
n:1 z pacjent i lekarz
1:1 z skierowanie, recepta

6. harmonogram
Zawiera informacje o dostępności lekarzy.

Pola: id_harmonogramu, id_lekarza, data, godzina_start, godzina_koniec

Relacje:
n:1 z lekarz (lekarz może mieć wiele dostępnych terminów).

7. raport
Rejestr raportów generowanych przez lekarzy.

Pola: id_raportu, id_lekarza, data_utworzenia, tresc

Relacje:
n:1 z lekarz

8. skierowanie
Zawiera informacje o skierowaniach wystawionych podczas wizyty.

Pola: id_skierowania, id_wizyty, rozpoznanie, opis

Relacje:
1:1 z wizyta

9. recepta
Zawiera dane dotyczące przepisanych leków.

Pola: id_recepty, id_wizyty, leki, dawkowanie, odplatnosc, uwagi

Relacje:
1:1 z wizyta

## Wykorzystane technologie 
- Język Java 17
  - JavaFX
  - ...
- Baza danych MySQL
- Inne z opisem

## Pliki instalacyjne wraz z opisem instalacji i konfiguracji wraz pierwszego uruchomienia

Po uruchomieniu pliku Setup.exe, pojawi się graficzny kreator instalacji. Poniżej opisano każdy krok tego procesu: 

Na tym etapie instalator pyta o lokalizację, w której ma zostać zainstalowana aplikacja. Można pozostawić domyślną ścieżkę lub kliknąć przycisk Browse..., aby wskazać inny folder docelowy. Po dokonaniu wyboru kliknij Next. 
![image](https://github.com/user-attachments/assets/91a00d45-36e7-4905-9e23-f398914abf37)

W tym oknie użytkownik wybiera nazwę folderu, który zostanie utworzony w menu Start systemu Windows. Domyślnie jest to: System_do_zarządzania_przychodnia_medyczna Można zmienić tę nazwę lub kliknąć Browse..., aby wybrać inny folder. Po dokonaniu wyboru kliknij Next. 

![image](https://github.com/user-attachments/assets/ec92c909-026c-40a2-85a2-4f6d6cb58f4f)

W tym kroku wyświetlane jest podsumowanie konfiguracji instalacji: 

Destination location – miejsce, gdzie zostanie zainstalowana aplikacja, np.: C:\Users[Nazwa_użytkownika]\Desktop\System_do_zarządzania_przychodnia_medyczna 

Start Menu folder – folder, w którym zostaną utworzone skróty w menu Start. 

Jeśli wszystkie dane się zgadzają, kliknij Install, aby rozpocząć instalację. 

![image](https://github.com/user-attachments/assets/9ac6f3b6-b33e-4eda-bfa2-f3cc2924c966)

Program instaluje się na komputerze. 

![image](https://github.com/user-attachments/assets/7222f989-99d8-4427-9e19-0852b510b92c)

Po zakończonej instalacji wyświetla się okno z poprawnie przeprowadzoną aplikacja, aby zakończyć proces instalacji klikamy przycisk “finish”. Możemy zaznaczyć, aby program po zakończonej instalacji odpalił aplikację.  

![image](https://github.com/user-attachments/assets/b5396a11-0151-410b-859e-aec0a6090e30)

Po wybraniu opcji uruchomienia aplikacji wyświetli nam się panel logowania aplikacji. 

![image](https://github.com/user-attachments/assets/c97521a7-a541-4846-ba19-dc30835b3ad0)





