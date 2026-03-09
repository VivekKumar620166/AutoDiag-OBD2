package com.vivek.autodiag.core.obd

import com.vivek.autodiag.core.utils.constants.ObdConstants

object AtInitSequence {
    fun default(): List<String> = listOf(
        ObdConstants.AtCommand.ECHO_OFF,
        ObdConstants.AtCommand.LINEFEEDS_OFF,
        ObdConstants.AtCommand.SPACES_ON,
        ObdConstants.AtCommand.AUTO_PROTOCOL,
    )
}
