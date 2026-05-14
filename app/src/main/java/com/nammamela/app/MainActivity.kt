package com.nammamela.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nammamela.app.ui.theme.NammaMelaTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NammaMelaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: NammaMelaViewModel = viewModel()
                    AppContent(viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppContent(viewModel: NammaMelaViewModel) {
    val lang = viewModel.selectedLanguage
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(2500) // Show splash for 2.5 seconds
        showSplash = false
    }

    if (showSplash) {
        SplashScreen(lang)
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            lang.label("Namma Mela", "ನಮ್ಮ ಮೇಳ"),
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        if (viewModel.currentScreen != AppScreen.Login) {
                            IconButton(onClick = {
                                viewModel.currentScreen = when (viewModel.currentScreen) {
                                    AppScreen.ManagerHome -> AppScreen.Login
                                    AppScreen.AddShow -> AppScreen.ManagerHome
                                    AppScreen.AudienceHome -> AppScreen.Login
                                    AppScreen.Booking -> AppScreen.AudienceHome
                                    AppScreen.Payment -> AppScreen.Booking
                                    AppScreen.TicketConfirmation -> AppScreen.AudienceHome
                                    AppScreen.ApplauseWall -> AppScreen.AudienceHome
                                    AppScreen.MyTickets -> AppScreen.AudienceHome
                                    else -> AppScreen.Login
                                }
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        }
                    },
                    actions = {
                        TextButton(onClick = {
                            viewModel.selectedLanguage = if (lang == AppLanguage.English) AppLanguage.Kannada else AppLanguage.English
                        }) {
                            Text(if (lang == AppLanguage.English) "ಕನ್ನಡ" else "English", color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                when (viewModel.currentScreen) {
                    AppScreen.Login -> LoginScreen(viewModel)
                    AppScreen.ManagerHome -> ManagerHomeScreen(viewModel)
                    AppScreen.AddShow -> AddShowScreen(viewModel)
                    AppScreen.AudienceHome -> AudienceHomeScreen(viewModel)
                    AppScreen.Booking -> BookingScreen(viewModel)
                    AppScreen.Payment -> PaymentScreen(viewModel)
                    AppScreen.TicketConfirmation -> TicketConfirmationScreen(viewModel)
                    AppScreen.ApplauseWall -> ApplauseWallScreen(viewModel)
                    AppScreen.MyTickets -> MyTicketsScreen(viewModel)
                }
            }
        }

        // Full Screen QR Dialog
        viewModel.fullScreenTicketId?.let { ticketId ->
            FullScreenQrDialog(ticketId) {
                viewModel.fullScreenTicketId = null
            }
        }
    }
}

@Composable
fun SplashScreen(lang: AppLanguage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.TheaterComedy,
            contentDescription = null,
            modifier = Modifier.size(120.dp),
            tint = MaterialTheme.colorScheme.onPrimary
        )
        Spacer(Modifier.height(16.dp))
        Text(
            lang.label("Namma Mela", "ನಮ್ಮ ಮೇಳ"),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onPrimary
        )
        Text(
            lang.label("Traditional Drama Booking", "ಸಾಂಪ್ರದಾಯಿಕ ನಾಟಕ ಬುಕಿಂಗ್"),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
        )
    }
}

@Composable
fun FullScreenQrDialog(ticketId: String, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "TICKET ID: $ticketId",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 32.dp)
                )
                TicketQr(ticketId = ticketId, size = 300.dp, cellSize = 24.dp)
                Spacer(Modifier.height(32.dp))
                Text(
                    "Click anywhere to close",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun LoginScreen(viewModel: NammaMelaViewModel) {
    val lang = viewModel.selectedLanguage
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.TheaterComedy,
            contentDescription = null,
            modifier = Modifier.size(100.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(24.dp))
        Text(
            lang.label("Welcome to Namma Mela", "ನಮ್ಮ ಮೇಳಕ್ಕೆ ಸ್ವಾಗತ"),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(48.dp))
        Button(
            onClick = { viewModel.currentScreen = AppScreen.ManagerHome },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text(lang.label("Login as Manager", "ವ್ಯವಸ್ಥಾಪಕರಾಗಿ ಲಾಗಿನ್ ಮಾಡಿ"))
        }
        Spacer(Modifier.height(16.dp))
        OutlinedButton(
            onClick = { viewModel.currentScreen = AppScreen.AudienceHome },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text(lang.label("Login as Audience", "ಪ್ರೇಕ್ಷಕರಾಗಿ ಲಾಗಿನ್ ಮಾಡಿ"))
        }
    }
}

