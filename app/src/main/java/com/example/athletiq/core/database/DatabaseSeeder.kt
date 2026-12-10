package com.example.athletiq.core.database

import com.example.athletiq.feature.exercises.data.local.dao.ExerciseDao
import com.example.athletiq.feature.exercises.data.local.entity.ExerciseCategory
import com.example.athletiq.feature.exercises.data.local.entity.ExerciseEntity
import com.example.athletiq.feature.profile.data.local.dao.UserDao
import com.example.athletiq.feature.profile.data.local.entity.UserEntity
import com.example.athletiq.feature.profile.domain.model.PlayerLevel
import com.example.athletiq.feature.training.data.local.dao.InjuryDao
import com.example.athletiq.feature.training.data.local.dao.WorkoutDao
import com.example.athletiq.feature.training.data.local.entity.InjuryRecordEntity
import com.example.athletiq.feature.training.data.local.entity.WorkoutSessionEntity
import com.example.athletiq.feature.training.data.local.entity.WorkoutType
import java.time.LocalDate

object DatabaseSeeder {

    suspend fun seedExercises(exerciseDao: ExerciseDao) {
        exerciseDao.clearAllExercises()
        val exercises = listOf(
            // TENIS
            ExerciseEntity(
                title = "Spider Drill (Poruszanie w pająku)",
                category = ExerciseCategory.TENNIS,
                targetMuscleOrSkill = "Zwinność, zmiana kierunku i szybki krok",
                instructions = "Start ze środka linii końcowej. Biegnij sprintem do 5 wyznaczonych punktów na korcie (narożnik lewy, narożnik prawy, siatka lewa, siatka prawa, środek karo), po każdym dotknięciu linii wracając tyłem lub krokiem odstawno-dostawnym do środka.",
                mediaUrl = null
            ),
            ExerciseEntity(
                title = "Sekwencja Serwis i Wolej",
                category = ExerciseCategory.TENNIS,
                targetMuscleOrSkill = "Gra przy siatce i czas reakcji",
                instructions = "Wykonaj pierwszy serwis na zewnątrz karo, natychmiast zrób dynamiczny naskok w kierunku siatki, zrób split-step przed uderzeniem rywala i wykończ punkt głębokim wolejem z góry.",
                mediaUrl = null
            ),
            ExerciseEntity(
                title = "Crosscourt Forehand z rotacją awansowaną",
                category = ExerciseCategory.TENNIS,
                targetMuscleOrSkill = "Głębokość i powtarzalność forehandu",
                instructions = "Wymień 20 kolejnych uderzeń forehand po przekątnej z głębokim kozłem za linię serwisową rywala. Skup się na pełnym skręcie tułowia i odprowadzeniu rakiety nad przeciwne ramię.",
                mediaUrl = null
            ),
            ExerciseEntity(
                title = "Atak na niskim koźle (Slajs i Skrót)",
                category = ExerciseCategory.TENNIS,
                targetMuscleOrSkill = "Czucie piłki i niska pozycja na nogach",
                instructions = "Uderzaj zmiennie slajs bekhendowy oraz podkręcany skrót na niskiej piłce, schodząc nisko na kolanach i utrzymując niski środek ciężkości.",
                mediaUrl = null
            ),
            ExerciseEntity(
                title = "Return ofensywny z drugiego serwisu",
                category = ExerciseCategory.TENNIS,
                targetMuscleOrSkill = "Wejście na piłkę i wywieranie presji",
                instructions = "Ustaw się krok przed linią końcową. Na wyrzut piłki rywala zrób naskok w przód i uderz agresywny return po linii, przejmując inicjatywę w punkcie.",
                mediaUrl = null
            ),

            // SIŁOWE
            ExerciseEntity(
                title = "Rzuty piłką lekarską bokiem do ściany",
                category = ExerciseCategory.STRENGTH,
                targetMuscleOrSkill = "Moc eksplozywna tułowia i bioder",
                instructions = "Stój bokiem do ściany w odległości 2 metrów. Trzymając piłkę lekarską (3-5 kg) przy biodrze, wykonaj dynamiczny skręt bioder i tułowia, wyrzucając piłkę z całą siłą w ścianę.",
                mediaUrl = null
            ),
            ExerciseEntity(
                title = "Przysiady bułgarskie z hantlami",
                category = ExerciseCategory.STRENGTH,
                targetMuscleOrSkill = "Siła jednonóż i stabilizacja kolan",
                instructions = "Oprzyj jedną stopę z tyłu na ławce. Z hantlami w dłoniach obniżaj biodra w dół, aż przednie udo znajdzie się równolegle do podłogi.",
                mediaUrl = null
            ),
            ExerciseEntity(
                title = "Wiosłowanie hantlem w opadzie tułowia",
                category = ExerciseCategory.STRENGTH,
                targetMuscleOrSkill = "Mięśnie pleców i ochrona barku",
                instructions = "Oprzyj rękę i kolano na ławce. Przyciągaj hantel do biodra, prowadząc łokieć blisko tułowia i mocno spinając łopatkę.",
                mediaUrl = null
            ),
            ExerciseEntity(
                title = "Martwy ciąg na jednej nodze z kettlebellem",
                category = ExerciseCategory.STRENGTH,
                targetMuscleOrSkill = "Równowaga i tył uda (hamstrings)",
                instructions = "Stój na jednej nodze z lekkim ugięciem kolana. Pochylaj tułów w przód, unosząc drugą nogę w tył do poziomu, i opuszczaj kettlebell do połowy piszczela.",
                mediaUrl = null
            ),
            ExerciseEntity(
                title = "Spacer farmera z obciążeniem",
                category = ExerciseCategory.STRENGTH,
                targetMuscleOrSkill = "Siła chwytu i stabilizacja mięśni głębokich",
                instructions = "Chwyć dwa ciężkie hantle i maszeruj wyprostowany przez 45 sekund, nie pozwalając na kołysanie tułowia na boki.",
                mediaUrl = null
            ),

            // KONDYCJA
            ExerciseEntity(
                title = "Interwały kortowe 10-20-30",
                category = ExerciseCategory.CONDITIONING,
                targetMuscleOrSkill = "Wytrzymałość beztlenowa i regeneracja między punktami",
                instructions = "10 sekund truchtu, 20 sekund biegu w umiarkowanym tempie, 10 sekund sprintu na maksimum możliwości. Powtórz w cyklu 5-minutowym.",
                mediaUrl = null
            ),
            ExerciseEntity(
                title = "Drabinka koordynacyjna: In-and-Out Shuffle",
                category = ExerciseCategory.CONDITIONING,
                targetMuscleOrSkill = "Szybkość stóp i praca na śródstopiu",
                instructions = "Poruszaj się w poprzek drabinki, wstawiając dwie stopy do środka szczebla i dwie na zewnątrz. Utrzymuj niskie ugięcie kolan i szybkie tempo.",
                mediaUrl = null
            ),
            ExerciseEntity(
                title = "Biegi wahadłowe do linii (Suicide Runs)",
                category = ExerciseCategory.CONDITIONING,
                targetMuscleOrSkill = "Wytrzymałość meczowa i wyhamowanie",
                instructions = "Start z linii końcowej -> sprint do linii serwisowej -> powrót -> sprint do siatki -> powrót -> sprint do przeciwległej linii końcowej. Czas odpoczynku: 45 sekund. 5 powtórzeń.",
                mediaUrl = null
            ),
            ExerciseEntity(
                title = "Dynamiczne skoki na skakance",
                category = ExerciseCategory.CONDITIONING,
                targetMuscleOrSkill = "Sprężystość stóp i sprężystość łydek",
                instructions = "Skacz na skakance w tempie 120-140 skoków na minutę, zachowując miękkie lądowanie na śródstopiu.",
                mediaUrl = null
            ),

            // MOBILNOŚĆ
            ExerciseEntity(
                title = "Rotacja w klęku",
                category = ExerciseCategory.MOBILITY,
                targetMuscleOrSkill = "Mobilizacja kręgosłupa piersiowego",
                instructions = "Przyjmij pozycję klęku podpartego, jedną rękę zegnij i złap się za głowę, następnie prowadź rękę do góry aż do uczucia oporu.",
                mediaUrl = null
            ),
            ExerciseEntity(
                title = "Otwieranie klatki piersiowej",
                category = ExerciseCategory.MOBILITY,
                targetMuscleOrSkill = "Mobilność kręgosłupa piersiowego",
                instructions = "Połóż się na plecach i zegnij nogi w kolanach, połóż ręce wzdłuż ciała a następnie przenieś je za głowę pilnując aby nie odrywać od ziemi odcinka lędźwiowego kręgosłupa.",
                mediaUrl = null
            ),
            ExerciseEntity(
                title = "Rozciaganie mięsnia czworogłowego",
                category = ExerciseCategory.MOBILITY,
                targetMuscleOrSkill = "Elastyczność zginaczy biodra i przodu uda",
                instructions = "Ustaw się w pozycji do klęku, wejdź w wykrok drugą nogą i wyprostuj tułów oraz wypychaj biodro do przodu. Przytrzymaj pozycję przez 60 sekund na stronę.",
                mediaUrl = null
            )
        )
        exerciseDao.insertExercises(exercises)
    }

