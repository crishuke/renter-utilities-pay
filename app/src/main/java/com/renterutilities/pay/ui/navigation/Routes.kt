package com.renterutilities.pay.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val PAY = "pay/{utilityId}"
    const val RECEIPT = "receipt/{confirmationCode}"

    fun pay(utilityId: String) = "pay/$utilityId"
    fun receipt(confirmationCode: String) = "receipt/$confirmationCode"
}
