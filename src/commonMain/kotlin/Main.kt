package org.example


import kotlinx.coroutines.*
import kotlinx.datetime.Clock // Importa specificamente questo
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

enum class TodoCycle
{
    PAST,
    FUTURE,
    CURRENT,
    CUSTOM,
    ALL
}

data class TodoList(
    val id_evento :Int = 0,
    val nomeEvento:String= "", // Nome dell'evento
    val descrizione:String = "", // Descrizione
    val alert: Boolean = false, // imposta true se ad esempio è necessaria una notifica
    val date:String = "", // la data dell'evento
    val atTime : String = "", // l'ora
    var notified: Boolean=false // imposta true se è giò passato
)
/*
TODO Servirà per la parte grafica
data class TodoListBox(
    var todoVar : MutableList<TodoList> = mutableListOf(),
    var filteredTodoList : MutableList<TodoList> = mutableListOf(),
    var currentTodo : TodoList = TodoList()
)*/

class Todo(){
    private var todoVar : MutableList<TodoList> = mutableListOf()
    private var filteredTodoList : MutableList<TodoList> = mutableListOf()
    private var currentTodo : TodoList = TodoList()
    private var id_evento = 0

    fun addTodo(nomeEvento:String,
                descrizione:String,
                alert: Boolean,
                dateEvent:String,
                atTimeEvent: String) {

        todoVar.add(TodoList(id_evento,nomeEvento = nomeEvento, descrizione = descrizione, alert = alert,date=dateEvent, atTime = atTimeEvent))
        id_evento++

    }

    // TODO Aggiorna la todo list, eventualmente chiamare  setForListEvent() per aggiornare anche la lista filtrata
    fun updateValueEvent(idEvento: Int,updateTodoList: TodoList){

        val oldEvent = todoVar[idEvento]
        val tmpIdEvento = oldEvent.id_evento

        val eventUpdated = oldEvent.copy(
            id_evento = tmpIdEvento,
            nomeEvento = updateTodoList.nomeEvento.ifEmpty { oldEvent.nomeEvento },
            descrizione = updateTodoList.descrizione.ifEmpty { oldEvent.descrizione },
            date = updateTodoList.date.ifEmpty { oldEvent.date },
            atTime = updateTodoList.atTime.ifEmpty { oldEvent.atTime }
        )

        todoVar[idEvento] = eventUpdated

    }

    // TODO Aggiorna la variabile ALERT, eventualmente chiamare  setForListEvent() per aggiornare anche la lista filtrata
    fun updateAlarmNotify(idEvento: Int,uWantANotify: Boolean){
        val oldEvent = todoVar[idEvento]

        val eventUpdated = oldEvent.copy(
           alert = uWantANotify
        )
        todoVar[idEvento] = eventUpdated
        setForListEvent()
    }

    // TODO Ritorna oggi come data
    fun getToday() : String {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        return "${now.year}-${now.monthNumber.toString().padStart(2, '0')}-${now.dayOfMonth.toString().padStart(2, '0')}"
    }
    private fun getNowTimeStr(): String {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        return "${now.hour.toString().padStart(2, '0')}:${now.minute.toString().padStart(2, '0')}"
    }

    // TODO Carica la lista degli eventi nella lista filterdTodoList se del giorno attuale,Passati o futuri a partire dalla data
    // data formato 2026-01-02
    fun setForListEvent(date:String = this.getToday(),
                        customHour:String = "",
                        todoOpz: TodoCycle = TodoCycle.FUTURE,
                        customFilter : MutableList<TodoList> = mutableListOf()){

        val hour = customHour.ifEmpty {  getNowTimeStr() } //LocalTime.parse(LocalTime.now().format(formatter)).toString()

        val filtered = when(todoOpz)
        {
            TodoCycle.FUTURE-> todoVar.filter { it-> it.date >= date && it.atTime > hour }
            TodoCycle.PAST -> todoVar.filter { it-> it.date <= date  && it.atTime < hour }
            TodoCycle.CURRENT -> todoVar.filter { it -> it.atTime == hour && it.date == date }
            TodoCycle.ALL -> todoVar.filter { it -> it.atTime > "" }
            else -> customFilter
        }
        filteredTodoList = filtered.toMutableList()
    }