    suspend fun seedMockUsers(userDao: UserDao) {
        val rafalUser = UserEntity(
            username = "rafal",
            email = "rafal@athletiq.com",
            password = "password123",
            firstName = "Rafał",
            lastName = "Żuk",
            dob = "1974-07-09",
            sport = "Tenis",
            skillLevel = "Advanced",
            playerLevel = PlayerLevel.AMATEUR,
            trainingAvailability = setOf("Wednesday", "Thursday", "Tuesday"),
            primaryGoals = setOf("Increase Agility")
        )
        val dianaUser = UserEntity(
            username = "diana",
            email = "diana@athletiq.com",
            password = "dianadiana",
            firstName = "Diana",
            lastName = "Kowalska",
            dob = "1995-04-12",
            sport = "Tenis",
            skillLevel = "Intermediate",
            playerLevel = PlayerLevel.AMATEUR,
            trainingAvailability = setOf("Monday", "Friday"),
            primaryGoals = setOf("Match Endurance")
        )
        userDao.insertUser(rafalUser)
        userDao.insertUser(dianaUser)
    }

    suspend fun seedMockInjuries(injuryDao: InjuryDao) {
        injuryDao.clearAllInjuries()
        val today = LocalDate.now()
        val mockInjury = InjuryRecordEntity(
            username = "rafal",
            bodyPart = "Bark",
            injuryDate = today.minusDays(16),
            isRecovered = false,
            notes = "Uraz stożka rotatorów (faza ostra)"
        )
        injuryDao.insertInjuryRecord(mockInjury)
    }

