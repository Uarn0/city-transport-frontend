package com.example.citytransport.screen.state

import com.example.citytransport.data.dvo.ScanResultDvo
import com.example.citytransport.data.dvo.ShiftDvo

data class ScannerState(
    val isChecking: Boolean = false,
    val shift: ShiftDvo? = null,
    val result: ScanResultDvo? = null,
    val error: String? = null
)