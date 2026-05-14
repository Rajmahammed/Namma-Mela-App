package com.nammamela.app

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nammamela.app.data.NammaMelaDatabase
import com.nammamela.app.data.RoomApplauseComment
import com.nammamela.app.data.RoomDramaShow
import com.nammamela.app.data.RoomTicket
import com.nammamela.app.data.SeatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.*

enum class AppScreen {
    Login,
    ManagerHome,
    AddShow,
    AudienceHome,
    Booking,
    Payment,
    TicketConfirmation,
    ApplauseWall,
    MyTickets
}

class NammaMelaViewModel(application: Application) : AndroidViewModel(application) {
    private val database = NammaMelaDatabase.getDatabase(application)
    private val dao = database.dao()

    var currentScreen by mutableStateOf(AppScreen.Login)
    var selectedLanguage by mutableStateOf(AppLanguage.English)
    var selectedShow by mutableStateOf<DramaShow?>(null)
    var selectedSeats by mutableStateOf(setOf<String>())
    var lastBookedTicket by mutableStateOf<Ticket?>(null)
    
    // State for Full Screen QR
    var fullScreenTicketId by mutableStateOf<String?>(null)

    val shows = dao.observeShows().map { list ->
        list.map { it.toDramaShow() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val applause = dao.observeApplause().map { list ->
        list.map { it.toApplauseComment() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val myTickets = dao.observeTickets().map { list ->
        list.map { roomTicket ->
            val show = shows.value.find { it.id == roomTicket.showId }
            roomTicket.toTicket(show)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addShow(title: String, troupe: String, village: String, date: String, language: String, price: Int, description: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val id = (shows.value.maxOfOrNull { it.id } ?: 0) + 1
            val newShow = RoomDramaShow(id, title, troupe, village, date, language, price, description, "")
            dao.insertShow(newShow)
        }
    }

    fun removeShow(showId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteShow(showId)
            dao.deleteTicketsForShow(showId)
        }
    }

    fun bookTicket(cardNumber: String? = null) {
        val show = selectedShow ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val ticketId = "TKT-" + UUID.randomUUID().toString().take(8).uppercase()
            val totalAmount = show.price * selectedSeats.size
            val bookingTime = java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())
            
            val ticket = Ticket(ticketId, show, selectedSeats, totalAmount, bookingTime)
            val roomTicket = RoomTicket.from(ticket, show.id)
            dao.insertTicket(roomTicket)

            val updatedBookedSeats = show.bookedSeats + selectedSeats
            dao.updateBookedSeats(show.id, SeatUtils.toSeatText(updatedBookedSeats))
            
            launch(Dispatchers.Main) {
                lastBookedTicket = ticket
                currentScreen = AppScreen.TicketConfirmation
            }
        }
    }

    fun postApplause(author: String, village: String, message: String, rating: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val comment = RoomApplauseComment(0, author, village, message, rating)
            dao.insertApplauseComment(comment)
        }
    }
}