    suspend fun seedMockWorkouts(workoutDao: WorkoutDao) {
        val today = LocalDate.now()
        val monday = today.minusDays(today.dayOfWeek.value.toLong() - 1)

        val sampleSessions = listOf(
            // Rafał's workouts
            WorkoutSessionEntity(
                username = "rafal",
                title = "Trening taktyczny & serwis",
                type = WorkoutType.TENNIS_PRACTICE,
                scheduledDate = monday,
                plannedDurationMinutes = 90,
                location = "Kort miejski",
                startTime = "09:00 - 10:30",
                isCompleted = true,
                rpeScore = 6,
                actualDurationMinutes = 90
            ),
            WorkoutSessionEntity(
                username = "rafal",
                title = "Trening motoryczny",
                type = WorkoutType.STRENGTH,
                scheduledDate = monday.plusDays(1),
                plannedDurationMinutes = 60,
                location = "Siłownia",
                startTime = "17:00 - 18:00",
                isCompleted = true,
                rpeScore = 7,
                actualDurationMinutes = 60
            ),
            WorkoutSessionEntity(
                username = "rafal",
                title = "Dzień regeneracji",
                type = WorkoutType.RECOVERY,
                scheduledDate = monday.plusDays(2),
                plannedDurationMinutes = 0,
                location = "",
                startTime = "",
                isCompleted = true,
                rpeScore = 0
            ),
            WorkoutSessionEntity(
                username = "rafal",
                title = "Mecz ligowy",
                type = WorkoutType.TENNIS_MATCH,
                scheduledDate = monday.plusDays(3),
                plannedDurationMinutes = 120,
                location = "Kort centralny",
                startTime = "16:00 - 18:00",
                isCompleted = false
            ),
            WorkoutSessionEntity(
                username = "rafal",
                title = "Wyciszenie & reset mentalny",
                type = WorkoutType.MENTAL,
                scheduledDate = monday.plusDays(4),
                plannedDurationMinutes = 15,
                location = "",
                startTime = "",
                isCompleted = false
            ),
            // Diana's workouts
            WorkoutSessionEntity(
                username = "diana",
                title = "Trening ogólnorozwojowy Diany",
                type = WorkoutType.CONDITIONING,
                scheduledDate = monday,
                plannedDurationMinutes = 45,
                location = "Park miejski",
                startTime = "10:00 - 10:45",
                isCompleted = true,
                rpeScore = 5,
                actualDurationMinutes = 45
            ),
            WorkoutSessionEntity(
                username = "diana",
                title = "Sparing tenisowy Diany",
                type = WorkoutType.TENNIS_PRACTICE,
                scheduledDate = monday.plusDays(4),
                plannedDurationMinutes = 60,
                location = "Kort kryty",
                startTime = "18:00 - 19:00",
                isCompleted = false
            )
        )

        sampleSessions.forEach { workoutDao.insertSession(it) }
    }
}