@Composable
fun ManagerHomeScreen(viewModel: NammaMelaViewModel) {
    val lang = viewModel.selectedLanguage
    val shows by viewModel.shows.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                lang.label("Show Management", "ಪ್ರದರ್ಶನ ನಿರ್ವಹಣೆ"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Button(onClick = { viewModel.currentScreen = AppScreen.AddShow }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(lang.label("Add Show", "ಪ್ರದರ್ಶನ ಸೇರಿಸಿ"))
            }
        }
        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            val totalRevenue = shows.sumOf { it.bookedSeats.size * it.price }
            val totalBooked = shows.sumOf { it.bookedSeats.size }
            Column(modifier = Modifier.padding(16.dp)) {
                Text(lang.label("Business Overview", "ವ್ಯವಹಾರದ ಅವಲೋಕನ"), fontWeight = FontWeight.Bold)
                Text(lang.label("Total Revenue: Rs $totalRevenue", "ಒಟ್ಟು ಆದಾಯ: Rs $totalRevenue"))
                Text(lang.label("Total Booked Seats: $totalBooked", "ಒಟ್ಟು ಬುಕ್ ಆದ ಸೀಟುಗಳು: $totalBooked"))
            }
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(shows) { show ->
                CardPanel {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(show.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("${show.village} | ${show.date}")
                            val total = 40
                            val booked = show.bookedSeats.size
                            val left = total - booked
                            Text(
                                lang.label(
                                    "Booked: $booked | Left: $left",
                                    "ಬುಕ್ ಆಗಿದೆ: $booked | ಬಾಕಿ: $left"
                                ),
                                color = if (left < 5) Color.Red else MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(onClick = { viewModel.removeShow(show.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddShowScreen(viewModel: NammaMelaViewModel) {
    val lang = viewModel.selectedLanguage
    var title by remember { mutableStateOf("") }
    var troupe by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(lang.label("Add New Show", "ಹೊಸ ಪ್ರದರ್ಶನ ಸೇರಿಸಿ"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(lang.label("Title", "ಶೀರ್ಷಿಕೆ")) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = troupe, onValueChange = { troupe = it }, label = { Text(lang.label("Troupe", "ತಂಡ")) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = village, onValueChange = { village = it }, label = { Text(lang.label("Village", "ಗ್ರಾಮ")) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text(lang.label("Date & Time", "ದಿನಾಂಕ ಮತ್ತು ಸಮಯ")) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            value = price,
            onValueChange = { if (it.all { char -> char.isDigit() }) price = it },
            label = { Text(lang.label("Price per Seat", "ಪ್ರತಿ ಸೀಟಿನ ಬೆಲೆ")) },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text(lang.label("Description", "ವಿವರಣೆ")) }, modifier = Modifier.fillMaxWidth(), minLines = 3)

        Button(
            onClick = {
                if (title.isNotBlank() && price.isNotBlank()) {
                    viewModel.addShow(title, troupe, village, date, "Kannada", price.toInt(), description)
                    viewModel.currentScreen = AppScreen.ManagerHome
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text(lang.label("Save Show", "ಪ್ರದರ್ಶನ ಉಳಿಸಿ"))
        }
    }
}

@Composable
fun AudienceHomeScreen(viewModel: NammaMelaViewModel) {
    val lang = viewModel.selectedLanguage
    val shows by viewModel.shows.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(lang.label("Available Shows", "ಲಭ್ಯವಿರುವ ಪ್ರದರ್ಶನಗಳು"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row {
                IconButton(onClick = { viewModel.currentScreen = AppScreen.MyTickets }) {
                    Icon(Icons.Default.ConfirmationNumber, contentDescription = "My Tickets", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = { viewModel.currentScreen = AppScreen.ApplauseWall }) {
                    Icon(Icons.Default.Chat, contentDescription = "Applause Wall", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(shows) { show ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        viewModel.selectedShow = show
                        viewModel.currentScreen = AppScreen.Booking
                    },
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(show.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("${show.village} | ${show.date}", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        Text(show.description, maxLines = 2)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            lang.label("Price: Rs ${show.price}", "ಬೆಲೆ: Rs ${show.price}"),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookingScreen(viewModel: NammaMelaViewModel) {
    val lang = viewModel.selectedLanguage
    val show = viewModel.selectedShow ?: return
    var selectedLocal by remember { mutableStateOf(setOf<String>()) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(show.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(show.village, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(16.dp))

        StageLabel(lang)
        Spacer(Modifier.height(16.dp))

        val rows = listOf("A", "B", "C", "D", "E")
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            rows.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    (1..8).forEach { num ->
                        val seatId = "$row$num"
                        val isBooked = show.bookedSeats.contains(seatId)
                        val isSelected = selectedLocal.contains(seatId)

                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .size(32.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    when {
                                        isBooked -> Color.Gray
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                                .clickable(enabled = !isBooked) {
                                    selectedLocal = if (isSelected) selectedLocal - seatId else selectedLocal + seatId
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(seatId, fontSize = 10.sp, color = if (isSelected) Color.White else Color.Black)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        val totalAmount = selectedLocal.size * show.price
        Text(
            lang.label("Selected: ${selectedLocal.size} seats | Total: Rs $totalAmount", "ಆಯ್ದ ಸೀಟುಗಳು: ${selectedLocal.size} | ಒಟ್ಟು: Rs $totalAmount"),
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                if (selectedLocal.isNotEmpty()) {
                    viewModel.selectedSeats = selectedLocal
                    viewModel.currentScreen = AppScreen.Payment
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            enabled = selectedLocal.isNotEmpty()
        ) {
            Text(lang.label("Proceed to Payment", "ಪಾವತಿಗೆ ಮುಂದುವರಿಯಿರಿ"))
        }
    }
}

@Composable
fun PaymentScreen(viewModel: NammaMelaViewModel) {
    val lang = viewModel.selectedLanguage
    var paymentMode by remember { mutableStateOf("card") } // "card" or "counter"
    var cardNumber by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(lang.label("Choose Payment Method", "ಪಾವತಿ ವಿಧಾನವನ್ನು ಆಯ್ಕೆಮಾಡಿ"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { paymentMode = "card" }) {
            RadioButton(selected = paymentMode == "card", onClick = { paymentMode = "card" })
            Text(lang.label("Credit/Debit Card", "ಕ್ರೆಡಿಟ್/ಡೆಬಿಟ್ ಕಾರ್ಡ್"))
        }

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { paymentMode = "counter" }) {
            RadioButton(selected = paymentMode == "counter", onClick = { paymentMode = "counter" })
            Text(lang.label("Pay at Counter", "ಕೌಂಟರ್‌ನಲ್ಲಿ ಪಾವತಿಸಿ"))
        }

        Divider(modifier = Modifier.padding(vertical = 8.dp))

        if (paymentMode == "card") {
            OutlinedTextField(
                value = cardNumber,
                onValueChange = { if (it.length <= 16 && it.all { c -> c.isDigit() }) cardNumber = it },
                label = { Text(lang.label("Card Number", "ಕಾರ್ಡ್ ಸಂಖ್ಯೆ")) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = expiry,
                    onValueChange = { if (it.length <= 5) expiry = it },
                    label = { Text(lang.label("Expiry (MM/YY)", "ಅವಧಿ ಮುಕ್ತಾಯ")) },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = cvv,
                    onValueChange = { if (it.length <= 3 && it.all { c -> c.isDigit() }) cvv = it },
                    label = { Text("CVV") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        } else {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Text(
                    lang.label("You can pay directly at the village drama counter before the show starts.", "ಶೋ ಪ್ರಾರಂಭವಾಗುವ ಮೊದಲು ನೀವು ನೇರವಾಗಿ ಗ್ರಾಮದ ನಾಟಕ ಕೌಂಟರ್‌ನಲ್ಲಿ ಪಾವತಿಸಬಹುದು."),
                    modifier = Modifier.padding(16.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {
                if (paymentMode == "card") {
                    if (cardNumber.length == 16) {
                        viewModel.bookTicket(cardNumber)
                    }
                } else {
                    viewModel.bookTicket()
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            enabled = if (paymentMode == "card") (cardNumber.length == 16 && expiry.isNotEmpty() && cvv.length == 3) else true
        ) {
            val amount = (viewModel.selectedShow?.price ?: 0) * viewModel.selectedSeats.size
            Text(if (paymentMode == "card") lang.label("Pay Rs $amount", "ಪಾವತಿಸಿ Rs $amount") else lang.label("Confirm Booking", "ಬುಕಿಂಗ್ ದೃಢೀಕರಿಸಿ"))
        }
    }
}

@Composable
fun TicketConfirmationScreen(viewModel: NammaMelaViewModel) {
    val lang = viewModel.selectedLanguage
    val ticket = viewModel.lastBookedTicket ?: return

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(64.dp))
        Text(lang.label("Booking Confirmed!", "ಬುಕಿಂಗ್ ದೃಢೀಕರಿಸಲಾಗಿದೆ!"), color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold, fontSize = 24.sp)

        TicketCard(ticket = ticket, language = lang, viewModel = viewModel)

        Button(onClick = { viewModel.currentScreen = AppScreen.AudienceHome }, modifier = Modifier.fillMaxWidth()) {
            Text(lang.label("Back to Home", "ಮುಖಪುಟಕ್ಕೆ ಹಿಂತಿರುಗಿ"))
        }
    }
}

@Composable
fun MyTicketsScreen(viewModel: NammaMelaViewModel) {
    val lang = viewModel.selectedLanguage
    val tickets by viewModel.myTickets.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(lang.label("My Tickets", "ನನ್ನ ಟಿಕೆಟ್‌ಗಳು"), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        if (tickets.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(lang.label("No tickets booked yet.", "ಇನ್ನೂ ಯಾವುದೇ ಟಿಕೆಟ್‌ಗಳನ್ನು ಬುಕ್ ಮಾಡಿಲ್ಲ."), color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(tickets) { ticket ->
                    if (ticket.show != null) {
                        TicketCard(ticket = ticket, language = lang, viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun ApplauseWallScreen(viewModel: NammaMelaViewModel) {
    val lang = viewModel.selectedLanguage
    val applause by viewModel.applause.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Default.Add, contentDescription = "Add Applause", tint = Color.White)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Text(lang.label("Applause Wall", "ಅಪ್ಪಾಸ್ ವಾಲ್"), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(applause) { comment ->
                    ApplauseCard(comment)
                }
            }
        }
    }

    if (showDialog) {
        var author by remember { mutableStateOf("") }
        var village by remember { mutableStateOf("") }
        var message by remember { mutableStateOf("") }
        var rating by remember { mutableStateOf(5) }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(lang.label("Post Your Applause", "ನಿಮ್ಮ ಪ್ರಶಂಸೆಯನ್ನು ಪೋಸ್ಟ್ ಮಾಡಿ")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text(lang.label("Your Name", "ನಿಮ್ಮ ಹೆಸರು")) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = village, onValueChange = { village = it }, label = { Text(lang.label("Village", "ಗ್ರಾಮ")) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text(lang.label("Comment", "ಅಭಿಪ್ರಾಯ")) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(lang.label("Rating: ", "ರೇಟಿಂಗ್: "))
                        (1..5).forEach { i ->
                            IconButton(onClick = { rating = i }) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    tint = if (i <= rating) Color(0xFFFFC107) else Color.LightGray
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (author.isNotBlank() && message.isNotBlank()) {
                        viewModel.postApplause(author, village, message, rating)
                        showDialog = false
                    }
                }) {
                    Text(lang.label("Post", "ಪೋಸ್ಟ್ ಮಾಡಿ"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(lang.label("Cancel", "ರದ್ದುಮಾಡಿ"))
                }
            }
        )
    }
}

@Composable
fun TicketCard(
    ticket: Ticket,
    language: AppLanguage,
    viewModel: NammaMelaViewModel
) {
    CardPanel {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { viewModel.fullScreenTicketId = ticket.id },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    ticket.show.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text("${ticket.show.village} | ${ticket.show.date}")
                Text(
                    language.label(
                        "Seats: ${ticket.seats.joinToString(", ")}",
                        "ಸೀಟ್‌ಗಳು: ${ticket.seats.joinToString(", ")}"
                    )
                )
                Text(
                    language.label(
                        "Paid: Rs ${ticket.totalAmount}",
                        "ಪಾವತಿಸಲಾಗಿದೆ: Rs ${ticket.totalAmount}"
                    ),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            TicketQr(ticket.id)
        }
    }
}

@Composable
private fun TicketQr(
    ticketId: String,
    size: androidx.compose.ui.unit.Dp = 100.dp,
    cellSize: androidx.compose.ui.unit.Dp = 8.dp
) {
    Column(
        modifier = Modifier
            .size(size)
            .background(Color.White, RoundedCornerShape(4.dp))
            .border(1.dp, Color.Black, RoundedCornerShape(4.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val seed = ticketId.map { it.code }.sum()
        val gridCount = 9
        repeat(gridCount) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                repeat(gridCount) { column ->
                    val finder = (row < 3 && column < 3) || (row < 3 && column > 5) || (row > 5 && column < 3)
                    val filled = finder || ((row * gridCount + column + seed) % 3 == 0)
                    Box(
                        modifier = Modifier
                            .size(cellSize / (size / 100.dp).coerceAtLeast(1f))
                            .background(if (filled) Color.Black else Color.White)
                    )
                }
            }
        }
    }
}

@Composable
private fun ApplauseCard(comment: ApplauseComment) {
    CardPanel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(comment.author, fontWeight = FontWeight.Bold)
                Text(comment.village, style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(comment.message)
        Spacer(Modifier.height(6.dp))
        Row {
            repeat(comment.rating) {
                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun CardPanel(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
private fun StageLabel(language: AppLanguage) {
    Box(
        modifier = Modifier.fillMaxWidth().height(32.dp).clip(RoundedCornerShape(4.dp)).background(MaterialTheme.colorScheme.secondary),
        contentAlignment = Alignment.Center
    ) {
        Text(language.label("STAGE", "ವೇದಿಕೆ"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

private fun AppLanguage.label(en: String, kn: String): String {
    return if (this == AppLanguage.Kannada) kn else en
}
