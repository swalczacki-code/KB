package com.example.data

import com.example.model.*

object ExerciseLibrarySeed {

    fun allExercises(): List<ExerciseLibraryItem> = listOf(
        // === 1. ROZGRZEWKA / MOBILNOŚĆ (10) ===
        ExerciseLibraryItem(
            id = "ex_prying_goblet",
            name = "Prying Goblet Squat",
            pattern = MovementPattern.MOBILITY,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.FRICTION_ZERO,
            defaultWeightKg = 16.0,
            category = VolumeCategory.CORE,
            cues = "Łokcie wbij w wewnętrzną część kolan, rozpychaj biodra na boki, klatka dumnie w górze, pełne stopy w podłodze."
        ),
        ExerciseLibraryItem(
            id = "ex_90_90_hip",
            name = "90/90 Hip Switches",
            pattern = MovementPattern.MOBILITY,
            equipment = EquipmentType.BODYWEIGHT,
            defaultLoadType = LoadType.BODYWEIGHT,
            defaultWeightKg = 0.0,
            category = VolumeCategory.KALISTENIKA_BW,
            cues = "Kolana zgięte pod kątem 90°, kontrolowane przejście z rotacji zewnętrznej do wewnętrznej bez zaokrąglania lędźwi."
        ),
        ExerciseLibraryItem(
            id = "ex_kb_halo",
            name = "KB Halo",
            pattern = MovementPattern.MOBILITY,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.FRICTION_ZERO,
            defaultWeightKg = 16.0,
            category = VolumeCategory.CORE,
            cues = "Kula dnem do góry blisko głowy, żebra zablokowane, pośladki spięte – ruch zachodzi wyłącznie w obręczy barkowej."
        ),
        ExerciseLibraryItem(
            id = "ex_scapular_pullup",
            name = "Scapular Pull-ups",
            pattern = MovementPattern.MOBILITY,
            equipment = EquipmentType.PULL_UP_BAR,
            defaultLoadType = LoadType.BODYWEIGHT,
            defaultWeightKg = 0.0,
            category = VolumeCategory.KALISTENIKA_BW,
            cues = "Łokcie proste w zwisie, aktywna depresja i retrakcja łopatek (schowaj barki w kieszenie spodni), pauza 1 s w górze."
        ),
        ExerciseLibraryItem(
            id = "ex_ankle_rocks",
            name = "Kneeling Ankle Rocks",
            pattern = MovementPattern.MOBILITY,
            equipment = EquipmentType.BODYWEIGHT,
            defaultLoadType = LoadType.BODYWEIGHT,
            defaultWeightKg = 0.0,
            category = VolumeCategory.KALISTENIKA_BW,
            cues = "Pięta przyklejona do podłogi, prowadź kolano daleko za linię palców stopy, otwieraj zgięcie grzbietowe stawu skokowego."
        ),
        ExerciseLibraryItem(
            id = "ex_thoracic_open_books",
            name = "Thoracic Open Books",
            pattern = MovementPattern.MOBILITY,
            equipment = EquipmentType.BODYWEIGHT,
            defaultLoadType = LoadType.BODYWEIGHT,
            defaultWeightKg = 0.0,
            category = VolumeCategory.CORE,
            cues = "Górne kolano dociśnięte do maty/wałka, otwieraj ramię za wzrokiem z wydechem, rotuj odcinek piersiowy, nie lędźwie."
        ),
        ExerciseLibraryItem(
            id = "ex_hardstyle_plank",
            name = "HardStyle Plank",
            pattern = MovementPattern.CORE_CARRY,
            equipment = EquipmentType.BODYWEIGHT,
            defaultLoadType = LoadType.BODYWEIGHT,
            defaultWeightKg = 0.0,
            category = VolumeCategory.CORE,
            cues = "Maksymalna iradiacja przez 10–20 s: ciągnij łokcie do stóp i stopy do łokci, pośladki jak stal, krótkie syczące wydechy."
        ),
        ExerciseLibraryItem(
            id = "ex_arm_bar",
            name = "Arm Bar",
            pattern = MovementPattern.MOBILITY,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.FRICTION_ZERO,
            defaultWeightKg = 16.0,
            category = VolumeCategory.CORE,
            cues = "Wzrok na kuli, łopatka zapakowana w staw, przetocz biodro w stronę podłogi rozciągając klatkę i stabilizując rotator."
        ),
        ExerciseLibraryItem(
            id = "ex_tgu",
            name = "Turkish Get-Up (TGU)",
            pattern = MovementPattern.CORE_CARRY,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 20.0,
            category = VolumeCategory.CORE,
            cues = "Każdy etap z pauzą: przetoczenie na łokieć → dłoń → mostek/przeciągnięcie nogi → klęk → wyprost. Ramię pionowo jak kolumna."
        ),
        ExerciseLibraryItem(
            id = "ex_russian_swing",
            name = "Russian Kettlebell Swing",
            pattern = MovementPattern.HINGE_BALLISTIC,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 24.0,
            category = VolumeCategory.DYNAMIKA,
            cues = "Głęboki zawias biodrowy (hike wysoko w pachwinę), eksplozywny wyprost bioder, pozycja stojącego planka na szczycie."
        ),

        // === 2. SIŁA / HIPERTROFIA KB (10) ===
        ExerciseLibraryItem(
            id = "ex_double_cp",
            name = "Double Clean & Press",
            pattern = MovementPattern.PUSH,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 20.0,
            category = VolumeCategory.SILA_GORA,
            cues = "Cichy clean do zwartego racka (nadgarstki proste), wdech w przeponę, spięte pośladki i czwórki, wyciśnięcie po łuku do pełnego lockoutu."
        ),
        ExerciseLibraryItem(
            id = "ex_double_strict_press",
            name = "Double Strict Press",
            pattern = MovementPattern.PUSH,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 24.0,
            category = VolumeCategory.SILA_GORA,
            cues = "Zero ugięcia kolan! Rozszerz najszerszy grzbietu jako półkę pod łokcie, wyciśnij pionowo w górę, biceps przy uchu."
        ),
        ExerciseLibraryItem(
            id = "ex_double_push_press",
            name = "Double Push Press",
            pattern = MovementPattern.PUSH,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 20.0,
            category = VolumeCategory.SILA_GORA,
            cues = "Krótki, pionowy dip kolan (5–10 cm), dynamiczny drive z nóg, domknięcie ramion i powolne 2-sekundowe opuszczanie do racka."
        ),
        ExerciseLibraryItem(
            id = "ex_double_fsq",
            name = "Double Front Squat",
            pattern = MovementPattern.SQUAT_LEGS,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 24.0,
            category = VolumeCategory.KOMPLEKSY_NOGI,
            cues = "Kule przyklejone w racku, wciągnij się aktywnie w dół zginaczami bioder, kolana na zewnątrz, wyjście z potężnym napięciem brzucha."
        ),
        ExerciseLibraryItem(
            id = "ex_double_floor_press",
            name = "Double KB Floor Press",
            pattern = MovementPattern.PUSH,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 24.0,
            category = VolumeCategory.SILA_GORA,
            cues = "Łopatki wbite w ziemię, łokcie pod kątem 45°, wyraźna pauza 1–2 s na podłodze bez utraty napięcia (dead stop), eksplozywny wyrzut."
        ),
        ExerciseLibraryItem(
            id = "ex_heavy_double_dl",
            name = "Heavy Double Deadlift",
            pattern = MovementPattern.HINGE_BALLISTIC,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 32.0,
            category = VolumeCategory.KOMPLEKSY_NOGI,
            cues = "Kule między stopami w linii kostek, złam rączki (aktywacja najszerszych), odepchnij podłogę nogami, pełne spięcie pośladków w górze."
        ),
        ExerciseLibraryItem(
            id = "ex_double_row",
            name = "Double Bent-Over Row",
            pattern = MovementPattern.PULL,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 20.0,
            category = VolumeCategory.SILA_GORA,
            cues = "Tułów równolegle do podłogi w stabilnym zawiasie, przyciągaj kule w stronę bioder, mocne ściśnięcie łopatek bez bujania lędźwiami."
        ),
        ExerciseLibraryItem(
            id = "ex_gorilla_row",
            name = "Gorilla Row",
            pattern = MovementPattern.PULL,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 32.0,
            category = VolumeCategory.SILA_GORA,
            cues = "Szeroki rozkrok, kule między stopami. Wciskaj jedną kulę w podłogę podczas gdy drugą wiosłujesz do biodra (efekt antyrotacyjny)."
        ),
        ExerciseLibraryItem(
            id = "ex_renegade_row",
            name = "Renegade Row",
            pattern = MovementPattern.PULL,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 20.0,
            category = VolumeCategory.CORE,
            cues = "Stopy szerzej niż biodra, biodra zabetonowane równolegle do podłogi. Wciśnij rękę podporową w uchwyt i przyciągnij drugą kulę do biodra."
        ),
        ExerciseLibraryItem(
            id = "ex_hollow_pullover",
            name = "KB Hollow Body Pullover Crunch",
            pattern = MovementPattern.CORE_CARRY,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 16.0,
            category = VolumeCategory.CORE,
            cues = "Lędźwie przyklejone do maty w pozycji Hollow, przenieś kulę za głowę z kontrolą, następnie wróć z mocnym spięciem brzucha."
        ),

        // === 3. DYNAMIKA / BALISTYKA KB (3 + 7 dodatkowych) ===
        ExerciseLibraryItem(
            id = "ex_explosive_double_swing",
            name = "Explosive Double Swing",
            pattern = MovementPattern.HINGE_BALLISTIC,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 24.0,
            category = VolumeCategory.DYNAMIKA,
            cues = "Szerszy rozkrok dla dwóch kul, maksymalna moc z bioder (PAP/A+A), kule szybują na wysokość klatki, ostry power breathing."
        ),
        ExerciseLibraryItem(
            id = "ex_one_arm_snatch",
            name = "One-Arm KB Snatch",
            pattern = MovementPattern.HINGE_BALLISTIC,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 20.0,
            category = VolumeCategory.DYNAMIKA,
            cues = "Hike → wyprost bioder → taming the arc (przebicie ręką w górę zanim kula uderzy przedramię). Cichy, solidny lockout nad głową."
        ),
        ExerciseLibraryItem(
            id = "ex_double_clean",
            name = "Double Clean",
            pattern = MovementPattern.HINGE_BALLISTIC,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 20.0,
            category = VolumeCategory.DYNAMIKA,
            cues = "Łokcie blisko żeber (T-Rex arms), wsuń dłonie wokół uchwytów bez obijania przedramion, lądowanie w zwartym racku."
        ),
        ExerciseLibraryItem(
            id = "ex_one_arm_swing",
            name = "One-Arm HardStyle Swing",
            pattern = MovementPattern.HINGE_BALLISTIC,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 24.0,
            category = VolumeCategory.DYNAMIKA,
            cues = "Barki idealnie równo w linii (antyrotacja), wolna ręka pracuje symetrycznie w rytm bioder, pełny wyprost kolan i pośladków."
        ),
        ExerciseLibraryItem(
            id = "ex_h2h_swing",
            name = "Hand-to-Hand Swing",
            pattern = MovementPattern.HINGE_BALLISTIC,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 20.0,
            category = VolumeCategory.DYNAMIKA,
            cues = "Przepinaj kulę w punkcie nieważkości (na wysokości klatki), nigdy w trakcie opadania. Utrzymuj sztywny tułów."
        ),
        ExerciseLibraryItem(
            id = "ex_double_snatch",
            name = "Double KB Snatch",
            pattern = MovementPattern.HINGE_BALLISTIC,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 20.0,
            category = VolumeCategory.DYNAMIKA,
            cues = "Potężny potrójny wyprost, trzymaj obie kule blisko środka ciężkości, równoczesny cichy lockout nad głową."
        ),
        ExerciseLibraryItem(
            id = "ex_clean_jerk",
            name = "Clean & Jerk (Long Cycle)",
            pattern = MovementPattern.COMPLEX,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 20.0,
            category = VolumeCategory.DYNAMIKA,
            cues = "Clean do racka → pierwszy dip → wyrzut → drugi dip (wejście pod kule z zablokowanymi łokciami) → wyprost kolan."
        ),
        ExerciseLibraryItem(
            id = "ex_half_snatch",
            name = "Half Snatch",
            pattern = MovementPattern.HINGE_BALLISTIC,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 24.0,
            category = VolumeCategory.DYNAMIKA,
            cues = "Rwij jak w klasycznym snatchu, ale opuszczaj kontrolowanie najpierw do pozycji rack, a dopiero potem w backswing."
        ),
        ExerciseLibraryItem(
            id = "ex_high_pull",
            name = "KB High Pull",
            pattern = MovementPattern.HINGE_BALLISTIC,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 24.0,
            category = VolumeCategory.DYNAMIKA,
            cues = "Eksplozywny swing przerwany cofnięciem łokcia w tył na wysokości barku – uczy pionowej ścieżki przed snatchem."
        ),
        ExerciseLibraryItem(
            id = "ex_double_thruster",
            name = "Double KB Thruster",
            pattern = MovementPattern.COMPLEX,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 20.0,
            category = VolumeCategory.KOMPLEKSY_NOGI,
            cues = "Pełny Front Squat połączony płynnie w jeden eksplozywny wyprost z wyciśnięciem kul nad głowę."
        ),

        // === 4. KOMPLEKSY PREDEFINIOWANE (3) ===
        ExerciseLibraryItem(
            id = "ex_abc_complex",
            name = "Armor Building Complex (ABC: 2C+1P+3S)",
            pattern = MovementPattern.COMPLEX,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 20.0,
            category = VolumeCategory.KOMPLEKSY_NOGI,
            cues = "Dan John klasyk (6 ruchów/rundę): 2× Double Clean → 1× Double Strict Press → 3× Double Front Squat. Zawsze bez odkładania kul."
        ),
        ExerciseLibraryItem(
            id = "ex_athletic_complex",
            name = "Athletic Density Complex (4C+4PP+6Row+4S)",
            pattern = MovementPattern.COMPLEX,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 20.0,
            category = VolumeCategory.KOMPLEKSY_NOGI,
            cues = "Łańcuch 14–18 ruchów bez odkładania kul: Clean → Push Press (2 s neg.) → Bent-Over Row → Front Squat. Stały rytm oddechu."
        ),
        ExerciseLibraryItem(
            id = "ex_dfw_triad",
            name = "DFW Triada (C&P + FSQ + Pull-up)",
            pattern = MovementPattern.COMPLEX,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 20.0,
            category = VolumeCategory.SILA_GORA,
            cues = "Autoregulowane drabiny gęstości (Geoff Neupert): wykonuj czyste, silne powtórzenia bez załamania technicznego, odpoczywaj do gotowości."
        ),

        // === 5. DRĄŻEK / KALISTENIKA / CORE Z PLANU (9) ===
        ExerciseLibraryItem(
            id = "ex_weighted_pullup",
            name = "Weighted Pull-ups (nachwyt)",
            pattern = MovementPattern.PULL,
            equipment = EquipmentType.PULL_UP_BAR,
            defaultLoadType = LoadType.ADDED_WEIGHT,
            defaultWeightKg = 16.0,
            category = VolumeCategory.SILA_GORA,
            cues = "Pas z kulą +16 kg, start z pełnego zwisu, klatka do drążka, łokcie w dół i lekko przed siebie, pełna kontrola fazy opuszczania."
        ),
        ExerciseLibraryItem(
            id = "ex_chinup",
            name = "Chin-ups (podchwyt)",
            pattern = MovementPattern.PULL,
            equipment = EquipmentType.PULL_UP_BAR,
            defaultLoadType = LoadType.BODYWEIGHT,
            defaultWeightKg = 0.0,
            category = VolumeCategory.KALISTENIKA_BW,
            cues = "Chwyt na szerokość barków, 3-sekundowa faza ekscentryczna (lub wersja dociążona +16 kg), broda wyraźnie nad drążkiem."
        ),
        ExerciseLibraryItem(
            id = "ex_deficit_pushup",
            name = "Deficit Push-ups na kulach",
            pattern = MovementPattern.PUSH,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.BODYWEIGHT,
            defaultWeightKg = 0.0,
            category = VolumeCategory.KALISTENIKA_BW,
            cues = "Dłonie na stabilnych uchwytach kul, schodź głęboko poniżej linii dłoni (tempo 3-1-X-0), tułów sztywny jak deska."
        ),
        ExerciseLibraryItem(
            id = "ex_hlr",
            name = "Strict Hanging Leg Raises",
            pattern = MovementPattern.CORE_CARRY,
            equipment = EquipmentType.PULL_UP_BAR,
            defaultLoadType = LoadType.BODYWEIGHT,
            defaultWeightKg = 0.0,
            category = VolumeCategory.KALISTENIKA_BW,
            cues = "Zero bujania! Aktywny zwis, podwiń miednicę i unieś proste nogi w tempie 2-1-1-0 z wyraźną pauzą na górze."
        ),
        ExerciseLibraryItem(
            id = "ex_t2b",
            name = "Toes-to-Bar (Strict)",
            pattern = MovementPattern.CORE_CARRY,
            equipment = EquipmentType.PULL_UP_BAR,
            defaultLoadType = LoadType.BODYWEIGHT,
            defaultWeightKg = 0.0,
            category = VolumeCategory.KALISTENIKA_BW,
            cues = "Kontrolowane dotknięcie palcami stóp do drążka bez kippingu, powolne opuszczanie bez utraty napięcia brzucha."
        ),
        ExerciseLibraryItem(
            id = "ex_suitcase_carry",
            name = "Heavy Suitcase Carry",
            pattern = MovementPattern.CORE_CARRY,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.CARRY,
            defaultWeightKg = 32.0,
            category = VolumeCategory.CARRIES,
            cues = "Kula w jednej dłoni, barki idealnie w poziomie (nie przechylaj się w żadną stronę!), krok płynny i szybki, napięte skośne brzucha."
        ),
        ExerciseLibraryItem(
            id = "ex_plank_pullthrough",
            name = "KB Plank Pull-Through",
            pattern = MovementPattern.CORE_CARRY,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.FRICTION_ZERO,
            defaultWeightKg = 20.0,
            category = VolumeCategory.CORE,
            cues = "Podpór przodem, przeciągaj kulę pod tułowiem ręką przeciwną bez kołysania biodrami. Liczone jako 0 kg tonażu podnoszonego."
        ),
        ExerciseLibraryItem(
            id = "ex_dead_bug",
            name = "Dead Bug",
            pattern = MovementPattern.CORE_CARRY,
            equipment = EquipmentType.BODYWEIGHT,
            defaultLoadType = LoadType.BODYWEIGHT,
            defaultWeightKg = 0.0,
            category = VolumeCategory.CORE,
            cues = "Odcinek lędźwiowy dociśnięty do maty przez cały ruch, prostuj naprzemiennie rękę i nogę na długim wydechu."
        ),
        ExerciseLibraryItem(
            id = "ex_passive_hang",
            name = "Zwis pasywny + oddech 4-8",
            pattern = MovementPattern.MOBILITY,
            equipment = EquipmentType.PULL_UP_BAR,
            defaultLoadType = LoadType.BODYWEIGHT,
            defaultWeightKg = 0.0,
            category = VolumeCategory.KALISTENIKA_BW,
            cues = "Rozluźnij barki i kręgosłup w pełnym zwisie (dekompresja dysków), wdech nosem 4 s, spokojny wydech 8 s."
        ),

        // === 6. DODATKOWE ĆWICZENIA SIŁA GÓRY (15) ===
        ExerciseLibraryItem(
            id = "ex_sa_military_press",
            name = "Single-Arm Military Press",
            pattern = MovementPattern.PUSH,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 24.0,
            category = VolumeCategory.SILA_GORA,
            cues = "Wolna ręka zaciśnięta w pięść dla iradiacji, zero odchylenia w bok, wyciśnij kulę po torze wokół barku."
        ),
        ExerciseLibraryItem(
            id = "ex_bottoms_up_press",
            name = "Bottoms-Up Press",
            pattern = MovementPattern.PUSH,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 16.0,
            category = VolumeCategory.SILA_GORA,
            cues = "Kula dnem do sufitu, miażdż uchwyt chwytem, łokieć dokładnie pod dłonią – maksymalna aktywacja stożka rotatorów."
        ),
        ExerciseLibraryItem(
            id = "ex_z_press",
            name = "Z-Press (siad prosty)",
            pattern = MovementPattern.PUSH,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 20.0,
            category = VolumeCategory.SILA_GORA,
            cues = "Siad na podłodze z prostymi nogami w lekkim rozkroku, pionowy tułów, bezwzględny test siły brzucha i mobilności barków."
        ),
        ExerciseLibraryItem(
            id = "ex_seesaw_press",
            name = "See-Saw Press",
            pattern = MovementPattern.PUSH,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 20.0,
            category = VolumeCategory.SILA_GORA,
            cues = "Naprzemienne wyciskanie: gdy prawa ręka schodzi do racka, lewa równocześnie rusza w górę w płynnym rytmie."
        ),
        ExerciseLibraryItem(
            id = "ex_sots_press",
            name = "Sots Press",
            pattern = MovementPattern.PUSH,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 16.0,
            category = VolumeCategory.SILA_GORA,
            cues = "Wyciskanie z samego dna głębokiego przysiadu z wyprostowanym odcinkiem piersiowym i pełną kontrolą toru kuli."
        ),
        ExerciseLibraryItem(
            id = "ex_sa_floor_press",
            name = "Single-Arm Floor Press",
            pattern = MovementPattern.PUSH,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 24.0,
            category = VolumeCategory.SILA_GORA,
            cues = "Jednostronne wyciskanie na podłodze z pauzą łokcia, silna praca antyrotacyjna tułowia."
        ),
        ExerciseLibraryItem(
            id = "ex_archer_pushup",
            name = "Archer Push-up",
            pattern = MovementPattern.PUSH,
            equipment = EquipmentType.BODYWEIGHT,
            defaultLoadType = LoadType.BODYWEIGHT,
            defaultWeightKg = 0.0,
            category = VolumeCategory.KALISTENIKA_BW,
            cues = "Szerokie rozstawienie dłoni, zejście ciężarem ciała na jedną stronę przy wyprostowanej ręce asekurującej."
        ),
        ExerciseLibraryItem(
            id = "ex_dips",
            name = "Dips (poręcze / kółka)",
            pattern = MovementPattern.PUSH,
            equipment = EquipmentType.BODYWEIGHT,
            defaultLoadType = LoadType.BODYWEIGHT,
            defaultWeightKg = 0.0,
            category = VolumeCategory.KALISTENIKA_BW,
            cues = "Barki w depresji, lekkie pochylenie tułowia, zejście poniżej linii łokci i pełne zablokowanie w górze."
        ),
        ExerciseLibraryItem(
            id = "ex_sa_row",
            name = "Single-Arm KB Row",
            pattern = MovementPattern.PULL,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 32.0,
            category = VolumeCategory.SILA_GORA,
            cues = "Pozycja wykroczna z łokciem opartym o udo, ciągnij łokieć w stronę tylnej kieszeni spodni, pauza u góry."
        ),
        ExerciseLibraryItem(
            id = "ex_kroc_row",
            name = "Meadows / Kroc KB Row",
            pattern = MovementPattern.PULL,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 32.0,
            category = VolumeCategory.SILA_GORA,
            cues = "Ciężkie, wysokopowtórzeniowe wiosłowanie jednorącz z kontrolowanym rozciągnięciem łopatki u dołu i mocnym dociągnięciem."
        ),
        ExerciseLibraryItem(
            id = "ex_seal_row",
            name = "Seal Row na kulach / ławce",
            pattern = MovementPattern.PULL,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 20.0,
            category = VolumeCategory.SILA_GORA,
            cues = "Leżenie przodem na podwyższeniu eliminujące pracę lędźwi – czysta izolowana siła górnej części pleców."
        ),
        ExerciseLibraryItem(
            id = "ex_tactical_pullup",
            name = "Tactical Pull-up",
            pattern = MovementPattern.PULL,
            equipment = EquipmentType.PULL_UP_BAR,
            defaultLoadType = LoadType.BODYWEIGHT,
            defaultWeightKg = 0.0,
            category = VolumeCategory.KALISTENIKA_BW,
            cues = "Nachwyt bez kciuka (overhand), pozycja hollow body, szyja dotyka drążka, zero szarpnięcia biodrami."
        ),
        ExerciseLibraryItem(
            id = "ex_commando_pullup",
            name = "Commando Pull-up",
            pattern = MovementPattern.PULL,
            equipment = EquipmentType.PULL_UP_BAR,
            defaultLoadType = LoadType.BODYWEIGHT,
            defaultWeightKg = 0.0,
            category = VolumeCategory.KALISTENIKA_BW,
            cues = "Chwyt neutralny jedna dłoń przed drugą, przyciągaj naprzemiennie lewy i prawy bark do drążka."
        ),
        ExerciseLibraryItem(
            id = "ex_crush_curl",
            name = "KB Hammer / Crush Curl",
            pattern = MovementPattern.PULL,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 16.0,
            category = VolumeCategory.SILA_GORA,
            cues = "Ściskaj czaszę kuli dłońmi z boku (crush grip), łokcie przyklejone do żeber, powolny negatyw 3 s."
        ),
        ExerciseLibraryItem(
            id = "ex_oh_triceps",
            name = "Overhead Triceps Extension",
            pattern = MovementPattern.PUSH,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 16.0,
            category = VolumeCategory.SILA_GORA,
            cues = "Chwyt za rogi kuli za głową, żebra ściągnięte, łokcie skierowane w przód, pełny wyprost tricepsa."
        ),

        // === 7. DODATKOWE NOGI / BIODRO (8) ===
        ExerciseLibraryItem(
            id = "ex_goblet_squat",
            name = "Goblet Squat",
            pattern = MovementPattern.SQUAT_LEGS,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 24.0,
            category = VolumeCategory.KOMPLEKSY_NOGI,
            cues = "Kula przy mostku za rogi, pionowy tułów, schodź między kolana z pełną kontrolą stopy."
        ),
        ExerciseLibraryItem(
            id = "ex_cossack_squat",
            name = "Cossack Squat",
            pattern = MovementPattern.SQUAT_LEGS,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 16.0,
            category = VolumeCategory.KOMPLEKSY_NOGI,
            cues = "Szeroki rozkrok, przysiad boczny na pełnej stopie, palce prostej nogi skierowane ku górze."
        ),
        ExerciseLibraryItem(
            id = "ex_bulgarian_split",
            name = "Bulgarian Split Squat (KB Rack/Suitcase)",
            pattern = MovementPattern.SQUAT_LEGS,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 20.0,
            category = VolumeCategory.KOMPLEKSY_NOGI,
            cues = "Tylna stopa na ławce, ciężar w 85% na przedniej nodze, kolano w linii palców, pionowe zejście biodrem."
        ),
        ExerciseLibraryItem(
            id = "ex_reverse_lunge",
            name = "Reverse / Walking Lunge (Rack)",
            pattern = MovementPattern.SQUAT_LEGS,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 20.0,
            category = VolumeCategory.KOMPLEKSY_NOGI,
            cues = "Kule w stabilnym racku, krok w tył z delikatnym muśnięciem kolana o podłoże, mocne odepchnięcie z przedniej pięty."
        ),
        ExerciseLibraryItem(
            id = "ex_sldl",
            name = "Single-Leg Romanian Deadlift (SLDL)",
            pattern = MovementPattern.HINGE_BALLISTIC,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 24.0,
            category = VolumeCategory.KOMPLEKSY_NOGI,
            cues = "Kula w dłoni przeciwnej do nogi podporowej, biodra zamknięte równolegle do podłogi, wypychaj piętę tylnej nogi w ścianę."
        ),
        ExerciseLibraryItem(
            id = "ex_sumo_dl",
            name = "Sumo Deadlift",
            pattern = MovementPattern.HINGE_BALLISTIC,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.DOUBLE_KB,
            defaultWeightKg = 32.0,
            category = VolumeCategory.KOMPLEKSY_NOGI,
            cues = "Szeroki rozstaw stóp, palce lekko na zewnątrz, pchaj kolana na boki, prosty grzbiet i mocne dopięcie bioder."
        ),
        ExerciseLibraryItem(
            id = "ex_tactical_lunge",
            name = "Tactical Lunge",
            pattern = MovementPattern.SQUAT_LEGS,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 20.0,
            category = VolumeCategory.KOMPLEKSY_NOGI,
            cues = "Wykrok w tył z przełożeniem kuli pod przednim udem do drugiej ręki – dynamiczna stabilizacja tułowia."
        ),
        ExerciseLibraryItem(
            id = "ex_swing_to_squat",
            name = "Swing-to-Squat",
            pattern = MovementPattern.COMPLEX,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 24.0,
            category = VolumeCategory.KOMPLEKSY_NOGI,
            cues = "Jeden silny Russian Swing, przechwyt kuli do gobletu w szczytowym punkcie i natychmiastowe zejście w przysiad."
        ),

        // === 8. DODATKOWE CORE / CARRIES / K1 CONDITIONING (11) ===
        ExerciseLibraryItem(
            id = "ex_farmers_walk",
            name = "Farmer’s Walk (2×KB)",
            pattern = MovementPattern.CORE_CARRY,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.CARRY,
            defaultWeightKg = 32.0,
            category = VolumeCategory.CARRIES,
            cues = "Dwie ciężkie kule po bokach, klatka dumnie, łopatki ściągnięte w dół, mocny chwyt i szybki, równy krok."
        ),
        ExerciseLibraryItem(
            id = "ex_rack_carry",
            name = "Rack Carry",
            pattern = MovementPattern.CORE_CARRY,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.CARRY,
            defaultWeightKg = 24.0,
            category = VolumeCategory.CARRIES,
            cues = "Kule ciasno przy klatce, łokcie w dół, nie odchylaj się w tył – oddychaj za tarczą napiętego brzucha."
        ),
        ExerciseLibraryItem(
            id = "ex_waiters_walk",
            name = "Waiter’s Walk (Overhead Carry)",
            pattern = MovementPattern.CORE_CARRY,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.CARRY,
            defaultWeightKg = 20.0,
            category = VolumeCategory.CARRIES,
            cues = "Ramię zablokowane pionowo przy uchu, łopatka zapakowana w dół, żebra schowane – bez wygięcia lędźwi."
        ),
        ExerciseLibraryItem(
            id = "ex_chaos_carry",
            name = "Chaos Carry (Rack + Suitcase)",
            pattern = MovementPattern.CORE_CARRY,
            equipment = EquipmentType.DOUBLE_KB,
            defaultLoadType = LoadType.CARRY,
            defaultWeightKg = 24.0,
            category = VolumeCategory.CARRIES,
            cues = "Asymetryczne obciążenie (np. jedna kula w racku/nad głową, druga w zwisie) – ekstremalna stabilizacja core."
        ),
        ExerciseLibraryItem(
            id = "ex_windmill",
            name = "KB Windmill",
            pattern = MovementPattern.CORE_CARRY,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 16.0,
            category = VolumeCategory.CORE,
            cues = "Wzrok stale na górnej kuli, wypychaj biodro po stronie obciążonej w tył, tylna noga prosta, rotacja w klatce."
        ),
        ExerciseLibraryItem(
            id = "ex_bent_press",
            name = "KB Bent Press",
            pattern = MovementPattern.PUSH,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 24.0,
            category = VolumeCategory.SILA_GORA,
            cues = "Stary styl strongmanów: odsuwaj ciało spod kuli w zawiasie bocznym aż łokieć zablokuje się pionowo, potem wstań."
        ),
        ExerciseLibraryItem(
            id = "ex_ab_rollout",
            name = "Ab Wheel / KB Rollout",
            pattern = MovementPattern.CORE_CARRY,
            equipment = EquipmentType.BODYWEIGHT,
            defaultLoadType = LoadType.BODYWEIGHT,
            defaultWeightKg = 0.0,
            category = VolumeCategory.CORE,
            cues = "Podwiń miednicę (posterior pelvic tilt) przed ruchem, wyjedź maksymalnie bez zapadania lędźwi, wróć z brzucha."
        ),
        ExerciseLibraryItem(
            id = "ex_pallof_press",
            name = "Pallof Press (guma)",
            pattern = MovementPattern.CORE_CARRY,
            equipment = EquipmentType.BODYWEIGHT,
            defaultLoadType = LoadType.BODYWEIGHT,
            defaultWeightKg = 0.0,
            category = VolumeCategory.CORE,
            cues = "Ustaw się bokiem do punktu zaczepienia gumy, wyprostuj ręce przed mostek z 2 s pauzą – pełna antyrotacja."
        ),
        ExerciseLibraryItem(
            id = "ex_russian_twist",
            name = "Russian Twist (kontrolowany)",
            pattern = MovementPattern.CORE_CARRY,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 16.0,
            category = VolumeCategory.CORE,
            cues = "Prosty kręgosłup pod kątem 45°, powolna rotacja całego mostka z pauzą po bokach bez szarpania lędźwiami."
        ),
        ExerciseLibraryItem(
            id = "ex_bear_crawl_drag",
            name = "Bear Crawl Drag",
            pattern = MovementPattern.CORE_CARRY,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.FRICTION_ZERO,
            defaultWeightKg = 20.0,
            category = VolumeCategory.CORE,
            cues = "Kolana 3 cm nad ziemią, plecy płaskie jak stół, przesuwaj kulę w przód po każdym kroku bez kołysania biodrami."
        ),
        ExerciseLibraryItem(
            id = "ex_sprawl_swing",
            name = "Sprawl + KB Swing (K1 Conditioning)",
            pattern = MovementPattern.COMPLEX,
            equipment = EquipmentType.SINGLE_KB,
            defaultLoadType = LoadType.SINGLE_KB,
            defaultWeightKg = 24.0,
            category = VolumeCategory.DYNAMIKA,
            cues = "Szybki zapaśniczy sprawl za kulą, dynamiczny powrót do pozycji startowej i natychmiastowy eksplozywny swing – moc pod sporty walki."
        )
    )
}
