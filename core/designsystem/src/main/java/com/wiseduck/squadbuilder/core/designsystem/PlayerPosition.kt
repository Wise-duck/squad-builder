package com.wiseduck.squadbuilder.core.designsystem

import androidx.compose.ui.graphics.Color
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens

enum class PlayerPosition(val abbr: String, val color: Color) {
    FW("FW", SquadColorTokens.PositionFw),
    MF("MF", SquadColorTokens.PositionMf),
    DF("DF", SquadColorTokens.PositionDf),
    GK("GK", SquadColorTokens.PositionGk),

    ST("ST", SquadColorTokens.PositionFw),
    CF("CF", SquadColorTokens.PositionFw),
    LW("LW", SquadColorTokens.PositionFw),
    RW("RW", SquadColorTokens.PositionFw),
    LF("LF", SquadColorTokens.PositionFw),
    RF("RF", SquadColorTokens.PositionFw),

    CAM("CAM", SquadColorTokens.PositionMf),
    LAM("LAM", SquadColorTokens.PositionMf),
    RAM("RAM", SquadColorTokens.PositionMf),
    CM("CM", SquadColorTokens.PositionMf),
    LCM("LCM", SquadColorTokens.PositionMf),
    RCM("RCM", SquadColorTokens.PositionMf),
    LM("LM", SquadColorTokens.PositionMf),
    RM("RM", SquadColorTokens.PositionMf),
    CDM("CDM", SquadColorTokens.PositionMf),
    LDM("LDM", SquadColorTokens.PositionMf),
    RDM("RDM", SquadColorTokens.PositionMf),

    CB("CB", SquadColorTokens.PositionDf),
    LCB("LCB", SquadColorTokens.PositionDf),
    RCB("RCB", SquadColorTokens.PositionDf),
    LB("LB", SquadColorTokens.PositionDf),
    RB("RB", SquadColorTokens.PositionDf),
    LWB("LWB", SquadColorTokens.PositionDf),
    RWB("RWB", SquadColorTokens.PositionDf),
    ;

    companion object {
        fun getColor(position: String): Color {
            return entries.find { it.abbr.equals(position, ignoreCase = true) }?.color ?: Color.White
        }
    }
}
