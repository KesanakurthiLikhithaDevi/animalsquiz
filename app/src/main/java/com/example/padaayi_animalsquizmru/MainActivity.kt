package com.example.padaayi_animalsquizmru


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.material3.Button
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape // For Card rounded corners
import androidx.compose.material3.ButtonDefaults // For custom button colors
import androidx.compose.ui.graphics.Color // For setting background and text colors
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.style.TextDecoration
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.text.ClickableText
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import kotlinx.coroutines.delay
import android.media.MediaPlayer
import androidx.compose.runtime.DisposableEffect



import com.example.padaayi_animalsquizmru.ui.theme.Padaayi_AnimalsQuizmruTheme

// Font setup
val navBharatiFont = FontFamily(
    Font(R.font.navbharati, weight = FontWeight.Normal)
)
val teluguFont = FontFamily(Font(R.font.noto_sans_telugu, weight = FontWeight.Normal)) // example Telugu font


// Data model

data class AnimalQuestion(
    val imageRes: Int,
    val correctAnswer: String,
    val options: List<String>
)

val questionList = listOf(
    AnimalQuestion(R.drawable.lion, "సింహం", listOf("సింహం", "ఏనుగు", "చిరుతపులి")),
    AnimalQuestion(R.drawable.elephant, "ఏనుగు", listOf("చిరుతపులి", "సింహం", "ఏనుగు")),
    AnimalQuestion(R.drawable.cheetah, "చిరుతపులి", listOf("ఏనుగు", "చిరుతపులి", "పులి")),
    AnimalQuestion(R.drawable.dog, "కుక్క", listOf("పిల్లి", "కుక్క", "పంది")),
    AnimalQuestion(R.drawable.cat, "పిల్లి", listOf("కుక్క", "చిరుతపులి", "పిల్లి")),
    AnimalQuestion(R.drawable.monkey, "కొండపాము", listOf("ఏనుగు", "కొండపాము", "కుక్క")),
    AnimalQuestion(R.drawable.tiger, "పులి", listOf("సింహం", "పులి", "చిరుతపులి"))
)
class MainActivity : ComponentActivity() {

        private lateinit var mediaPlayer: MediaPlayer

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)

            // 🔊 Initialize and start the music
            mediaPlayer = MediaPlayer.create(this, R.raw.vidushi_music)
            mediaPlayer.isLooping = true // Repeat forever
            mediaPlayer.start()

            enableEdgeToEdge()
            setContent {
                Padaayi_AnimalsQuizmruTheme {
                    QuizNavHost()
                }
            }
        }

        override fun onDestroy() {
            super.onDestroy()
            // 🔇 Release resources
            mediaPlayer.release()
        }
    }






@Composable
fun QuizNavHost() {
    val navController = rememberNavController()
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                onStartClick = {
                    currentQuestionIndex = 0
                    score = 0
                    navController.navigate("quiz")
                },
                navController = navController // ✅ Pass this!
            )
        }


        composable("quiz") {
            if (currentQuestionIndex < questionList.size) {
                AnimalQuizWithNavigation(
                    question = questionList[currentQuestionIndex],
                    onAnswerSelected = { correct -> if (correct) score++ },
                    onNext = {
                        currentQuestionIndex++
                        if (currentQuestionIndex < questionList.size) {
                            navController.navigate("quiz") {
                                popUpTo("quiz") { inclusive = true }
                            }
                        } else {
                            navController.navigate("result")
                        }
                    }
                )
            }
        }

        composable("result") {
            ResultScreen(
                score = score,
                total = questionList.size,
                onRetry = {
                    currentQuestionIndex = 0
                    score = 0
                    navController.navigate("quiz") {
                        popUpTo("home") { inclusive = false }
                    }
                },
                onHome = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }

        // ✅ Add this at the bottom of the same NavHost block
        composable("about") {
            AboutScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
@Composable
fun PadaayiLogo(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.padaayi_logo),
        contentDescription = "Padaayi Logo",
        modifier = modifier
            .size(64.dp) // You can adjust size
            .padding(8.dp),
        contentScale = ContentScale.Fit
    )
}





@Composable
fun HomeScreen(
    onStartClick: () -> Unit,
    navController: NavController
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Background Image
        Image(
            painter = painterResource(id = R.drawable.home_background),
            contentDescription = "Home Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )



        // Foreground UI Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "నమస్తే ",
                fontSize = 28.sp,
                fontFamily = teluguFont
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "🐾 పడాయీ   జంతు క్విజ్ 🐾",
                fontSize = 26.sp,
                fontFamily = teluguFont
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(onClick = onStartClick) {
                Text("క్విజ్ ప్రారంభించండి", fontFamily = teluguFont)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = {
                navController.navigate("about")
            }) {
                Text("భారతి స్క్రిప్ట్ గురించి", fontFamily = teluguFont)
            }
        }
    }
}

