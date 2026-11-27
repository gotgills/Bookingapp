package com.example.bookmyshow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class AppUser(
    val id: Int,
    var name: String,
    var email: String,
    var phone: String,
    var password: String,
    var isActive: Boolean = true
)

data class ReviewItem(
    val user: String,
    val rating: Int,
    val comment: String
)

data class ShowItem(
    val id: Int,
    var title: String,
    var category: String,
    var venue: String,
    var location: String,
    var offer: String,
    var rating: Double,
    var bookingCharge: Double,
    var ticketPrice: Double,
    var duration: String,
    var description: String,
    var dates: List<String> = listOf("Today, Nov 27", "Tomorrow, Nov 28"),
    var times: List<String> = listOf("10:30 AM", "02:15 PM", "06:30 PM", "09:45 PM"),
    val reviews: MutableList<ReviewItem> = mutableListOf()
)

data class VenueItem(
    val id: Int,
    var name: String,
    var location: String,
    var screens: Int
)

data class BookingRecord(
    val bookingId: String,
    val userName: String,
    val userEmail: String,
    val userPhone: String,
    val showTitle: String,
    val venue: String,
    val dateTime: String,
    val seats: List<String>,
    val totalAmount: Double,
    val paymentMethod: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFF43F5E),
                    secondary = Color(0xFF38BDF8),
                    background = Color(0xFF0F172A),
                    surface = Color(0xFF1E293B),
                    onPrimary = Color.White,
                    onBackground = Color(0xFFF8FAFC),
                    onSurface = Color(0xFFF8FAFC)
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    BookMyShowApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookMyShowApp() {
    val users = remember {
        mutableStateListOf(
            AppUser(1, "Shreyash Duwadi", "shreyash@demo.com", "9841000000", "pass123", true),
            AppUser(2, "Aarav Sharma", "aarav@demo.com", "9801112233", "pass123", true),
            AppUser(3, "Priya Thapa", "priya@demo.com", "9812233445", "pass123", false)
        )
    }

    val venues = remember {
        mutableStateListOf(
            VenueItem(1, "QFX Civil Mall", "Sundhara, Kathmandu", 3),
            VenueItem(2, "QFX Chhaya Center", "Thamel, Kathmandu", 3),
            VenueItem(3, "Big Movies", "Kamalpokhari, Kathmandu", 3)
        )
    }

    val shows = remember {
        mutableStateListOf(
            ShowItem(
                id = 101,
                title = "Interstellar: IMAX Re-Release",
                category = "Movies",
                venue = "QFX Civil Mall",
                location = "Sundhara, Kathmandu",
                offer = "15% OFF via eSewa",
                rating = 4.9,
                bookingCharge = 35.0,
                ticketPrice = 450.0,
                duration = "2h 49m",
                description = "A team of explorers travel through a wormhole in space in an attempt to ensure humanity's survival.",
                reviews = mutableStateListOf(
                    ReviewItem("Shreyash", 5, "Incredible sound and visuals on the big screen!"),
                    ReviewItem("Aarav", 5, "A timeless sci-fi masterpiece.")
                )
            ),
            ShowItem(
                id = 102,
                title = "Dune: Part Two",
                category = "Movies",
                venue = "QFX Chhaya Center",
                location = "Thamel, Kathmandu",
                offer = "Free Popcorn Combo",
                rating = 4.8,
                bookingCharge = 30.0,
                ticketPrice = 400.0,
                duration = "2h 46m",
                description = "Paul Atreides unites with Chani and the Fremen while seeking revenge against the conspirators who destroyed his family.",
                reviews = mutableStateListOf(
                    ReviewItem("Priya", 5, "Stunning cinematography and score.")
                )
            ),
            ShowItem(
                id = 103,
                title = "Kathmandu Comedy Night Live",
                category = "Comedy",
                venue = "Big Movies",
                location = "Kamalpokhari, Kathmandu",
                offer = "Buy 2 Get 1 Free",
                rating = 4.6,
                bookingCharge = 25.0,
                ticketPrice = 500.0,
                duration = "1h 45m",
                description = "An evening of stand-up comedy featuring Nepal's top comedians performing brand-new sets.",
                reviews = mutableStateListOf()
            )
        )
    }

    val bookings = remember {
        mutableStateListOf(
            BookingRecord(
                "BMS-8841", "Shreyash Duwadi", "shreyash@demo.com", "9841000000",
                "Interstellar: IMAX Re-Release", "QFX Civil Mall", "Today, Nov 27 • 06:30 PM",
                listOf("D4", "D5"), 935.0, "eSewa (9841000000)"
            )
        )
    }

    var isAdminMode by remember { mutableStateOf(false) }
    var currentUser by remember { mutableStateOf<AppUser?>(users.first()) }
    var selectedShow by remember { mutableStateOf<ShowItem?>(null) }
    var pendingBooking by remember { mutableStateOf<BookingRecord?>(null) }
    var confirmedTicket by remember { mutableStateOf<BookingRecord?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Movie, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Book My Show", fontWeight = FontWeight.Bold, fontSize = 19.sp)
                    }
                },
                actions = {
                    FilterChip(
                        selected = !isAdminMode,
                        onClick = { isAdminMode = false },
                        label = { Text("User", fontSize = 12.sp) }
                    )
                    Spacer(Modifier.width(6.dp))
                    FilterChip(
                        selected = isAdminMode,
                        onClick = { isAdminMode = true },
                        label = { Text("Admin", fontSize = 12.sp) }
                    )
                    Spacer(Modifier.width(8.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E293B))
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (isAdminMode) {
                AdminPanelScreen(users = users, shows = shows, venues = venues, bookings = bookings)
            } else {
                when {
                    currentUser == null -> {
                        AuthScreen(users = users, onLoginSuccess = { currentUser = it })
                    }
                    confirmedTicket != null -> {
                        TicketConfirmationScreen(
                            booking = confirmedTicket!!,
                            onDone = {
                                confirmedTicket = null
                                pendingBooking = null
                                selectedShow = null
                            }
                        )
                    }
                    pendingBooking != null -> {
                        BookingAndPaymentScreen(
                            booking = pendingBooking!!,
                            onBack = { pendingBooking = null },
                            onPaymentSuccess = { finalRecord ->
                                bookings.add(0, finalRecord)
                                confirmedTicket = finalRecord
                            }
                        )
                    }
                    selectedShow != null -> {
                        ShowDetailScreen(
                            show = selectedShow!!,
                            user = currentUser!!,
                            onBack = { selectedShow = null },
                            onProceedToBooking = { draft -> pendingBooking = draft }
                        )
                    }
                    else -> {
                        ShowListingsScreen(
                            user = currentUser!!,
                            shows = shows,
                            onSelectShow = { selectedShow = it },
                            onLogout = { currentUser = null }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AuthScreen(users: MutableList<AppUser>, onLoginSuccess: (AppUser) -> Unit) {
    var isRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("shreyash@demo.com") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("pass123") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (isRegister) "Create Account" else "Welcome Back",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (isRegister) "Register to book movie & event tickets" else "Log in with your credentials",
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        if (isRegister) {
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = phone, onValueChange = { phone = it },
                label = { Text("Phone Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
        }

        OutlinedTextField(
            value = email, onValueChange = { email = it },
            label = { Text("Email ID") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        errorMsg?.let {
            Text(it, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {
                errorMsg = null
                if (isRegister) {
                    if (name.isBlank() || email.isBlank() || phone.isBlank() || password.isBlank()) {
                        errorMsg = "All fields are required."
                    } else if (users.any { it.email.equals(email, ignoreCase = true) }) {
                        errorMsg = "Email is already registered."
                    } else {
                        val newUser = AppUser(users.size + 1, name, email, phone, password, true)
                        users.add(newUser)
                        onLoginSuccess(newUser)
                    }
                } else {
                    val found = users.find { it.email.equals(email, ignoreCase = true) && it.password == password }
                    if (found != null) onLoginSuccess(found)
                    else errorMsg = "Invalid email or password."
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text(if (isRegister) "Register" else "Log In", fontWeight = FontWeight.Bold)
        }

        TextButton(
            onClick = { isRegister = !isRegister; errorMsg = null },
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp)
        ) {
            Text(if (isRegister) "Already have an account? Log In" else "New user? Register here")
        }
    }
}

@Composable
fun ShowListingsScreen(
    user: AppUser,
    shows: List<ShowItem>,
    onSelectShow: (ShowItem) -> Unit,
    onLogout: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Movies", "Comedy", "Events")

    val suggestions = remember(searchQuery, shows) {
        if (searchQuery.length >= 2) {
            shows.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                        it.venue.contains(searchQuery, ignoreCase = true) ||
                        it.location.contains(searchQuery, ignoreCase = true)
            }
        } else emptyList()
    }

    val filteredShows = shows.filter { show ->
        val matchesCat = selectedCategory == "All" || show.category.equals(selectedCategory, ignoreCase = true)
        val matchesSearch = searchQuery.isBlank() ||
                show.title.contains(searchQuery, ignoreCase = true) ||
                show.venue.contains(searchQuery, ignoreCase = true) ||
                show.location.contains(searchQuery, ignoreCase = true)
        matchesCat && matchesSearch
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Hi, ${user.name}", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            TextButton(onClick = onLogout) { Text("Log Out") }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search movies, venues, or locations...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (suggestions.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF334155))
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    suggestions.take(3).forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectShow(item) }
                                .padding(vertical = 8.dp, horizontal = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(item.venue, color = Color.LightGray, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) }
                )
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(filteredShows) { show ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onSelectShow(show) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(show.title, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFACC15), modifier = Modifier.size(18.dp))
                                Text(" ${show.rating}", fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("${show.venue} • ${show.location}", color = Color.LightGray, fontSize = 13.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color(0xFF064E3B),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = show.offer,
                                    color = Color(0xFF6EE7B7),
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "NPR ${show.ticketPrice.toInt()} (+${show.bookingCharge.toInt()} fee)",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShowDetailScreen(
    show: ShowItem,
    user: AppUser,
    onBack: () -> Unit,
    onProceedToBooking: (BookingRecord) -> Unit
) {
    var selectedDate by remember { mutableStateOf(show.dates.first()) }
    var selectedTime by remember { mutableStateOf(show.times.first()) }
    val selectedSeats = remember { mutableStateListOf<String>() }
    var newReviewText by remember { mutableStateOf("") }

    val rows = listOf("A", "B", "C", "D")
    val cols = listOf(1, 2, 3, 4, 5, 6)

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF334155)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Theaters, contentDescription = null, modifier = Modifier.size(42.dp), tint = MaterialTheme.colorScheme.primary)
                Text("${show.category} • ${show.duration}", color = Color.LightGray, fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(show.title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("${show.venue} (${show.location}) • ★ ${show.rating}", color = Color.LightGray, fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))
        Text(show.description, fontSize = 14.sp, color = Color(0xFFCBD5E1))

        HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp))

        Text("Select Date & Showtime", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
            show.dates.forEach { d ->
                FilterChip(selected = selectedDate == d, onClick = { selectedDate = d }, label = { Text(d) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            show.times.forEach { t ->
                FilterChip(selected = selectedTime == t, onClick = { selectedTime = t }, label = { Text(t) })
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp))

        Text("Select Seats (NPR ${show.ticketPrice.toInt()} each)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(Modifier.height(8.dp))
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                cols.forEach { col ->
                    val seatId = "$row$col"
                    val isSelected = selectedSeats.contains(seatId)
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF334155))
                            .clickable {
                                if (isSelected) selectedSeats.remove(seatId) else selectedSeats.add(seatId)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(seatId, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        val subtotal = selectedSeats.size * show.ticketPrice
        val total = if (selectedSeats.isEmpty()) 0.0 else subtotal + show.bookingCharge

        Button(
            onClick = {
                onProceedToBooking(
                    BookingRecord(
                        bookingId = "BMS-${(1000..9999).random()}",
                        userName = user.name,
                        userEmail = user.email,
                        userPhone = user.phone,
                        showTitle = show.title,
                        venue = show.venue,
                        dateTime = "$selectedDate • $selectedTime",
                        seats = selectedSeats.toList(),
                        totalAmount = total,
                        paymentMethod = ""
                    )
                )
            },
            enabled = selectedSeats.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Continue (${selectedSeats.size} Seats • NPR ${total.toInt()})", fontWeight = FontWeight.Bold)
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        Text("Customer Reviews (${show.reviews.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Row(modifier = Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = newReviewText,
                onValueChange = { newReviewText = it },
                placeholder = { Text("Write a review...") },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                if (newReviewText.isNotBlank()) {
                    show.reviews.add(0, ReviewItem(user.name, 5, newReviewText))
                    newReviewText = ""
                }
            }) { Text("Post") }
        }
        show.reviews.forEach { rev ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("${rev.user} • ★ ${rev.rating}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(rev.comment, fontSize = 13.sp, color = Color.LightGray)
                }
            }
        }
    }
}

@Composable
fun BookingAndPaymentScreen(
    booking: BookingRecord,
    onBack: () -> Unit,
    onPaymentSuccess: (BookingRecord) -> Unit
) {
    var isConfirmed by remember { mutableStateOf(false) }
    var selectedGateway by remember { mutableStateOf("eSewa") }
    var paymentNumber by remember { mutableStateOf(booking.userPhone) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }

        Text("Booking Order Summary", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(booking.showTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Venue: ${booking.venue}")
                Text("Date & Time: ${booking.dateTime}")
                Text("Seat Numbers: ${booking.seats.joinToString(", ")}", fontWeight = FontWeight.SemiBold)
                Text("Email ID: ${booking.userEmail}")
                Text("Phone Number: ${booking.userPhone}")
                HorizontalDivider()
                Text(
                    "Total Price: NPR ${booking.totalAmount.toInt()}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        if (!isConfirmed) {
            Button(
                onClick = { isConfirmed = true },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("View & Confirm Order", fontWeight = FontWeight.Bold)
            }
        } else {
            Text("Payment Options", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                listOf("eSewa", "Khalti", "Mobile Banking").forEach { method ->
                    FilterChip(
                        selected = selectedGateway == method,
                        onClick = { selectedGateway = method },
                        label = { Text(method) }
                    )
                }
            }
            OutlinedTextField(
                value = paymentNumber,
                onValueChange = { paymentNumber = it },
                label = { Text("Wallet / Account Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    onPaymentSuccess(booking.copy(paymentMethod = "$selectedGateway ($paymentNumber)"))
                },
                enabled = paymentNumber.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Pay NPR ${booking.totalAmount.toInt()} Now", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun TicketConfirmationScreen(booking: BookingRecord, onDone: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(12.dp))
        Text("Booking Confirmed!", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Booking ID: ${booking.bookingId}", color = Color.LightGray)
        Spacer(Modifier.height(20.dp))

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(booking.showTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("${booking.venue} • ${booking.dateTime}")
                Text("Seats: ${booking.seats.joinToString(", ")}")
                Text("Paid: NPR ${booking.totalAmount.toInt()} via ${booking.paymentMethod}")
            }
        }
        Spacer(Modifier.height(24.dp))
        Button(onClick = onDone, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("Back to Shows")
        }
    }
}

@Composable
fun AdminPanelScreen(
    users: MutableList<AppUser>,
    shows: MutableList<ShowItem>,
    venues: MutableList<VenueItem>,
    bookings: List<BookingRecord>
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Dashboard", "Users", "Shows", "Venues")

    var newUserName by remember { mutableStateOf("") }
    var newUserEmail by remember { mutableStateOf("") }
    var newShowTitle by remember { mutableStateOf("") }
    var newVenueName by remember { mutableStateOf("") }

    val totalEarnings = bookings.sumOf { it.totalAmount }
    val activeUsersCount = users.count { it.isActive }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(selected = selectedTab == index, onClick = { selectedTab = index }, text = { Text(title) })
            }
        }

        Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
            when (selectedTab) {
                0 -> {
                    Text("Admin Data Control Dashboard", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiCard("Total Users", "${users.size}", Modifier.weight(1f))
                        KpiCard("Active Users", "$activeUsersCount", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiCard("Listed Cinemas", "${venues.size}", Modifier.weight(1f))
                        KpiCard("Listed Shows", "${shows.size}", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiCard("Total Bookings", "${bookings.size}", Modifier.weight(1f))
                        KpiCard("Total Earnings", "NPR ${totalEarnings.toInt()}", Modifier.weight(1f))
                    }
                }
                1 -> {
                    Text("Manage Users", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = newUserName, onValueChange = { newUserName = it }, label = { Text("Name") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = newUserEmail, onValueChange = { newUserEmail = it }, label = { Text("Email") }, modifier = Modifier.weight(1f))
                        Button(onClick = {
                            if (newUserName.isNotBlank() && newUserEmail.isNotBlank()) {
                                users.add(AppUser(users.size + 1, newUserName, newUserEmail, "9800000000", "pass123", true))
                                newUserName = ""; newUserEmail = ""
                            }
                        }) { Text("Add") }
                    }
                    users.forEach { u ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(u.name, fontWeight = FontWeight.Bold)
                                    Text("${u.email} • ${if (u.isActive) "Active" else "Inactive"}", fontSize = 12.sp, color = Color.LightGray)
                                }
                                Row {
                                    TextButton(onClick = {
                                        val idx = users.indexOf(u)
                                        users[idx] = u.copy(isActive = !u.isActive)
                                    }) { Text("Toggle") }
                                    IconButton(onClick = { users.remove(u) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    Text("Manage Shows", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = newShowTitle, onValueChange = { newShowTitle = it }, label = { Text("New Show Title") }, modifier = Modifier.weight(1f))
                        Button(onClick = {
                            if (newShowTitle.isNotBlank()) {
                                shows.add(
                                    ShowItem(
                                        id = (200..999).random(),
                                        title = newShowTitle,
                                        category = "Movies",
                                        venue = venues.firstOrNull()?.name ?: "QFX Civil Mall",
                                        location = "Kathmandu",
                                        offer = "10% Launch Offer",
                                        rating = 4.7,
                                        bookingCharge = 30.0,
                                        ticketPrice = 400.0,
                                        duration = "2h 15m",
                                        description = "Newly added show from Admin Panel."
                                    )
                                )
                                newShowTitle = ""
                            }
                        }) { Text("Add Show") }
                    }
                    shows.forEach { s ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(s.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${s.venue} • NPR ${s.ticketPrice.toInt()}", fontSize = 12.sp, color = Color.LightGray)
                                }
                                IconButton(onClick = { shows.remove(s) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Show", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
                3 -> {
                    Text("Manage Cinemas & Venues", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = newVenueName, onValueChange = { newVenueName = it }, label = { Text("Venue Name") }, modifier = Modifier.weight(1f))
                        Button(onClick = {
                            if (newVenueName.isNotBlank()) {
                                venues.add(VenueItem(venues.size + 1, newVenueName, "Kathmandu", 3))
                                newVenueName = ""
                            }
                        }) { Text("Add") }
                    }
                    venues.forEach { v ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(v.name, fontWeight = FontWeight.Bold)
                                    Text("${v.location} • ${v.screens} Screens", fontSize = 12.sp, color = Color.LightGray)
                                }
                                IconButton(onClick = { venues.remove(v) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Venue", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KpiCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, fontSize = 12.sp, color = Color.LightGray)
            Spacer(Modifier.height(4.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
        }
    }
}
