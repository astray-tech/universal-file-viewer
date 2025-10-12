package com.mahmood.universalFileViewer.presentation.viewer_screens.JsonViewerScreen

import java.util.regex.Pattern

 val regexUrl = Pattern.compile(
    "^((https|http|ftp|rtsp|mms)?://)"
            + "?(([\\da-z_!~*'().&=+$%-]+: )?[\\da-z_!~*'().&=+$%-]+@)?"
            + "((\\d{1,3}\\.){3}\\d{1,3}"
            + "|"
            + "([\\da-z_!~*'()-]+\\.)*"
            + "([\\da-z][\\da-z-]{0,61})?[\\da-z]\\."
            + "[a-z]{2,6})"
            + "(:\\d{1,4})?"
            + "((/?)|"
            + "(/[\\da-z_!~*'().;?:@&=+$,%#-]+)+/?)$",
    Pattern.CASE_INSENSITIVE
)