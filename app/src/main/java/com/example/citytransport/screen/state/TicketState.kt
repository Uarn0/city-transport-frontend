package com.example.citytransport.screen.state

data class TicketOption(
    val id: String,
    val type: Int,
    val title: String,
    val subtitle: String,
    val price: Double,
    val bonus: Double,
    val isBonusTrip: Boolean = false
)
data class TicketState(
    val profileId: Int = 1,
    val options: List<TicketOption> = emptyList(),
    val selectedOption: String? = null,
    val tripsCount: Int = 0,
    val bonusBalance: Int = 32
) {
    val tripsUntilBonus: Int get() = (TRIPS_FOR_BONUS - tripsCount).coerceAtLeast(0)
    val bonusUnlocked: Boolean get() = tripsCount >= TRIPS_FOR_BONUS

    companion object {
        const val TRIPS_FOR_BONUS = 10
    }
}