    // TODO Se è un evento imposta su true la notifica di esecuzione e lo rimuove dalla lista mutabile
    // TODO GESTIRE IL DOPPIO EVENTO ALLA STESSSA ORA
    fun listenAtTimeEvent(onEventFired:(TodoList)->Unit) : Boolean{

        val time = getNowTimeStr()

        filteredTodoList.forEachIndexed{ index,value->
            if(time == value.atTime && !value.notified)
            {
                filteredTodoList[index].notified = true
                currentTodo = filteredTodoList[index]
                onEventFired(currentTodo)
                removeEventPast(currentTodo)
                return true
            }
        }
        return false
    }


    // TODO Ritorna il numero di eventi rimasti
    fun getRemainEventsCount(): Int  { return filteredTodoList.size }

    // TODO Ritorna la lista originale
    fun getTodoList(): List<TodoList> { return todoVar }

    // TODO Ritorna la lista filtrata
    fun getFilteredTodoList(): List<TodoList> { return filteredTodoList }

    // TODO Rimuove l'evento dalla lista filtrata(nel caso sia un evento FUTURE)
    fun getCurrentTodo(): TodoList { return currentTodo }

    // TODO Rimuove un evento dalla lista
    private fun removeEventPast(event: TodoList){
        filteredTodoList.remove(event)

        println("The event ${event.nomeEvento} has been removed from the list")
    }
}


//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
fun main(): kotlin.Unit = runBlocking{

    val todoObj = Todo()
    val date = todoObj.getToday()

    todoObj.addTodo("TV","guardare la tv",true, dateEvent =date, "11:19")
    todoObj.addTodo("Uscire","Prendere la legna",false, dateEvent =date,"11:19")
    todoObj.addTodo("Nanna","Andare a dormire",true, dateEvent=date, "11:21")

    todoObj.updateValueEvent(1, TodoList(nomeEvento = "Tv Prova SAMSUNG"))
    todoObj.updateAlarmNotify(1,true)
    todoObj.setForListEvent(todoOpz = TodoCycle.ALL)
    var tmp = todoObj.getFilteredTodoList()
        println("Events saved in MutableList")
    tmp.forEach{ value->
        println("Nome -> ${value.nomeEvento}\nDescrizione -> ${value.descrizione}\nAllarme impostato?  -> ${value.alert}\nData/Ora? -> ${value.date}/${value.atTime}\n")
    }

    todoObj.setForListEvent()

    launch{
        println("Waiting for an Event.....")
        while (isActive) {
            todoObj.listenAtTimeEvent() { it ->
                println("It's Arrived the Event Just Now\n")
                if (it.alert) println("Request notitification for this event\n")
                println("${TodoCycle.FUTURE.name} Orario: ${it.atTime} in data ${it.date}\nEvento: ${it.nomeEvento}\nMemo: ${it.descrizione}\nAllarme Attivo:${it.alert}")
            }
            delay(1000)
        }
    }
    // Ascolta la console aspettando il tasto invio per insire un nuovo todo
    launch{
        while(isActive)
        {

            // Usiamo readlnOrNull per evitare il crash EOF
            val trigger = readlnOrNull()

            if (trigger == null) {
                // Se siamo nel terminale di IntelliJ e dà errore,
                // aspettiamo un po' per non mandare la CPU al 100%
                delay(5000)
                continue
            }
                println("Insert Name Event")

                val name = readln()
                println("Insert Description Event")
                val description = readln()

                println("Insert Date Event")
                val idate = readln()
                println("Insert Hour Event")
                val ihour = readln()
            val finalDate = if (idate == "today") date else idate
                todoObj.addTodo(name,description,true,finalDate,ihour)

                todoObj.setForListEvent()
                tmp = todoObj.getFilteredTodoList()
                println("Events saved in MutableList")
                tmp.forEach{ value->
                    println("descrizione -> ${value.descrizione} Allarme impostato?  -> ${value.alert} A che ora? -> ${value.atTime}")
                }



        }
    }
}