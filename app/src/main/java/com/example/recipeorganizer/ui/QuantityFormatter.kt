package com.example.recipeorganizer.ui

import kotlin.math.round

//global function to display fractional units for decimal quantities
fun formatQuantity(quantity: Double): String {
    val wholeQuantity = quantity.toInt()
    val fractionalQuantity = quantity - wholeQuantity
    val roundedFraction = round((fractionalQuantity *1000))/1000
    val fractionString =
        when(roundedFraction) {
            0.0 -> ""
            0.125 -> "1/8"
            0.25 -> "1/4"
            0.333 -> "1/3"
            0.375 -> "3/8"
            0.5 -> "1/2"
            0.625 -> "5/8"
            0.667 -> "2/3"
            0.75 -> "3/4"
            0.875 -> "7/8"
            else -> null
        }
    if (fractionString == null) {
        return quantity.toString()
    }
    if (fractionString == "") {
        return wholeQuantity.toString()
    }
    if (wholeQuantity == 0) {
        return fractionString
    }
    return ("$wholeQuantity $fractionString")

}