@Composable
fun ResultScreen(score: Int, total: Int, onRetry: () -> Unit, onHome: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {


        Image(
            painter = painterResource(id = R.drawable.result_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )

        Card(
            elevation = CardDefaults.cardElevation(8.dp),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "🎉 క్విజ్ పూర్తైంది 🎉", fontSize = 24.sp, fontFamily = teluguFont)
                Spacer(modifier = Modifier.height(8.dp))
                Text("మీ స్కోరు: $score / $total", fontSize = 18.sp, fontFamily = teluguFont)
                Spacer(modifier = Modifier.height(8.dp))
                Text("ధన్యవాదాలు!", fontSize = 16.sp, fontFamily = teluguFont)
                Spacer(modifier = Modifier.height(8.dp))

                // 🎻 Acknowledgment
                Text(
                    text = "🎻 సంగీతం: విదుషి కన్యాకుమారి గారి క్లాసికల్ మ్యూజిక్",
                    fontSize = 14.sp,
                    fontFamily = teluguFont,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row {
                    Button(onClick = onHome) {
                        Text("🏠 హోం", fontFamily = teluguFont)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = onRetry) {
                        Text("🔄 మళ్లీ ప్రయత్నించండి", fontFamily = teluguFont)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ✅ New Footer Section
               5
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "📧 likkivmsl@gmail.com",
                    fontSize = 15.sp,
                    color = Color.Black
                )
                Text(
                    text = "📧 sivanandini7888@gmail.com",
                    fontSize = 15.sp,
                    color = Color.Black
                )
                Text(
                    text = "Made with ❤️ by MRU Students",
                    fontSize = 16.sp,
                    color = Color.Black
                )
            }
        }
    }
}









@Composable
fun AnimalImageViewer(currentIndex: Int) {
    val animalImages = listOf(
        R.drawable.elephant,
        R.drawable.tiger,
        R.drawable.lion,
        R.drawable.monkey,
        R.drawable.dog,
        R.drawable.cat,
        R.drawable.cheetah
    )

    Image(
        painter = painterResource(id = animalImages[currentIndex]),
        contentDescription = "Animal Image",
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .padding(8.dp)
    )
}

@Composable
fun AnimalQuizScreen() {
    var currentQuestionIndex by remember { mutableStateOf(0) }

    Box(modifier = Modifier.fillMaxSize()) {


        // Background image
        Image(
            painter = painterResource(id = R.drawable.quiz_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.2f // light overlay
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Card with animal image
            Card(
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            ) {
                AnimalImageViewer(currentIndex = currentQuestionIndex)
            }

            // TODO: Add question options below this
        }
    }
}




@Composable
fun AnimalQuizWithNavigation(
    question: AnimalQuestion,
    onAnswerSelected: (Boolean) -> Unit,
    onNext: () -> Unit
) {
    var answered by remember(question) { mutableStateOf(false) }
    var isCorrect by remember(question) { mutableStateOf(false) }
    var timeLeft by remember(question) { mutableStateOf(5) } // 5 seconds countdown

    // Timer logic
    LaunchedEffect(key1 = question) {
        timeLeft = 5
        while (timeLeft > 0 && !answered) {
            delay(1000)
            timeLeft--
        }

        if (!answered) {
            answered = true
            isCorrect = false
            delay(1000)
            onAnswerSelected(false)
            onNext()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Background image
        Image(
            painter = painterResource(id = R.drawable.quiz_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.2f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // Timer display
            Text(
                text = "సమయం: $timeLeft సెకన్లు",
                fontFamily = teluguFont,
                fontSize = 18.sp,
                color = Color.Red
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Animal image
            Image(
                painter = painterResource(id = question.imageRes),
                contentDescription = "Animal",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.5f)
                    .padding(8.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Options
            question.options.forEach { option ->
                Button(
                    onClick = {
                        if (!answered) {
                            answered = true
                            isCorrect = option == question.correctAnswer
                        }
                    },
                    enabled = !answered,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7986CB))
                ) {
                    Text(
                        text = option,
                        fontFamily = navBharatiFont,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                }
            }

            if (answered) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (isCorrect) "సరైనది!" else "తప్పు",
                    fontFamily = navBharatiFont,
                    fontSize = 20.sp
                )

                LaunchedEffect(key1 = answered) {
                    delay(1000)
                    onAnswerSelected(isCorrect)
                    onNext()
                }
            }
        }
    }
}



@Composable
fun ShowAnimalImage() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.lion),
            contentDescription = "Lion ",
            contentScale = ContentScale.Crop
        )
    }
}
@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val linkStyle = TextStyle(color = Color.Blue, textDecoration = TextDecoration.Underline)
    Box(
            modifier = Modifier
                .fillMaxSize()


        ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PadaayiLogo() // ✅ Shows the Padaayi logo


            // other UI...
        }


        Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(WindowInsets.systemBars.asPaddingValues())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "భారతి స్క్రిప్ట్ గురించి",
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    fontFamily = teluguFont,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "భారతి అనేది భారతదేశానికి సాధార‌ణ లిపిగా ప్రతిపాదించబడుతుంది. యూరోప్‌లోని భిన్న భాష‌ల కోసం రోమ‌న్ లిపిని సాధార‌ణంగా వాడ‌తారు...",
                            fontSize = 16.sp,
                            fontFamily = teluguFont,
                            color = Color.DarkGray
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "వెబ్ లింకులు:",
                            fontWeight = FontWeight.Bold,
                            fontFamily = teluguFont
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        val links = listOf(
                            "https://bharatiscript.org",
                            "https://www.nptel.ac.in",
                            "https://arvindguptatoys.com"
                        )

                        links.forEach { url ->
                            ClickableText(
                                text = AnnotatedString(url),
                                style = linkStyle,
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    context.startActivity(intent)
                                }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = onBack,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text("వెనక్కి వెళ్లండి", fontFamily = teluguFont)
                        }
                    }
                }
            }
        }
    }




    @Composable
    fun Greeting(name: String, modifier: Modifier = Modifier) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(text = "Hello $name!", modifier = Modifier.padding(8.dp))

            Image(
                painter = painterResource(id = R.drawable.lion),
                contentDescription = "Animal Image",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .padding(top = 16.dp),
                contentScale = ContentScale.Crop
            )
        }
    }







@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Padaayi_AnimalsQuizmruTheme {
        Greeting("Android")
    }
}

