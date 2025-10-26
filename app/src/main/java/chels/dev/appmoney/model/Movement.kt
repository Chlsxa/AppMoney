package chels.dev.appmoney.model

data class Movement(
    val id: Int = 0,
    val type: String, // "Ingreso" o "Gasto"
    val description: String,
    val category: String,
    val amount: Double,
    val date: String // Formato: "yyyy-MM-dd"
)