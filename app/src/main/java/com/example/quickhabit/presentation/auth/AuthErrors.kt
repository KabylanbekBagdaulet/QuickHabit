package com.example.quickhabit.presentation.auth

import androidx.annotation.StringRes
import com.example.quickhabit.R
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

// Текст ошибки берём из strings.xml: возвращаем id строки
@StringRes
fun Throwable.toUserMessage(): Int = when (this) {
    is FirebaseAuthWeakPasswordException -> R.string.error_weak_password
    is FirebaseAuthInvalidCredentialsException -> R.string.error_wrong_credentials
    is FirebaseAuthInvalidUserException -> R.string.error_wrong_credentials
    is FirebaseAuthUserCollisionException -> R.string.error_email_taken
    is FirebaseNetworkException -> R.string.error_no_connection_short
    else -> R.string.error_generic
}