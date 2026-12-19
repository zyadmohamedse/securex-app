package com.securex.core.designsystem.icon

import com.securex.core.designsystem.R

/**
 * The SecureX icon set: vector drawables generated from "new designs/assets/icons" by
 * tools/svg_to_vector.py. Use with `Icon(painterResource(SecureXIcons.Link), ...)`.
 */
object SecureXIcons {
    val History = R.drawable.sx_solar_history
    val Unlock = R.drawable.sx_solar_unlock
    val Question = R.drawable.sx_solar_question
    val Home = R.drawable.sx_ic_home
    val DevicePhone = R.drawable.sx_ic_device_phone
    val Scan = R.drawable.sx_solar_content_selected
    val Settings = R.drawable.sx_ic_settings
    val SettingsGear = R.drawable.sx_ic_settings_gear
    val Layers = R.drawable.sx_ic_layers
    val Link = R.drawable.sx_ic_link
    val Message = R.drawable.sx_ic_message
    val Wifi = R.drawable.sx_ic_wifi
    val Shield = R.drawable.sx_ic_shield
    val Lock = R.drawable.sx_ic_lock
    val Apps = R.drawable.sx_solar_apps
    val Book = R.drawable.sx_solar_guide
    val Alert = R.drawable.sx_solar_warning
    val Info = R.drawable.sx_ic_info
    val Qr = R.drawable.sx_ic_qr
    val Check = R.drawable.sx_ic_check
    val Database = R.drawable.sx_ic_database
    val Fingerprint = R.drawable.sx_ic_fingerprint
    val Clock = R.drawable.sx_solar_clock
    val External = R.drawable.sx_ic_external
    val Eye = R.drawable.sx_ic_eye
    val Globe = R.drawable.sx_ic_globe
    val Trash = R.drawable.sx_ic_trash
    val Help = R.drawable.sx_ic_help
    val Microphone = R.drawable.sx_ic_microphone
    val Location = R.drawable.sx_ic_location
    val Contacts = R.drawable.sx_ic_contacts
    val Calendar = R.drawable.sx_ic_calendar
    val Phone = R.drawable.sx_ic_phone
    val Media = R.drawable.sx_ic_media
    val Camera = R.drawable.sx_ic_camera
    val List = R.drawable.sx_ic_list
    val Search = R.drawable.sx_ic_search
    val File = R.drawable.sx_ic_file
    val Box = R.drawable.sx_ic_box
    val Clipboard = R.drawable.sx_ic_clipboard
    val Retry = R.drawable.sx_solar_refresh
    val Stop = R.drawable.sx_ic_stop
    val ChevronDown = R.drawable.sx_ic_chevron_down
    val Sun = R.drawable.sx_ic_sun
    val Moon = R.drawable.sx_ic_moon

    /** The gold brand mark (not tinted). */
    val BrandMark = R.drawable.sx_brand_mark

    // Direction-aware: these flip automatically in Arabic (right-to-left).
    val ChevronForward = R.drawable.sx_ic_chevron_forward
    val ArrowBack = R.drawable.sx_ic_arrow_back
    val ArrowForward = R.drawable.sx_ic_arrow_forward
}

/** Bold selected silhouettes and lighter outlines from the approved Solar set. */
internal fun navigationSymbol(icon: Int, selected: Boolean): Int = when (icon) {
    SecureXIcons.Home -> if (selected) {
        R.drawable.sx_solar_home_selected
    } else {
        R.drawable.sx_solar_home
    }

    SecureXIcons.DevicePhone -> if (selected) {
        R.drawable.sx_solar_device_selected
    } else {
        R.drawable.sx_solar_device
    }

    SecureXIcons.Wifi -> if (selected) {
        R.drawable.sx_solar_network_selected
    } else {
        R.drawable.sx_solar_network
    }

    SecureXIcons.Layers -> if (selected) {
        R.drawable.sx_solar_content_selected
    } else {
        R.drawable.sx_solar_content
    }

    SecureXIcons.SettingsGear -> if (selected) {
        R.drawable.sx_solar_settings_selected
    } else {
        R.drawable.sx_solar_settings
    }

    else -> icon
}
